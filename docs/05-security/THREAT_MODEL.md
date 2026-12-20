# Threat Model (OWASP API Security Top 10 Baseline)

**Document ID:** `SEC-THR-001`  
**Phase:** `P06 — Security, identity, tenant and access foundation`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(review again at `P24` pen-test / `G5` gate)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Security Lead  
**Related PDRs / Requirements:** `SEC-001`, `SEC-002`, `API-002`, `API-004`, `API-005`, `SRC-SEC-01`

---

## 1. OWASP API Security Top 10 Mapping

| # | Threat | Platform Attack Surface | Primary Mitigations | Test Requirement |
|---|---|---|---|---|
| `API1` | **Broken Object-Level AuthZ (BOLA)** | `/accounts/{id}`, `/payments/{id}`, `/documents/{id}`, `/disputes/{id}` | Service-level `owner_id` + `tenant_id` check on every query; opaque UUIDs | Cross-customer & cross-tenant ID fuzzing (`P06`/`P24`) |
| `API2` | **Broken Authentication** | Login, OTP, refresh, partner token endpoints | Keycloak OIDC+PKCE, short TTL, refresh rotation, device bind, brute-force throttle | Expired/revoked/forged token tests |
| `API3` | **Broken Property-Level AuthZ** | Mass assignment (`role`, `tenantId`, `status`, `balance`), over-exposure | Strict DTO allowlists, masked responses, never accept client-set `role`/`status` | Payload pollution & response leak checks |
| `API4` | **Unrestricted Resource Consumption** | OTP send, status polling, search, exports, catalogue sync | Per-user/tenant/API quotas (incl. NPCI UPI OC No. 215A style rules), pagination caps | Rate-limit & burst tests |
| `API5` | **Broken Function-Level AuthZ (BFLA)** | `/admin/*`, DLQ redrive, `pii:reveal`, capability publish | Distinct Admin BFF, policy scopes, deny-by-default, dual approval | `CUSTOMER` hitting `/admin/*` → `403` |
| `API6` | **Unrestricted Access to Sensitive Business Flows** | Payment retry spam, beneficiary bypass, coupon/loan abuse | Idempotency keys, cooling periods, velocity/limit rules, step-up auth | Replay & rapid-repeat tests |
| `API7` | **SSRF** | Provider endpoint editor, webhook registration, URL fetchers | Scheme/host allowlist, resolved-IP private-range block, egress control | `169.254.169.254` & loopback URL rejection |
| `API8` | **Security Misconfiguration** | CORS `*`, debug endpoints, default creds, verbose stack traces | Hardened profiles, structured safe errors, CSP headers, CI scans | Header & config audit (`P24`) |
| `API9` | **Improper Inventory Management** | Shadow/deprecated APIs, unauthenticated mock routes | Canonical OpenAPI/AsyncAPI registry under `/contracts/`, deprecation gates | Contract vs route diff |
| `API10` | **Unsafe Consumption of APIs** | External provider responses, malformed webhooks, AI outputs | Strict schema validation, timeouts, bulkheads, zero trust on raw status, AI review | Fuzz/malformed provider fixture tests |

## 2. Platform-Specific High-Severity Threats
- **Webhook forgery / replay:** Mitigated via HMAC/asymmetric sig check + timestamp window + inbox dedup.
- **Self-approval on dual control:** Server enforces `approver_id != initiator_id` even inside `SUPER_ADMIN`.
- **Card/PIN leakage:** Never collect/store UPI PIN, CVV, or full PAN; PCI DSS v4.0.1 scoping before real card data (`P15`).
- **Real PII in local/free demo tiers:** Blocked by synthetic-only policy (`EXR-009`) + secret/PII scanning in CI.
