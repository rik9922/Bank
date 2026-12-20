# Webhook & Event Ingestion Standard

**Document ID:** `INT-WHK-001`  
**Phase:** `P09 — Webhooks, events, workflow and provider observability`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Integrations & Reliability Lead  
**Related PDRs / Requirements:** `PDR-013`, `API-004`, `API-007`, `OPS-001`

---

## 1. Inbound Verification Pipeline
1. **Transport & size cap:** TLS only; enforce strict payload byte limit.
2. **Signature verification:** Verify HMAC-SHA256 or asymmetric signature using vault-referenced provider signing key (constant-time compare). Reject invalid signatures (`401`/`403`) & audit.
3. **Timestamp tolerance & replay check:** Reject stale timestamps outside configured skew window (e.g., `±5 min`) and deduplicate `(provider_id, event_id)` via persistent inbox before triggering any side effect.
4. **Normalisation & ack:** Store redacted raw envelope + normalised event atomically in `webhook_gateway` + outbox, return fast `2xx` ack; downstream processing is asynchronous & idempotent.
5. **Out-of-order handling:** Domain services enforce monotonic state transitions using state-machine versions and source timestamps (a delayed `SUBMITTED` callback must never overwrite authoritative `SUCCESS`).
6. **DLQ & replay:** Failed deliveries route to DLQ after bounded exponential backoff w/ jitter; manual replay/redrive requires scoped `SUPER_ADMIN` permission and emits an immutable `AuditEvent`.
