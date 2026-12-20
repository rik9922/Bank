# Security Baseline (`P06` Foundation)

**Document ID:** `SEC-BAS-001`  
**Phase:** `P06 — Security, identity, tenant and access foundation`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(implementation starts once Docker Desktop & Java 25 LTS are installed locally)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Security Lead  
**Related PDRs / Requirements:** `PDR-004`, `PDR-009`, `EXR-005`, `CUS-001`–`004`, `ADM-001`, `ADM-006`, `SEC-001`, `SEC-002`

---

## 1. Identity & Access Standards
- **Standards-based IdP:** Keycloak (Apache 2.0) using OAuth 2.0 / OpenID Connect (PKCE for mobile/SPA). Adopt **FAPI 2.0** profile where counterparties support/require it (`SRC-SEC-02`).
- **Exactly two human application roles (`PDR-004`):** `CUSTOMER` and `SUPER_ADMIN` only.
  - `CUSTOMER`: self-scoped resources (`sub == owner_id && tenant_id == claim.tenant_id`).
  - `SUPER_ADMIN`: MFA mandatory; fine-grained **policy scopes** (e.g., `providers:write`, `providers:approve`, `recon:maker`, `recon:checker`, `pii:reveal`) enforce least privilege & dual control without adding new app roles.
- **Separate machine identities:** Partner API clients use OAuth Client Credentials + optional mTLS, bound to `(tenant_id, environment, api_product, scopes, ip_allowlist, quota)`.
- **Tokens & sessions:** Short-lived access tokens (`5–15 min`), rotating refresh tokens bound to registered `device_id`, server-side session revocation, suspicious-login alerts.
- **Step-up authentication:** Required for payment confirmation, beneficiary activation/high-value transfer, card controls, loan acceptance, sensitive profile changes, secret rotation, and `SUPER_ADMIN` prod-approval actions.

## 2. Transport, Storage & Redaction Controls
- **In transit:** TLS 1.2+ (prefer TLS 1.3) everywhere externally; mTLS for service-to-service & partner API channels where appropriate.
- **At rest:** Encrypted DB/volumes/object store; envelope encryption & managed KMS in production (`P25`).
- **Schema-based redaction (never regex-only):** Strip `T5` fields (`password`, `otp`, `upiPin`, `cvv`, `fullPan`, `accessToken`, `refreshToken`, `clientSecret`, `privateKey`) before structured logging, tracing, or diagnostic persistence.
- **UI masking:** Account numbers, card numbers, phone numbers, KYC IDs masked by default (`XXXX 4821`).

## 3. Outbound & Webhook Safety
- Strict **SSRF protection** on provider base URLs & admin test consoles: domain allowlists, private/link-local/metadata IP blocking (`127.0.0.0/8`, `10.0.0.0/8`, `169.254.169.254`, `172.16.0.0/12`, `192.168.0.0/16`), redirect disabled/re-validated.
- Inbound webhooks require **signature verification**, **timestamp tolerance window**, and **event-ID deduplication** via consumer inbox.
- Sandbox/test credentials strictly blocked from production routes; zero unrestricted generic production payload console.
