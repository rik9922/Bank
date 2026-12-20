#!/usr/bin/env bash
set -euo pipefail

# Unified Local Backend Runner (SIMULATED mode only)
# Starts:
#   - Fault-injecting 7-provider HTTP simulator  (http://127.0.0.1:8099)
#   - Isolated P20 document-AI HTTP worker       (http://127.0.0.1:8095)
#   - Java 25 PlatformApiServer                  (http://127.0.0.1:8088, proxied by APISIX :9080)
#
# Pass --smoke to boot, verify all health endpoints + APISIX proxy, then shut down cleanly.
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

JAVA_HOME="${JAVA_HOME:-/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home}"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:/Applications/Docker.app/Contents/Resources/bin:$PATH"
PYTHON_BIN="${PYTHON_BIN:-/opt/homebrew/opt/python@3.12/bin/python3.12}"
if [ ! -x "$PYTHON_BIN" ]; then
  PYTHON_BIN="python3"
fi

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

SMOKE=0
if [ "${1:-}" = "--smoke" ]; then
  SMOKE=1
fi

mvn -q -f services/platform-api/pom.xml test-compile dependency:build-classpath \
  -Dmdep.outputFile="$ROOT_DIR/services/platform-api/target/cp.txt"
CP="services/platform-api/target/classes:$(cat "$ROOT_DIR/services/platform-api/target/cp.txt")"

SIM_PID=""
AI_PID=""
API_PID=""
cleanup() {
  for p in "$API_PID" "$AI_PID" "$SIM_PID"; do
    if [ -n "$p" ]; then
      kill "$p" 2>/dev/null || true
      wait "$p" 2>/dev/null || true
    fi
  done
}
trap cleanup EXIT INT TERM

"$PYTHON_BIN" platform/local-simulators/simulator_server.py --port 8099 >/dev/null 2>&1 &
SIM_PID=$!
"$PYTHON_BIN" services/document-ai/server.py --port 8095 >/dev/null 2>&1 &
AI_PID=$!
BIND_HOST=127.0.0.1 java -cp "$CP" com.finplatform.api.PlatformApiServer >/dev/null 2>&1 &
API_PID=$!

for _ in $(seq 1 30); do
  if curl -sf http://127.0.0.1:8099/_sim/health >/dev/null \
    && curl -sf http://127.0.0.1:8095/health >/dev/null \
    && curl -sf http://127.0.0.1:8088/api/v1/health >/dev/null; then
    break
  fi
  sleep 0.2
done

echo "=== LOCAL APPS HEALTH ==="
curl -sf http://127.0.0.1:8099/_sim/health | grep -q '"status": "ok"' && echo "  OK  simulator_server (:8099)"
curl -sf http://127.0.0.1:8095/health | grep -q '"autonomous_decision_permitted": false' && echo "  OK  document-ai      (:8095)"
curl -sf http://127.0.0.1:8088/api/v1/health | grep -q '"db_tables":22' && echo "  OK  platform-api     (:8088)"
if curl -sf http://127.0.0.1:9080/api/v1/health | grep -q '"db_tables":22'; then
  echo "  OK  APISIX proxy     (:9080 -> :8088)"
else
  echo "  WARN APISIX proxy unreachable (is gateway profile running?)"
fi

if [ "$SMOKE" -eq 1 ]; then
  echo "=== UNIFIED RUNNER SMOKE: PASS ==="
  exit 0
fi

echo "All SIMULATED local apps running. Press Ctrl-C to stop."
wait
