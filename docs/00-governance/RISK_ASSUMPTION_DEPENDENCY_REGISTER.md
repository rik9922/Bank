# Risk, Assumption, Dependency & Open-Questions Register

**Document ID:** `GOV-RAD-001`  
**Phase:** `P00 — Governance, scope lock and decision control`  
**Baseline date:** 20 December 2026

Living governance register tracking technical, product, regulatory, commercial, security, design, and local-environment risks, explicit assumptions, external dependencies (including the India regulatory tracker), and open questions.

---

## 1. Risk Register

| Risk ID | Category | Description | Likelihood | Impact | Mitigation / Control | Trigger / Owner | Status |
|---|---|---|---|---|---|---|---|
| `RSK-001` | Regulatory | Treating a software-vendor app as exempt from regulated perimeters when actual activities resemble PA/PG, TPAP, BBPOU, Digital Lending LSP, PPI, or KYC handling. | Medium | Critical | Enforce operating-model review per flow (`G7`), partner/sponsor architecture, capability registry gating, and qualified Indian legal review before `PARTNER_UAT`/`PRODUCTION`. | Compliance / Legal | `OPEN` |
| `RSK-002` | Financial Integrity | Duplicate payments, premature `SUCCESS` display, or auto-`FAILED` on post-submit provider timeout causing double debits or broken reconciliation. | Medium | Critical | Explicit state machine (`UNKNOWN`/`PENDING`), idempotency keys, outbox/inbox, raw+mapped status preservation, independent reconciliation, and failure-injection tests (`P13`, `P19`). | Payments Lead | `OPEN` |
| `RSK-003` | Security / Multi-Tenancy | Cross-tenant data exposure, broken object-level authorization (BOLA), or leaked secrets/OTPs/PINs/CVV in logs. | Medium | Critical | Tenant scoping at gateway + token + service + DB + storage; OWASP API Top 10 tests; schema-based log redaction; secret vault refs; automated secret scanning (`P06`, `P24`). | Security Lead | `OPEN` |
| `RSK-004` | Local Environment (AC4) | **Docker CLI & daemon missing** despite `docker-desktop` cask entry; **RabbitMQ absent**; **default Node 26.7 broken** (`libllhttp.9.4.dylib` missing); **Java 25 LTS not installed** (only 17/21/26). Blocks `P05` local stack bring-up. | High | High | Repair Docker Desktop cask (or approve Colima/OrbStack/Podman), pin Java 25 or 21 LTS, export `JAVA_HOME`, pin `node@24` or fix `llhttp`, run RabbitMQ 4.2 + PostgreSQL + Valkey via Compose (`PDR-023`–`PDR-026`). | Dev Platform / `P05` | `OPEN` |
| `RSK-005` | Hardware Capacity (AC4) | Developer workstation has **16 GiB RAM** (Apple M5, 135 GiB free disk). Booting 25+ microservices + Keycloak + APISIX + RabbitMQ + PostgreSQL + Temporal + Ollama + OTel simultaneously will cause OOM/thrashing. | High | Medium | Design modular Docker Compose profiles (`core`, `integration`, `finance`, `ai`, `observability`) and run only required bounded contexts per task (`PDR-027`). | Dev Platform / `P05` | `OPEN` |
| `RSK-006` | Provider / API Drift | Provider APIs change schemas/versions, lack OpenAPI specs, enforce strict frequency/TPS quotas (e.g., NPCI UPI OC No. 215A), or silently discontinue operations. | High | High | Versioned API catalogue, canonical mapping layer, OpenAPI/AsyncAPI + manual SOAP/SFTP/MQ definitions, contract tests, rate-limit policies, deprecation alerts, circuit breakers (`P08`–`P10`). | Integrations Lead | `OPEN` |
| `RSK-007` | AI / Licensing | Pretrained OCR/VLM model weights may carry restrictive commercial-use licences despite Apache 2.0 repo code; AI hallucinations could mislead operators. | Medium | High | Audit every model card & transitive dependency licence (`THIRD_PARTY_LICENSE_REGISTER.md`); mandatory human review; explicit AI-generated labels; zero autonomous regulated decisions (`P20`). | AI / Legal Lead | `OPEN` |
| `RSK-008` | Scope & Role Drift | Feature pressure introduces extra human app roles (`BANK_ADMIN`, `MAKER`, `CHECKER`, `AGENT`) or drops agreed domains from the master backlog. | Medium | Medium | Enforce `PDR-004` (2 roles only), `PDR-016` (no deletion), and change-control impact assessments on every PDR. | Product Owner | `OPEN` |
| `RSK-009` | Zero-Cash Commercial Trap | Assuming open-source zero licence cost equals zero production operating cost (hosting, SMS/OTP, pen-test, legal, bank onboarding, certs, 24/7 staffing). | Medium | High | Explicitly separate `SIMULATED` demo budget from funded `P25` pilot/production budgets; never promise unstaffed 24/7 SLAs (`PDR-012`). | Product / Commercial | `OPEN` |
| `RSK-010` | Brand / IP / Trade Dress | Resembling Slice or another bank's UI/marks, or using unapproved bank/provider logos, fabricated metrics, or unearned certification badges. | Low | High | Original brand brief + 3 territories (`P02`), asset provenance register, legal trademark/domain checks, anti-generic-AI design gate (`RELEASE_GATES.md` §5). | Design / Legal | `OPEN` |
| `RSK-011` | Technology Compatibility | Bleeding-edge versions (Spring Boot 4.2.x, Java 25/26, PostgreSQL 19, Flutter 3.50.x) may have extension/driver/library gaps (`pgvector`, Testcontainers, Flyway/Liquibase, Keycloak themes). | Medium | Medium | Run explicit compatibility spike in `P05` before pinning versions across services (`PDR-010`). | Architecture Lead | `OPEN` |
| `RSK-012` | PCI DSS / Cardholder Data | Accidentally persisting PAN, CVV, or UPI PIN in backend DBs, logs, or raw webhook storage pulls platform into full PCI DSS scope. | Low | Critical | Issuer/processor-hosted flows, network tokenisation, schema-based redaction, PCI DSS v4.0.1 scoping review prior to real card data (`P15`, `P24`). | Security Lead | `OPEN` |
| `RSK-013` | Tooling / Hook Drift | Unverified `gravitas-native` plugin/session-initialization mismatch caused hook deadlocks in `P00`; must be resolved before relying on automated ledger gating in `P01+`. | Medium | Low | Verify `gravitas-native` session-key initialization with plugin maintainer/docs separately before re-enabling hooks. | Engineering Ops | `OPEN` |

---

## 2. Core Assumptions Register

| Assumption ID | Statement | Validation Method / Phase | If Invalidated |
|---|---|---|---|
| `ASM-001` | Local build, unit/integration testing, and stakeholder demos run strictly with synthetic data and zero paid cloud/API spend. | Verified continuously via `EXR-009` and `P05`–`P24`. | Requires explicit approved funding & data-protection controls before handling real data. |
| `ASM-002` | Partner banks, NBFCs, PSP banks, BBPOUs, card issuers, and telecom aggregators will supply official current API specs and sandboxes during `P25` (or earlier sponsored POC). | Validate during `P01` discovery and `P25` outreach. | Mark unsupported/unavailable APIs explicitly as `unknown` or `SANDBOX-DEPENDENT`; never invent endpoints. |
| `ASM-003` | `CUSTOMER` and `SUPER_ADMIN` plus policy scopes/dual control and machine client identities cover all initial platform operations. | Re-evaluated at `P04`, `P06`, `P21`, and `P23`. | Raise a formal PDR if an external human developer/partner portal role becomes commercially mandatory. |
| `ASM-004` | RabbitMQ 4.2 + PostgreSQL transactional outbox/inbox meets initial demonstrator and early-pilot throughput without Kafka. | Load/soak baselines in `P24` and `P25`. | Revisit Kafka adoption only when retention, replay, or fan-out throughput justifies operational overhead. |
| `ASM-005` | Docker Compose profiles suffice for local development and single-node demo; Kubernetes is unnecessary before pilot/multi-tenant HA scale. | Measure memory/startup/deploy friction in `P05` & `P24`. | Adopt container orchestration only in `Stage G` with funded production ops. |
| `ASM-006` | India-first regulations referenced as of 19–20 Dec 2026 remain baseline architectural inputs but **must** be re-checked with qualified counsel prior to launch. | Formal legal review gate `G7` in `P25`. | Update `INDIA_REGULATORY_CAPABILITY_MATRIX.md` and affected capability records. |
| `ASM-007` | Light-first UI theme and five-tab Customer App navigation (`Home`, `Pay`, `Services`, `Activity`, `Profile`) fit target usability. | Usability testing in `P04` and mobile QA in `P11`/`P24`. | Adjust navigation via design decision + PDR if testing exposes confusion. |
| `ASM-008` | Existing pretrained local OCR/VLM models can run acceptably on Apple M5 / 16 GiB RAM in quantized/compact form without paid inference APIs. | Benchmark in `P20` on labelled synthetic docs. | Use lighter OCR-only pipeline (e.g., PaddleOCR) or mark heavy VLM features optional/degraded. |

---

## 3. External & Regulatory Dependencies Tracker (India Baseline)

> **Legal disclaimer:** The instruments below (from Product Blueprint §2.3) are **architectural inputs, not legal advice**. Applicability to each contracting entity, product, feature, and operating flow must be confirmed by qualified Indian legal/compliance counsel prior to production use (`G7`).

| Dep ID | Instrument / Reference | Key Architectural Impact | Affected Phases | Target Activation | Primary Source |
|---|---|---|---|---|---|
| `REG-001` | **RBI Payment Aggregator Master Direction** (updated 11 Nov 2026) | Authorisation, capital, governance, dispute, risk, security, due diligence for relevant PA activity. | `P01`, `P13`, `P19`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://rbi.org.in/SCRIPTS/BS_ViewMasDirections.aspx?id=12896 |
| `REG-002` | **RBI Digital Payments — Card-based Transaction Directions, 2026** (27 Nov 2026) | Card standards, customer controls, tokenisation, restrictions on actual card data storage. | `P01`, `P15`, `P24`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://www.rbi.org.in/Scripts/BS_ViewMasDirections.aspx?id=13760 |
| `REG-003` | **RBI Domestic Money Transfer Directions, 2026** (11 Nov 2026) | Applicability to specified banks/authorised PSOs for DMT services. | `P01`, `P13`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://www.rbi.org.in/scripts/NotificationUser.aspx?Id=13752&Mode=0 |
| `REG-004` | **RBI Master Directions on Cyber Resilience & Digital Payment Security Controls (non-bank PSOs)** (5 Nov 2026) | Risk management, third-party provider linkages, phase-in checks per PSO category. | `P01`, `P06`, `P09`, `P24`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://www.rbi.org.in/Scripts/BS_ViewMasterDirections.aspx?id=13751 |
| `REG-005` | **RBI Digital Payments — E-mandate Framework, 2026** (21 Apr 2026) | Mandate registration/revocation, first & recurring txns, pre/post notifications, limits, velocity, disputes. | `P01`, `P16`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://www.rbi.org.in/Scripts/NotificationUser.aspx?Id=13374&Mode=0&fn=9 |
| `REG-006` | **RBI BBPS Directions, 2024** (effective 1 Apr 2024) | NBBL authorised PSP; BBPOU / Agent Institution participation model required. | `P01`, `P14`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://www.rbi.org.in/Scripts/BS_ViewMasDirections.aspx?id=12616 |
| `REG-007` | **RBI Digital Lending Directions, 2025** | RE–LSP contracts, lender due diligence, KFS/APR disclosures, disbursal/servicing/repayment, data storage. | `P01`, `P16`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://www.rbi.org.in/Scripts/BS_ViewMasDirections.aspx?id=12848 |
| `REG-008` | **RBI KYC Master Direction, 2016 & amendments** (updated 14 Aug 2025; Nov 2026 bank amendments) | Verification authority, re-KYC, record retention, bank-specific rules. | `P01`, `P11`, `P18`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://rbi.org.in/scripts/BS_ViewMasDirections.aspx?id=11566 |
| `REG-009` | **RBI PPI Directions** (updated 30 Sep 2026) | Relevant only if any wallet/PPI issuer relationship enters scope. | `P01`, `P17`, `P25` | `LATER-CAPABILITY` | https://www.rbi.org.in/Scripts/NotificationUser.aspx?Id=12156&Mode=0 |
| `REG-010` | **RBI Payment-System Data Storage Circular** | India data residency requirements for payment-system data and third-party vendor flows. | `P01`, `P05`, `P06`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://www.rbi.org.in/Scripts/BS_CircularIndexDisplay.aspx?Id=11244 |
| `REG-011` | **NPCI UPI FAQ & UPI API Usage Circular** (OC No. 215A, 21 May 2025) | TPAP via sponsor bank; acquiring bank for merchants; per-API frequency/TPS quotas & customer-initiated checks. | `P01`, `P08`, `P13`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://www.npci.org.in/what-we-do/upi/faqs ; https://www.npci.org.in/uploads/UPI_OC_No_215_A_FY_2025_26_Guidelines_on_usage_of_UPI_AP_Is_51f4521ef0.pdf |
| `REG-012` | **UIDAI Aadhaar Paperless Offline e-KYC** | Voluntary user-shared digitally signed XML w/ reference ID; does not imply permission for all Aadhaar auth modes. | `P01`, `P11`, `P18`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://uidai.gov.in/en/aadhaar-paperless-offline-e-kyc |
| `REG-013` | **MeitY DPDP Rules, 2025** | Consent notices, purpose limitation, revocation, data-subject requests, retention/deletion, phased commencement. | `P01`, `P06`, `P11`, `P18`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://www.meity.gov.in/documents/act-and-policies/digital-personal-data-protection-rules-2025-gDOxUjMtQWa |
| `REG-014` | **PCI DSS v4.0.1** | Scope assessment wherever cardholder data is stored/processed/transmitted; minimise via tokenisation/hosted flows. | `P01`, `P15`, `P24`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://www.pcisecuritystandards.org/document_library/ |
| `REG-015` | **CERT-In Directions & Advisories** | Incident detection, evidence/log preservation, regulator & partner escalation windows. | `P01`, `P09`, `P24`, `P25` | `CONTRACT-AND-APPROVAL-DEPENDENT` | https://www.cert-in.org.in/ |

### Non-Regulatory External Dependencies
- `DEP-001`: **Provider API documentation & sandboxes** (banks, UPI sponsor, telecom/DTH/BBPS aggregators, lenders, issuers, KYC, AA, CICs, SMS/email/push vendors) — needed only at `SANDBOX-DEPENDENT` / `P25`.
- `DEP-002`: **Domain, trademark, company-name, social & app-store checks** — required in `P02` before final brand commitment.
- `DEP-003`: **Android SDK / emulator & iOS simulator readiness** — `ANDROID_HOME` unset and `flutter doctor` not yet run; verify in `P05` before `P11` builds.
- `DEP-004`: **Third-party source & model-weight licence audit** — create `docs/00-governance/THIRD_PARTY_LICENSE_REGISTER.md` before commercial distribution (`P05`/`P20`).

---

## 4. Open Questions Register

| QID | Question | Owner | Target Resolution Phase |
|---|---|---|---|
| `OQ-001` | What final original platform brand name, wordmark, and domain will be registered? *(Visual territory **B — Contemporary Institutional** locked via `PDR-028`.)* | Product / Design | `P02` (name/trademark) |
| `OQ-002` | **RESOLVED (`PDR-023`):** Pin **Java 25 LTS** (install OpenJDK 25 & set `JAVA_HOME` in `P05`). | Architecture | `P05` |
| `OQ-003` | Repair Docker Desktop cask, or adopt Colima / OrbStack / Podman for local Docker Compose? | Dev Platform | `P05` |
| `OQ-004` | Which PostgreSQL major version (17, 18, or 19) passes `pgvector`, Spring Boot 4.2.x, migration tooling, and backup/restore validation? | Architecture | `P05` |
| `OQ-005` | Which OpenJDK distribution (Eclipse Temurin, Azul Zulu, Homebrew OpenJDK, etc.) matches commercial redistribution/support terms? | Legal / Architecture | `P05` / `P25` |
| `OQ-006` | Which Indian languages (e.g., Hindi/Devanagari first, others later) are required at demo vs. pilot, and which open-licensed fonts cover them with tabular numerals? | Product / Design | `P02`–`P03` |
| `OQ-007` | Which first external provider category (recharge/biller aggregator, NBFC/lender, or sponsor bank) offers the most realistic funded POC path for `P25`? | Commercial / Product | `P01` / `P25` |
| `OQ-008` | What exact model weights (OCR + optional compact VLM/text) pass commercial licence + Apple M5 16 GiB RAM benchmarks? | AI / Legal | `P20` |
| `OQ-009` | Will dark mode be added post-initial launch, and if so, for Customer App only or Super Admin as well? | Design / Product | Post-`P04` |
| `OQ-010` | Why did `gravitas-native`'s `PreToolUse` hook reject session `conversation-4b870d8c-7962-480c-b6d9-d5c1a8cb1ddb` despite `gravitas status` reporting `"contract": true`? | Engineering Ops | Before re-enabling hooks |
