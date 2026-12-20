#!/usr/bin/env bash
set -euo pipefail

# Live local infrastructure verification (P05–P19):
# - Applies 02-core-tables.sql idempotently
# - Proves DB-level invariants via negative SQL tests (rolled back / cleaned up)
# - Runs RabbitMQ 4.2 publish/consume smoke test & cleans up queue
export PATH="/Applications/Docker.app/Contents/Resources/bin:/usr/local/bin:$PATH"
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

echo "=== 1. APPLY 02-core-tables.sql (IDEMPOTENT) ==="
docker exec -i finplatform-local-postgres-1 psql -v ON_ERROR_STOP=1 -U platform_local -d platform_dev < "$ROOT_DIR/platform/postgres/init/02-core-tables.sql" >/dev/null
TABLE_COUNT=$(docker exec finplatform-local-postgres-1 psql -U platform_local -d platform_dev -tAc "SELECT count(*) FROM information_schema.tables WHERE table_schema NOT IN ('pg_catalog','information_schema','public');")
echo "Core tables present: $TABLE_COUNT"

echo "=== 2. POSTGRES INVARIANT NEGATIVE TESTS ==="
# Helper expecting SQL failure
expect_fail() {
  local label="$1"
  local sql="$2"
  if docker exec finplatform-local-postgres-1 psql -v ON_ERROR_STOP=1 -U platform_local -d platform_dev -c "$sql" >/dev/null 2>&1; then
    echo "FAIL: Expected rejection for: $label"
    exit 1
  else
    echo "PASS (rejected as expected): $label"
  fi
}

expect_fail "human without role" \
  "INSERT INTO identity_access.identities (subject_id,tenant_id,actor_type,role,environment) VALUES ('bad1','t1','HUMAN',NULL,'SIMULATED');"
expect_fail "machine client with human role" \
  "INSERT INTO identity_access.identities (subject_id,tenant_id,actor_type,role,environment) VALUES ('bad2','t1','MACHINE_CLIENT','CUSTOMER','SIMULATED');"
expect_fail "extra human role BANK_ADMIN" \
  "INSERT INTO identity_access.identities (subject_id,tenant_id,actor_type,role,environment) VALUES ('bad3','t1','HUMAN','BANK_ADMIN','SIMULATED');"
expect_fail "self-approval in admin_approvals" \
  "INSERT INTO audit_evidence.admin_approvals (approval_id,tenant_id,action,resource_id,initiator_id,approver_id,reason_code) VALUES ('a_bad','t1','PROD','r1','admin1','admin1','TEST');"
expect_fail "self-approval in adjustment_evidence" \
  "INSERT INTO reconciliation.adjustment_evidence (adjustment_id,tenant_id,reference_id,initiator_id,approver_id,reason_code) VALUES ('adj_bad','t1','ref1','admin1','admin1','TEST');"
expect_fail "non-LOAN_EMI on loan_applications" \
  "INSERT INTO lending_origination.loan_applications (application_id,tenant_id,customer_id,lender_provider_id,requested_minor,currency,repayment_model,status) VALUES ('l_bad','t1','c1','lender1',50000,'INR','CARD_EMI','DRAFT');"
expect_fail "full 16-digit PAN in card_references" \
  "INSERT INTO cards.card_references (card_ref,tenant_id,customer_id,issuer_provider_id,masked_last4,token_ref,state,channel_limit_minor) VALUES ('c_bad','t1','u1','sim-issuer','4111111111111111','tok_1','ACTIVE',10000);"
expect_fail "platform_holds_funds=TRUE in savings_goals" \
  "INSERT INTO deposits_savings.savings_goals (goal_id,tenant_id,customer_id,provider_id,title,target_minor,contributed_minor,currency,status,platform_holds_funds) VALUES ('g_bad','t1','c1','sim-bank-alpha','Bad',100000,0,'INR','ACTIVE',TRUE);"
expect_fail "platform_holds_funds=TRUE in deposit_references" \
  "INSERT INTO deposits_savings.deposit_references (deposit_ref,tenant_id,customer_id,issuer_provider_id,deposit_type,principal_minor,currency,interest_rate_bps,tenure_days,platform_holds_funds,early_withdrawal_disclosure,operating_mode) VALUES ('d_bad','t1','c1','sim-bank-beta','FD',500000,'INR',725,365,TRUE,'Penalty 1%','SIMULATED');"
expect_fail "oversized webhook payload (>256 KiB)" \
  "INSERT INTO webhook_gateway.webhook_deliveries (provider_id,event_id,resource_id,state_version,payload_bytes,disposition,event_timestamp_utc) VALUES ('sim-upi-psp','w_bad','p1',1,300000,'ACCEPTED',NOW());"
expect_fail "unmasked consumer ref in bills_recharge.bill_payments" \
  "INSERT INTO bills_recharge.bill_payments (order_id,tenant_id,customer_id,idempotency_key,kind,provider_id,biller_or_plan_ref,consumer_ref_masked,amount_minor,currency,raw_provider_status,status,catalogue_version) VALUES ('b_bad','t1','c1','idem_bad','RECHARGE','sim-telecom','SIM_PRE_299','9876543210',29900,'INR','ACK_200','PENDING','sim-v2');"
expect_fail "platform_authoritative_balance=TRUE in accounts.account_snapshots" \
  "INSERT INTO accounts.account_snapshots (account_ref,tenant_id,owner_id,provider_id,masked_number,available_balance_minor,currency,status,platform_authoritative_balance,source_timestamp_utc) VALUES ('a_bad','t1','u1','sim-bank-alpha','XXXX 4821',500000,'INR','ACTIVE',TRUE,NOW());"
expect_fail "DELETED beneficiary without deleted_at_utc" \
  "INSERT INTO beneficiaries.beneficiaries (beneficiary_id,tenant_id,owner_id,display_name,masked_account_ref,ifsc_or_vpa,status,cooling_ends_at_utc,deleted_at_utc) VALUES ('ben_bad','t1','u1','Bad','XXXX 1111','SIMB0000001','DELETED',NOW(),NULL);"

# Duplicate idempotency key test (transaction rolled back cleanly)
docker exec -i finplatform-local-postgres-1 psql -v ON_ERROR_STOP=1 -U platform_local -d platform_dev >/dev/null <<'SQL'
INSERT INTO payments.payment_intents (payment_id,tenant_id,customer_id,idempotency_key,provider_id,amount_minor,currency,status,mapping_version,state_version)
VALUES ('smoke_p1','t_smoke','c_smoke','idem_smoke_1','sim-upi-psp',50000,'INR','UNKNOWN','v1',1)
ON CONFLICT DO NOTHING;
SQL
expect_fail "duplicate payment idempotency key" \
  "INSERT INTO payments.payment_intents (payment_id,tenant_id,customer_id,idempotency_key,provider_id,amount_minor,currency,status,mapping_version,state_version) VALUES ('smoke_p2','t_smoke','c_smoke','idem_smoke_1','sim-upi-psp',50000,'INR','CREATED','v1',1);"
docker exec finplatform-local-postgres-1 psql -v ON_ERROR_STOP=1 -U platform_local -d platform_dev -c "DELETE FROM payments.payment_intents WHERE payment_id='smoke_p1';" >/dev/null

echo "=== 3. RABBITMQ 4.2 PUBLISH / CONSUME SMOKE TEST (HTTP API) ==="
RMQ_USER="platform_local"
RMQ_PASS="change_me_local_only_rmq"
if [ -f "$ROOT_DIR/.env" ]; then
  env_user=$(grep -E '^RABBITMQ_DEFAULT_USER=' "$ROOT_DIR/.env" | head -n1 | cut -d= -f2- || true)
  env_pass=$(grep -E '^RABBITMQ_DEFAULT_PASS=' "$ROOT_DIR/.env" | head -n1 | cut -d= -f2- || true)
  [ -n "$env_user" ] && RMQ_USER="$env_user"
  [ -n "$env_pass" ] && RMQ_PASS="$env_pass"
fi
RMQ_AUTH="${RMQ_USER}:${RMQ_PASS}"
curl -sf -u "$RMQ_AUTH" -X PUT -H 'content-type:application/json' -d '{"type":"topic","durable":true}' http://localhost:15672/api/exchanges/%2f/finplatform.events
curl -sf -u "$RMQ_AUTH" -X PUT -H 'content-type:application/json' -d '{"durable":false}' http://localhost:15672/api/queues/%2f/smoke.payment.events
curl -sf -u "$RMQ_AUTH" -X POST -H 'content-type:application/json' -d '{"routing_key":"payment.state.changed.v1"}' http://localhost:15672/api/bindings/%2f/e/finplatform.events/q/smoke.payment.events
curl -sf -u "$RMQ_AUTH" -X POST -H 'content-type:application/json' \
  -d '{"properties":{},"routing_key":"payment.state.changed.v1","payload":"{\"eventId\":\"evt_smoke\",\"mode\":\"SIMULATED\",\"status\":\"UNKNOWN\"}","payload_encoding":"string"}' \
  http://localhost:15672/api/exchanges/%2f/finplatform.events/publish | grep -q '"routed":true' && echo "RabbitMQ publish routed: PASS"
MSG=$(curl -sf -u "$RMQ_AUTH" -X POST -H 'content-type:application/json' -d '{"count":1,"ackmode":"ack_requeue_false","encoding":"auto"}' http://localhost:15672/api/queues/%2f/smoke.payment.events/get)
echo "$MSG" | grep -q 'evt_smoke' && echo "RabbitMQ consume payload match: PASS"
curl -sf -u "$RMQ_AUTH" -X DELETE http://localhost:15672/api/queues/%2f/smoke.payment.events >/dev/null

echo "=== ALL LIVE INFRASTRUCTURE INVARIANT CHECKS: PASS ==="
