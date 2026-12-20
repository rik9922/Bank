# Definition of Done & Service Readiness Checklist

**Document ID:** `DEL-DOD-001`  
**Phase:** `P05 — Repository, developer platform and local environment`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Engineering Lead  
**Related PDRs / Requirements:** `EXR-002`, `EXR-004`, `EXR-005`, [RELEASE_GATES.md](../00-governance/RELEASE_GATES.md)

The authoritative **20-point feature Definition of Done** and **8 Release Gates (`G1`–`G8`)** live in [RELEASE_GATES.md](../00-governance/RELEASE_GATES.md). Use the service-contract checklist below when activating each service in `P06`–`P23`:

- [ ] Purpose & non-goals documented
- [ ] Owning bounded context & PostgreSQL schema explicit (zero cross-service writes)
- [ ] Versioned OpenAPI 3.2.1 / AsyncAPI 3.0 contract checked in under `/contracts/`
- [ ] AuthN + resource-level AuthZ + tenant isolation enforced in owning service
- [ ] Input validation, error taxonomy & safe retry/idempotency rules implemented
- [ ] Timeout/circuit-breaker/rate-limit bounds configured
- [ ] Immutable audit events emitted for sensitive/privileged actions
- [ ] Structured logs w/ schema-based T5 redaction (zero OTP/PIN/CVV/tokens/keys)
- [ ] `/actuator/health` (or equivalent), Prometheus metrics, and OTel trace propagation active
- [ ] Data classification (`T1`–`T5`) & retention policy tagged
- [ ] Flyway/Liquibase (or Alembic) migration & backward-compatibility plan tested
- [ ] Unit, Testcontainers/DB, contract, and negative/failure-path tests passing
- [ ] Capability flag / kill switch & rollback runbook ready
