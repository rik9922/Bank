#!/usr/bin/env bash
set -euo pipefail

# P24 Master Verification Runner
# Runs static validation, secret scan, all 10 Java 25 services, both Python 3.12 suites,
# Flutter customer-mobile, all 3 web apps, and optionally (--live) Docker DB/MQ + DR drill.
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

JAVA_HOME="${JAVA_HOME:-/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home}"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:/opt/homebrew/opt/node@24/bin:/Applications/Docker.app/Contents/Resources/bin:$PATH"
PYTHON_BIN="${PYTHON_BIN:-/opt/homebrew/opt/python@3.12/bin/python3.12}"
if [ ! -x "$PYTHON_BIN" ]; then
  PYTHON_BIN="python3"
fi

RUN_LIVE=0
if [ "${1:-}" = "--live" ]; then
  RUN_LIVE=1
fi

echo "=== [1/6] REPO & YAML VALIDATION ==="
./scripts/dev.sh validate
bash -n scripts/dev.sh scripts/verify-live-infra.sh scripts/drill-backup-restore.sh scripts/verify-oidc-realm.sh scripts/verify-all.sh scripts/verify-vertical-slice.sh scripts/run-local-apps.sh

echo "=== [2/6] SECRET PATTERN SCAN ==="
if grep -rnE '(gho_[A-Za-z0-9]{20,}|ghp_[A-Za-z0-9]{20,}|sk-[A-Za-z0-9]{20,}|AKIA[0-9A-Z]{16}|BEGIN (RSA|OPENSSH|PRIVATE|EC) KEY)' \
  --exclude-dir=.git --exclude-dir=node_modules --exclude-dir=.next --exclude-dir=.dart_tool --exclude-dir=build --exclude-dir=target \
  --exclude-dir=.agents --exclude-dir=.gravitas --exclude-dir=.serena .; then
  echo "FAIL: Potential secret pattern detected!"
  exit 1
fi
echo "Secret pattern scan: CLEAN"

echo "=== [3/6] ALL 11 JAVA 25 MODULES ==="
JAVA_TOTAL=0
for svc in identity-access payments partner-catalogue reconciliation lending risk-cards deposits-savings webhook-gateway bills-recharge accounts platform-api; do
  mvn -q -f "services/$svc/pom.xml" test
  n=$(grep -h -oE 'tests="[0-9]+"' "services/$svc/target/surefire-reports/"TEST-*.xml | grep -oE '[0-9]+' | awk '{s+=$1} END {print s+0}')
  echo "  $svc: $n pass"
  JAVA_TOTAL=$((JAVA_TOTAL + n))
done
echo "Total Java 25 tests: $JAVA_TOTAL"

echo "=== [4/6] PYTHON 3.12 SUITES ==="
"$PYTHON_BIN" -m unittest discover -s services/document-ai 2>&1 | tail -n 1
"$PYTHON_BIN" -m unittest discover -s platform/local-simulators 2>&1 | tail -n 1

echo "=== [5/6] CLIENT APPS (FLUTTER + 3 WEB APPS) ==="
(cd apps/customer-mobile && flutter analyze && flutter test)
for web in super-admin public-website partner-portal-later; do
  echo "  Building apps/$web..."
  (cd "apps/$web" && npm run build >/dev/null)
  echo "  apps/$web: BUILD OK"
done

if [ "$RUN_LIVE" -eq 1 ]; then
  echo "=== [6/6] LIVE INFRA, DB/MQ INVARIANTS, DR DRILL, OIDC & VERTICAL SLICE ==="
  ./scripts/verify-live-infra.sh
  ./scripts/drill-backup-restore.sh
  ./scripts/verify-oidc-realm.sh
  ./scripts/verify-vertical-slice.sh
  ./scripts/run-local-apps.sh --smoke
  for url in \
    "http://localhost:9080/healthz" \
    "http://localhost:8081/realms/finplatform-simulated/.well-known/openid-configuration" \
    "http://localhost:8025/api/v1/messages" \
    "http://localhost:8333" \
    "http://localhost:16686" \
    "http://localhost:9090/-/ready" \
    "http://localhost:3001/api/health" \
    "http://localhost:15672"; do
    code=$(curl -s -o /dev/null -w "%{http_code}" --max-time 5 "$url" || echo "ERR")
    echo "  $code $url"
    [ "$code" = "200" ] || { echo "FAIL: $url returned $code"; exit 1; }
  done
else
  echo "=== [6/6] LIVE INFRA SKIPPED (pass --live when Docker stack is running) ==="
fi

echo "=== MASTER VERIFICATION COMPLETE: PASS ==="
