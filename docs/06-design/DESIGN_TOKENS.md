# Design Foundations & Semantic Token System

**Document ID:** `DSN-TOK-001`  
**Phase:** `P03 — Design foundations and design-token system`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(source of truth: [tokens.json](tokens/tokens.json); CSS/Dart code generation executes in `P05`/`P11`/`P21`)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Design Systems Lead  
**Related PDRs / Requirements:** `PDR-011`, `PDR-028`, `DSN-002`

---

## 1. Token Architecture (Three-Tier)

1. **Primitive tokens** (`color.primitive.*`): raw hex/numeric values. Never bound directly in feature screens.
2. **Semantic tokens** (`color.semantic.*`, `typography.*`, `spacing.*`): intent-based names shared across Figma, CSS variables (`Super Admin` / `Website`), and Flutter `ThemeExtension` (`Customer App`).
3. **Component tokens** (scoped in `P04`/`P11`/`P21`): e.g., `button.primary.bg = color.brand.primary`.

Light theme only for initial lock (`PDR-009` / `SCOPE`); dark theme is a separate future decision (`OQ-009`).

---

## 2. Verified WCAG 2.2 AA Contrast Matrix (Territory B)

Mathematically verified via relative-luminance computation (`20 Dec 2026`):

| Foreground / Background Pair | Ratio | Minimum | Result |
|---|---|---|---|
| `text.primary` (`#0F1E30`) / `bg.canvas` (`#F6F8F9`) | `15.79:1` | `4.5:1` | `PASS` |
| `text.primary` (`#0F1E30`) / `bg.surface` (`#FFFFFF`) | `16.82:1` | `4.5:1` | `PASS` |
| `text.secondary` (`#435568`) / `bg.canvas` (`#F6F8F9`) | `7.20:1` | `4.5:1` | `PASS` |
| `text.secondary` (`#435568`) / `bg.surface` (`#FFFFFF`) | `7.67:1` | `4.5:1` | `PASS` |
| `text.muted` (`#5B6B7C`) / `bg.surface` (`#FFFFFF`) | `5.47:1` | `4.5:1` | `PASS` |
| `text.inverse` (`#FFFFFF`) / `brand.primary` (`#0B6B58`) | `6.45:1` | `4.5:1` | `PASS` |
| `text.inverse` (`#FFFFFF`) / `brand.primaryHover` (`#085445`) | `8.88:1` | `4.5:1` | `PASS` |
| `text.inverse` (`#FFFFFF`) / `ink.navy` (`#0F1E30`) | `16.82:1` | `4.5:1` | `PASS` |
| `brand.primary` (`#0B6B58`) / `bg.surface` (`#FFFFFF`) | `6.45:1` | `4.5:1` | `PASS` |
| `brand.primary` (`#0B6B58`) / `brand.tint` (`#E8F4F0`) | `5.72:1` | `4.5:1` | `PASS` |
| `status.success.text` (`#14633A`) / `bg` (`#E7F5ED`) | `6.50:1` | `4.5:1` | `PASS` |
| `status.warning.text` (`#8A4B08`) / `bg` (`#FDF3E3`) | `6.18:1` | `4.5:1` | `PASS` |
| `status.danger.text` (`#9E1C20`) / `bg` (`#FDECEC`) | `6.96:1` | `4.5:1` | `PASS` |
| `status.info.text` (`#0D4F7A`) / `bg` (`#E8F2F9`) | `7.66:1` | `4.5:1` | `PASS` |
| `status.unknown.text` (`#5A3B7A`) / `bg` (`#F2ECF8`) | `7.74:1` | `4.5:1` | `PASS` |
| `border.strong` (`#6D7D8E`) / `bg.surface` (`#FFFFFF`) | `4.22:1` | `3.0:1` (UI) | `PASS` |
| `border.focus` (`#0B6B58`) / `bg.canvas` (`#F6F8F9`) | `6.05:1` | `3.0:1` (UI) | `PASS` |

---

## 3. Spacing, Grid, Radius & Layer Rules

- **Spacing:** `4 px` base unit, `8 px` primary rhythm (`0, 4, 8, 12, 16, 20, 24, 32, 40, 48, 64`).
- **Radii:** Restrained — `4–6 px` inputs/badges, `8 px` buttons/table controls, `12 px` cards, `16 px` sheets/modals, `full` only for avatars/status dots/selected pills (do not make every control a pill).
- **Elevation:** Flat borders (`#DCE3E9`) first; `raised` (`0 1px 2px`) sparingly; `overlay` only for drawers/popovers/modals.
- **Z-layers:** `base (0)` → `sticky (100)` → `drawer (200)` → `popover (300)` → `sheet (400)` → `modal (500)` → `toast (600)`.
- **Breakpoints:** Mobile `360`–`430 px` (4-col, 16 px margin), Tablet `768 px` (8-col, 24 px margin), Desktop `1280`–`1440 px` (12-col, persistent collapsible sidebar `240 px`).

---

## 4. Data Formatting Standards

| Data Type | Canonical Format | Rule |
|---|---|---|
| **Currency (INR)** | `₹1,24,500.00` (Indian numbering) | Decimal-safe string/minor units, `tabular-nums`, explicit symbol/ISO (`INR`) |
| **Negative / Debit / Credit** | `−₹500.00` / `+₹500.00` | Sign + label + icon; never colour alone |
| **Timestamps** | Stored UTC ISO-8601; displayed `20 Dec 2026, 17:10 IST` | Always show tenant/customer timezone; show source vs received separately where relevant |
| **Account / Card Refs** | `•••• 4821` / `XXXX1234` | Masked by default; reveal audited in Super Admin only |
| **Phone (India)** | `+91 98XXX XXX21` (masked) / `+91 98765 43210` (owner input) | Preserve country code |
| **Interest / APR / Rate** | `10.75% p.a.` (tabular) | Never round away lender precision |
| **UTR / Provider Refs** | Monospace (`IBM Plex Mono`) + one-tap copy | Never truncate without expand/copy |

---

## 5. Cross-Platform Token Mapping Reference

| Semantic Token | CSS Custom Property (`Super Admin` / `Website`) | Flutter Dart (`AppTokens`) |
|---|---|---|
| `color.semantic.bg.canvas` | `--color-bg-canvas` | `AppColors.bgCanvas` |
| `color.semantic.bg.surface` | `--color-bg-surface` | `AppColors.bgSurface` |
| `color.semantic.text.primary` | `--color-text-primary` | `AppColors.textPrimary` |
| `color.semantic.brand.primary` | `--color-brand-primary` | `AppColors.brandPrimary` |
| `color.semantic.status.unknown.text` | `--color-status-unknown-text` | `AppColors.statusUnknownText` |
| `spacing.scalePx[4]` (`16 px`) | `--space-4` | `AppSpace.s16` |
| `radius.md` (`8 px`) | `--radius-md` | `AppRadius.md` |

## 6. iOS vs. Android Platform Conventions
- **Touch targets:** Android `≥ 48 dp`, iOS `≥ 44 pt`, Web `≥ 40 px`.
- **Safe areas:** Respect notches, Dynamic Island, home indicator, and Android gesture nav bar independently.
- **Navigation chrome:** Standard platform back gesture + swipe-back on iOS; predictive back on Android; shared brand tokens and 5-tab bar geometry.
- **Typography scaling:** Honour iOS Dynamic Type & Android font scaling up to `200%` without clipping amounts or CTAs.
