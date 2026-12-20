# Sandbox & Contract Testing Standard

**Document ID:** `INT-SCT-001`  
**Phase:** `P08`–`P10` (`G4` gate)  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** QA & Integrations Lead  
**Related PDRs / Requirements:** `PRV-003`, `API-003`, `G4`

Mandatory test categories stored as immutable `TestEvidence` before any integration passes `G4`:
1. **Schema & mapping tests:** OpenAPI/AsyncAPI validation across ≥ 2 differing schemas (`sim-bank-alpha` vs `sim-bank-beta`).
2. **Auth & cert tests:** Valid token, expired token, wrong tenant, revoked cert, sandbox key blocked on prod.
3. **Fault injection:** Timeout *before* submit (safe retry), timeout *after* submit (`UNKNOWN`), HTTP `5xx`, HTTP `429` rate limit, malformed JSON/XML.
4. **Webhook resilience:** Forged signature rejection, stale timestamp replay rejection, duplicate event dedup, out-of-order callback monotonicity.
5. **Catalogue integrity:** Added/changed/expired/removed plans, failed sync preserving LKG.
6. **UAT sign-off:** Partner-controlled sandbox evidence before moving to `PARTNER_UAT` / `PRODUCTION`.
