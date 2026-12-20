# Competitor & Category Teardown Matrix

**Document ID:** `RES-CMP-001`  
**Phase:** `P01 — Market, user, provider and regulatory discovery`  
**Version:** `1.0.0`  
**Status:** `DRAFT` (category-level synthesis — live screenshot teardown board pending Figma `P02`/`P04`)  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Product & Design Lead  
**Related PDRs / Requirements:** `PDR-011`, `PDR-015`, `EXR-011`, `DSN-001`

> **Originality rule (`EXR-011`):** Every external product listed below is analysed purely for category conventions, usability strengths, and gaps. **Never copy** any competitor's brand, logo, colour palette, layout, illustrations, wording, or distinctive trade dress. Slice is referenced **solely** for bottom-navigation responsiveness and interaction smoothness.

---

## 1. Category Benchmarks

| Category | Reference Archetypes / Public Case Studies | Observed Strengths | Common Weaknesses / Gaps | Originality Boundary for Our Platform |
|---|---|---|---|---|
| **Consumer Fintech / Modern UPI Apps** | Slice (interaction quality only), modern Indian consumer payment apps | Fast one-thumb reachability, crisp bottom-nav transitions, clean payment feedback, clear receipt search | Feature sprawl on home screen; unclear distinction between promotional credit/offers and regulated bank balances; limited multi-institution visibility | Create original brand, calm light-first palette, 5-tab IA, and explicit source/freshness badges; zero visual cloning of Slice |
| **Indian Scheduled Bank Mobile Apps** | YES BANK redesign (`SRC-CS-04`), Federal Bank FedMobile (`SRC-CS-07`), HSBC (`SRC-CS-06`) | Broad product depth (accounts, deposits, cheques, cards, loans, statements, service requests) | Overloaded grids (20+ tiles on home), inconsistent styling across modules, opaque pending/failure messages, slow multi-step servicing | Use progressive disclosure, one shared token/component system, and unified activity timeline across rails |
| **Enterprise Banking & Ops Design Systems** | IndusInd corporate banking system (`SRC-CS-01`), GOV.UK tables/errors (`SRC-DES-10`, `SRC-DES-11`) | Consistent dense tables, tabular numerals, clear error recovery, scalable component governance | Generic/dated aesthetic if unrefined; weak linkage between ops dashboards and live provider API/webhook internals | Combine disciplined table density with purpose-built provider integration, mapping, and reconciliation workspaces |
| **API / Integration Portals** | Modern developer/fintech API consoles & OpenAPI portals | Clear auth/key scoping, interactive request examples, webhook delivery logs, explicit environment separation | Rarely unified with business-side contracts, 4-axis provider lifecycle, 3-tier plan catalogue sync, and financial reconciliation | Unify outbound provider onboarding + inbound API products inside one governed control plane (Super Admin first, portal later in `P23`) |
| **Neobank Motion & Visual Craft** | Layer (`SRC-CS-02`), Odeabank (`SRC-CS-03`), Private Banking (`SRC-CS-05`), Tomorrow motion (`SRC-CS-08`) | Quiet confidence, generous whitespace, motion that explains hierarchy rather than decorating | Sometimes under-serves dense Indian multi-biller, multilingual, and low-bandwidth realities | Preserve calm visual craft while supporting Devanagari, tabular INR numerals, offline states, and low-end Android performance |

---

## 2. Ten Design Principles Derived from Research

1. **Quiet confidence:** Restrained colour, deliberate whitespace, strong typography, clear data hierarchy.
2. **Originality:** Bespoke mark, icon set, illustration style, layout rhythm, and copy.
3. **Clarity before decoration:** Amount, recipient, source account, fees, date, and status scannable at a glance.
4. **Progressive disclosure:** Focused next action first; long-tail banking & config in structured sub-pages.
5. **Operational density without clutter:** Admin tables support serious volume with crisp filtering and saved views.
6. **Consistency with context:** Shared primitives adapted differently for Customer App, Super Admin, and Website.
7. **Real assets:** Bespoke vectors & genuine product screenshots — never fake bank logos, charts, or metrics.
8. **Accessible by default:** WCAG 2.2 AA web target + native mobile a11y + non-colour cues.
9. **Honest state communication:** Explicitly distinguish `SUBMITTED`, `PROCESSING`, `PENDING`, `UNKNOWN`, `SUCCESS`, `FAILED`, `REVERSED`, and `REFUNDED`.
10. **Performance as polish:** No oversized hero videos, unnecessary blur, or decorative constant animation.

---

## 3. Screenshot Teardown Board Checklist (`PENDING — P02 / P04`)

When capturing live reference screenshots inside Figma file `00 — Research & Product Strategy`, record for every capture:
- Source app / URL, capture date, OS/platform, and version
- Specific flow observed (e.g., transfer review, plan filter, card controls, admin table)
- Usability strengths (what makes the task faster/safer)
- Usability weaknesses / gaps (ambiguity, density, contrast, missing `UNKNOWN` state)
- Originality boundary (explicitly state what must **not** be replicated)

*No screenshots have been captured or claimed as reviewed in `P01` yet.*
