# Brand Guidelines (Territory B — Contemporary Institutional)

**Document ID:** `DSN-BRG-001`  
**Phase:** `P02 — Brand strategy and original visual identity`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(palette, typography, usage & white-label rules locked; final logo SVG files & trademark check `PENDING` under `OQ-001`)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Brand & Design Lead  
**Related PDRs / Requirements:** `PDR-011`, `PDR-015`, `PDR-028`, `EXR-010`, `EXR-011`, `DSN-001`, `OQ-001`, `OQ-006`

---

## 1. Identity Summary

- **Locked territory:** **Territory B — Contemporary Institutional** (`PDR-028`).
- **Placeholder brand slot:** `[PLATFORM_NAME]` (never use `Slice` or imply a banking licence; swap globally once trademark/domain clearance passes in `OQ-001`).
- **Tone of voice:** Calm, precise, plain-language, transparent. State fees, data sources, timestamps, and `PENDING`/`UNKNOWN` realities explicitly. Never use hype copy, countdown urgency, or vague AI buzzwords.

---

## 2. Core Brand Palette (Light-First — Verified WCAG 2.2 AA)

Exact token definitions live in [DESIGN_TOKENS.md](DESIGN_TOKENS.md) and [tokens.json](tokens/tokens.json).

| Role | Token | Hex | Usage |
|---|---|---|---|
| **Ink Navy** | `color.ink.navy` | `#0F1E30` | Primary text, high-trust headings, dark anchor chrome |
| **Brand Emerald** | `color.brand.primary` | `#0B6B58` | Primary CTAs, active nav indicator, focus ring |
| **Brand Hover** | `color.brand.primaryHover` | `#085445` | Pressed/hover primary button state |
| **Mineral Tint** | `color.brand.tint` | `#E8F4F0` | Subtle active pill, informational callouts |
| **Canvas** | `color.bg.canvas` | `#F6F8F9` | Global cool-neutral app/admin background |
| **Surface** | `color.bg.surface` | `#FFFFFF` | Cards, sheets, tables, modals |
| **Hairline Border** | `color.border.subtle` | `#DCE3E9` | Structural separation (prefer borders/tones over shadows) |
| **Strong Border** | `color.border.strong` | `#6D7D8E` | Inputs & accessible control boundaries (`4.22:1` on white) |

**Status colours** (always paired with text label + icon — never colour alone):
- `SUCCESS` `#14633A` on `#E7F5ED` (`6.50:1`)
- `WARNING / PENDING` `#8A4B08` on `#FDF3E3` (`6.18:1`)
- `UNKNOWN` `#5A3B7A` on `#F2ECF8` (`7.74:1`) — distinct from `FAILED` and `PENDING`!
- `DANGER / FAILED` `#9E1C20` on `#FDECEC` (`6.96:1`)
- `INFO / SYNCING` `#0D4F7A` on `#E8F2F9` (`7.66:1`)

---

## 3. Typography Rules

| Role | Primary Family | Fallback / Script Pairing | Weight Range | Numerals |
|---|---|---|---|---|
| **UI & Headings** | `Inter` (verify OFL bundle) | `Noto Sans Devanagari`, `system-ui`, sans-serif | `400`, `500`, `600`, `700` | `font-variant-numeric: tabular-nums` on **all** amounts, balances, UTRs, dates & tables |
| **Technical / API / Code** | `IBM Plex Mono` (verify OFL bundle) | `ui-monospace`, monospace | `400`, `500` | Tabular by default |

**Rules:** Never use weights below `400` for financial values. Maintain generous line height (`>= 1.5`) when rendering Devanagari glyphs to prevent matra clipping.

---

## 4. Logo, Clearspace & White-Label Slot Rules

Final vector logo production is `PENDING` (`OQ-001` name clearance). Reserve these variant slots in `FIGMA_FILE_GUIDE.md`:
- `brand-mark-primary.svg`, `brand-wordmark-horizontal.svg`, `brand-lockup-stacked.svg`, `brand-monogram.svg`, `brand-app-icon.svg`, `brand-favicon.svg`, `brand-inverse.svg`, `brand-mono.svg`.
- **Clearspace:** Minimum `1×` height of the geometric mark on all four sides.
- **Minimum size:** `16 px` favicon / `24 px` nav icon / `1024×1024` store icon master.
- **White-label tenant override:** Tenants may override `brand.primary`, `brand.primaryHover`, `brand.tint`, logo SVG, and display entity name — **never** semantic status colours (`SUCCESS`/`WARNING`/`UNKNOWN`/`DANGER`), contrast minimums, or operating-mode banners (`SIMULATED`/`SANDBOX`).

---

## 5. Do / Don't Guardrails

| Do | Don't |
|---|---|
| Pair every status badge with icon + plain label | Encode success/failure/pending by colour alone |
| Use restrained crisp borders & tonal surfaces | Cover every card in heavy drop shadows or glassmorphism |
| Show explicit `SIMULATED` / `SANDBOX` badges & timestamps | Imply live bank balances, approvals, or fake partner logos |
| Keep motion short, purposeful, and reduced-motion safe | Play celebratory confetti/checkmarks before authoritative confirmation |
| Use bespoke flat vector diagrams & coherent 1-pack icons | Use floating 3D blobs, AI robot sparkles, or generic stock smiles |
