#!/usr/bin/env bash
set -euo pipefail

# Verifies P06 Keycloak realm invariants (static JSON + live :8081 OIDC discovery & JWKS)
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PYTHON_BIN="${PYTHON_BIN:-/opt/homebrew/opt/python@3.12/bin/python3.12}"
if [ ! -x "$PYTHON_BIN" ]; then
  PYTHON_BIN="python3"
fi

echo "=== 1. STATIC KEYCLOAK REALM INVARIANTS ==="
"$PYTHON_BIN" - "$ROOT_DIR/platform/keycloak/realm-finplatform-simulated.json" <<'PY'
import json, sys
realm = json.load(open(sys.argv[1], encoding="utf-8"))
assert realm["realm"] == "finplatform-simulated"
assert realm["refreshTokenMaxReuse"] == 0, "refreshTokenMaxReuse must be 0"
assert realm["revokeRefreshToken"] is True, "revokeRefreshToken must be True"
assert realm["registrationAllowed"] is False, "open self-registration must be disabled"

roles = {r["name"] for r in realm["roles"]["realm"]}
assert roles == {"CUSTOMER", "SUPER_ADMIN"}, f"Unexpected realm roles: {roles}"

by_id = {c["clientId"]: c for c in realm["clients"]}
for pub in ("customer-mobile", "super-admin-web"):
    c = by_id[pub]
    assert c["publicClient"] is True
    assert c["directAccessGrantsEnabled"] is False, f"ROPC must be disabled on {pub}"
    assert c["attributes"]["pkce.code.challenge.method"] == "S256", f"PKCE S256 required on {pub}"

m2m = by_id["partner-sim-client-alpha"]
assert m2m["publicClient"] is False
assert m2m["serviceAccountsEnabled"] is True
assert m2m["standardFlowEnabled"] is False
assert m2m["directAccessGrantsEnabled"] is False
print("Realm invariants OK: 2 human roles, PKCE S256, ROPC off, refresh rotation on, M2M isolated")
PY

echo "=== 2. LIVE KEYCLOAK OIDC DISCOVERY & JWKS ==="
KC_URL="${KC_URL:-http://localhost:8081}"
curl -sf "$KC_URL/realms/finplatform-simulated/.well-known/openid-configuration" | "$PYTHON_BIN" -c '
import json, sys, urllib.request
d = json.load(sys.stdin)
assert d["issuer"].endswith("/realms/finplatform-simulated")
jwks = json.loads(urllib.request.urlopen(d["jwks_uri"], timeout=5).read())
algs = {k.get("alg") for k in jwks.get("keys", [])}
assert "RS256" in algs, f"Missing RS256 signing key in JWKS: {algs}"
n_keys = len(jwks["keys"])
print(f"Live OIDC discovery OK | JWKS keys={n_keys} | algs={sorted(algs)}")
'
echo "=== OIDC REALM VERIFICATION: PASS ==="
