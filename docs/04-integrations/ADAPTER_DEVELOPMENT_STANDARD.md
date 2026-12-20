# Provider Adapter Development Standard

**Document ID:** `INT-ADS-001`  
**Phase:** `P08 — API management, adapter runtime and canonical mapping`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Integrations Lead  
**Related PDRs / Requirements:** `PDR-002`, `EXR-006`, `EXR-007`, `API-002`, `API-003`

Every adapter module built in `P08`–`P17` must satisfy:
1. **Explicit capability declaration:** Return `UNSUPPORTED_OPERATION` for capabilities not offered by the provider — never simulate missing capabilities as real.
2. **Protocol isolation:** Provider DTOs, XML/SOAP envelopes, SFTP parsers, and vendor SDKs never leak past the adapter boundary.
3. **Resilience defaults:** Connect + read timeouts, per-provider bulkhead semaphore, rate limiter, circuit breaker, bounded retry only for provably idempotent reads/status probes.
4. **SSRF & egress guards:** Resolved host checked against allowlist & blocked private/loopback/metadata IP ranges; redirects disabled or re-validated.
5. **Dual status preservation:** Always return both immutable `rawStatus` and mapped `normalisedStatus` with `mappingVersion`.
6. **Redacted diagnostics:** Strip `T5` fields by schema before logging/tracing; propagate `X-Correlation-Id`.
7. **Contract fixture suite:** Ship sanitised positive, negative, timeout-before-submit, timeout-after-submit (`UNKNOWN`), `429`, malformed-body, and callback-replay test fixtures.
