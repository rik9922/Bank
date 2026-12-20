# Motion & Accessibility Baseline

**Document ID:** `DSN-MAC-001`  
**Phase:** `P03 — Design foundations and design-token system`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Design Systems & Accessibility Lead  
**Related PDRs / Requirements:** `PDR-013`, `PDR-015`, `DSN-002`, `SRC-DES-03`, `SRC-DES-07`

---

## 1. Motion Rules & Tokens

Motion **explains state and hierarchy** — it never decorates continuously, delays critical financial actions, or simulates completion before authoritative confirmation.

| Token | Duration | Easing | Usage |
|---|---|---|---|
| `instant` | `100 ms` | `standard` | Hover, press, checkbox tick |
| `fast` | `150 ms` | `standard` | Active tab indicator, icon transition, focus ring |
| `standard` | `220 ms` | `standard` | Route push/fade, accordion, inline state change |
| `sheet` | `280 ms` | `decelerate` (enter) / `accelerate` (exit `180 ms`) | Bottom sheets, drawers, modals |

**Mandatory guardrails:**
- **Never** animate celebratory success icons before authoritative provider confirmation (`PDR-013`).
- Skeleton shimmer **only** while genuinely loading; switch to explicit `PENDING`/`UNKNOWN` status UI when payment finality is unresolved.
- Animate **only** the bottom-nav active indicator/icon (not the whole bar).
- **Reduced motion (`prefers-reduced-motion` / OS setting):** Collapse translations/springs to `opacity`-only transitions `≤ 100 ms`.
- Optional subtle haptics on mobile confirmation/error only where hardware supports and OS allows.

---

## 2. WCAG 2.2 AA & Mobile Accessibility Checklist

| Requirement | Standard / Target | Verification Method |
|---|---|---|
| **Text contrast** | `≥ 4.5:1` body, `≥ 3:1` large text (verified `5.47:1`–`16.82:1` in [DESIGN_TOKENS.md](DESIGN_TOKENS.md)) | Automated contrast check + manual audit |
| **Non-text contrast** | `≥ 3:1` borders, icons, focus rings (`4.22:1`–`6.05:1`) | Token check |
| **Non-colour status cues** | Every status pairs **colour + icon + text label** | Design QA |
| **Focus visibility** | `2 px` solid `#0B6B58` outline w/ `2 px` offset on keyboard focus | Keyboard-only walkthrough |
| **Keyboard operability (web)** | All tables, filters, drawers, modals, command palette reachable & escapable (`Esc` closes, focus trap inside modals) | Manual tab/arrow testing (`P24`) |
| **Target sizes** | `≥ 48 dp` Android, `≥ 44 pt` iOS, `≥ 40 px` Web | Component QA |
| **Screen readers** | Meaningful `aria-label` / Flutter `Semantics` on icon-only controls, tables, balances (`₹1,24,500`), masked refs | VoiceOver + TalkBack (`P24`) |
| **Text scaling / zoom** | Up to `200%` without overlapping/truncating amounts or CTAs | Device & browser zoom tests |
| **Actionable errors** | Inline field error + summary for long forms; preserve non-sensitive inputs on failure | Form QA |
| **Reduced motion** | Respect OS setting across all surfaces | Toggle test (`P24`) |
