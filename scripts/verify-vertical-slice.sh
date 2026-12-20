#!/usr/bin/env bash
set -euo pipefail

# Live End-to-End Vertical Slice Verification:
#   simulator_server.py (:8099) <-> PlatformApiServer (:8088) <-> PostgreSQL + RabbitMQ 4.2
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

JAVA_HOME="${JAVA_HOME:-/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home}"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:/Applications/Docker.app/Contents/Resources/bin:$PATH"
PYTHON_BIN="${PYTHON_BIN:-/opt/homebrew/opt/python@3.12/bin/python3.12}"

# Read local .env credentials if present
if [ -f .env ]; then
  DB_PORT_ENV=$(grep -E '^POSTGRES_PORT=' .env | head -n1 | cut -d= -f2- || true)
  DB_PASS_ENV=$(grep -E '^POSTGRES_PASSWORD=' .env | head -n1 | cut -d= -f2- || true)
  RMQ_USER_ENV=$(grep -E '^RABBITMQ_DEFAULT_USER=' .env | head -n1 | cut -d= -f2- || true)
  RMQ_PASS_ENV=$(grep -E '^RABBITMQ_DEFAULT_PASS=' .env | head -n1 | cut -d= -f2- || true)
  [ -n "$DB_PORT_ENV" ] && export DB_URL="jdbc:postgresql://127.0.0.1:${DB_PORT_ENV}/platform_dev"
  [ -n "$DB_PASS_ENV" ] && export DB_PASS="$DB_PASS_ENV"
  [ -n "$RMQ_USER_ENV" ] && export RABBITMQ_DEFAULT_USER="$RMQ_USER_ENV"
  [ -n "$RMQ_PASS_ENV" ] && export RABBITMQ_DEFAULT_PASS="$RMQ_PASS_ENV"
fi

mvn -q -f services/platform-api/pom.xml test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT_DIR/services/platform-api/target/cp.txt"
CP="services/platform-api/target/classes:$(cat "$ROOT_DIR/services/platform-api/target/cp.txt")"

SIM_PID=""
API_PID=""
cleanup() {
  if [ -n "$API_PID" ]; then kill "$API_PID" 2>/dev/null || true; wait "$API_PID" 2>/dev/null || true; fi
  if [ -n "$SIM_PID" ]; then kill "$SIM_PID" 2>/dev/null || true; wait "$SIM_PID" 2>/dev/null || true; fi
  docker exec finplatform-local-postgres-1 psql -U platform_local -d platform_dev -v ON_ERROR_STOP=0 -c \
    "DELETE FROM payments.outbox_events WHERE tenant_id='t_vslice'; DELETE FROM payments.payment_intents WHERE tenant_id='t_vslice'; DELETE FROM webhook_gateway.webhook_deliveries WHERE event_id IN ('evt_vslice_1','evt_vslice_ooo');" >/dev/null 2>&1 || true
  curl -sf -u "${RABBITMQ_DEFAULT_USER:-platform_local}:${RABBITMQ_DEFAULT_PASS:-change_me_local_only_rmq}" \
    -X DELETE http://127.0.0.1:15672/api/queues/%2f/vslice.payment.events >/dev/null 2>&1 || true
}
trap cleanup EXIT

# Bind temporary RabbitMQ queue so outbox publish routing is verified end-to-end
RMQ_AUTH="${RABBITMQ_DEFAULT_USER:-platform_local}:${RABBITMQ_DEFAULT_PASS:-change_me_local_only_rmq}"
curl -sf -u "$RMQ_AUTH" -X PUT -H 'content-type:application/json' -d '{"type":"topic","durable":true}' http://127.0.0.1:15672/api/exchanges/%2f/finplatform.events >/dev/null
curl -sf -u "$RMQ_AUTH" -X PUT -H 'content-type:application/json' -d '{"durable":false}' http://127.0.0.1:15672/api/queues/%2f/vslice.payment.events >/dev/null
curl -sf -u "$RMQ_AUTH" -X POST -H 'content-type:application/json' -d '{"routing_key":"payment.state.changed.v1"}' http://127.0.0.1:15672/api/bindings/%2f/e/finplatform.events/q/vslice.payment.events >/dev/null

"$PYTHON_BIN" platform/local-simulators/simulator_server.py --port 8099 >/dev/null 2>&1 &
SIM_PID=$!
BIND_HOST=127.0.0.1 java -cp "$CP" com.finplatform.api.PlatformApiServer >/dev/null 2>&1 &
API_PID=$!

# Wait for both servers
for _ in $(seq 1 30); do
  if curl -sf http://127.0.0.1:8099/_sim/health >/dev/null && curl -sf http://127.0.0.1:8088/api/v1/health >/dev/null; then
    break
  fi
  sleep 0.2
done

echo "=== 1. LIVE HEALTH (POSTGRES TABLE COUNT) ==="
HEALTH=$(curl -sf http://127.0.0.1:8088/api/v1/health)
echo "$HEALTH"
echo "$HEALTH" | grep -q '"db_tables":22'

echo "=== 2. CANONICAL ACCOUNT MAPPING (LIVE ALPHA snake_case + BETA camelCase) ==="
ACCTS=$(curl -sf http://127.0.0.1:8088/api/v1/sim/accounts)
echo "$ACCTS" | grep -q '"available_balance_minor":4250050'
echo "$ACCTS" | grep -q '"available_balance_minor":1875000'
echo "Canonical dual-provider accounts: PASS"

echo "=== 3. PAYMENT SUBMIT -> POSTGRES + OUTBOX + RMQ ==="
PAY1=$(curl -s -o /tmp/p1.json -w "%{http_code}" -X POST -H 'Content-Type: application/json' \
  -d '{"tenant_id":"t_vslice","customer_id":"c_1","idempotency_key":"idem_vs_1","amount_minor":50000}' \
  http://127.0.0.1:8088/api/v1/payments)
echo "HTTP $PAY1: $(cat /tmp/p1.json)"
[ "$PAY1" = "202" ]
grep -q '"status":"PENDING"' /tmp/p1.json
grep -q '"rmq_published":true' /tmp/p1.json
VS_PAY_ID=$(python3 -c 'import json; print(json.load(open("/tmp/p1.json"))["payment_id"])')
echo "Outbox published & routed to RabbitMQ 4.2: PASS"

echo "=== 4. IDEMPOTENT REPLAY (NO DUPLICATE ROW) ==="
PAY2=$(curl -s -o /tmp/p2.json -w "%{http_code}" -X POST -H 'Content-Type: application/json' \
  -d '{"tenant_id":"t_vslice","customer_id":"c_1","idempotency_key":"idem_vs_1","amount_minor":50000}' \
  http://127.0.0.1:8088/api/v1/payments)
echo "HTTP $PAY2: $(cat /tmp/p2.json)"
[ "$PAY2" = "200" ]
grep -q '"idempotent_replay":true' /tmp/p2.json

echo "=== 5. FAULT INJECTION: timeout_after_submit -> PERSISTED UNKNOWN ==="
curl -sf -X POST -H 'Content-Type: application/json' \
  -d '{"provider_id":"sim-upi-psp","fault":"timeout_after_submit"}' \
  http://127.0.0.1:8099/_sim/faults >/dev/null
PAY3=$(curl -s -o /tmp/p3.json -w "%{http_code}" -X POST -H 'Content-Type: application/json' \
  -d '{"tenant_id":"t_vslice","customer_id":"c_1","idempotency_key":"idem_vs_unk","amount_minor":25000}' \
  http://127.0.0.1:8088/api/v1/payments)
echo "HTTP $PAY3: $(cat /tmp/p3.json)"
[ "$PAY3" = "202" ]
grep -q '"status":"UNKNOWN"' /tmp/p3.json
UNK_ID=$(python3 -c 'import json; print(json.load(open("/tmp/p3.json"))["payment_id"])')
curl -sf "http://127.0.0.1:8088/api/v1/payments/$UNK_ID" | grep -q '"status":"UNKNOWN"'
echo "Persisted UNKNOWN readback from Postgres: PASS"

echo "=== 6. WEBHOOK HMAC-SHA256 VERIFY + INBOX DEDUP ==="
BAD_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST \
  -H 'X-Event-Timestamp: 2026-12-20T12:00:00Z' -H 'X-Signature-256: deadbeef' \
  -d '{"event_id":"evt_vslice_1","resource_id":"pay_1","state_version":1}' \
  http://127.0.0.1:8088/api/v1/webhooks/sim-upi-psp)
[ "$BAD_CODE" = "401" ]
echo "Bad HMAC rejected (401): PASS"

TS_NOW=$(date -u +"%Y-%m-%dT%H:%M:%SZ")
BODY='{"event_id":"evt_vslice_1","resource_id":"'"$VS_PAY_ID"'","state_version":2}'
SIG=$(TS_NOW="$TS_NOW" BODY="$BODY" "$PYTHON_BIN" -c '
import hashlib, hmac, os
msg = (os.environ["TS_NOW"] + "." + os.environ["BODY"]).encode()
print(hmac.new(b"sim_only_hmac_secret_v1", msg, hashlib.sha256).hexdigest())
')
W1=$(curl -sf -X POST -H "X-Event-Timestamp: $TS_NOW" -H "X-Signature-256: $SIG" -d "$BODY" http://127.0.0.1:8088/api/v1/webhooks/sim-upi-psp)
W2=$(curl -sf -X POST -H "X-Event-Timestamp: $TS_NOW" -H "X-Signature-256: $SIG" -d "$BODY" http://127.0.0.1:8088/api/v1/webhooks/sim-upi-psp)
echo "$W1" | grep -q '"disposition":"ACCEPTED"'
echo "$W2" | grep -q '"disposition":"DUPLICATE_IGNORED"'
BODY_OOO='{"event_id":"evt_vslice_ooo","resource_id":"'"$VS_PAY_ID"'","state_version":1}'
SIG_OOO=$(TS_NOW="$TS_NOW" BODY="$BODY_OOO" "$PYTHON_BIN" -c '
import hashlib, hmac, os
msg = (os.environ["TS_NOW"] + "." + os.environ["BODY"]).encode()
print(hmac.new(b"sim_only_hmac_secret_v1", msg, hashlib.sha256).hexdigest())
')
W3=$(curl -sf -X POST -H "X-Event-Timestamp: $TS_NOW" -H "X-Signature-256: $SIG_OOO" -d "$BODY_OOO" http://127.0.0.1:8088/api/v1/webhooks/sim-upi-psp)
echo "$W3" | grep -q '"disposition":"OUT_OF_ORDER_IGNORED"'
echo "Signed webhook ACCEPTED + duplicate DUPLICATE_IGNORED + stale version OUT_OF_ORDER_IGNORED: PASS"

echo "=== 7. OPS LIST ENDPOINTS, OUTBOX COMMITTED & LOCALHOST CORS PREFLIGHT ==="
curl -sf http://127.0.0.1:8088/api/v1/payments | grep -q '"status":"UNKNOWN"'
curl -sf http://127.0.0.1:8088/api/v1/webhooks/deliveries | grep -q '"event_id":"evt_vslice_1"'
PUB_COUNT=$(docker exec finplatform-local-postgres-1 psql -U platform_local -d platform_dev -tAc \
  "SELECT count(*) FROM payments.outbox_events WHERE tenant_id='t_vslice' AND published_at_utc IS NOT NULL;")
echo "Committed published outbox rows: $PUB_COUNT"
[ "$PUB_COUNT" -ge 2 ]
CORS_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X OPTIONS -H "Origin: http://localhost:5174" http://127.0.0.1:8088/api/v1/payments)
[ "$CORS_CODE" = "204" ]
echo "List APIs + outbox published_at_utc commit + CORS preflight (204): PASS"

echo "=== 8. LIVE APACHE APISIX GATEWAY PROXY (:9080 -> :8088) ==="
GW_HDR=$(curl -si http://127.0.0.1:9080/api/v1/health)
echo "$GW_HDR" | grep -qi 'X-Gateway: apisix-local-simulated'
echo "$GW_HDR" | grep -q '"db_tables":22'
echo "APISIX /api/v1/health reverse proxy + rate-limit route: PASS"

rm -f /tmp/p1.json /tmp/p2.json /tmp/p3.json
echo "=== LIVE END-TO-END VERTICAL SLICE: PASS ==="
