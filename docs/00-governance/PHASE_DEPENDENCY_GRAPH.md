# Phase Dependency Graph & Execution Roadmap (`P00`–`P25`)

**Document ID:** `GOV-PDG-001`  
**Phase:** `P00 — Governance, scope lock and decision control`  
**Baseline date:** 20 December 2026

This document locks the execution order, dependencies, parallel tracks, stage mapping, and exit criteria across all **26 phases** (`P00`–`P25`) of the Master Implementation Plan and maps them to the **7 strategic stages** (`Stage A`–`Stage G`) of the Product Blueprint (`PDR-020`).

---

## 1. Visual Dependency Graph

```mermaid
flowchart TD
    P00["P00: Governance, Scope Lock & Decision Control"]
    P01["P01: Market, User, Provider & Regulatory Discovery"]
    P02["P02: Brand Strategy & Visual Identity"]
    P03["P03: Design Foundations & Token System"]
    P04["P04: UX Architecture & Clickable Prototypes"]
    P05["P05: Repo, Dev Platform & Local Environment"]
    P06["P06: Security, Identity, Tenant & Access Foundation"]
    P07["P07: Provider Registry & Partner Lifecycle"]
    P08["P08: API Management, Adapter Runtime & Mapping"]
    P09["P09: Webhooks, Events, Workflows & Observability"]
    P10["P10: Product Catalogue & Recharge/Biller Sync"]
    P11["P11: Customer App Shell, Onboarding & Profile"]
    P12["P12: Accounts, Statements & Beneficiaries"]
    P13["P13: Payment Orchestration & Transfers"]
    P14["P14: Recharge, Bills & BBPS-Ready Workflows"]
    P15["P15: Cards & Card Servicing"]
    P16["P16: Lending, Loan Servicing, EMI & Mandates"]
    P17["P17: Savings, Deposits, Rewards & Extra Services"]
    P18["P18: Risk, Fraud, KYC Ops & Compliance Cases"]
    P19["P19: Reconciliation, Settlement, Subledger & Disputes"]
    P20["P20: AI / Document Intelligence (Assistive)"]
    P21["P21: Super Admin Complete Operations Console"]
    P22["P22: Public Website & Commercial Storytelling"]
    P23["P23: Developer / Partner Portal (Inbound APIs)"]
    P24["P24: Full QA, A11y, Security & Perf Validation"]
    P25["P25: Institutional Pilot, Certification & Production"]

    P00 --> P01
    P00 --> P05
    P01 --> P02
    P02 --> P03
    P03 --> P04
    P01 --> P04

    P05 --> P06
    P04 --> P06
    P06 --> P07
    P07 --> P08
    P08 --> P09
    P08 --> P10
    P09 --> P10

    P04 --> P11
    P06 --> P11
    P09 --> P11
    P08 --> P12
    P11 --> P12
    P12 --> P13
    P09 --> P13
    P10 --> P14
    P13 --> P14

    P12 --> P15
    P08 --> P15
    P13 --> P16
    P09 --> P16
    P12 --> P17
    P10 --> P17

    P13 --> P18
    P11 --> P18
    P13 --> P19
    P14 --> P19
    P16 --> P19
    P18 --> P20
    P11 --> P20

    P07 --> P21
    P09 --> P21
    P10 --> P21
    P18 --> P21
    P19 --> P21
    P20 --> P21

    P02 --> P22
    P03 --> P22
    P14 --> P22
    P21 --> P22
    P08 --> P23
    P09 --> P23
    P21 --> P23

    P14 --> P24
    P15 --> P24
    P16 --> P24
    P17 --> P24
    P19 --> P24
    P20 --> P24
    P21 --> P24
    P22 --> P24
    P23 --> P24

    P24 --> P25
```

---

## 2. Strategic Stage Mapping (Blueprint §14 ↔ Implementation Plan §9)

| Blueprint Stage | Description | Mapped Execution Phases |
|---|---|---|
| **Stage A — Decisions & Foundations** | Product vision, regulatory matrix, master feature catalogue, DDD context map, security/data model, design foundations, repo/CI/licence baseline. | `P00`, `P01`, `P02`, `P03`, `P04`, `P05` |
| **Stage B — Core Platform & Local Simulation** | Gateway/BFFs, identity/tenant/consent, provider registry, API catalogue, adapters, PostgreSQL ownership, outbox/inbox, RabbitMQ, simulators. | `P06`, `P07`, `P08`, `P09`, `P10` |
| **Stage C — First Complete End-to-End Journeys** | Onboarding/synthetic KYC, simulated accounts, payment intent/UPI/transfer, recharge plan sync & recharge, activity/receipts, Super Admin provider & payment ops. | `P11`, `P12`, `P13`, `P14` |
| **Stage D — Financial Product Expansion** | Cards, FD/RD, lending/EMI/mandates, risk/fraud, reconciliation, disputes, commercial subledger, AI document extraction, complete Super Admin console. | `P15`, `P16`, `P17`, `P18`, `P19`, `P20`, `P21` |
| **Stage E — Institutional Credibility** | Public website, OpenAPI/AsyncAPI docs, security/threat model evidence, synthetic demo tenant, SDK/examples, validation suite. | `P22`, `P23` (sandbox prep), `P24` |
| **Stage F — Paid Pilot & Authorised Integrations** | First funded/sponsored partner POC, live docs/sandbox/UAT, legal & security certification, written production approval, canary launch. | `P25` |
| **Stage G — Scale & Product Maturity** | Multi-bank HA/DR/SLOs, Kafka or Kubernetes *only if measured workloads justify*, full partner self-service marketplace, enterprise isolation. | Post-`P25` continuous maturity |

---

## 3. Complete Phase Specification Matrix (`P00`–`P25`)

| Phase | Name | Stage | Depends On | Primary Deliverable / Result | Primary Exit Criteria | Key Gates |
|---|---|---|---|---|---|---|
| `P00` | Governance, scope lock & decision control | A | None | `docs/00-governance/*`, `README.md`, `.gitignore`, verified local audit | Every agreed capability has a stable ID; no unresolved blueprint/plan contradiction; operating-mode labels locked; human roles strictly `CUSTOMER` & `SUPER_ADMIN`; local readiness audited honestly. | — |
| `P01` | Market, user, provider & regulatory discovery | A | `P00` | Research register, competitor teardowns, journey maps, provider capability matrix, India regulatory matrix | Major journeys mapped; provider capabilities evidence-backed or marked unknown; regulatory questions flagged for qualified review. | — |
| `P02` | Brand strategy & original visual identity | A | `P01` | Brand brief, 3 visual territories + scorecard, logo system, app icon, colour/type direction, art direction | One original territory selected; scales small/large; zero competitor lookalikes; fonts/assets licences recorded. | `G1` |
| `P03` | Design foundations & token system | A | `P02` | Figma foundations file, JSON/CSS/Dart semantic tokens, spacing/grid/motion/a11y baseline | Semantic tokens match Figma & code; contrast passes WCAG 2.2 AA with non-colour cues; light-first theme locked. | `G1` |
| `P04` | Complete UX architecture & clickable prototypes | A | `P01`, `P03` | App/Admin/Website sitemaps, task flows, screen-state inventory, high-fidelity prototypes, usability findings | Critical journeys prototype-complete incl. pending/unknown/outage states; every screen maps to a data source & action outcome. | `G1` |
| `P05` | Repo, dev platform & local environment | A | `P00` | Multi-app/service repo skeleton, Docker Compose profiles, PostgreSQL/RabbitMQ/Keycloak/APISIX/OTel local stack, CI, synthetic seeders | Clean clone starts via documented commands; CI passes on templates; deterministic synthetic seeds; trace correlation across ≥2 services; zero secrets committed. | `G2`, `G3`, `G6` |
| `P06` | Security, identity, tenant & access foundation | B | `P04`, `P05` | Keycloak OAuth/OIDC, `CUSTOMER` vs `SUPER_ADMIN` policies, MFA/step-up, tenant isolation, machine identities, audit, masking/redaction, consent | Customer cannot access admin; Tenant A blocked from Tenant B; partner client isolated; sensitive actions audited; zero secrets/tokens in logs. | `G2`, `G3`, `G5` |
| `P07` | Provider registry & partner lifecycle | B | `P06` | Provider/institution/agreement/contact models, 4-axis provider states, onboarding wizard, due diligence, capability matrix | Simulated Airtel-like telco, bank, lender & biller registered independently with 4 separate states; unsupported ops stay disabled; changes audited. | `G2`, `G3`, `G4` |
| `P08` | API management, adapter runtime & canonical mapping | B | `P07` | OpenAPI/AsyncAPI import + manual specs, endpoint/auth config, secret refs, canonical mapper, isolated adapter runtime, inbound API products, SSRF guards | Two simulators with different schemas map to one canonical capability; adapter failure isolated; inbound clients scoped; no unrestricted prod console. | `G2`, `G3`, `G4`, `G5` |
| `P09` | Webhooks, events, workflows & provider observability | B | `P08` | Webhook gateway w/ signature + replay protection, outbox/inbox, DLQ + redrive, Temporal/durable workflows, health/SLA/metrics/traces | Duplicate webhook cannot duplicate side effects; out-of-order callbacks safe; broker outage loses zero committed events; redrive audited; provider outage isolated. | `G2`, `G3`, `G4`, `G6` |
| `P10` | Product catalogue & recharge/biller management | B | `P08`, `P09` | 3-tier catalogue (raw/normalised/published), operators/circles/plans, schema-driven biller params, sync schedule, diffs, stale alerts | Provider can add/change/expire/remove plans; failed sync keeps last-known-good; customers see published eligible plans only; price diffs visible. | `G1`–`G4` |
| `P11` | Customer app shell, onboarding & profile | C | `P04`, `P06`, `P09` | Flutter 5-tab shell, boot/routing/deep links, synthetic onboarding/OTP/biometrics, profile, consent, devices/sessions, a11y/offline states | Synthetic onboarding works end-to-end; session revocation works; deep links enforce auth; Android/iOS form factors & a11y pass. | `G1`, `G3`, `G5` |
| `P12` | Accounts, statements & beneficiary services | C | `P08`, `P11` | Bank simulator adapter, account refs/snapshots w/ source timestamps, statements, nominee/cheque requests, beneficiary CRUD + cooling period | Balances explicitly partner/simulator-sourced; zero fabricated ledger entries; beneficiary cooling rules enforced; statements access-controlled. | `G1`–`G5` |
| `P13` | Payment orchestration & transfer journeys | C | `P09`, `P12` | Payment intent/attempt/event state machine, idempotency, UPI/IMPS/NEFT/RTGS simulators, failure injection, refunds/reversals, admin ops queue | Retries never duplicate payment; post-submit timeout becomes `UNKNOWN`/`PENDING`; `SUCCESS` only on confirmation; refund preserves original txn. | `G1`–`G6` |
| `P14` | Recharge, bills & BBPS-ready workflows | C | `P10`, `P13` | Prepaid/postpaid/DTH/FASTag/utility flows, schema-driven biller forms, fetch bill, pay, status enquiry, complaint/refund, simulated BBPS label | Same UI runs multiple provider adapters via canonical contracts; unsupported billers hidden; pending/unknown & refund paths tested. | `G1`–`G4` |
| `P15` | Cards & card servicing | D | `P08`, `P12` | Issuer simulator, masked/tokenised card UI, freeze/unfreeze, channel limits, PIN handoff shell, replacement, statements, EMI offers, disputes | No sensitive PAN/CVV/PIN stored in app backend; controls reflect issuer confirmation; actions audited; PCI scoping documented. | `G1`–`G5` |
| `P16` | Lending, loan servicing, EMI & mandates | D | `P09`, `P13` | Lender simulator, loan catalogue, eligibility, application, KFS/APR disclosure, schedules, separate EMI models, foreclosure/NOC, mandates | Platform never makes credit decisions; KFS/APR shown before accept; schedules lender-sourced; loan/card/merchant EMI & savings distinct. | `G1`–`G5` |
| `P17` | Savings, deposits, rewards & additional services | D | `P10`, `P12` | FD/RD simulator, savings goals (non-bank), budgets, rewards w/ terms, gated insurance/investment/forex/bureau placeholders | Claims match capability; savings goals not presented as deposits; regulated verticals remain disabled until authorised. | `G1`–`G4` |
| `P18` | Risk, fraud, KYC operations & compliance cases | D | `P11`, `P13` | Deterministic velocity/limit/device/payee rules, versioned reason codes, alert/KYC/screening queues, dual approval, evidence export | AI makes zero final decisions; every risk action has reason & audit; override/false-positive flow documented; rules reversible. | `G1`–`G5` |
| `P19` | Reconciliation, settlement, subledger & disputes | D | `P13`, `P14`, `P16` | Platform commercial subledger, file/API intake + checksum, matching rules, exception queues, maker/checker adjustments, disputes/chargebacks/SLA | Detects all seeded mismatch types; no adjustment without permission & evidence; subledger distinct from bank CBS; dispute SLA tracked. | `G1`–`G6` |
| `P20` | AI / document intelligence & assistive automation | D | `P11`, `P18` | Pretrained OCR/extraction (e.g., PaddleOCR), malware/MIME checks, confidence + human review, doc lineage, RAG support, admin case summaries | Model weights licence reviewed; zero custom training; human review mandatory for consequential fields; AI outage never blocks core flows. | `G2`, `G3`, `G5`, `G6` |
| `P21` | Super Admin complete operations console | D | `P07`, `P09`, `P10`, `P18`, `P19`, `P20` | Full React+TS+Vite admin console across all 16 nav groups, saved views, keyboard ops, masked reveal w/ reason, config without code edits | All admin screens implemented or explicitly marked later; full trace from customer intent → provider call → callback → reconciliation. | `G1`–`G6` |
| `P22` | Public website & commercial storytelling | E | `P02`, `P03`, `P14`, `P21` | Next.js+TS responsive marketing site (23 page types), genuine demo screenshots, truthful security/architecture pages, lead/demo forms, SEO | Platform explained in <1 min; zero fake logos/claims/certifications/metrics; Core Web Vitals & a11y measured; enquiry flow secured. | `G1`, `G3`, `G5` |
| `P23` | Developer / partner portal & inbound API products | E | `P08`, `P09`, `P21` | Separate portal boundary, API products, OpenAPI/AsyncAPI docs, sandbox keys, webhook signature tester, SDK samples, usage analytics | Client isolated to org/tenant/scopes; sandbox keys blocked from prod; docs match live contract tests; zero extra human role in customer app. | `G1`–`G6` |
| `P24` | Full QA, accessibility, security & performance validation | E | `P14`, `P15`, `P16`, `P17`, `P19`, `P20`, `P21`, `P22`, `P23` | Full test evidence across functional, financial invariants, integration resilience, security, a11y, perf baselines, compatibility, design QA | Zero critical/high security issues; all 12 financial invariants pass; zero cross-tenant leaks; restore & rollback tested; synthetic-only demo verified. | `G3`, `G5`, `G6` |
| `P25` | Institutional pilot, partner certification & production readiness | F | `P24` | Signed partner contract, official docs/UAT, legal review, pen-test, India prod hosting/DR/monitoring, written go-live approval, canary launch | Zero live features without contract & approval; staffed incident ownership; retention/breach obligations assigned; partner sign-off; funded prod budget. | `G4`–`G8` |

---

## 4. Parallel Execution Tracks (After Prerequisites)

- **Design vs. Dev-Platform Track:** Once `P00` finishes, `P01`–`P04` (discovery, brand, tokens, prototypes) can run in parallel with `P05` (local repository, Docker Compose repair, CI, synthetic seeders).
- **Financial Product Fan-Out:** After `P13` (payment core) and `P10` (catalogue), `P14` (recharge/bills), `P15` (cards), `P16` (lending/EMI/mandates), `P17` (deposits/rewards), and `P18` (risk/KYC) can progress concurrently as separate bounded contexts.
- **Public Presence Track:** `P22` (website copy, layout, and architecture diagrams) can start after `P02`–`P03`, capturing genuine screenshots once `P14`/`P21` demo journeys are working.
- **Portal Track:** `P23` depends on stable inbound API products (`P08`–`P09`) and Super Admin governance (`P21`).

> **Hard barrier:** `P24` cannot pass until every implemented phase has zero open critical/high defects and all 12 financial invariants hold. `P25` cannot activate `PRODUCTION` mode without `G7` (Commercial/Regulatory) and `G8` (Production) sign-offs.
