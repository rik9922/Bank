# Product Vision & Business Model

**Document ID:** `PRD-VIS-001`  
**Phase:** `P01 — Market, user, provider and regulatory discovery`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Product Owner / Commercial Lead  
**Related PDRs / Requirements:** `PDR-001`, `PDR-004`, `PDR-007`, `PDR-012`, `PDR-016`

---

## 1. Product Vision & Identity

Build a **multi-institution financial-services technology platform** (India-first starting point) that banks, NBFCs, payment partners, issuers, and service aggregators can license, white-label, integrate with, or adopt module by module.

**Core identity rules:**
- The platform is a **technology vendor and integration platform**, **not** a bank owned or operated by the development team.
- Combines three primary capabilities: (1) **Customer Financial App**, (2) **Partner Ecosystem & Bidirectional Integration Platform**, and (3) **Platform Operations & Super Admin Control Plane** — supported by a **Public Product Website** and later **Partner/Developer Portal**.
- Human application roles remain strictly **`CUSTOMER`** and **`SUPER_ADMIN`** (`PDR-004`). Partner API consumers use scoped machine identities.

---

## 2. Commercial Packaging & Licensing Modules

Each capability can be licensed independently or as an integrated suite:

1. Full white-label customer banking / financial-services platform
2. Customer mobile app & banking experience module
3. Bank / provider integration & API management platform
4. Recharge, bill-payment & 3-tier catalogue-management module
5. Payment orchestration & transaction operations module
6. Lending origination, loan servicing & EMI module
7. KYC & assistive document intelligence module
8. Super Admin operations, reconciliation & commercial subledger module
9. Workflow, notifications & analytics module
10. Institution-specific implementation & supported customisations

---

## 3. Target Revenue Streams (Contract-Dependent)

| Stream | Mechanism | Caveat |
|---|---|---|
| One-time implementation | Discovery, tenant branding, integration mapping, UAT & launch setup | Quoted per institution scope |
| Annual platform licence | Full suite or per-module recurring software licence | IP/licensing terms reviewed by counsel |
| Recurring support & maintenance | SLA-backed ops, upgrades, security patches & provider change mgmt | No unstaffed 24/7 SLA promises (`PDR-012`) |
| Integration charges | Onboarding new banks, billers, telcos, issuers, lenders, custom protocols | Priced per API family/complexity |
| Approved usage-based fees | Per-transaction / API-call fees where contractually & legally allowed | Do **not** assume fees/interchange/commissions exist before signed contracts |
| Custom development | Institution-specific journeys, reports, or dedicated deployment isolation | Governed via PDR change control |

---

## 4. Zero-Cash Build vs. Funded Production Economics (`PDR-012`)

| Stage | Funding Model | Data & Infrastructure | What Cannot Be Claimed as Free |
|---|---|---|---|
| **Build & Demo (`P00`–`P24`)** | Zero cash investment | Open-source stack, local hardware, deterministic synthetic simulators (`SIMULATED`) | Developer hardware, electricity, internet, backup storage, human effort |
| **Paid Pilot / Production (`P25`+)** | Funded by pilot partner / commercial revenue | Hardened India-region infrastructure, real contracts, certificates, security audit & staffed ops | Hosting, domains, SMS/OTP, pen-testing, legal/compliance counsel, bank integrations, certs, insurance, support staffing |

**Commercial subledger rule (`PDR-007`):** Track our own licence fees, invoices, commissions, receivables, and payables in a separate platform commercial subledger — never impersonating a partner bank CBS.
