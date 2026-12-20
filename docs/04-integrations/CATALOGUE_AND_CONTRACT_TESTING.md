# Catalogue Sync & Contract Testing Standard

**Document ID:** `INT-CAT-001`  
**Phase:** `P10 — Product catalogue and recharge/biller management`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Product Catalogue & QA Lead  
**Related PDRs / Requirements:** `BIL-001`–`BIL-003`, `PRV-003`, `G4`

---

## 1. Three-Tier Catalogue Architecture
1. **Raw Provider Catalogue:** Immutable provider payload provenance (`provider_id`, `fetched_at_utc`, `source_version`, SHA-256 hash).
2. **Normalised Internal Catalogue:** Validated, deduplicated, mapped to canonical `Operator` / `TelecomCircle` / `RechargePlan` / `Biller` schemas with price & benefit diffs flagged.
3. **Customer-Published Catalogue:** Approved visibility, effective dates, tenant eligibility, and customer-visible **freshness / source disclosure**.

**Non-negotiable sync rules:**
- A failed or partial sync **never erases** the last-known-good (LKG) published catalogue.
- Quarantine invalid/duplicate/suspect price-change records for operator review.
- Surface explicit stale-catalogue alerts when freshness SLA expires; require re-confirmation if a plan price changes between browse and payment review.

## 2. Sandbox & Contract Test Matrix (Required Before `G4`)
- Positive schema & enum mapping tests across **≥ 2 intentionally different simulator schemas** (`sim-bank-alpha` vs `sim-bank-beta`)
- Malformed payload / missing field rejection
- Auth failure (`401`/`403`) & expired certificate simulation
- Rate-limit (`429`) backoff & quota compliance
- Timeout **before** submit vs **after** submit (`UNKNOWN` state!)
- Duplicate & out-of-order webhook replay
- Contradictory status handling & stale catalogue fallback
