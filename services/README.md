# Domain Microservices (`/services`)

Boundary manifest created in `P05`. Each service owns its own PostgreSQL schema (see [01-schemas.sql](../platform/postgres/init/01-schemas.sql)) with **no cross-service direct database writes** (`PDR-003`).

Core backend stack: **Java 25 LTS** (`PDR-023`) + Spring Boot 4.2.x (compatibility validated at build start). AI/document workloads: **Python 3.12 + FastAPI/workers** isolated from payment-critical services (`PDR-009`).

| Logical Domain | PostgreSQL Schema | Implementation Phase |
|---|---|---|
| `identity-access` | `identity_access` | **`P06` domain/policy/audit core (`Java 25` + `JUnit 5`, `8/8` pass); HTTP/DB/Keycloak adapter pending** |
| `tenant-config` | `tenant_config`, `product_capability` | `P06` |
| `customer-profile-consent` | `customer_profile_consent`, `audit_evidence` | `P06`, `P11` |
| `partner-registry` | `partner_registry` | **`P07` 4-axis lifecycle in `services/partner-catalogue/` (`Java 25`, tested)** |
| `integration-management` / `api-catalogue` | `integration_config`, `api_catalogue` | `P08` (canonical mapper in `partner-catalogue`) |
| `provider-adapter-runtime` / `canonical-mapping` | `canonical_mapping` | **`P08` alpha/beta canonical mapper in `services/partner-catalogue/` (`Java 25`, tested)** |
| `webhook-gateway` | `webhook_gateway` | **`P09` Java 25 HMAC-SHA256, replay-window, inbox dedup, OOO guard & audited DLQ replay tested (`3/3`)** |
| `product-catalogue` | `product_catalogue` | **`P10` 3-tier LKG sync in `services/partner-catalogue/` (`Java 25`, tested)** |
| `onboarding-kyc` | `onboarding_kyc` | `P11`, `P18` |
| `accounts` / `beneficiaries` | `accounts`, `beneficiaries` | **`P12` Java 25 CBS-sourced snapshots, owner/tenant scope, step-up closure & beneficiary cooling tested (`3/3`)** |
| `payments` (orchestration + rail adapters) | `payments` | **`P13` Java 25 state machine/idempotency/`UNKNOWN`/refund core (`6/6` pass); HTTP/DB/rail adapters pending** |
| `bills-recharge` | `bills_recharge` | **`P14` Java 25 schema-driven billers, LKG price guard, ACK≠SUCCESS & masked refs tested (`3/3`)** |
| `cards` | `cards` | **`P15` masked/tokenised issuer refs + `FREEZE_UNKNOWN` in `services/risk-cards/` (`Java 25`, tested)** |
| `lending-origination` / `loan-servicing` / `mandates` | `lending_origination`, `loan_servicing`, `mandates` | **`P16` Java 25 KFS/APR gate, distinct EMIs & mandates core tested (`3/3`)** |
| `deposits-savings` / `rewards` | `deposits_savings` | **`P17` Java 25 savings goals, partner deposits & idempotent rewards core tested (`3/3`)** |
| `risk-compliance` | `risk_compliance` | **`P18` deterministic risk rules + reason codes + kill switch in `services/risk-cards/` (`Java 25`, tested)** |
| `reconciliation` / `platform-subledger` / `disputes-support` | `reconciliation`, `platform_subledger`, `disputes_support` | **`P19` Java 25 recon engine + dual-control adjustment + balanced commercial subledger tested (`3/3`)** |
| `document-ai` (Python/FastAPI) | `document_ai` | **`P20` Python `3.12` assistive extraction/lineage/fallback core tested (`3/3`); FastAPI & weights pending `OQ-008`** |
| `notifications-activity` / `workflow` / `reporting` | `notifications_activity`, `workflow`, `reporting` | `P09`, `P11`, `P21` |
| `platform-api` (live vertical slice) | Reads/writes `payments`, `webhook_gateway` via JDBC | **Live Java 25 HTTP + PostgreSQL (`:5433`) + RabbitMQ `4.2` + Simulators (`:8099`) verified via `scripts/verify-vertical-slice.sh`** |
