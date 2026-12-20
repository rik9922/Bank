# Platform Live Vertical Slice API (`Java 25 + PostgreSQL + RabbitMQ + Simulators`)

Runnable **Java 25 LTS** (virtual threads + `HttpServer` + `HttpClient` + PostgreSQL JDBC) vertical slice proving real end-to-end integration against the running Docker stack and fault-injecting local partner simulators.

> **Note (`PDR-010`):** Uses JDK built-in HTTP + `org.postgresql:postgresql` for a lightweight, zero-framework baseline on 16 GiB RAM while keeping the service boundary ready to migrate to Spring Boot `4.2.x` after compatibility validation.

## Endpoints (`http://127.0.0.1:8088`)
- `GET /api/v1/health` — queries live PostgreSQL table count (`22`)
- `GET /api/v1/sim/accounts` — fetches `sim-bank-alpha` (snake_case) & `sim-bank-beta` (camelCase) from `:8099` and normalises both into one canonical schema
- `POST /api/v1/payments` — idempotent transactional write to `payments.payment_intents` + `payments.outbox_events`, forwards to `sim-upi-psp` (`504 timeout_after_submit` → persists `UNKNOWN`, never fakes `SUCCESS`), relays outbox event to RabbitMQ `4.2`
- `GET /api/v1/payments/{paymentId}` — reads persisted live PostgreSQL state
- `POST /api/v1/webhooks/sim-upi-psp` — constant-time HMAC-SHA256 verification, `±5 min` skew check, persistent inbox dedup in `webhook_gateway.webhook_deliveries`

## Test
```bash
# Unit tests (no Docker needed)
JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home \
  mvn -f services/platform-api/pom.xml test

# Full live end-to-end verification (requires Docker Compose core stack)
./scripts/verify-vertical-slice.sh
```
