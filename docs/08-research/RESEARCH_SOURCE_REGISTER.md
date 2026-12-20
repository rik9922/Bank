# Research Plan & Source Register

**Document ID:** `RES-SRC-001`  
**Phase:** `P01 — Market, user, provider and regulatory discovery`  
**Version:** `1.0.0`  
**Status:** `APPROVED` (baseline discovery — field interviews/usability tests pending)  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Product & Design Lead  
**Related PDRs / Requirements:** `PDR-001`, `PDR-010`, `PDR-011`, `PDR-015`, `DSN-001`, `DSN-003`

---

## 1. Research Integrity & Limitation Statement

- Sources listed below were compiled as **documented reference inputs** from the Product Blueprint (19 Dec 2026) and Master Implementation Plan (20 Dec 2026).
- **Media limitation:** Publicly indexed descriptions, chapter timestamps, case-study pages, and official documentation inform this baseline. No claim is made that private/gated content, Instagram Reels, or every video frame was directly watched.
- **Validation limitation:** **Zero live user interviews, card-sorting sessions, or moderated usability tests have been executed yet.** No participant metrics or validation claims may be fabricated (`EXR-009`, `P01` §11). Field validation tasks are explicitly marked `PENDING` below.
- **Legal limitation:** Regulatory URLs are architectural inputs only — not legal advice.

---

## 2. Primary Source Register

### 2.1 Platform, Accessibility & Design-System Guidance
| ID | Source | URL | Purpose |
|---|---|---|---|
| `SRC-DES-01` | Apple HIG — Layout | https://developer.apple.com/design/human-interface-guidelines/layout | iOS safe areas, grids, spacing |
| `SRC-DES-02` | Apple HIG — Typography | https://developer.apple.com/design/human-interface-guidelines/typography | Dynamic Type, legibility |
| `SRC-DES-03` | Apple HIG — Motion | https://developer.apple.com/design/human-interface-guidelines/motion | Purposeful transitions, reduced motion |
| `SRC-DES-04` | Apple HIG — Materials | https://developer.apple.com/design/human-interface-guidelines/materials | Tonal elevation & restraint |
| `SRC-DES-05` | Material Design 3 — Design tokens | https://m3.material.io/foundations/design-tokens/overview | Semantic token taxonomy |
| `SRC-DES-06` | Material Design 3 — App bars | https://m3.material.io/components/app-bars/guidelines | Android navigation headers |
| `SRC-DES-07` | W3C WCAG 2.2 | https://www.w3.org/TR/WCAG22/ | Contrast, focus, target size, keyboard a11y |
| `SRC-DES-08` | Figma — Auto Layout | https://help.figma.com/hc/en-us/articles/360040451373-Guide-to-auto-layout-in-Figma | Responsive component authoring |
| `SRC-DES-09` | Figma — Components & shared libraries | https://www.figma.com/best-practices/components-styles-and-shared-libraries/ | Variant/library hygiene |
| `SRC-DES-10` | GOV.UK — Table component | https://design-system.service.gov.uk/components/table/ | Dense operational tables & tabular alignment |
| `SRC-DES-11` | GOV.UK — Error messages | https://design-system.service.gov.uk/components/error-message/ | Actionable validation & recovery copy |

### 2.2 Banking & Fintech Case Studies & Public Walkthroughs
| ID | Source | URL | Viewing / Review Scope |
|---|---|---|---|
| `SRC-CS-01` | Enterprise banking design system (IndusInd corporate) | https://www.kormoan.in/case-studies/building-a-scalable-design-system-for-enterprise-banking/ | Case study reference |
| `SRC-CS-02` | Layer mobile banking case study | https://guilschmitt.com/work/layer-fintech | Case study reference |
| `SRC-CS-03` | Odeabank product design case study | https://salonisinha.com/case-odeabank | Case study reference |
| `SRC-CS-04` | YES BANK app redesign case study | https://screenroot.com/work/yes-bank-app-ui-design/ | Case study reference |
| `SRC-CS-05` | Private banking UX case study | https://indulge.digital/work/private-banking-app | Case study reference |
| `SRC-CS-06` | HSBC mobile banking case study | https://rittim.com/projects/hsbc | Case study reference |
| `SRC-CS-07` | Federal Bank FedMobile redesign | https://ram.framer.ai/fedmobile | Case study reference |
| `SRC-CS-08` | Tomorrow neobank motion design | https://hannahpohlmann.com/motion-design-tomorrow-bank/ | Motion reference |
| `SRC-VID-01` | UI Collective — Banking App in Figma (10 Jun 2025, ~2h 28m) | https://www.youtube.com/watch?v=EPhAp2uW49Q | Viewing list for `P02`–`P04` (chapters indexed) |
| `SRC-VID-02` | DSCODE — Fintech App UI & Prototype (16 Dec 2025) | https://www.youtube.com/watch?v=fDkCdTc8LUY | Viewing list for `P02`–`P04` (chapters indexed) |
| `SRC-VID-03` | Designed.org — Fintech mobile app tutorial (66 min) | https://designed.org/videos/figma-mobile-app-design-tutorial-fintech-app-ui-ux-design-tutorial-for-begin | Viewing list for `P02`–`P04` |

### 2.3 Architecture, Security, Contracts & Technology
| ID | Source | URL |
|---|---|---|
| `SRC-ARC-01` | Microsoft Azure — Microservices Architecture | https://learn.microsoft.com/azure/architecture/guide/architecture-styles/microservices |
| `SRC-ARC-02` | Microsoft Azure — API Gateway Design | https://learn.microsoft.com/azure/architecture/microservices/design/gateway |
| `SRC-ARC-03` | Microservices.io — Transactional Outbox | https://microservices.io/patterns/data/transactional-outbox.html |
| `SRC-ARC-04` | Microservices.io — Saga Pattern | https://microservices.io/patterns/data/saga.html |
| `SRC-SEC-01` | OWASP API Security Top 10 | https://devguide.owasp.org/en/07-training-education/07-api-top-ten/ |
| `SRC-SEC-02` | OpenID FAPI 2.0 Security Profile | https://openid.net/specs/fapi-security-profile-2_0-05.html |
| `SRC-API-01` | OpenAPI 3.2.1 | https://spec.openapis.org/oas/v3.2.1.html |
| `SRC-API-02` | AsyncAPI 3.0 | https://www.asyncapi.com/docs/reference/specification/v3.0.0 |
| `SRC-TEC-01` | Flutter release notes | https://docs.flutter.dev/release/release-notes |
| `SRC-TEC-02` | Spring Boot system requirements | https://docs.spring.io/spring-boot/system-requirements.html |
| `SRC-TEC-03` | Oracle Java SE support roadmap (Java 25 LTS) | https://www.oracle.com/java/technologies/java-se-support-roadmap.html |
| `SRC-TEC-04` | PostgreSQL 19 docs | https://www.postgresql.org/docs/19/ |
| `SRC-TEC-05` | Valkey | https://valkey.io/ |
| `SRC-TEC-06` | RabbitMQ 4.2 docs | https://www.rabbitmq.com/docs/4.2 |
| `SRC-TEC-07` | Temporal | https://github.com/temporalio/temporal |
| `SRC-TEC-08` | Apache APISIX | https://github.com/apache/apisix |
| `SRC-TEC-09` | Keycloak | https://github.com/keycloak/keycloak |
| `SRC-TEC-10` | OPA / Rego | https://www.openpolicyagent.org/docs |
| `SRC-TEC-11` | SeaweedFS licence | https://github.com/seaweedfs/seaweedfs/blob/master/LICENSE |
| `SRC-TEC-12` | pgvector | https://github.com/pgvector/pgvector |
| `SRC-TEC-13` | OpenTelemetry / Prometheus / Grafana | https://opentelemetry.io/ ; https://prometheus.io/docs/introduction/overview/ ; https://grafana.com/docs/grafana/latest/introduction/ |
| `SRC-TEC-14` | PaddleOCR | https://github.com/PaddlePaddle/PaddleOCR |

*(India regulatory primary sources `REG-001`–`REG-015` are maintained canonically in [RISK_ASSUMPTION_DEPENDENCY_REGISTER.md](../00-governance/RISK_ASSUMPTION_DEPENDENCY_REGISTER.md) and mapped in [INDIA_REGULATORY_CAPABILITY_MATRIX.md](../02-regulatory/INDIA_REGULATORY_CAPABILITY_MATRIX.md).)*

---

## 3. India Constraints & Real-World Operating Factors

| Constraint | Product / UX / Engineering Implication |
|---|---|
| **Low bandwidth & intermittent networks** | Offline/degraded banners, skeleton loaders only while genuinely fetching, preserve non-sensitive form inputs on timeout, never auto-retry non-idempotent payments on reconnect. |
| **Lower-end Android devices** | Lightweight Flutter rendering, avoid heavy blur/continuous animations/oversized hero videos, compress assets (SVG/WebP), strict memory budgets. |
| **Multilingual & Devanagari typography** | Plan open-licensed font pairings with Devanagari coverage and tall line-height rules (`OQ-006`); externalise UI copy from day one. |
| **Device permissions & privacy** | Camera (QR/KYC), contacts (optional payee pick w/ manual entry fallback), notifications — always show rationale first; never force unnecessary permissions. |
| **Digital literacy & trust** | Plain-language fee/limit/APR disclosures, explicit `PENDING`/`UNKNOWN` explanations, UTR/reference copy-to-clipboard, non-colour status cues (label + icon + colour). |

---

## 4. Prioritised Problem Statements

| ID | Problem Statement | Primary Beneficiary | Evidence Status |
|---|---|---|---|
| `PROB-01` | Institutions integrating multiple payment, biller, telco, card, and lending providers face brittle point-to-point adapters, opaque raw statuses, and manual reconciliation. | Banks, NBFCs, Aggregators (`SUPER_ADMIN`) | Hypothesis from blueprint; validate in `P25` |
| `PROB-02` | Everyday financial users lose trust when apps show ambiguous timeouts, conflate HTTP acknowledgement with success, hide fees/freshness, or scatter transactions across products. | `CUSTOMER` | Supported by UX guidance (`SRC-DES-07`, `SRC-DES-11`) & NPCI rules |
| `PROB-03` | Operators lack unified workspaces linking customer intent → provider call → webhook → reconciliation → dispute with strict masking and dual-control audit trails. | `SUPER_ADMIN` | Blueprint core thesis |
| `PROB-04` | Regulated financial features are frequently built without capability gating, creating legal exposure when software ships ahead of contracts or approvals. | Institutional buyers & platform vendor | Informed by `REG-001`–`REG-015` |
| `PROB-05` | Multi-category bill/recharge plans drift stale or break UI when hardcoded per provider instead of driven by versioned 3-tier catalogues and parameter schemas. | `CUSTOMER` & `SUPER_ADMIN` | Airtel-style operational model (Blueprint §4.7) |

---

## 5. Planned Field Validation Plan (`PENDING`)

| Activity | Target Participants | Goal | Status |
|---|---|---|---|
| Customer IA card sort (`Home/Pay/Services/Activity/Profile`) | 5–8 everyday Indian mobile-banking users | Validate 5-tab hypothesis (`ASM-007`) | `PENDING` (target `P04`) |
| Payment `PENDING`/`UNKNOWN` comprehension test | 5–8 active UPI/bill users | Verify users understand timeout != failure and do not double-pay | `PENDING` (target `P04`) |
| Recharge plan freshness & dynamic biller form walkthrough | 5–8 prepaid/utility users | Check filter/sort usability & source-timestamp trust | `PENDING` (target `P04`) |
| Super Admin provider onboarding & recon walkthrough | 2–4 ops/integration engineers (if available) | Validate table density, 4-axis states, and mapping grid ergonomics | `PENDING` (target `P04`) |
| Official provider API intake (Airtel-style aggregator, bank, NBFC, BBPOU) | Target pilot partners | Replace `UNKNOWN` endpoints with verified specs | `PENDING` (`P25` or sponsored POC) |
