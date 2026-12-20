# Figma Workspace Architecture & Naming Guide

**Document ID:** `DSN-FIG-001`  
**Phase:** `P03 — Design foundations and design-token system`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(blueprint only — live Figma files are **`PENDING` creation** in Figma)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Design Systems Lead  
**Related PDRs / Requirements:** `PDR-011`, `DSN-002`, `DSN-003`

> **Status honesty note:** No live Figma file URLs exist yet. This guide specifies the exact workspace structure before visual screen authoring begins.

---

## 1. Ten-File Workspace Structure (`Project: Financial Platform — Product Design`)

| File | Contents | Key Gate |
|---|---|---|
| `00 — Research & Product Strategy` | Competitor teardown boards (w/ URLs & dates), journey maps, service blueprints, usability plans | `P01`/`P04` |
| `01 — Brand Identity` | Brand brief, 3 territories, logo exploration & approved vector variants, palette/type, motif | `P02` (`OQ-001`) |
| `02 — Foundations & Design Tokens` | Variables matching [tokens.json](tokens/tokens.json), type/spacing/radius/elevation/motion, a11y annotations | `P03` |
| `03 — Core Component Library` | Shared primitives, Customer App kit, Super Admin dense table/workspace kit, all 13 states | `P03` |
| `04 — Customer App` | Global shell, Onboarding, Home, Pay, Recharge/Bills, Accounts, Cards, Lending, Services, Activity, Support, Profile | `P04` (`G1`) |
| `05 — Super Admin` | Shell, Overview, Customers, Tenants, Providers/Integrations, API Mgmt, Catalogues, Fin Ops, Recon, Risk, Automation, Governance | `P04` (`G1`) |
| `06 — Public Website` | 23 responsive page templates, product screenshot slots, enquiry forms, legal pages | `P04`/`P22` |
| `07 — Partner Portal (Later)` | API products, OpenAPI docs, sandbox keys, webhook tester, usage dashboards | `P23` |
| `08 — Motion & Prototypes` | Tab indicator, bottom sheets, transaction `PENDING`/`UNKNOWN`/`SUCCESS` transitions, clickable flows | `P04` |
| `09 — Handoff & QA` | Annotated specs, asset export table, component status, design-to-code diffs | `P11`–`P24` |

## 2. Naming & Hygiene Rules
- Tokens: `Color / Brand / Primary / 700`, `Color / Semantic / Unknown / Text`, `Type / Mobile / Amount / Hero`.
- Components: `Component / Button / Primary / Large / Enabled`, `Component / Table / Row / Selected`.
- Patterns & screens: `Pattern / Payment / Review`, `Screen / Customer / Pay / Transfer Review`, `Screen / Admin / Integrations / Provider Detail`.
- Use **Auto Layout**, **variables**, and **variant properties** — never detached copies or one-off screen buttons.
- Production order: (1) Brand & foundations → (2) Shared components/states → (3) Customer shell & core txns → (4) Admin shell & table/detail patterns → (5) Provider onboarding & API config → (6) Recharge catalogue → (7) Remaining modules → (8) Website → (9) Partner portal → (10) Motion/a11y QA.
