# Service Readiness Checklist (`P05`–`P25`)

**Document ID:** `DEL-SRC-001`  
**Phase:** `P05 — Repository, developer platform and local environment`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Engineering & Ops Lead  
**Related PDRs / Requirements:** `OPS-001`–`OPS-004`, `G2`–`G8`

Track every deployable service prior to `P24` QA and `P25` pilot launch.

| Check Category | Mandatory Evidence | Gate |
|---|---|---|
| **Contract & Ownership** | OpenAPI/AsyncAPI spec linted; schema isolation verified | `G2` |
| **Security & Multi-Tenancy** | BOLA/BFLA tests pass; Tenant A↔B blocked; secret scan clean; T5 redaction proven | `G5` |
| **Financial Safety** | Idempotency, decimal precision, `UNKNOWN` timeout handling, outbox/inbox dedup tested | `G3` |
| **Provider Resilience** | Timeout, 429 rate-limit, duplicate/out-of-order callback, circuit breaker, outage isolation tested | `G4` |
| **Observability** | Correlated trace IDs across gateway → service → adapter → webhook; alert rules defined | `G6` |
| **Recovery & Ops** | Backup/restore drill recorded; DLQ redrive audited; kill switch & rollback tested; runbook linked | `G6`/`G8` |
| **Compliance & Approval** | Licence check (`GOV-LIC-001`), legal review (`G7`), partner sign-off (`G8`) | `G7`/`G8` |
