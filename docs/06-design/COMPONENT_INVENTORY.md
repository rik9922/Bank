# Component Inventory & Interactive State Matrix

**Document ID:** `DSN-CMP-001`  
**Phase:** `P03 — Design foundations and design-token system`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(specification — Figma variants & Flutter/React code built in `P04`/`P11`/`P21`)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Design Systems Lead  
**Related PDRs / Requirements:** `PDR-011`, `PDR-028`, `DSN-002`

---

## 1. Customer App Components (`Flutter + Dart`)

| Group | Components |
|---|---|
| **Navigation** | Bottom tab bar (5 tabs, active indicator only), app bar, back header, segmented tabs, stepper, search entry |
| **Actions** | Primary, secondary, tertiary, destructive, quiet, icon button, quick-action tile, secure confirm bar, contextual FAB (only when justified) |
| **Inputs / Forms** | Text, phone (`+91`), email, amount (tabular INR), account number, IFSC, UPI ID, OTP boxes, date picker, select, searchable selector, radio, checkbox, switch, slider, textarea, doc uploader, camera capture, consent panel, validation summary |
| **Financial Display** | Balance tile (w/ source + timestamp), masked account card, card visual (masked, zero CVV/PAN), amount summary, fee breakdown, APR/KFS summary, repayment schedule row, progress bar, transaction row, UTR copy block, receipt card, statement row, due-date pill |
| **Recharge & Bills** | Operator selector, circle selector, plan comparison card/row, benefits list, price/validity tags, biller selector, **schema-driven dynamic parameter form**, bill summary, freshness/source disclosure badge, saved biller row |
| **Feedback & States** | Inline error, success/warning/unknown/danger/info banners, snackbar/toast, skeleton (fetch only), empty state, offline banner, `PENDING`/`UNKNOWN` panel, retry card, support CTA |
| **Overlays** | Bottom sheet, modal, confirmation dialog, action sheet, tooltip, full-screen QR viewfinder, secure bank/issuer handoff shell |

---

## 2. Super Admin Components (`React + TypeScript + Vite`)

| Group | Components |
|---|---|
| **Application Shell** | Collapsible sidebar (16 nav groups), top bar, tenant switcher, **environment banner (`SIMULATED`/`SANDBOX`/`UAT`/`PRODUCTION`)**, global search, command palette, breadcrumbs, page header, sticky action bar, right context drawer |
| **Data Operations** | Dense data table (column chooser, filter builder, saved views, sort, pagination, bulk select, export, row menu), detail workspace, diff viewer, JSON/XML viewer, schema tree, mapping grid |
| **Integration Ops** | Provider card, 4-axis lifecycle badge, capability matrix, API op row, endpoint/auth editor, secret-ref panel (masked), cert expiry badge, transform preview, webhook timeline, redacted request trace, health/latency chart, contract test runner, release checklist |
| **Financial Ops** | Payment state timeline, attempt/callback evidence panel, reconciliation matcher, exception case card, dispute timeline, **dual-control approval bar**, masked customer ref w/ audited reveal, immutable audit log |
| **Workflow & Automation** | Trigger/schedule/retry editors, read-only workflow graph, execution timeline, DLQ browser, permissioned redrive modal, kill switch |
| **Analytics** | KPI tile (w/ freshness & demo label), time-series chart, stacked status chart, latency percentile chart, SLA panel, exception-ageing chart, drill-down table |

---

## 3. Mandatory 13-State Interactive Matrix

Every interactive component MUST specify applicable states:
1. `Default`
2. `Hover` (web only)
3. `Focus-visible` (`2 px #0B6B58` outline, `2 px` offset)
4. `Pressed / Active`
5. `Selected`
6. `Disabled`
7. `Loading`
8. `Error / Invalid` (preserve non-sensitive user input!)
9. `Success / Confirmed` (authoritative only)
10. `Read-only`
11. `Empty / Unavailable`
12. `Permission denied`
13. `High contrast & reduced motion`
