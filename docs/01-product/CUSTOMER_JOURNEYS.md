# Customer Research Segments & End-to-End Journeys

**Document ID:** `PRD-JRN-001`  
**Phase:** `P01 — Market, user, provider and regulatory discovery`  
**Version:** `1.0.0`  
**Status:** `APPROVED` (target-state flows — usability validation pending `P04`)  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Product & UX Lead  
**Related PDRs / Requirements:** `PDR-004`, `PDR-006`, `PDR-008`, `PDR-013`, `CUS-001`–`CUS-008`, `PAY-001`–`PAY-005`, `ACC-001`–`ACC-005`, `CRD-001`–`CRD-003`, `LND-001`–`LND-005`, `BIL-002`–`BIL-003`

> **Role rule (`PDR-004`):** All archetypes below are **research segments**, **not** application roles. Every segment uses the single human role `CUSTOMER`.

---

## 1. Customer Research Segments

| Segment | Primary Jobs | Key Anxieties / UX Risks | Core Modules Used |
|---|---|---|---|
| **Everyday Account User** | Check partner-sourced balances, download statements, track activity, manage profile/nominee | Stale balances mistaken as live; confusing account numbers; hidden charges | Home, Accounts, Activity, Profile |
| **Active Payer** | Pay via UPI/QR/VPA or IMPS/NEFT/RTGS, manage beneficiaries, verify receipts | Double payment on retry; unclear timeout (`UNKNOWN`); recipient typos | Pay, Beneficiaries, Activity |
| **Recharge & Bill User** | Recharge mobile/DTH, fetch/pay utility/FASTag bills, track due dates & reminders | Outdated plans/prices; confusing biller parameters; paid-but-unfulfilled status | Bills & Recharge, Reminders, Activity |
| **Borrower** | Discover indicative offers, review KFS/APR, submit docs, track EMIs/mandates/closure | Surprise fees; confusing Loan vs Card vs Merchant EMI; failed mandate penalty | Lending, Mandates, Activity |
| **Cardholder** | View masked card, freeze/unfreeze, toggle channel limits, replace lost card, dispute charge | Exposed card data; slow emergency freeze; unclear issuer confirmation | Cards, Disputes, Activity |
| **Savings-Oriented User** | Compare/book partner FD/RD, track personal savings goals & spending insights | Confusing non-bank goals with insured deposits; premature closure penalties | Services, Deposits, Insights |
| **Support-Dependent User** | Raise disputes/tickets, attach evidence, understand recovery steps, manage consent | Dead-end errors; missing UTR/reference IDs; inaccessible labels or tiny text | Support, Disputes, Consent/Privacy |

---

## 2. Institutional Buyer Profiles (Commercial Context — Not App Roles)

| Buyer Profile | Primary Buying Trigger | Likely Module Packaging |
|---|---|---|
| **Scheduled / Small Finance / Cooperative Bank** | Modernise customer mobile UX + govern third-party APIs safely | Full white-label suite or App + Integration Platform |
| **NBFC / Digital Lender** | Compliant RE–LSP origination, KFS/APR disclosures, EMI & mandate servicing | Lending + KYC/Doc AI + Operations modules |
| **Fintech / Payment Partner** | Fast payment orchestration, reconciliation, dispute & Super Admin ops | Payments + Integration + Reconciliation modules |
| **Card Issuer / Co-brand Partner** | Tokenised controls, lifecycle servicing, disputes without rebuilding UX | Cards + Customer App + Admin ops modules |
| **Biller / Recharge Aggregator** | 3-tier plan/biller catalogue sync, schema-driven forms, SLA monitoring | Catalogue + Bills/Recharge + Integration modules |
| **Technology / Implementation Partner** | Reusable multi-tenant foundation for client customisations | Platform licence + implementation services |

---

## 3. Target-State Customer Journeys (Happy + Unhappy Paths)

### JRN-01: Customer Onboarding & Synthetic KYC (`CUS-001`–`CUS-005`, `P11`, `P18`)
1. **Current friction:** Disjointed forms, lost inputs on error, premature "verified" messages before partner check.
2. **Target flow:** Splash → Auth entry → OTP/approved auth + device confirmation → Optional biometric unlock → Purpose-specific consent & DPDP notice → Required-field checklist → Document capture (camera rationale first) → Malware/MIME check → Assistive OCR/extraction → Customer review & correction → Submission to partner/simulator KYC source → Explicit status (`PENDING` / `NEEDS_INFO` / `VERIFIED` / `REJECTED`) → Account-opening request (if enabled) → Partner response → Audit & notification.
3. **Failure / edge states:** OTP expired/throttled, camera denied (manual upload fallback), blurry/invalid file, OCR low confidence (manual entry), KYC timeout (`PENDING`), partner rejection (clear reason + resubmit path where permitted).
4. **Authority rule:** AI extracts/flags only; verification outcome belongs strictly to authorised entity/simulator.

### JRN-02: Bank Account Overview, Statements & Beneficiaries (`ACC-001`–`ACC-004`, `P12`)
1. **Target flow:** Accounts list → Select account → Balance + masked details + IFSC + **source & last-updated timestamp** → Transactions / Statement period select → Secure preview/download (or nominee/cheque/closure request). Beneficiaries: Add payee → Validation → **Cooling period / pending activation** → Active → Edit/Remove.
2. **Failure / edge states:** Bank CBS timeout (show last cached snapshot marked stale), cooling-period transfer blocked with clear countdown, unsupported servicing op hidden/disabled, closure tracks bank status (never instant local delete).

### JRN-03: Payment / UPI / Domestic Transfer (`PAY-001`–`PAY-005`, `P13`)
1. **Target flow:** Pay hub → Select QR scan / VPA / contact (optional perm w/ manual fallback) / beneficiary → Source account + amount + note → Limit/risk/cooling check → **Review screen** (recipient, amount, source, rail, fees, limits, warnings) → Step-up / secure bank/UPI authorisation handoff (never collect UPI PIN in backend) → `SUBMITTED` → `PROCESSING` → Authoritative status:
   - `SUCCESS` → Receipt + UTR + Activity + Notification
   - `FAILED` → Reason + safe next step (no auto-retry)
   - `PENDING` / `UNKNOWN` → Clear explanation ("do not pay again; checking status within policy limits") → Status enquiry / webhook / reconciliation → Final outcome
   - Post-settlement issue → Linked `REFUND_PENDING -> REFUNDED` / `REVERSAL_PENDING -> REVERSED` / `DISPUTED` (original txn immutable).
2. **Critical UX invariant:** HTTP `200` ack or post-submit timeout is **never** displayed as `SUCCESS` or auto-`FAILED`.

### JRN-04: Recharge Plan Sync & Mobile / DTH / Utility Payment (`BIL-001`–`BIL-003`, `P10`, `P14`)
1. **Target flow (prepaid):** Hub → Prepaid → Number + operator/circle detect (confirmable) → Browse published plans (search/filter price, validity, data, benefits) with **source & freshness label** → Plan detail → Review → Auth handoff → Recharge command (idempotency key) → Ack != fulfilment → Callback/status enquiry → Receipt or Refund/Complaint.
2. **Target flow (bills/BBPS-ready):** Biller discovery → **Schema-driven customer-parameter form** → Fetch bill → Due date/amount detail → Pay review → Auth handoff → Status lifecycle → Receipt / Complaint.
3. **Failure / edge states:** Stale catalogue disclosure, price changed since selection (re-confirm before pay), no bill found, biller outage, `UNKNOWN` fulfilment, simulated BBPS explicitly labelled (never impersonating live BBPS participation).

### JRN-05: Card Viewing, Controls & Disputes (`CRD-001`–`CRD-003`, `P15`)
1. **Target flow:** Cards hub → Masked/tokenised card visual (no PAN/CVV stored) → Freeze/unfreeze or channel toggle (online/POS/ATM/intl) or limit change → Step-up auth → Issuer confirmation → Updated state. PIN reset uses issuer-hosted handoff shell. Lost/stolen → report → replacement & delivery tracker. Card EMI conversion offer & disputes stay distinct from Loan EMI.
2. **Failure / edge states:** Issuer timeout (`UNKNOWN` — do not claim card is frozen until issuer confirms!), replacement unavailable, dispute evidence upload failure.

### JRN-06: Loan Origination, KFS/APR, Servicing & Mandates (`LND-001`–`LND-004`, `P16`)
1. **Target flow:** Credit hub → Loan catalogue (lender identity disclosed) → Eligibility enquiry → Indicative result (caveated) → Stepper (personal, employment, income, docs) → Bureau/data-sharing consent → **Mandatory KFS/APR/total-cost disclosure** → Explicit acceptance → Lender decision (`APPROVED`/`REJECTED`/`NEEDS_INFO`) → Agreement → Disbursal → Servicing (lender-sourced principal/interest schedule, Loan EMI distinct from Card/Merchant EMI & savings) → Mandate registration/pause/revoke → Repayment / Prepayment / Foreclosure / NOC.
2. **Failure / edge states:** Failed repayment keeps debt accurate & shows retry/charge rules; mandate revocation halts future scheduled runs while preserving history.

### JRN-07: Deposits, Savings Goals & Gated Additional Services (`ACC-005`, `LND-005`, `P17`)
1. **Target flow:** Partner FD/RD calculator → Booking review → Partner status → Maturity/renewal/premature closure. Separate **non-bank savings goals & budgeting** clearly labelled informational. Insurance/investments/forex/credit score stay hidden or marked unavailable until authorised partner & regulatory gates pass.

### JRN-08: Activity, Dispute & Grievance Resolution (`CUS-007`–`CUS-008`, `REC-003`, `P19`)
1. **Target flow:** Activity feed (filter by type/date/amount/status/provider, search UTR) → Detail timeline (source + timestamps) → "Report a problem" → Issue reason → Evidence upload → Review & submit → Case ID + SLA tracker → Escalation / grievance path → Linked resolution/refund.

---

## 4. UX Risks Identified in `P01`

| ID | Risk | Mitigation for `P04` |
|---|---|---|
| `UXR-01` | Users tap "Pay Again" during an `UNKNOWN` timeout | Explicit amber warning, lock duplicate tap, show UTR/reference & background-status promise. |
| `UXR-02` | Home screen becomes a cluttered 20-tile bank menu | Limit Home to account summary + source timestamp + top quick actions + due items + recent activity; put long tail in `Services` & Search. |
| `UXR-03` | Users mistake non-bank savings goals or simulated balances for insured bank deposits | Dedicated `SIMULATED` banner + clear "Informational / Not a bank deposit" labels. |
| `UXR-04` | Loan/Card/Merchant EMI conflation confuses interest & closure expectations | Distinct labels, icons, domain views, and repayment breakdowns. |
| `UXR-05` | Multi-step KYC/loan forms lose user data on poor network | Persist non-sensitive draft state locally; clear inline error summary; retry only failed step. |
