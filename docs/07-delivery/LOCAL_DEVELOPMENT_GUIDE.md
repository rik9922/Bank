# Local Development Guide (`P05` Baseline)

**Document ID:** `DEL-DEV-001`  
**Phase:** `P05 — Repository, developer platform and local environment`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Dev Platform Lead  
**Related PDRs / Requirements:** `PDR-023`–`PDR-027`, `OPS-003`, `RSK-004`, `RSK-005`

---

## 1. Host Prerequisites & Current Verified Status

On the audited workstation (**Apple M5, 16 GiB RAM, macOS 27.3, 135 GiB free disk**):
- **Java 25 LTS (`openjdk@25` `25.0.5.1`):** Installed (export `JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home`).
- **Docker `29.10.2` / Compose `v5.8.1`:** Live and running with all 11 containers across 4 profiles (`~1.06 GiB` RAM).
- **PostgreSQL port `5433`:** Local Compose Postgres binds host port **`5433`** (`.env.example`) to avoid colliding with Homebrew `postgresql@17` on `5432`.
- **Node.js `24` (`node@24` `v24.20.0`):** Prepend `/opt/homebrew/opt/node@24/bin` to `PATH` (default Homebrew `node 26.7.0` has missing `libllhttp.9.4.dylib`).
- **Flutter / Android SDK (`DEP-003` — Android verified):** `flutter doctor` shows Flutter `3.50.1`, Android SDK `37.0.0` (all licenses accepted), `flutter analyze` & `flutter test` (`9/9`) pass, and `android-arm64` debug APK built (`29.2s`) & launched cleanly on a physical **Android 14 (`API 34`, `arm64`)** device with `adb reverse tcp:9080 tcp:9080` reaching APISIX `200`. *(Debug-only `network_security_config.xml` allows localhost cleartext; release stays HTTPS-only. Minor warnings: duplicate `adb` binaries; `iOS 27.3 Simulator` not installed.)*

---

## 2. Quickstart (After Host Prerequisites Pass)

```bash
cp .env.example .env                  # synthetic local-only defaults (gitignored)
./scripts/dev.sh audit                # check local tools
./scripts/dev.sh seed                 # generate deterministic SIMULATED fixtures
./scripts/dev.sh validate             # run JSON/CSV/syntax checks
./scripts/dev.sh up core              # boot PostgreSQL+pgvector (:5433), Valkey, RabbitMQ 4.2, Keycloak, Mailpit
./scripts/dev.sh status               # verify container health
./scripts/run-local-apps.sh           # start simulators (:8099), document-ai (:8095), and platform-api (:8088 -> APISIX :9080)
./scripts/verify-all.sh --live        # run full verification (68 tests, 14 SQL checks, DR drill, OIDC, vertical slice)
```

## 3. Modular Compose Profiles (16 GiB RAM Budget — `PDR-027`)

| Profile | Services | Memory Limit Sum |
|---|---|---|
| `core` | `postgres` (`pgvector:pg17`), `valkey`, `rabbitmq:4.2`, `keycloak`, `mailpit` | ~2.7 GiB |
| `gateway` | `apisix` (standalone) | ~0.4 GiB |
| `storage` | `seaweedfs` (S3-compatible dev store) | ~0.4 GiB |
| `observability` | `otel-collector`, `jaeger`, `prometheus`, `grafana` | ~1.4 GiB |

*Never boot every optional service/LLM simultaneously on 16 GiB RAM.* All 4 profiles (`11` containers) are verified live (`~1.06 GiB` actual RAM usage).

## 4. Synthetic Data & Local Notifications Rule
- Every generated fixture carries `"mode": "SIMULATED"` and `"synthetic": true`.
- `mailpit` captures emails locally (`http://localhost:8025`) — **zero real emails or SMS** are ever dispatched in local dev.
