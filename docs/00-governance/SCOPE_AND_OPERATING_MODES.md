# Scope Boundaries and Operating Modes

**Document ID:** `GOV-SCOPE-001`  
**Phase:** `P00 — Governance, scope lock and decision control`  
**Baseline date:** 20 December 2026

---

## 1. Product Identity & Distinct Surfaces

The product is a **multi-institution financial-services technology platform** — a reusable software, integration, and operations layer licensed/white-labelled to banks, NBFCs, payment partners, and authorised service providers. It is **not** a bank owned or operated by the development team.

| Surface | Technology Baseline | Primary Purpose | Current Status |
|---|---|---|---|
| **Customer Mobile App** | Flutter + Dart (Android/iOS) | End-user banking access, payments, cards, credit/EMI, bills, recharge, deposits, savings, activity, consent, and support. Five-tab initial hypothesis: Home, Pay, Services, Activity, Profile. | `LOCAL-SIMULATION` |
| **Super Admin Web Console** | React + TypeScript + Vite | Operations control room, customer 360, tenant/institution setup, provider onboarding, API catalogue/mapping, sandbox testing, catalogue sync, financial ops, reconciliation, disputes, risk/compliance, automation, analytics, governance. | `LOCAL-SIMULATION` |
| **Public Marketing Website** | Next.js + TypeScript | Platform positioning, modular licensing story, truthful security/architecture pages, demo/partner enquiry forms. No fake logos, metrics, or certifications. | `LOCAL-SIMULATION` |
| **Developer / Partner Portal** | React/Next.js + TypeScript (separate app boundary) | Institutional API product discovery, OpenAPI/AsyncAPI specs, sandbox keys, webhook setup, contract test runner, usage dashboards. Initially Super Admin-managed. | `LATER-CAPABILITY` |

---

## 2. Human Application Roles vs. Machine Identities

> **Non-negotiable invariant (`PDR-004`):** The primary application has **exactly two** human application roles:
> 1. `CUSTOMER`
> 2. `SUPER_ADMIN`

Do **not** create `BANK_ADMIN`, `PROVIDER_ADMIN`, `AGENT`, `MAKER`, `CHECKER`, or similar application roles without a formal PDR amendment.

- Fine-grained responsibilities (operations, provider onboarding, KYC review, reconciliation maker/checker, risk review, secret rotation, release approval) are enforced via **policy scopes, resource conditions, and dual-approval workflows** assigned to `SUPER_ADMIN` identities.
- Institutional API consumers and external integrations use **scoped machine-to-machine client identities** (bound to tenant, API product, environment, operations, IP allowlist, mTLS, and quota), never human customer accounts.
- Research personas (`everyday payer`, `borrower`, `integration engineer`, `settlement contact`) and institutional buyer profiles (`bank`, `NBFC`, `aggregator`) are **research/discovery constructs only**, not runtime roles.
- Any future external human portal identity model (beyond Super Admin-managed P23) requires a standalone PDR before implementation.

---

## 3. Activation Labels (Backlog Classification)

Both master specs use four backlog labels. Per `PDR-017`, the canonical uppercase token is used in `REQUIREMENT_TRACEABILITY.csv`, with exact equivalence shown below:

| Canonical Token (Implementation Plan) | Equivalent Label (Product Blueprint §0) | Meaning |
|---|---|---|
| `LOCAL-SIMULATION` | **Buildable now** | Can be built, tested, and demonstrated locally using open-source software, synthetic data, and local provider simulators. |
| `SANDBOX-DEPENDENT` | **Sandbox-dependent** | Requires real provider documentation, sandbox credentials, network access, or test-environment certification. |
| `CONTRACT-AND-APPROVAL-DEPENDENT` | **Contract/approval-dependent** | Requires commercial agreement, legal/regulatory applicability confirmation, certification, production approval, or live credentials. |
| `LATER-CAPABILITY` | **Later capability** | Part of the complete agreed product scope, sequenced after the initial credible demonstrator (never deleted). |

---

## 4. Runtime Operating Modes & Capability Gating

Every customer-visible or partner-facing feature has a runtime **Capability Record** operating in one of four explicit modes. Interfaces and API responses must **visibly distinguish** the active mode — never present simulated data as live financial truth.

| Operating Mode | Data Source | External Money / Regulated Action? | Allowed Environment | Mandatory UI & API Disclosure |
|---|---|---|---|---|
| `SIMULATED` | Deterministic synthetic fixtures & local provider simulators | **No** — zero real funds, zero real PII | Local laptop, demo tenant, CI | Explicit "Simulated / Demo Data" badge; labelled synthetic providers (never impersonating live partner approval) |
| `SANDBOX` | Official partner sandbox with sandbox-issued credentials | **No** — test rails/accounts only | Isolated sandbox environment | "Sandbox Test Environment" indicator; sandbox keys strictly blocked from production endpoints |
| `PARTNER_UAT` | Partner UAT/certification environment under agreement | **No** (or partner-controlled test funds only) | Restricted UAT with named contacts | Environment banner, formal UAT checklist & evidence retention |
| `PRODUCTION` | Contracted, certified, legally approved live partner/regulated entity | **Yes** — authorised partner executes | Hardened India-compliant production deployment | Written go-live approval, active monitoring, incident ownership, kill switch, rollback, and canary limits |

### Mandatory Fields on Every Capability Record
1. Operating mode (`SIMULATED` | `SANDBOX` | `PARTNER_UAT` | `PRODUCTION`)
2. Institution / tenant and provider eligibility
3. Regulatory / contractual basis and evidence references
4. Required approvals and certification state
5. Required API operations and webhook capabilities
6. Customer consent and step-up authentication requirements
7. Product availability, geography, limits, and effective dates
8. Kill switch and graceful fallback behaviour

---

## 5. Authority & Source-of-Truth Boundaries

| Domain Data / Action | Authoritative Party | Our Platform's Permitted Role | Strictly Prohibited |
|---|---|---|---|
| Deposit accounts & balances | Partner bank CBS | Display/cache permitted partner data with source timestamp and reference | Fabricating balances or treating cache as bank ledger |
| UPI authority & payment finality | Relevant UPI/PSP bank / NPCI ecosystem | Orchestrate permitted journeys; retain UTR/references/status evidence | Inventing success, auto-failing post-submit timeout, calling APIs outside quotas |
| Card issuance, PAN/token, authorisation & card ledger | Issuer / network / processor | Display masked/tokenised issuer-sourced data and allowed controls | Storing CVV/UPI PIN/full PAN unnecessarily |
| Loan sanction, APR/KFS, principal & interest | Regulated lender (bank/NBFC) | Origination/servicing interface as contractually permitted (LSP boundary) | Fabricating underwriting/credit decisions or merging distinct EMI types |
| Bill & recharge fulfilment | Contracted provider / BBPS participant / operator | Submit requests, preserve raw + mapped status, reconcile, display provider result | Treating HTTP `200` acknowledgement as fulfilment; impersonating live BBPS |
| KYC outcome | Authorised regulated entity / verification source | Assist document capture, OCR/extraction, routing, and review queue | Autonomous AI approval or clearance |
| Platform licence fees, invoices, commissions & receivables | Our contractual accounting records | Maintain separate platform commercial subledger | Mixing vendor revenue with customer deposits or bank ledgers |

---

## 6. Explicit Out-of-Scope Boundaries for Initial Software-Vendor Model

> These boundaries constrain **initial commercial positioning and live activation only**. Full domain capabilities remain in the master backlog (`PDR-016`) and are staged behind capability gates.

1. **Not a licensed bank or NBFC:** No independent deposit taking, lending balance sheet, or regulated account issuance.
2. **Not an unauthorised PA/PG, TPAP, BBPOU, or PPI issuer:** Live activation requires an authorised partner/sponsor relationship and legal confirmation.
3. **No zero-cost production banking:** Free/open-source development covers local simulation only; hosting, SMS/OTP, audits, legal, bank onboarding, certificates, compliance, support, and staffing require pilot/commercial funding.
4. **No real customer PII/financial data in local or free tiers:** Synthetic data only during `SIMULATED` phases.
5. **No custom AI model training or fine-tuning:** Pretrained local/self-hosted models only (subject to weight licence checks); zero autonomous regulated/financial decisions.
6. **No day-one Kafka or Kubernetes:** RabbitMQ 4.2 + Docker Compose baseline; add streaming/orchestration platforms only when measured workload justifies them.
7. **No dark theme in initial design lock:** Light-first theme approved for initial foundation (`P03`); dark mode is a separate future product decision after contrast/ops research.
8. **No unapproved third-party trademarks or fabricated proof:** No fake bank logos, testimonials, client metrics, or unearned security/compliance badges.

---

## 7. Commercial Packaging Options (Target Product Line)

The platform is architected to be licensed modularly or as a full suite:
- Full white-label customer financial-services platform
- Customer app & banking experience module
- Bank/provider integration & API management platform
- Recharge, bill-payment & catalogue-management module
- Payment orchestration & transaction operations module
- Lending, loan servicing & EMI module
- KYC & document intelligence module
- Super Admin operations & reconciliation module
- Workflow, notifications & analytics module
- Institution-specific implementation & supported customisations

Do **not** assume customer fees, provider commissions, or interchange revenue exist until contracts and legal review permit them.
