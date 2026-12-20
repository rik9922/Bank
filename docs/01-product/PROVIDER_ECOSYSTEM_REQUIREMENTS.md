# Provider Ecosystem & Capability Discovery Matrix

**Document ID:** `PRD-PRV-001`  
**Phase:** `P01 — Market, user, provider and regulatory discovery`  
**Version:** `1.0.0`  
**Status:** `APPROVED` (live partner API docs marked `UNKNOWN` until supplied officially)  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Integrations & Partner Lead  
**Related PDRs / Requirements:** `PDR-002`, `PDR-005`, `PDR-008`, `EXR-006`, `EXR-007`, `PRV-001`–`PRV-004`, `API-001`–`API-007`

> **Evidence rule (`EXR-007`):** Provider names below are **discovery target categories**, **not** claims that they offer public APIs or have approved our integration. **Zero live partner endpoints are invented here.** Every real integration starts as `DOC_STATUS = UNKNOWN` until current official documentation is ingested under `P07`–`P08` / `P25`.

---

## 1. Bidirectional Integration Model

- **Outbound:** Our platform calls external provider APIs, SFTP/MQ channels, or consumes their webhooks/files via isolated adapters.
- **Inbound:** Authorised banks, NBFCs, providers, and institutional clients invoke APIs exposed through our Partner API Gateway or subscribe to our webhooks/events using scoped machine identities.

---

## 2. 18-Category Provider Capability Discovery Matrix

| # | Category | Discovery Examples (Targets Only) | Typical Target Capabilities | Official API Spec Status | Local Build Status | Live Activation Gate |
|---|---|---|---|---|---|---|
| 1 | **Banks** | Scheduled banks, SFBs, cooperative banks (where eligible) | CBS, accounts, statements, nominees, cheques, beneficiaries, transfers, FD/RD, cards, loans, KYC | `UNKNOWN` (per-bank contract) | `LOCAL-SIMULATION` | `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 2 | **UPI Ecosystem** | Sponsor PSP banks, issuer/acquirer banks, authorised participants | TPAP/merchant/UPI journeys, VPA, QR, collect, AutoPay, callbacks (per NPCI OC No. 215A quotas) | `UNKNOWN` (sponsor bank) | `LOCAL-SIMULATION` | `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 3 | **Payment Partners** | Authorised PAs, PGs, processors, acquiring banks | Collection, status, refunds, reversals, settlement files, reconciliation | `UNKNOWN` (partner contract) | `LOCAL-SIMULATION` | `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 4 | **Telecom** | Airtel, Jio, Vi, BSNL & authorised aggregators | Operator/circle lookup, 3-tier plan catalogue, recharge, status enquiry, refund, webhook | `UNKNOWN` (aggregator/telco) | `LOCAL-SIMULATION` | `SANDBOX-DEPENDENT` / `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 5 | **DTH** | Tata Play, Airtel Digital TV, Dish TV & aggregators | Subscriber lookup, pack catalogue, recharge, status, refund | `UNKNOWN` | `LOCAL-SIMULATION` | `SANDBOX-DEPENDENT` / `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 6 | **BBPS Ecosystem** | BBPOUs, Agent Institutions & supported billers | Biller discovery, param validation, fetch bill, pay, status, complaint | `UNKNOWN` (NBBL / BBPOU) | `LOCAL-SIMULATION` *(labelled simulated BBPS-style)* | `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 7 | **Utility Billers** | Electricity, water, gas, LPG, broadband, municipal, education, housing | Schema-driven customer params, bill fetch, payment, receipt | `UNKNOWN` | `LOCAL-SIMULATION` | `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 8 | **FASTag** | Issuers & authorised recharge providers | Tag lookup, balance, recharge, status | `UNKNOWN` | `LOCAL-SIMULATION` | `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 9 | **Card Ecosystem** | Issuing banks, processors, networks, token service providers | Issuance, masked/tokenised display, freeze/limits, PIN handoff, replacement, statements, disputes | `UNKNOWN` | `LOCAL-SIMULATION` | `CONTRACT-AND-APPROVAL-DEPENDENT` (+ PCI scope) |
| 10 | **Lending** | Banks, NBFCs & regulated lenders | Product catalogue, eligibility, origination, KFS/APR, sanction, disbursal, servicing, EMI, NOC | `UNKNOWN` | `LOCAL-SIMULATION` | `CONTRACT-AND-APPROVAL-DEPENDENT` (RE–LSP) |
| 11 | **Identity / KYC** | Permitted verification, PAN, CKYCR, document providers | Verification, doc validation, case evidence (subject to authority) | `UNKNOWN` | `LOCAL-SIMULATION` | `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 12 | **Account Aggregator** | Licensed AA ecosystem participants, FIPs/FIUs | Consent-based financial info sharing (**not** payment initiation) | `UNKNOWN` | `LATER-CAPABILITY` | `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 13 | **Credit Bureaus** | Authorised CICs | Credit report/score strictly w/ legal purpose & explicit consent | `UNKNOWN` | `LATER-CAPABILITY` | `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 14 | **Insurance** | Insurers & authorised intermediaries | Quotes, policy issue, servicing, claims (as permitted) | `UNKNOWN` | `LATER-CAPABILITY` | `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 15 | **Investments** | AMCs, RTAs, exchanges / regulated intermediaries | Mutual funds/securities info & permitted transactions | `UNKNOWN` | `LATER-CAPABILITY` | `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 16 | **Forex / Remittance** | Authorised Dealers (AD banks) & permitted providers | Quotes, remittance, FEMA/compliance checks | `UNKNOWN` | `LATER-CAPABILITY` | `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 17 | **Communications** | SMS, email, push, voice vendors | Template dispatch, delivery callbacks, retries (local simulator in dev!) | `UNKNOWN` (prod vendor) | `LOCAL-SIMULATION` *(local sim only)* | `SANDBOX-DEPENDENT` / `CONTRACT-AND-APPROVAL-DEPENDENT` |
| 18 | **Risk / Data Services** | Fraud signals, device intel, screening, analytics vendors | Scores/signals, screening match evidence under privacy/contract | `UNKNOWN` | `LOCAL-SIMULATION` | `CONTRACT-AND-APPROVAL-DEPENDENT` |

---

## 3. Bank API Discovery Families (Per-Institution Checklist)

Never infer API existence from a bank's marketing site or outdated SDK. Record exact availability (`AVAILABLE` / `SANDBOX_ONLY` / `UNAVAILABLE` / `UNKNOWN`) per tenant/environment for:
1. Customer create/read/update & profile maintenance
2. Account opening, detail, balance, status, closure, nominee, statements & certificates
3. Beneficiary/payee CRUD & cooling-period status
4. Payment initiate, read, status, refund, reversal & complaint
5. UPI linking, VPA, intent, QR, mandate & status (where approved)
6. IMPS / NEFT / RTGS & DMT (where authorised)
7. Card issuance, status, controls, statements & disputes
8. FD/RD book, read, maturity, renewal & premature closure
9. Loan product, eligibility, application, docs, KFS, agreement, disbursal, servicing & repayment
10. KYC upload, status, update & re-KYC
11. Webhooks, settlement files & reconciliation reports

---

## 4. Operation Catalogue Requirements (Minimum Fields per API Operation)

Every outbound or inbound operation registered in `P08` must capture:
- Provider, institution, tenant, environment, API product, API ID, operation ID, version, resource, business capability
- Protocol (`REST`, `SOAP`, `GraphQL`, `SFTP`, `MQ`, file exchange, custom), endpoint, method/message type, required headers
- Auth (OAuth scopes, mTLS, signing/encryption, IP allowlist) + **secret reference**
- Request/response schemas & sanitised samples + field data classification
- Canonical field mapping + enum/status mapping + error code mapping + reconciliation path
- Timeout, concurrency, TPS/rate limit, circuit breaker, idempotency key support, safe retry policy
- Webhook signature verification & replay protection
- Consent / step-up auth requirements, contract test evidence, approval & support owner

---

## 5. Reference Local Simulators Required for Stage B–C (`P05`–`P14`)

To prove the full platform at zero cost without fabricating real partnerships, build clearly labelled **synthetic simulators** supporting fault injection (`timeout before submit`, `timeout after submit`, `duplicate callback`, `out-of-order callback`, `delayed success`, `contradictory status`, `rate limit 429`, `stale catalogue`):
1. `sim-bank-alpha` & `sim-bank-beta` (intentionally *different* schemas to prove canonical mapping in `P08`)
2. `sim-upi-psp` (UPI VPA/QR/intent/callback/AutoPay simulation)
3. `sim-telecom-airtel-style` (operator/circle/3-tier plan feed w/ add/change/expire/remove/failed-sync scenarios)
4. `sim-biller-bbps-style` (multi-category dynamic parameter schemas + fetch/pay/complaint)
5. `sim-card-issuer` (masked/tokenised card controls + issuer timeouts)
6. `sim-nbfc-lender` (eligibility, KFS/APR, decision, schedule, repayment, NOC)
7. `sim-comms` (local email/SMS/push capture inbox — zero real messages sent)
