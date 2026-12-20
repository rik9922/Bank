# API Contracts & Interface Governance Standard

**Document ID:** `ARC-API-001`  
**Phase:** `P05`–`P08`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Architecture Lead  
**Related PDRs / Requirements:** `EXR-005`, `API-001`, `API-005`, [identity-access-v1.yaml](../../contracts/openapi/identity-access-v1.yaml), [platform-events-v1.yaml](../../contracts/asyncapi/platform-events-v1.yaml)

---

## 1. Contract Inventory & Versioning
- **REST/HTTP:** `/contracts/openapi/<service>-v<major>.yaml` (OpenAPI `3.1.0` baseline for tooling compatibility; migrate to `3.2.1` when linter/codegen support verified per `PDR-010`).
- **Async/Events:** `/contracts/asyncapi/<domain>-v<major>.yaml` (AsyncAPI `3.0.0`).
- **Breaking changes:** Require new major path/topic version (`/v2/`, `.v2`), deprecation window, changelog, and consumer migration notice.

## 2. Mandatory HTTP Headers & Conventions
- `Authorization: Bearer <JWT>` (OIDC access token; `tenant_id` verified from signed claim)
- `X-Correlation-Id` (UUID v4 propagated across gateway → services → adapters → events)
- `Idempotency-Key` (**required** on all money-moving/state-creating POST commands)
- Money fields: decimal string or integer `amountMinor` + explicit ISO-4217 `currency` (`INR`) — **never JSON float**.
- Timestamps: UTC ISO-8601 (`2026-12-20T12:00:00Z`).
- Pagination: cursor or bounded `limit` (max `100`) + `nextCursor`.

## 3. Standard Error Taxonomy (RFC 9457-Style)
```json
{
  "code": "PAYMENT_TIMEOUT_UNKNOWN",
  "title": "Payment status not yet confirmed",
  "detail": "Provider timed out after submission. Do not retry payment; tracking status.",
  "status": 202,
  "correlationId": "trace_id",
  "retryable": false,
  "timestampUtc": "2026-12-20T12:00:00Z"
}
```
Never expose stack traces, SQL messages, internal hostnames, or `T5` secrets in API error responses.
