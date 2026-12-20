# Secrets, Credentials & Key Management Standard

**Document ID:** `SEC-KEY-001`  
**Phase:** `P06 — Security, identity, tenant and access foundation`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Security Lead  
**Related PDRs / Requirements:** `PRV-004`, `SEC-001`, `SEC-002`, `EXR-009`

---

## 1. Core Secret-Handling Rules
1. **Never commit secrets** to Git, `.env.example`, OpenAPI samples, Figma, logs, or ordinary application DB tables.
2. Application tables store **metadata & vault references only** (`secret_ref`, `version`, `expires_at`, `last_rotated_at`, `status`, `tenant_id`, `provider_id`, `environment`).
3. **Environment separation:** `SIMULATED`, `SANDBOX`, `PARTNER_UAT`, and `PRODUCTION` use completely separate credentials, certificates, signing keys, and egress policies.
4. **Local development:** Use `.env` (gitignored) with synthetic placeholder values only (`change_me_local_only_*`).
5. **Production (`P25`):** External KMS / secrets vault (e.g., Vault / cloud KMS in India region), envelope encryption, automated rotation reminders, HSM-backed keys where partner/network mandates.

## 2. Certificate & Credential Lifecycle
- Track expiry alerts at `60 / 30 / 14 / 7` days for TLS, mTLS, webhook signing, and OAuth keys.
- Rotation requires dual-control `SUPER_ADMIN` approval (`secrets:rotate` + `secrets:approve`) with overlap grace window and immediate revocation path on compromise.
- Zero plaintext secret display after initial write — admin UI shows masked metadata & reference ID only.
