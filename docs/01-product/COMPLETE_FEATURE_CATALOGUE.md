# Complete Feature Catalogue (Master Scope Baseline)

**Document ID:** `PRD-FTC-001`  
**Phase:** `P01 — Market, user, provider and regulatory discovery`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Product Owner  
**Related PDRs / Requirements:** `PDR-005`, `PDR-016`, `EXR-012`, [REQUIREMENT_TRACEABILITY.csv](../00-governance/REQUIREMENT_TRACEABILITY.csv)

> **Scope retention rule (`PDR-016` / `EXR-012`):** Zero-cash development **never** deletes agreed features. Every item below stays in the master backlog with an activation label (`LOCAL-SIMULATION`, `SANDBOX-DEPENDENT`, `CONTRACT-AND-APPROVAL-DEPENDENT`, or `LATER-CAPABILITY`) and runtime capability gating.

---

## 3.1 Customer Identity, Onboarding & Security (`CUS-001`–`CUS-005`, `P06`, `P11`, `P18`)
- Sign-up/sign-in, OTP/approved auth, device registration & trusted devices (`LOCAL-SIMULATION`)
- Native biometric unlock & step-up authentication for sensitive actions (`LOCAL-SIMULATION`)
- Customer profile, contact/address, language & accessibility preferences (`LOCAL-SIMULATION`)
- Active session/device list, revocation, suspicious login alerts & account recovery (`LOCAL-SIMULATION`)
- Purpose-specific consent capture, notices, history & revocation (`LOCAL-SIMULATION`)
- Partner account-opening journey: selection, eligibility, docs, nominee, declarations (`CONTRACT-AND-APPROVAL-DEPENDENT` — simulated in `P12`)
- KYC doc capture, assistive OCR/extraction, verification status & manual review queue (`LOCAL-SIMULATION` / `CONTRACT-AND-APPROVAL-DEPENDENT` live)
- Re-KYC, incomplete cases, resubmission, rejection reasons & audit evidence (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Profile change requests & bank-owned approval workflows (`SANDBOX-DEPENDENT`)

## 3.2 Banking Accounts & Savings (`ACC-001`–`ACC-005`, `P12`, `P17`)
- Savings/current account discovery & partner account-opening journey (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Account overview, masked details, IFSC/branch & bank-sourced balance w/ timestamp (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Transaction list, downloadable statements, account/tax/interest certificates (`SANDBOX-DEPENDENT`)
- Nominee details, permitted maintenance & status tracking (`SANDBOX-DEPENDENT`)
- Cheque book request, stop-cheque, status & charges where supported (`SANDBOX-DEPENDENT`)
- Account freeze/block/unblock strictly via authorised bank flow (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Account closure request & closure tracking (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- FD & RD discovery, eligibility, rate/tenure catalogue, booking, maturity, renewal, premature closure & statements (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Non-bank savings goals & budgeting views (explicitly informational, never bank balances) (`LOCAL-SIMULATION`)

## 3.3 Payments & Transfers (`PAY-001`–`PAY-006`, `P13`)
- UPI linking/registration via sponsor PSP bank (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- VPA discovery, send/receive, QR scan, contact pay (optional perm), merchant QR, history & collect (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- UPI Lite, Tap & Pay, UPI AutoPay, RuPay Credit on UPI, Credit Line on UPI & International UPI (`LATER-CAPABILITY`)
- IMPS, NEFT, RTGS & other domestic rails (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Beneficiary add/edit/delete, cooling periods, limits & risk checks (`LOCAL-SIMULATION`)
- Scheduled & repeat transfers where provider rules permit (`SANDBOX-DEPENDENT`)
- Transfer status, UTR tracking, `PENDING`/`UNKNOWN`, failed investigation, refunds, reversals & complaints (`LOCAL-SIMULATION`)
- Domestic Money Transfer (DMT) strictly via authorised model (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Receipts, downloadable confirmations & customer activity history (`LOCAL-SIMULATION`)

## 3.4 Cards (`CRD-001`–`CRD-003`, `P15`)
- Debit/credit/virtual/co-branded card discovery & application (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Masked/tokenised card details (no PAN/CVV/PIN stored unnecessarily) (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Freeze/unfreeze, online/POS/ATM/intl toggles, channel limits & tx alerts (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Issuer-controlled secure PIN set/reset handoff (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Replacement, lost/stolen reporting, delivery tracking & lifecycle (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Card EMI conversion offers, statement, due date, payment, disputes & chargebacks (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Network/wallet token lifecycle where supported (`LATER-CAPABILITY`)

## 3.5 Recharge, Bills & BBPS (`BIL-001`–`BIL-003`, `P10`, `P14`)
- Mobile prepaid recharge (number, operator, circle, eligible plan) (`LOCAL-SIMULATION`)
- Postpaid bill retrieval/payment; data packs, top-ups, roaming (`LOCAL-SIMULATION`)
- DTH recharge & subscriber/bill enquiry (`LOCAL-SIMULATION`)
- Electricity, water, piped gas, LPG, landline, broadband, FASTag, insurance premium, loan repayment, credit-card bill, education, municipal tax & housing society billers (`CONTRACT-AND-APPROVAL-DEPENDENT` live; simulated via schemas)
- Biller discovery, schema-driven customer params, fetch bill, pay, receipt, status enquiry, refund & grievance (`LOCAL-SIMULATION` / `CONTRACT-AND-APPROVAL-DEPENDENT` live)
- BBPS participant journeys (labelled "simulated BBPS-style" locally) (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- 3-tier operator/circle/plan catalogue w/ provenance, version, freshness & publish status (`LOCAL-SIMULATION`)
- Searchable/filterable plan comparison from provider-verified data (`LOCAL-SIMULATION`)

## 3.6 Lending, Credit & EMI (`LND-001`–`LND-004`, `P16`)
- Personal, home, vehicle, education, business loans & credit lines (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Eligibility enquiry & indicative offers w/ disclaimers (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Application, consent, income/doc collection, lender checks & status (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- KFS/APR, fees, repayment schedule, agreement & disclosures (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Underwriting/sanction strictly by regulated lender (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Disbursal, loan account, principal/interest/charges, repayment history & statements (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Servicing: part-payment, prepayment, foreclosure, closure & NOC (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Separate models for **Loan EMI**, **Card EMI**, **Merchant EMI** & **Recurring Savings** (`LOCAL-SIMULATION` schema)
- Due-date reminders, mandates, failed repayment, retry, late charges & disputes (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- BNPL / credit-line features only w/ regulated partner approval (`LATER-CAPABILITY`)

## 3.7 Wealth, Insurance & Additional Financial Services (`ACC-005`, `LND-005`, `P17`)
- FD/RD & partner savings products (`CONTRACT-AND-APPROVAL-DEPENDENT`)
- Credit score/report via authorised bureau + consent (`LATER-CAPABILITY`)
- Insurance discovery & servicing via authorised insurer/intermediary (`LATER-CAPABILITY`)
- Mutual funds / securities / investments via regulated intermediary (`LATER-CAPABILITY`)
- Forex/remittance via AD-bank / FEMA-compliant channels (`LATER-CAPABILITY`)
- Rewards, offers, cashback & loyalty w/ transparent terms & settlement source (`LATER-CAPABILITY`)
- Budgeting, spending categorisation, subscription detection & wellness (informational, non-advisory) (`LOCAL-SIMULATION`)

## 3.8 Customer Support, Disputes & Activity (`CUS-007`–`CUS-008`, `REC-003`, `P19`)
- Unified activity feed across all financial & service events w/ source + timestamp (`LOCAL-SIMULATION`)
- Receipt / UTR / provider reference details & lifecycle timeline (`LOCAL-SIMULATION`)
- In-app help, FAQs, secure support tickets, complaints & escalations (`LOCAL-SIMULATION`)
- Payment/UPI/bill/card/lending disputes, chargebacks, refunds, reversals & grievance SLA (`LOCAL-SIMULATION`)
- Evidence attachment & clear next steps (`LOCAL-SIMULATION`)
- Multi-channel notifications (transaction, balance threshold, salary, EMI/bill due, KYC, card, incident) (`LOCAL-SIMULATION`)

## 3.9 Platform-Wide Automation (`OPS-001`–`OPS-002`, `P09`, `P21`)
- Rate-limited payment/transfer status polling (`LOCAL-SIMULATION`)
- Provider webhook ingestion, dedup & retry (`LOCAL-SIMULATION`)
- Catalogue synchronisation & stale-data alerts (`LOCAL-SIMULATION`)
- Reconciliation matching & exception routing (`LOCAL-SIMULATION`)
- KYC routing, incomplete-case reminders & doc reprocessing (`LOCAL-SIMULATION`)
- Failed mandate/EMI/bill alerts & permitted retry schedules (`LOCAL-SIMULATION`)
- Provider health probes, cert expiry, API version-change alerts & incident escalation (`LOCAL-SIMULATION`)
- Customer reminders, savings goals & recurring notifications (`LOCAL-SIMULATION`)
- Scheduled reporting, settlement checks, audit exports & retention workflows (`LOCAL-SIMULATION`)
- *Mandatory rule:* every automation requires owner, trigger, policy, max attempts, escalation, audit & kill switch.
