# Customer Mobile App — Information Architecture & Screen Inventory

**Document ID:** `DSN-CIA-001`  
**Phase:** `P04 — Complete UX architecture and clickable prototypes`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(IA & screen list locked — Figma clickable prototypes & usability tests `PENDING`)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** UX & Product Lead  
**Related PDRs / Requirements:** `PDR-004`, `PDR-005`, `PDR-011`, `CUS-001`–`CUS-008`, `PAY-001`–`005`, `ACC-001`–`005`, `CRD-001`–`003`, `LND-001`–`005`, `BIL-002`–`003`, `DSN-003`

---

## 1. Global Five-Tab Navigation Shell (`CUSTOMER` Role Only)

Initial hypothesis (`ASM-007` — validate via card sort in [USABILITY_TESTS.md](../08-research/USABILITY_TESTS.md)):
1. **Home** — selected account summary (source + timestamp), small set of quick actions, due/attention items, recent activity, optional discovery. *Never a 20-tile grid.*
2. **Pay** — UPI, QR scanner, VPA/contact pay, saved beneficiaries, domestic transfer rails, recharge & bills.
3. **Services** — accounts, cards, loans/EMI/mandates, FD/RD, savings goals, gated wealth/insurance/forex.
4. **Activity** — unified searchable transaction & service lifecycle timeline across all modules.
5. **Profile** — identity, linked institutions, devices/sessions, security, consent/privacy, preferences, help.

**Navigation invariants:**
- Capability-aware: hide/disable products unsupported for tenant/bank/geography/approval state.
- Persistent `SIMULATED` / `SANDBOX` indicator when not in `PRODUCTION`.
- Active tab indicator animates only the indicator/icon (150 ms; reduced-motion safe).
- Deep links **always** verify authentication, tenant, and resource ownership before rendering.
- Grouped global search returns: features, transactions, beneficiaries, providers/billers, help articles, settings.

---

## 2. Exhaustive Screen Inventory by Area

| Area | Screen Inventory |
|---|---|
| **Global Shell (17)** | Splash/boot; First-run intro; Login/sign-up; Auth method select; OTP & resend timer; Passkey/biometric prompt; Trusted device confirm; Permission rationales (camera/notifications/contacts-optional); Language select; App lock/session expired; 5-tab main shell; Global search; Notifications inbox; Contextual help; Offline/degraded shell; Mandatory update/maintenance; Terms/privacy/consent entry |
| **Home (14)** | Dashboard; Account overview selector; Total relationship view (bank vs informational); Quick action reorder; Recent activity preview; Upcoming bill/EMI/mandate summary; Card shortcut; Savings goal summary; Service discovery; Contextual offers (disclosed); Provider unavailable; Empty/new customer home; Stale/last-updated state; Informational spending insight |
| **Payments & Transfers (37)** | Pay hub; UPI status/link; Scan QR camera; QR permission denied; QR result confirm; Enter VPA; Verify VPA; Pick contact (optional w/ manual fallback); Recent payees; Saved beneficiaries; Add beneficiary; Details & bank validation; Cooling-period pending; Edit beneficiary; Remove confirm; Select source account; Enter amount; Add note; **Payment review**; Secure auth handoff; Processing; `PENDING`; `UNKNOWN`; `SUCCESS` receipt; `FAILED` + safe next step; Reversal pending/reversed; Refund pending/refunded; Tx detail & timeline; Report problem/dispute; UTR search; Rail select (IMPS/NEFT/RTGS); Bank transfer form; Schedule/repeat; Limits & disclosures; UPI Lite/Tap/AutoPay (gated); Collect/request (gated); Intl/credit-on-UPI (gated) |
| **Recharge & Bills (36)** | Hub; Category dir; Prepaid entry; Operator discovery; Number validation/confirm; Circle select; Plan catalogue; Plan search; Plan filters; Plan detail; Source/freshness disclosure; Recharge review; Auth handoff; Submitted; `PENDING`/`UNKNOWN`; Success receipt; Failed/retry guide; Status tracker; Postpaid bill fetch; DTH lookup; DTH pack/recharge; Electricity biller discovery; **Schema-driven utility param form**; Bill fetch result; Bill detail/due date; Bill review; Bill processing/result; FASTag lookup/recharge; Loan repayment biller; Configurable insurance/edu/municipal/gas/water/broadband forms; Saved billers; Reminders; History; Provider outage; Stale/no-plans/no-bill; Complaint & refund tracker |
| **Accounts & Deposits (29)** | Accounts list; Account detail; Balance breakdown (ledger/avail/hold where bank defines); Masked metadata; Tx list; Tx detail; Statement period select; Statement preview/download; Interest/tax certs; Nominee details; Add/update nominee; Cheque book request; Stop-cheque; Cheque status; Account service request; Freeze/block (bank-auth); Closure request; Closure tracking; Account opening discovery; Eligibility & disclosure; Opening form; Doc upload/review; Nominee/declaration; Application status; FD/RD catalogue; FD/RD calculator/compare; Booking review; Booking receipt; Deposit detail/maturity/renew/premature close |
| **Cards (21)** | Card hub/list; Detail; Masked card visual (zero PAN/CVV); Freeze/unfreeze; Online/POS/ATM/intl toggles; Channel limits; Tx history; Statement; Issuer PIN handoff shell; Lost/stolen report; Replacement request; Delivery tracker; Card discovery/application; Eligibility/disclosure; Application status; Virtual card (if supported); Tokenised wallet status; Card EMI offer list; EMI conversion review; Card dispute/chargeback; Issuer unavailable/timeout |
| **Lending, EMI & Mandates (31)** | Credit hub; Loan marketplace; Product detail; Lender disclosure; Eligibility enquiry; Caveated indicative result; Application stepper; Personal/employment; Income/obligations; Doc checklist/upload; Consent & bureau disclosure; Review; **KFS/APR & total cost**; Agreement accept; Decision pending; Approved/rejected/needs-info; Disbursal status; Loan overview; Loan statement; Repayment schedule; EMI detail; Upcoming dues; Mandate setup; Repayment attempt status; Failed repayment & next steps; Part-payment; Prepayment/foreclosure quote; Foreclosure confirm; Closure/NOC status; Credit-line view (gated); Credit score entry (gated) |
| **Services, Goals & Rewards (18)** | Services dir; Category detail; Savings goals list; Create/edit goal; Goal detail; Budget overview; Spending categories; Monthly insight; Category correction; Recurring/subscription view; Rewards overview; Reward detail/terms; Cashback history; Offers & terms; Insurance (gated); Investments (gated); Forex/remittance (gated); Partner not connected state |
| **Activity, Support & Profile (36)** | *Activity (8):* All; Filters; Search; Detail; Timeline; Receipt share/download; Pending/unknown resolution; Refund/reversal detail. *Support (12):* Help centre; Search article; Category help; Create ticket; Dispute wizard; Reason select; Evidence upload; Review/submit; Case timeline; Add response; Escalation/grievance; Contact/hours. *Profile (16):* Overview; Edit request; Contact verify; Linked banks; Devices/sessions; Revoke session; App lock/biometrics; Auth prefs; Notification prefs; Consent & privacy centre; Consent history/revoke; DSR request; Language & a11y; Terms/privacy; About/version/OSS notices; Logout/recovery |

**Total baseline screens/views:** `239` (excluding modal/sheet sub-variants catalogued in [SCREEN_STATE_INVENTORY.md](SCREEN_STATE_INVENTORY.md)).
