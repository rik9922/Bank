# Graphics, Illustration & Asset Catalogue

**Document ID:** `DSN-AST-001`  
**Phase:** `P03 — Design foundations and design-token system`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(specification & metadata schema — vector asset production starts after `OQ-001` name lock)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Brand & Asset Lead  
**Related PDRs / Requirements:** `PDR-015`, `EXR-010`, `EXR-011`, `DSN-001`

---

## 1. Asset Production Inventory

| Category | Required Original Assets | Format Standard | Status |
|---|---|---|---|
| **Brand** | Primary logo, horizontal/stacked lockups, monogram, app icon (`1024 px`), favicon (`16–32 px`), monochrome & inverse variants, social avatar | SVG source + PNG/ICO export | `PENDING` (`OQ-001`) |
| **Customer Illustrations** | Onboarding, accounts, cards (*clearly illustrative*), transfer/QR, recharge, utility bills, loan/EMI, savings/FD, security/privacy, KYC capture instructions | Editable flat SVG | `PENDING` |
| **State Illustrations** | Empty, loading, success, `PENDING`, `UNKNOWN`, failed, offline, maintenance | Editable SVG + compact WebP | `PENDING` |
| **Icon Set** | Coherent 1-family stroke/active icons (`16/20/24/32 px`) across all financial & admin ops categories | SVG sprite / icon font / Dart vector | `PENDING` |
| **Technical Diagrams** | System context, data ownership, 12-stage provider onboarding, API/webhook flow, catalogue sync, payment state machine, reconciliation flow | SVG / Mermaid source | `PENDING` (`P04`+) |
| **Marketing Visuals** | Hero compositions, genuine app & admin screenshots (captured post-`P14`/`P21`), module illustrations, demo thumbnails | SVG + AVIF/WebP + `@2x/@3x` PNG | `PENDING` (`P22`) |
| **Motion Assets** | Tab indicator, bottom sheet, QR viewfinder pulse, subtle pending state | Native code / compact Lottie w/ static fallback | `PENDING` |

## 2. File Naming & Export Rules
- Naming pattern: `<type>-<subject>-<variant/size>.<ext>` (e.g., `brand-mark-primary.svg`, `illustration-payment-pending.svg`, `icon-provider-bank-24.svg`, `customer-home@3x.png`).
- Keep **source files** separate from **export-ready bundles**.
- **Prohibited:** Unapproved third-party bank/operator logos, fake certification badges, fake PAN/card details, stock smiling portraits, AI visual artefacts.

## 3. Mandatory Asset Provenance Metadata Schema
Every shipped asset must record:
`asset_id | filename | owner | source/creator | licence | permitted_usage | date | version | dimensions | alt_text | replacement_notes`
