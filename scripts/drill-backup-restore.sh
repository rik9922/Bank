#!/usr/bin/env bash
set -euo pipefail

# P24 / RB-006: Live PostgreSQL Backup & Restore Drill (SIMULATED local container)
# Dumps platform_dev schema+data via pg_dump, restores into a temporary scratch DB,
# verifies all 29 schemas, 22+ core tables, pgvector extension, and a synthetic row round-trip,
# then drops the scratch DB and removes the temporary dump file cleanly.
export PATH="/Applications/Docker.app/Contents/Resources/bin:/usr/local/bin:$PATH"

PG_CONTAINER="${PG_CONTAINER:-finplatform-local-postgres-1}"
PG_USER="${PG_USER:-platform_local}"
SRC_DB="${SRC_DB:-platform_dev}"
SCRATCH_DB="platform_dr_drill_tmp"
TMP_DUMP="$(mktemp -t finplatform_pg_dump.XXXXXX.sql)"

cleanup() {
  rm -f "$TMP_DUMP"
  docker exec "$PG_CONTAINER" psql -U "$PG_USER" -d postgres -v ON_ERROR_STOP=0 \
    -c "DROP DATABASE IF EXISTS $SCRATCH_DB WITH (FORCE);" >/dev/null 2>&1 || true
  docker exec "$PG_CONTAINER" psql -U "$PG_USER" -d "$SRC_DB" -v ON_ERROR_STOP=0 \
    -c "DELETE FROM audit_evidence.audit_events WHERE audit_id = 'dr_drill_marker';" >/dev/null 2>&1 || true
}
trap cleanup EXIT

START_MS=$(python3 -c 'import time; print(int(time.time()*1000))')

echo "=== 1. INSERT SYNTHETIC DR MARKER & BACKUP ($SRC_DB) ==="
docker exec "$PG_CONTAINER" psql -U "$PG_USER" -d "$SRC_DB" -v ON_ERROR_STOP=1 -c \
  "INSERT INTO audit_evidence.audit_events (audit_id,tenant_id,actor_id,actor_type,role,action,resource_type,resource_id,environment) VALUES ('dr_drill_marker','t_sim','sys_dr','MACHINE_CLIENT',NULL,'DR_DRILL_MARKER','SYSTEM','postgres','SIMULATED') ON CONFLICT DO NOTHING;" >/dev/null

docker exec "$PG_CONTAINER" pg_dump -U "$PG_USER" -d "$SRC_DB" --no-owner --no-privileges > "$TMP_DUMP"
DUMP_BYTES=$(wc -c < "$TMP_DUMP" | tr -d ' ')
echo "Dump bytes: $DUMP_BYTES"
[ "$DUMP_BYTES" -gt 1024 ] || { echo "FAIL: dump unexpectedly small"; exit 1; }

echo "=== 2. RESTORE INTO SCRATCH DB ($SCRATCH_DB) ==="
docker exec "$PG_CONTAINER" psql -U "$PG_USER" -d postgres -v ON_ERROR_STOP=1 \
  -c "DROP DATABASE IF EXISTS $SCRATCH_DB WITH (FORCE);" >/dev/null
docker exec "$PG_CONTAINER" psql -U "$PG_USER" -d postgres -v ON_ERROR_STOP=1 \
  -c "CREATE DATABASE $SCRATCH_DB;" >/dev/null
docker exec -i "$PG_CONTAINER" psql -U "$PG_USER" -d "$SCRATCH_DB" -v ON_ERROR_STOP=1 < "$TMP_DUMP" >/dev/null

echo "=== 3. VERIFY RESTORED SCHEMAS, TABLES, PGVECTOR & MARKER ROW ==="
SCHEMA_COUNT=$(docker exec "$PG_CONTAINER" psql -U "$PG_USER" -d "$SCRATCH_DB" -tAc \
  "SELECT count(*) FROM information_schema.schemata WHERE schema_name NOT IN ('pg_catalog','information_schema','public') AND schema_name NOT LIKE 'pg_%';")
TABLE_COUNT=$(docker exec "$PG_CONTAINER" psql -U "$PG_USER" -d "$SCRATCH_DB" -tAc \
  "SELECT count(*) FROM information_schema.tables WHERE table_schema NOT IN ('pg_catalog','information_schema','public');")
EXT_VEC=$(docker exec "$PG_CONTAINER" psql -U "$PG_USER" -d "$SCRATCH_DB" -tAc \
  "SELECT extversion FROM pg_extension WHERE extname='vector';")
MARKER_OK=$(docker exec "$PG_CONTAINER" psql -U "$PG_USER" -d "$SCRATCH_DB" -tAc \
  "SELECT count(*) FROM audit_evidence.audit_events WHERE audit_id='dr_drill_marker';")

END_MS=$(python3 -c 'import time; print(int(time.time()*1000))')
RTO_MS=$((END_MS - START_MS))

echo "Restored schemas: $SCHEMA_COUNT (expected >= 29)"
echo "Restored tables:  $TABLE_COUNT (expected >= 22)"
echo "pgvector version: $EXT_VEC"
echo "Marker row count: $MARKER_OK (expected 1)"
echo "Observed local drill elapsed (RTO): ${RTO_MS}ms"

[ "$SCHEMA_COUNT" -ge 29 ] || { echo "FAIL: schema count mismatch"; exit 1; }
[ "$TABLE_COUNT" -ge 22 ] || { echo "FAIL: table count mismatch"; exit 1; }
[ -n "$EXT_VEC" ] || { echo "FAIL: pgvector extension missing after restore"; exit 1; }
[ "$MARKER_OK" -eq 1 ] || { echo "FAIL: marker row missing after restore"; exit 1; }

echo "=== BACKUP & RESTORE DRILL: PASS ==="
