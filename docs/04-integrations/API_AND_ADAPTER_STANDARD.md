# API Catalogue, Adapter & Canonical Model Standard

**Document ID:** `INT-ADP-001`  
**Phase:** `P08 — API management, adapter runtime and canonical mapping`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Integrations & Architecture Lead  
**Related PDRs / Requirements:** `PDR-002`, `PDR-013`, `EXR-006`, `EXR-007`, `API-001`–`API-005`

---

## 1. Supported Protocols & Specs
- **HTTP APIs:** Import OpenAPI (`3.1`/`3.2.1` as tooling validates — `PDR-010`).
- **Event / Webhook Interfaces:** AsyncAPI `3.0`.
- **Non-REST Protocols:** Manual operation registration for `SOAP`, `GraphQL`, `SFTP`, `MQ`, file exchanges, and custom protocols.

## 2. Adapter Runtime Guardrails
Every provider adapter executes inside an isolated bulkhead with:
- Configurable timeout, max concurrency, per-operation TPS/rate limit (e.g., NPCI UPI OC No. 215A style), circuit breaker.
- Explicit retry safety classification: **`NEVER`** blindly retry non-idempotent financial writes (`initiatePayment`, `disburseLoan`, `reversePayment`).
- Strict **SSRF controls**: host allowlist, private/metadata IP blocking, egress policy.
- Schema-based `T5` log redaction before diagnostic write; raw payloads stored only when contract permits.
- **No arbitrary production payload console:** Generic diagnostic calls allowed in `SIMULATED`/`SANDBOX` only; production financial actions must execute through domain services.

## 3. Canonical Envelope Fields (Required on All Canonical Models)
Every internal canonical object (`AccountReference`, `PaymentIntent`, `Biller`, `RechargePlan`, `LoanApplication`, `Mandate`, `ProviderCapability`) carries:
- `providerId`, `tenantId`, `environment`, `providerReference`
- `sourceTimestamp`, `receivedTimestamp` (both UTC ISO-8601)
- `schemaVersion`, `mappingVersion`
- `rawStatus` (immutable provider string), `normalisedStatus` (internal enum)
- `freshnessState` & optional/unsupported capability indicators

*(Business operations such as `initiatePayment`, `reversePayment`, `freezeCard`, `closeAccount`, `createMandate`, `forecloseLoan`, and `submitKyc` are modelled as governed domain commands — never generic CRUD.)*
