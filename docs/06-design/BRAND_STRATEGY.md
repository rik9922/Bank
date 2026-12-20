# Brand Strategy & Original Visual Identity Direction

**Document ID:** `DSN-BRN-001`  
**Phase:** `P02 — Brand strategy and original visual identity`  
**Version:** `1.1.0`  
**Status:** `APPROVED` *(Territory B locked via `PDR-028`; final brand name/trademark/domain check still `PENDING` under `OQ-001`)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Brand & Design Lead  
**Related PDRs / Requirements:** `PDR-011`, `PDR-015`, `EXR-010`, `EXR-011`, `DSN-001`, `OQ-001`, `OQ-006`

> **Originality guardrail (`EXR-011`):** **Slice is NOT the product name** and must never be used in logo prompts or lookalike marks. Build an original brand identity, wordmark, monogram, icon family, and illustration system that can scale across Customer App, Super Admin, Public Website, Partner Portal, and white-label tenant deployments.

---

## 1. Brand Brief

| Element | Definition |
|---|---|
| **Product promise (one sentence)** | Calm, verifiable financial software that connects customers, banks, and service providers through transparent journeys and governed integrations. |
| **Primary institutional buyer** | Banks, SFBs, NBFCs, payment partners, card issuers, biller/telecom aggregators, and implementation partners. |
| **Primary end user** | Everyday Indian mobile-banking customers across urban/semi-urban contexts (`CUSTOMER`) and platform/integration operators (`SUPER_ADMIN`). |
| **Three target attributes** | **Composed** (calm under financial tension), **Capable** (handles real multi-provider complexity), **Transparent** (never hides fees, source, or `UNKNOWN` status). |
| **Three anti-attributes** | **Speculative** (crypto/hype aesthetics), **Unseriously playful** (gamified/neon fintech tropes), **AI-template generic** (purple gradients, glowing orbs, floating 3D blobs). |
| **Brand architecture** | (1) *Platform master brand* (B2B site, docs, Super Admin, partner portal), (2) *Reference demo customer app* (clearly labelled `SIMULATED`), (3) *White-label tenant slot* (partner bank/NBFC logo, primary token override & legal entity name without breaking structural hierarchy). |
| **Naming criteria** | Short (1–2 syllables / ≤ 10 chars), easy to spell & pronounce in English and Indian contexts, avoids implying "bank" licence, avoids competitor confusion, extensible internationally. |

---

## 2. Three Visual Territories & Evaluation Scorecard

Score scale: `1` (weak) to `5` (strong). Preliminary design-fit rubric — **final selection pending owner review (`OQ-001`)**.

| Dimension | Territory A: **Editorial Finance** | Territory B: **Contemporary Institutional** *(Recommended)* | Territory C: **Modern Utility** |
|---|---|---|---|
| **Palette direction** | Warm paper-white, deep ink, deep forest/teal accent, minimal ornament | Cool neutral surfaces, deep navy-ink + rich emerald/teal primary, muted sage info tones, crisp borders | Warm neutrals, single confident saturated accent, compact functional hierarchy |
| **Typography feel** | Refined humanist/editorial display + crisp sans body | Precise neo-grotesque/geometric sans + tabular numerals + technical mono for APIs | Compact utilitarian sans, high-density numeric legibility |
| **Customer App trust (1–5)** | 4 | **5** | 4 |
| **Super Admin density fit (1–5)** | 3 | **5** | 4 |
| **Public B2B credibility (1–5)** | 4 | **5** | 3 |
| **White-label adaptability (1–5)** | 4 | **5** | 4 |
| **Low-end Android clarity (1–5)** | 4 | **5** | 5 |
| **Distinctiveness vs generic AI (1–5)** | 5 | **4** | 4 |
| **Weighted Total (/30)** | **24 / 30** | **29 / 30** | **24 / 30** |

**Recommendation:** Select **Territory B — Contemporary Institutional** as the primary baseline (blending restrained warmth from A so it never feels sterile), subject to human sign-off (`OQ-001`).

---

## 3. Semantic Colour Direction (Exploratory — Contrast Verification in `P03`)

All final hex values must pass **WCAG 2.2 AA** contrast (`≥ 4.5:1` body text, `≥ 3:1` UI/large text) and pair **colour + icon + text label** (never colour alone). Light theme first (`PDR-009` / `SCOPE`).

- **Primary Ink:** Deep blue-black / charcoal for text & high-trust navigation.
- **Brand Primary:** Deep emerald or mineral teal for primary actions & key focus states.
- **Brand Secondary:** Muted sage / mineral tint for subtle informational surfaces.
- **Canvas & Surfaces:** Warm near-white background, crisp white surface layers, subtle low-contrast neutral borders (borders/tones before heavy shadows).
- **Semantic Status:** Accessible green (`SUCCESS`), amber/ochre (`PENDING`/`UNKNOWN`/attention), restrained red (`FAILED`/destructive/high-risk), blue-teal (`INFO`/syncing).
- **Data Visualisation:** Colour-blind-distinguishable categorical palette.
- **Prohibited:** Primary neon-purple/blue gradient identity, rainbow cards, full-page glassmorphism.

---

## 4. Typography Evaluation Matrix (`OQ-006`)

Evaluate open-licensed font families only (verify licence before commercial distribution and record in `THIRD_PARTY_LICENSE_REGISTER.md`):

| Candidate | Licence Check | Tabular Numerals | Devanagari Companion | Best Fit Role |
|---|---|---|---|---|
| **Inter** | SIL OFL (verify bundle) | Strong (`tnum`) | Pair w/ `Noto Sans Devanagari` | Mobile UI, Admin tables, dense forms |
| **IBM Plex Sans** | SIL OFL (verify bundle) | Strong | Pair w/ `IBM Plex Sans Devanagari` / `Noto` | Institutional/technical clarity + `IBM Plex Mono` for APIs |
| **Manrope** | SIL OFL (verify bundle) | Verify glyph widths | Pair w/ `Noto Sans Devanagari` | Warm geometric headings & balances |
| **Plus Jakarta Sans** | SIL OFL (verify bundle) | Verify | Pair w/ `Noto Sans Devanagari` | Marketing display / contemporary tone |
| **Noto Sans + Devanagari** | SIL OFL (verify bundle) | Good | Native | Multilingual fallback & line-height parity |

Required typographic roles for `P03`: marketing display, mobile screen title, section title, body, dense admin table, **tabular INR money/balance styles**, form label/helper/error, caption, and code/JSON/API schema monospace.

---

## 5. Iconography, Illustration, Motif & Asset Direction

- **Iconography:** One coherent family (stroke weight, corner radius, optical alignment, filled only for active nav/emphasis) at `16 / 20 / 24 / 32 px`. Never mix unrelated icon packs. Semantic set covers: home, pay, transfer, QR, bank, account, card, loan, EMI, recharge, bill, utility, deposit, mandate, activity, support, notification, profile, security, document, provider, API, webhook, env, sync, test, health, recon, dispute, workflow, audit, reporting.
- **Illustrations & Diagrams:** Bespoke flat/structured vector illustrations and crisp data/architecture diagrams (account/card concepts clearly labelled *illustrative*, payment/KYC/recharge/loan flows, empty/offline/pending/error states, provider onboarding & reconciliation maps). Zero generic stock smiles, zero AI artefacts, zero fake bank marks.
- **Subtle Brand Motif:** Geometric ledger/grid-intersection or routing-node linework used sparingly on onboarding headers, empty states, and website dividers — never distracting behind financial amounts.
- **Export Standards:** SVG for logos/icons/diagrams, WebP/AVIF for web rasters, PNG only when required, Lottie/Rive only for compact purposeful motion with static reduced-motion fallback. Naming convention: `brand-mark-primary.svg`, `illustration-payment-pending.svg`, `icon-provider-bank-24.svg`, `customer-home@3x.png`.

---

## 6. Logo & Availability Verification Checklist (`PENDING — OQ-001`)

Do **not** commit to a final name or wordmark until all checks below pass externally:
- [ ] Shortlist 3–5 original names (zero banking licence implication; zero Slice resemblance)
- [ ] India trademark search (IP India Class 9 / 35 / 36 / 42)
- [ ] Company / LLP name availability check
- [ ] Primary domain (`.com` / `.in` / `.tech`) availability
- [ ] Social handle & GitHub org availability
- [ ] Google Play / Apple App Store name collision check
- [ ] Small-size legibility test (`16 px` favicon, `24 px` header, `48–1024 px` app icon, monochrome & inverse)
- [ ] Record final approved logo suite (`primary`, `horizontal`, `stacked`, `monogram`, `app-icon`, `favicon`, `monochrome`, `inverse`) + licences in `BRAND_GUIDELINES.md` and asset catalogue (`P03`).

*No trademark searches, domain checks, or final logo files have been executed in this session.*
