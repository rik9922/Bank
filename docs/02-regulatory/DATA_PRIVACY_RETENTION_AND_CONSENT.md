# Data Privacy, Classification, Retention & Consent Baseline

**Document ID:** `REG-DPR-001`  
**Phase:** `P01 — Market, user, provider and regulatory discovery`  
**Version:** `1.0.0`  
**Status:** `APPROVED` (baseline architecture — legal validation required in `G7` before real PII)  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Security & Privacy Lead  
**Related PDRs / Requirements:** `PDR-006`, `PDR-008`, `EXR-009`, `CUS-004`, `RISK-003`, `SEC-002`, `REG-010`, `REG-013`, `REG-015`

---

## 1. Zero Real-PII Rule in Local / Free Demos (`EXR-009`)

Never store real customer KYC documents, PAN, Aadhaar, bank account numbers, phone numbers, card details, or financial records in local laptops, free-tier cloud services, public Git repos, or unapproved AI APIs. `SIMULATED` mode uses **deterministic synthetic fixtures only**.

---

## 2. Five-Tier Data Classification Matrix

| Tier | Label | Examples | Encryption & Storage | UI / Log Handling |
|---|---|---|---|---|
| **T1** | `Public` | Marketing copy, public product categories, published non-personal FAQs | Standard TLS in transit | Unrestricted display & logs |
| **T2** | `Internal` | Service metrics, anonymised ops counts, API schema specs, runbooks | TLS + internal access control | Internal only (`SUPER_ADMIN`) |
| **T3** | `Confidential` | Provider contracts, tenant config, pricing agreements, SLA reports, internal subledger | TLS + encrypted DB/object store + tenant isolation | Scoped access; audit exports |
| **T4** | `Restricted Personal / Financial` | Customer profile, masked account/card refs, KYC docs, statements, UTR/payment history, loan/KFS, consent records | TLS + encryption at rest + envelope keys (prod) + signed short-lived doc URLs + India residency check | **Masked by default**; reveal requires reason code + scope + TTL + immutable audit |
| **T5** | `Secret / Cryptographic` | Passwords, OTPs, UPI PIN, CVV, full PAN, OAuth secrets, access/refresh tokens, webhook secrets, private keys | External secrets vault (never plain env/DB/source); rotation & mTLS | **Schema-level redaction** — NEVER log, display, or persist unnecessarily |

---

## 3. Consent Lifecycle & DPDP Rules, 2025 Alignment

1. **Purpose-specific capture:** Separate consent receipts per purpose (core account access, KYC document sharing, bureau/lending check, recurring mandate, marketing/offers, optional analytics).
2. **Notice versioning:** Store exact notice text/version hash, language, timestamp (UTC), tenant, and customer confirmation alongside every receipt.
3. **Granular revocation:** Customers can inspect and revoke non-mandatory consent in Profile → Consent & Privacy Centre. Revocation stops downstream optional processing immediately while preserving immutable historical evidence.
4. **Data-Subject Requests (DSR):** Access, correction, and deletion workflows tracked in `RISK-003` with legal-retention override awareness (e.g., statutory financial/audit/payment records cannot be silently deleted while a retention hold applies — record exact legal basis).
5. **Phased commencement tracker:** Qualified counsel must verify active DPDP Rules, 2025 commencement dates before `P25` go-live.

---

## 4. Document Handling & AI Privacy Rules

- Separate binary document storage (local filesystem in dev; encrypted S3-compatible / SeaweedFS / contracted store in prod) from relational metadata.
- Enforce malware scanning, MIME/extension allowlist, size limits, SHA-256 hash lineage, and short-lived signed access URLs.
- Raw provider payloads retained in restricted diagnostic storage **only** where contractually permitted, with T5 fields redacted by schema before write.
- AI/OCR pipelines run locally/self-hosted in `SIMULATED` mode; zero customer data sent to unapproved third-party LLM APIs.
- Specific statutory retention durations (in years/days per Indian instrument) are **`PENDING_LEGAL_REVIEW`** and will be parameterised as tenant/policy-driven `RetentionPolicy` records rather than hardcoded guesses.
