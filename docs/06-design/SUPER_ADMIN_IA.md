# Super Admin Web Console — Information Architecture

**Document ID:** `DSN-AIA-001`  
**Phase:** `P04 — Complete UX architecture and clickable prototypes`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(IA locked — Figma prototypes & React console build in `P07`–`P10`/`P21`)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** UX & Operations Lead  
**Related PDRs / Requirements:** `PDR-002`, `PDR-004`, `PDR-011`, `ADM-001`–`007`, `PRV-001`–`004`, `API-001`–`007`, `PAY-006`, `REC-001`–`003`

---

## 1. Global Operations Shell (`SUPER_ADMIN` Only)

- **Left collapsible sidebar:** 16 navigation groups below (policy-scope filtered inside `SUPER_ADMIN`).
- **Top bar:** tenant/institution switcher, **persistent environment banner (`SIMULATED`/`SANDBOX`/`PARTNER_UAT`/`PRODUCTION`)**, global search, command palette (`Cmd+K`), notifications, help, signed-in identity.
- **Workspace chrome:** breadcrumbs, page title, primary action + overflow menu, filter toolbar w/ saved views, right context drawer, global incident banner.
- **Primary target:** Desktop `1280`–`1440 px+` (graceful tablet support). Dense but calm tables with keyboard navigation & tabular numerals.

---

## 2. Sixteen Navigation Groups & Workspace Inventory

| # | Group | Key Workspaces / Routes |
|---|---|---|
| 1 | **Overview** | Platform overview, tenant health, service/dependency map, throughput, status distribution, aged pending/`UNKNOWN` queue, provider latency, incidents, KYC backlog, recon breaks, dispute SLA, risk alerts, worker health, maintenance, alert ack, saved views |
| 2 | **Customers** | Directory, advanced search, **Customer 360**, identity/profile, linked accounts, KYC queue/detail, audited doc viewer, OCR review/correction, verification evidence, consent history, devices/sessions, activity, payments, cards/loans/mandates, risk links, support history, permitted actions (no balance-edit!) |
| 3 | **Institutions & Tenants** | Directory, detail, create wizard, legal profile, lifecycle, brand/white-label config, product entitlements, provider connection matrix, feature capability matrix, residency/isolation, quotas, contract evidence, contacts, audit timeline, **dual-control suspend/restore** |
| 4 | **Providers & Integrations** | *Directory & Onboarding (12):* list, filter, profile, wizard, legal, contacts, contracts, due diligence, docs, capabilities, 4-axis timeline, suspend/terminate. *Config (16):* env URLs, protocol, auth, OAuth, mTLS metadata, secret refs, headers, IP allowlist, timeout/concurrency/rate limits, retry/CB, rotation, conn test, history. *API Catalogue & Mapping (18):* OpenAPI/AsyncAPI import, manual spec, schema viewer, samples, field/enum/error mapping, preview, diff, deprecation. *Test & Activation (12):* sandbox/contract/negative/rate/webhook tests, UAT, cert evidence, readiness review, **dual-control prod activation**, canary, rollback. *Runtime Ops (12):* redacted logs, trace detail, raw/mapped status, webhook log/replay, DLQ, health/SLA, incidents, maintenance, cert expiry, change log |
| 5 | **API Management** | Inbound API products, classification, endpoints, client dir, registration, credential issue/rotate/revoke, scopes, tenant binding, quotas, IP allowlist, mTLS, webhook subscriptions, secret rotation, usage/latency analytics, versioning/changelog, sandbox reset, access audit |
| 6 | **Product Catalogues** | Overview, raw/normalised/published views, operators, circles, recharge plans/detail/versions/price diff, sync schedule/manual/runs/errors, duplicate/invalid quarantine, stale alerts, publish approval, visibility/effective dates, billers, **biller param schema editor**, utility categories, loan/card/deposit products, eligibility, permitted pricing |
| 7 | **Financial Operations** | *Payments (12):* list, search UTR/ID, detail/timeline, attempts, unknown/pending, failed, refund/reversal, manual review, duplicate suspicion, limits, routing, audit. *Cards (6):* ops dir, lifecycle, issuer status, control queue, replacement, disputes. *Bills/Recharge (6):* recharge ops/detail/plan evidence, biller payments, unknown queue, refund/complaint. *Loans/EMI/Mandates (9):* app queue/detail, KFS evidence, lender timeline, servicing, failed EMI, mandate list/pause/revoke, repayment exceptions |
| 8 | **Risk & Compliance** | Risk overview, rule catalogue/versions, velocity/limits, alert queue, fraud case, device/session evidence, txn graph, AML/compliance queue, match review, KYC queue, evidence record, incident/breach log, DSR queue, retention/deletion evidence |
| 9 | **Disputes & Support** | Dispute dir/detail/timeline, chargebacks, grievance/SLA tracker, support queue/detail, knowledge articles, escalation workflow |
| 10 | **Reconciliation & Settlement** | Overview, run list, file/API intake, checksum validation, mapping profile, match rules, matched/unmatched/duplicate/late/mismatch queues, exception detail, maker review, **checker dual approval**, adjustment evidence (never overwrite source), settlement batches/reports, fee agreements, invoices/receivables, **platform commercial subledger**, period close, export |
| 11 | **Automation & Workflows** | Workflow catalogue/detail/graph, triggers, schedules, retry policy, DLQ, job detail, permissioned redrive, kill switch, execution history, SLA/escalation |
| 12 | **Notifications & Communications** | Templates/editor/versions, channel config, preference rules, provider delivery logs, failed queue, callback verification, analytics |
| 13 | **Reports & Analytics** | Adoption, volume, status split, provider health, latency percentiles, catalogue freshness, KYC ageing, recon variance, dispute SLA, worker throughput, tenant usage, commercial reporting *(every chart shows range, timezone, freshness, filters & drill-down)* |
| 14 | **Security & Access** | `SUPER_ADMIN` identity list, policy scopes, privileged approvals, maker-checker queue, access review, secret metadata, cert inventory |
| 15 | **Platform Configuration** | Feature flags, capability registry, templates, notification policies, config diff history |
| 16 | **Audit & Governance** | Immutable audit search, release versions, incident timeline, backup/restore evidence, policy version history |
