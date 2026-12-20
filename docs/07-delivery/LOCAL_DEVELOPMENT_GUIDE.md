# Local Development Guide (`P05` Baseline)

**Document ID:** `DEL-DEV-001`  
**Phase:** `P05 — Repository, developer platform and local environment`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Dev Platform Lead  
**Related PDRs / Requirements:** `PDR-023`–`PDR-027`, `OPS-003`, `RSK-004`, `RSK-005`

---

## 1. Host Prerequisites & Known Gaps to Remediate Locally

On the audited workstation (**Apple M5, 16 GiB RAM, macOS 27.3, 135 GiB free disk**), run these host repairs **once** in your terminal (deliberately not auto-executed during `P05` repo scaffolding):

```bash
# 1. Install Java 25 LTS (locked via PDR-023)
brew install openjdk@25
export JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home

# 2. Repair Docker Desktop cask (currently installed as 0B broken bundle 4.84.0)
brew reinstall --cask docker-desktop
# Launch Docker.app once so the daemon starts, then verify:
docker --version && docker compose version

# 3. Node@24 workaround (default node 26.7.0 has missing libllhttp.9.4.dylib)
export PATH="/opt/homebrew/opt/node@24/bin:$PATH"
node --version   # expects v24.20.0+

# 4. Verify Flutter / Android SDK readiness (DEP-003)
flutter doctor
```

---

## 2. Quickstart (After Host Prerequisites Pass)

```bash
cp .env.example .env                  # synthetic local-only defaults (gitignored)
./scripts/dev.sh audit                # check local tools
./scripts/dev.sh seed                 # generate deterministic SIMULATED fixtures
./scripts/dev.sh validate             # run JSON/CSV/syntax checks
./scripts/dev.sh up core              # boot PostgreSQL+pgvector, Valkey, RabbitMQ 4.2, Keycloak, Mailpit
./scripts/dev.sh status               # verify container health
```

## 3. Modular Compose Profiles (16 GiB RAM Budget — `PDR-027`)

| Profile | Services | Memory Limit Sum |
|---|---|---|
| `core` | `postgres` (`pgvector:pg17`), `valkey`, `rabbitmq:4.2`, `keycloak`, `mailpit` | ~2.7 GiB |
| `gateway` | `apisix` (standalone) | ~0.4 GiB |
| `storage` | `seaweedfs` (S3-compatible dev store) | ~0.4 GiB |
| `observability` | `otel-collector`, `jaeger`, `prometheus`, `grafana` | ~1.4 GiB |

*Never boot every optional service/LLM simultaneously on 16 GiB RAM.* Note: `platform/docker-compose.yml` is verified for YAML structure; **live container boot is `PENDING` Docker Desktop repair**.

## 4. Synthetic Data & Local Notifications Rule
- Every generated fixture carries `"mode": "SIMULATED"` and `"synthetic": true`.
- `mailpit` captures emails locally (`http://localhost:8025`) — **zero real emails or SMS** are ever dispatched in local dev.
