# India Regulatory Capability Matrix

**Document ID:** `REG-IND-001`  
**Phase:** `P01 — Market, user, provider and regulatory discovery`  
**Version:** `1.0.0`  
**Status:** `PENDING_REVIEW` *(requires qualified Indian legal/compliance counsel sign-off before `PARTNER_UAT`/`PRODUCTION`)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Compliance / Legal Reviewer & Product Lead  
**Related PDRs / Requirements:** `PDR-005`, `PDR-006`, `PDR-012`, `REG-001`–`REG-015`

> **Legal disclaimer:** This matrix translates official regulatory references (research baseline 19 Dec 2026; URLs canonically tracked in [RISK_ASSUMPTION_DEPENDENCY_REGISTER.md](../00-governance/RISK_ASSUMPTION_DEPENDENCY_REGISTER.md)) into **architectural controls and review flags**. It is **not legal advice** and grants zero regulatory permission. Re-verify every instrument, amendment, and phased commencement date before live launch (`G7`).

---

## 1. Operating-Model Boundary Rule

Starting posture: **software/platform vendor & integration technology provider** working with properly authorised banks, NBFCs, payment-system participants, and BBPS participants. Legal applicability depends on **actual activities performed**, not marketing labels (handling funds, operating payment systems, acting as PA/TPAP/LSP/BBPOU can bring the platform inside regulated perimeters).

---

## 2. Regulatory Instrument → Product & Architecture Mapping

| Ref | Instrument | Covered Features / Modules | Required Architectural Controls | Mode Allowed Today | Legal Review Flag |
|---|---|---|---|---|---|
| `REG-001` | **RBI Payment Aggregator Master Direction** (upd. 11 Nov 2026) | Payment collection, merchant settlement, disputes, risk (`PAY-001`, `REC-002`–`003`) | Do not pool/settle customer funds unless authorised; PA governance, dispute & due-diligence evidence hooks | `SIMULATED` only | `REVIEW_REQUIRED` (`G7`) |
| `REG-002` | **RBI Card-based Transaction Directions, 2026** (27 Nov 2026) | Cards hub, controls, tokenisation (`CRD-001`–`003`) | Issuer-controlled flows; tokenised/masked display; prohibit storing actual card credentials unnecessarily | `SIMULATED` only | `REVIEW_REQUIRED` (`G7`) |
| `REG-003` | **RBI Domestic Money Transfer Directions, 2026** (11 Nov 2026) | DMT journeys (`PAY-003`) | Gate DMT behind authorised bank/PSO partner capability & transaction limits | `SIMULATED` only | `REVIEW_REQUIRED` (`G7`) |
| `REG-004` | **RBI Cyber Resilience & Digital Payment Security Controls (non-bank PSOs)** (5 Nov 2026) | Security, third-party linkages, incident mgmt (`SEC-001`–`002`, `API-007`, `OPS-002`) | Vendor risk records, access control, encryption, monitoring, third-party linkage mapping | `LOCAL-SIMULATION` controls built | `APPLICABILITY_CHECK` (`G7`) |
| `REG-005` | **RBI E-mandate Framework, 2026** (21 Apr 2026) | Recurring debits, AutoPay, loan mandates (`LND-004`, `PAY-004`) | Registration, explicit consent, revocation, pre/post notifications, limits, velocity checks, disputes | `SIMULATED` only | `REVIEW_REQUIRED` (`G7`) |
| `REG-006` | **RBI BBPS Directions, 2024** (eff. 1 Apr 2024) | Utility/bill fetch, pay, complaints (`BIL-003`) | Require authorised BBPOU / Agent Institution relationship; label dev flow as "simulated BBPS-style" | `SIMULATED` only | `REVIEW_REQUIRED` (`G7`) |
| `REG-007` | **RBI Digital Lending Directions, 2025** | Loan origination, KFS/APR, servicing, disbursal (`LND-001`–`003`) | RE–LSP contract record; mandatory KFS/APR before acceptance; lender-only sanction; data storage limits | `SIMULATED` only | `REVIEW_REQUIRED` (`G7`) |
| `REG-008` | **RBI KYC Master Direction, 2016 & amendments** (upd. 14 Aug 2025; Nov 2026) | Onboarding, KYC, re-KYC (`CUS-005`, `RISK-002`) | Verification authority stays w/ regulated entity; case lineage, rejection reasons, retention holds | `SIMULATED` only | `REVIEW_REQUIRED` (`G7`) |
| `REG-009` | **RBI PPI Directions** (upd. 30 Sep 2026) | Wallets / stored value (not in initial scope) | Disabled unless a licensed PPI issuer relationship is contracted | `DISABLED` (`LATER-CAPABILITY`) | `OUT_OF_SCOPE_INITIAL` |
| `REG-010` | **RBI Payment-System Data Storage Circular** | Payment DBs, logs, backups, object storage (`SEC-002`, `OPS-004`) | Plan India-region deployment & vendor sub-processor inventory before live payment data | Local dev synthetic only | `MANDATORY_FOR_PROD` (`G7`/`G8`) |
| `REG-011` | **NPCI UPI FAQ & API Usage Circular OC No. 215A** (21 May 2025) | UPI linking, VPA, QR, status enquiry (`PAY-002`) | Sponsor PSP bank model; configurable per-API TPS/frequency quotas; customer-initiated restrictions | `SIMULATED` only | `REVIEW_REQUIRED` (`G7`) |
| `REG-012` | **UIDAI Aadhaar Paperless Offline e-KYC** | Optional document intake (`CUS-005`) | Voluntary user-shared digitally signed XML + reference ID only; never assume broad Aadhaar auth rights | `SIMULATED` only | `REVIEW_REQUIRED` (`G7`) |
| `REG-013` | **MeitY DPDP Rules, 2025** | Consent, notices, DSR, deletion, breach (`CUS-004`, `RISK-003`) | Purpose-specific consent receipts, revocation, notice history, DSR tracking, phased commencement tracker | `LOCAL-SIMULATION` controls built | `REVIEW_REQUIRED` (`G7`) |
| `REG-014` | **PCI DSS v4.0.1** | Card flows & diagnostics (`CRD-001`–`003`) | Scope reduction via hosted/tokenised flows; redaction; formal QSA/scope assessment before live card data | `SIMULATED` only | `MANDATORY_IF_CARD_DATA` (`G5`/`G7`) |
| `REG-015` | **CERT-In Directions & Advisories** | Incident response, log retention (`RISK-003`, `OPS-002`) | Synchronised UTC logs, immutable evidence preservation, escalation matrix & notification runbooks | `LOCAL-SIMULATION` controls built | `REVIEW_REQUIRED` (`G7`/`G8`) |

---

## 3. Additional Regulated Verticals (Future Gating Only)

- **Account Aggregator (AA):** Consent-based info sharing only (not payments); requires licensed participant contract.
- **Credit Bureaus (CICs):** Explicit purpose + customer consent + bureau agreement.
- **Insurance / Mutual Funds / Securities:** Authorised insurer/intermediary/distributor/exchange arrangement + mandatory risk disclosures.
- **Forex / Remittance:** FEMA / AD-bank authorised channels & compliance checks.

All remain disabled in the Capability Registry (`PDR-005`) until contract, legal, and partner approvals are uploaded.
