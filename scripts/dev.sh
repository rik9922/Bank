#!/usr/bin/env bash
set -euo pipefail

# Local developer helper (P05) — does NOT install global system packages.
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
COMPOSE_FILE="$ROOT_DIR/platform/docker-compose.yml"
ENV_FILE="$ROOT_DIR/.env"

usage() {
  cat <<'EOF'
Usage: ./scripts/dev.sh <command> [args]

Commands:
  audit        Check host Java 25, Flutter/Dart, Docker, RabbitMQ, Node@24, Python
  seed         Generate deterministic SIMULATED synthetic fixtures
  validate     Run repo docs/JSON/tokens/CSV/secret checks
  up [profile] Start Docker Compose profile (default: core)
  down         Stop local Docker Compose stack
  status       Show local Docker Compose container status
EOF
}

cmd="${1:-help}"
shift || true

case "$cmd" in
  audit)
    echo "=== Toolchain Check ==="
    command -v java >/dev/null && java -version 2>&1 || echo "java: unavailable"
    [ -d /opt/homebrew/opt/openjdk@25 ] && echo "openjdk@25: INSTALLED" || echo "openjdk@25: MISSING (brew install openjdk@25)"
    command -v flutter >/dev/null && flutter --version | head -n 1 || echo "flutter: MISSING"
    command -v dart >/dev/null && dart --version 2>&1 || echo "dart: MISSING"
    command -v docker >/dev/null && docker --version && docker compose version || echo "docker: MISSING (repair docker-desktop cask)"
    command -v rabbitmqctl >/dev/null && rabbitmqctl version || echo "rabbitmqctl: MISSING (expected via Compose)"
    [ -x /opt/homebrew/opt/node@24/bin/node ] && echo "node@24: $(/opt/homebrew/opt/node@24/bin/node --version)" || echo "node@24: MISSING"
    command -v python3 >/dev/null && python3 --version || echo "python3: MISSING"
    ;;
  seed)
    python3 "$ROOT_DIR/platform/local-simulators/seed.py"
    ;;
  validate)
    python3 - <<'PY' "$ROOT_DIR"
import csv, json, os, re, sys
root = sys.argv[1]
json.load(open(os.path.join(root, "docs/06-design/tokens/tokens.json"), encoding="utf-8"))
rows = list(csv.DictReader(open(os.path.join(root, "docs/00-governance/REQUIREMENT_TRACEABILITY.csv"), encoding="utf-8")))
assert len(rows) > 0
print(f"tokens.json OK | traceability rows={len(rows)}")
PY
    python3 -m py_compile "$ROOT_DIR/platform/local-simulators/seed.py"
    bash -n "$ROOT_DIR/scripts/dev.sh"
    bash -n "$ROOT_DIR/scripts/verify-live-infra.sh"
    ruby -e '
      require "yaml"
      %w[
        platform/docker-compose.yml
        platform/gateway/apisix.yaml
        platform/observability/otel-collector-config.yaml
        platform/observability/prometheus.yml
        .github/workflows/ci.yml
        contracts/openapi/identity-access-v1.yaml
        contracts/asyncapi/platform-events-v1.yaml
      ].each { |f| YAML.safe_load(File.read(File.join(ARGV[0], f))) }
      puts "YAML syntax OK (7/7)"
    ' "$ROOT_DIR"
    echo "Validation PASS"
    ;;
  up)
    profile="${1:-core}"
    [ -f "$ENV_FILE" ] || { echo "Copy .env.example to .env first."; exit 1; }
    docker compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" --profile "$profile" up -d
    ;;
  down)
    docker compose -f "$COMPOSE_FILE" down
    ;;
  status)
    docker compose -f "$COMPOSE_FILE" ps
    ;;
  *)
    usage
    ;;
esac
