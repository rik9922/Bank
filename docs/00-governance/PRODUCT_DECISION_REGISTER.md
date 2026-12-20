# Product Decision Register (PDR)

**Document ID:** `GOV-PDR-001`  
**Phase:** `P00 — Governance, scope lock and decision control`  
**Baseline date:** 20 December 2026  
**Companion authorities:**
- Product Blueprint (`financial_services_platform_blueprint.md`, research baseline 19 December 2026)
- Master Implementation, Experience, Design and Asset Production Plan (research baseline 20 December 2026)

**Status values:** `ACCEPTED` | `PROPOSED` | `SUPERSEDED` | `DEFERRED` | `PENDING_REVIEW`

> **Governance rule:** Decisions in this register are the controlled baseline across product, architecture, design, and engineering. Do not silently overwrite either master specification. Any change affecting application roles, service boundaries, data authority, financial state machines, regulatory boundaries, or primary navigation requires a new PDR entry with explicit impact assessment and supersedes reference.

---

## 1. Foundational Architectural Decisions (ADR-001 to ADR-016)

All 16 final architectural decisions from Section 16 of the Product Blueprint are locked below.

| ID | Date | Decision | Rationale | Alternatives Considered | Owner | Status | Superseded |
|---|---|---|---|---|---|---|---|
| `PDR-001` | 2026-12-20 | **Build a multi-institution financial-services technology platform** — not merely a single consumer banking app. | Enables software licensing, white-label deployments, modular adoption, and partner integrations with zero initial cash investment using synthetic demos. | Single-brand consumer fintech app (rejected: requires regulated sponsorship upfront and narrows commercial packaging). | Product Owner / Platform Lead | `ACCEPTED` | None |
| `PDR-002` | 2026-12-20 | **Operate a full bidirectional partner ecosystem and API integration management product** covering both outbound provider connections and inbound institutional APIs. | Provider onboarding, API catalogue, canonical mapping, testing, webhooks, version control, SLA, and inbound API governance are core differentiators rather than ad-hoc scripts. | Hardcoded one-off provider adapters only (rejected: unmaintainable across banks, NBFCs, telcos, billers, issuers). | Architecture / Integrations Lead | `ACCEPTED` | None |
| `PDR-003` | 2026-12-20 | **Use domain-driven microservices and event-driven workflows** with explicit bounded contexts and independent service data ownership (no cross-service direct DB writes). | Enables independent versioning, fault isolation, clear data lineage, and gradual extraction of deployables based on risk, workload, and release cadence. | Shared-schema monolith (rejected: weakens isolation and ownership); table-per-microservice (rejected: excessive operational sprawl). | Architecture Lead | `ACCEPTED` | None |
| `PDR-004` | 2026-12-20 | **Keep exactly two human application roles: `CUSTOMER` and `SUPER_ADMIN`.** Enforce fine-grained permissions, policy scopes, and dual approval inside `SUPER_ADMIN`; use separate scoped machine identities for partner API clients. | Prevents premature role explosion (`BANK_ADMIN`, `PROVIDER_ADMIN`, `AGENT`, `MAKER`, `CHECKER`) while preserving least privilege and maker-checker controls. Future external developer portal access requires a separate decision. | Multi-role human RBAC matrix in the customer app (rejected: complicates auth model and leaks internal/partner boundaries). | Product Owner / Security Lead | `ACCEPTED` | None |
| `PDR-005` | 2026-12-20 | **Maintain a capability registry** binding every customer-visible feature to tenant, partner/provider, contract, regulatory status, API support, test evidence, operating mode, kill switch, and production approval. | Prevents coding an adapter from implicitly activating a regulated or unapproved live feature. | Simple boolean feature flags only (rejected: lacks regulatory, contract, and partner-evidence linkage). | Product / Compliance / Architecture | `ACCEPTED` | None |
| `PDR-006` | 2026-12-20 | **Preserve external institutional authority.** Deposit balances, payment finality, card issuance/PAN/token/ledger, loan sanction/APR/KFS/schedules, bill/recharge fulfilment, and KYC outcomes remain owned by the relevant regulated/authorised institution. | Platform is a technology vendor/integration layer, not a bank. Never fabricate balances, lending decisions, or payment finality. | Treating internal cache tables as ledger authority (rejected: regulatory and financial-integrity violation). | Architecture / Compliance | `ACCEPTED` | None |
| `PDR-007` | 2026-12-20 | **Build a separate platform commercial subledger** strictly for our own contractual fees, invoices, commissions, receivables, payables, and reconciliation evidence — never impersonating a bank Core Banking System (CBS). | Separates commercial platform accounting from partner customer funds and keeps audit boundaries clear. | Mixing platform fees and customer balances in one ledger (rejected: conflates vendor revenue with regulated funds). | Finance / Architecture | `ACCEPTED` | None |
| `PDR-008` | 2026-12-20 | **Start with synthetic-data simulators** for banks, UPI, telecom, DTH, billers, cards, and lenders. Clearly label all simulated data, transactions, balances, and providers across every UI and API surface. | Allows full end-to-end engineering and stakeholder demos at zero cash cost without storing real PII/financial data or misrepresenting real integrations. | Waiting for paid bank sandboxes before building (rejected: stalls product and UX proof); using real customer data in free/local demos (prohibited). | Product Owner / Engineering | `ACCEPTED` | None |
| `PDR-009` | 2026-12-20 | **Adopt the baseline open-source technology stack:** Java + Spring Boot (core services), Flutter + Dart (customer mobile), React + TypeScript + Vite (Super Admin), Next.js + TypeScript (public website), Python + FastAPI/workers (AI/document), PostgreSQL (service data), Valkey (cache), RabbitMQ (initial messaging), Temporal (selected durable workflows), Apache APISIX (API gateway), Keycloak (IdP), OPA/Rego (policy where justified), OpenTelemetry + Prometheus + Grafana + tracing (observability), Docker Compose (local). | Enterprise integration maturity, open-source licensing, local-first operability, and isolation of AI/document compute from payment-critical Java services. Kafka and Kubernetes deferred until measured workload requires them. | Running Kafka + Kubernetes from day one (rejected: excessive resource/ops cost on local hardware); custom auth primitives (rejected: high security risk). | Architecture Lead | `ACCEPTED` | None |
| `PDR-010` | 2026-12-20 | **Treat technology versions and licences as version-controlled decisions.** Validate dependency compatibility, model-weight licences, and commercial-use implications before implementation and release. | Open-source code licences do not automatically cover model weights, hosted services, third-party distributions, or transitive dependencies. | Pinning unverified cutting-edge versions as permanent doctrine (rejected: causes runtime/legal surprises). | Engineering / Legal | `ACCEPTED` | None |
| `PDR-011` | 2026-12-20 | **Design all product surfaces as coordinated yet distinct experiences:** Customer Mobile App, Super Admin Web Console, Provider/Integration Workspaces, Public Marketing Website, and later Partner/Developer Portal. | Each surface serves a distinct user job and information density; shares one brand family and semantic token system without forcing one layout across all surfaces. | Single responsive web shell for customer, admin, and marketing (rejected: degrades mobile UX and dense operations usability). | Design Lead / Product | `ACCEPTED` | None |
| `PDR-012` | 2026-12-20 | **Do not claim free production banking.** Distinguish zero-cost local development/simulation from funded production operations (hosting, SMS/OTP, audits, legal, bank integrations, certificates, compliance, support, staffing). | Prevents misleading commercial planning and unbudgeted production risk. | Treating open-source zero licence cost as zero total cost of ownership (rejected: inaccurate). | Product Owner / Commercial | `ACCEPTED` | None |
| `PDR-013` | 2026-12-20 | **Enforce strict financial state-machine and failure semantics.** Payment timeout after submission transitions to `UNKNOWN`/`PENDING`, never auto-`FAILED`; never show `SUCCESS` before authoritative confirmation; refunds/reversals are distinct lifecycles; use transactional outbox/inbox and idempotent consumers; decimal-safe money only. | Prevents duplicate transfers, false confirmations, silent data loss, and rounding errors. | Optimistic success UI or floating-point money types (rejected: violates core financial invariants). | Payments / Architecture | `ACCEPTED` | None |
| `PDR-014` | 2026-12-20 | **Restrict AI strictly to assistive, human-reviewed tasks using existing pretrained models.** No custom model training/fine-tuning; no autonomous KYC approval, AML clearance, loan sanction, payment authorisation, account freeze, or money posting. | Reduces regulatory, bias, cost, and hallucination risk while providing practical OCR, extraction, classification, retrieval, and summarisation. | Custom LLM training or autonomous regulated decisions (rejected: violates compliance and zero-cash direction). | AI / Compliance Lead | `ACCEPTED` | None |
| `PDR-015` | 2026-12-20 | **Build an original, non-generic brand and visual identity.** Do not copy Slice or any competitor's brand, layouts, icons, graphics, wording, or trade dress; Slice is referenced solely for bottom-navigation responsiveness and interaction-quality benchmark. | Protects IP/trademark integrity and builds institutional trust rather than generic AI-template visuals. | Cloning competitor UI or using generic gradient/glass templates (rejected: legal and credibility risk). | Design Lead | `ACCEPTED` | None |
| `PDR-016` | 2026-12-20 | **Preserve the full agreed feature scope in the master backlog.** Prioritisation and zero-cash constraints sequence delivery and activation modes; they never delete agreed capabilities. | Maintains coherent long-term architecture while enabling incremental demonstrable releases. | Cutting unbuilt/partner-gated domains out of architecture and docs (rejected: causes costly rework later). | Product Owner | `ACCEPTED` | None |

---

## 2. Non-Negotiable Execution Rules (EXR-001 to EXR-012)

All 12 execution rules from the Master Implementation Plan apply to every phase (`P00`–`P25`).

| Rule ID | Rule Statement | Enforcement Mechanism |
|---|---|---|
| `EXR-001` | No implementation phase starts without its inputs, dependencies, acceptance criteria, and design decisions understood. | Phase entry checklist + `PHASE_DEPENDENCY_GRAPH.md` + handoff artefacts. |
| `EXR-002` | Do not move to the next phase while the current phase has failing critical tests, unresolved financial invariants, or broken existing journeys. | `RELEASE_GATES.md` phase exit verification. |
| `EXR-003` | Do not redesign a working module casually during feature implementation; use the design system and documented change process. | Design-system tokens + change-control process in Section 5. |
| `EXR-004` | Every user-facing capability needs a complete journey, not just a happy-path screen (include loading, empty, error, offline, pending, unknown, denied, expired, unsupported). | Screen-state inventory + Design/Implementation gates. |
| `EXR-005` | Every API needs authentication, authorization, validation, rate limits, audit, idempotency where appropriate, observability, and a failure contract. | OpenAPI/AsyncAPI contract review + Security/Operational gates. |
| `EXR-006` | Every provider integration needs a documented contract, capability map, environment, credential reference, mapping version, test evidence, and production approval state. | Integration gate + Partner Registry lifecycle. |
| `EXR-007` | Never fabricate provider capabilities. Unsupported operations must be marked unsupported, not simulated as if available from a real provider. | Capability registry + adapter contract tests. |
| `EXR-008` | AI may assist with extraction, classification, search, and summaries; it must not autonomously approve KYC, clear AML, sanction loans, authorize payments, freeze accounts, post money, or make regulated decisions. | Service policy + human review queues + AI output labelling. |
| `EXR-009` | Do not use production personal/financial data in a local or free demonstration environment. | Synthetic-data-only policy + secret/PII scanning. |
| `EXR-010` | Do not use a generic AI-generated visual style. Ground design decisions in product research, real workflows, usability testing, visual craft, and a coherent brand system. | Design quality checklist (`RELEASE_GATES.md` Section 5). |
| `EXR-011` | Do not clone Slice or any other product. Slice is a reference for bottom-navigation quality, responsiveness, and interaction smoothness only; create original brand assets, layout, iconography, typography, copy, and visual language. | Brand review + asset provenance register. |
| `EXR-012` | Keep the complete agreed feature scope in the master backlog. Prioritisation determines delivery order, not deletion. | `REQUIREMENT_TRACEABILITY.csv` + PDR change control. |

---

## 3. Spec-Reconciliation Decisions (P00 Findings)

Per the Implementation Plan rule (*"If the two documents appear inconsistent, record a decision in the decision register; do not silently overwrite one"*), the following discrepancies between the two master specs are formally reconciled:

| ID | Date | Discrepancy Found | Resolution / Decision | Rationale | Status |
|---|---|---|---|---|---|
| `PDR-017` | 2026-12-20 | **Activation label terminology:** Blueprint §0 uses *Buildable now / Sandbox-dependent / Contract/approval-dependent / Later capability*; Implementation Plan uses `LOCAL-SIMULATION` / `SANDBOX-DEPENDENT` / `CONTRACT-AND-APPROVAL-DEPENDENT` / `LATER-CAPABILITY`. | Adopt canonical uppercase tokens `LOCAL-SIMULATION`, `SANDBOX-DEPENDENT`, `CONTRACT-AND-APPROVAL-DEPENDENT`, `LATER-CAPABILITY` in CSV/configs, while documenting their exact 1:1 equivalence to the Blueprint labels in `SCOPE_AND_OPERATING_MODES.md`. Separate these *backlog activation labels* from the 4 *runtime operating modes* (`SIMULATED`, `SANDBOX`, `PARTNER_UAT`, `PRODUCTION`). | Keeps machine-readable traceability unambiguous while honouring both documents. | `ACCEPTED` |
| `PDR-018` | 2026-12-20 | **Traceability file format:** Blueprint §15 lists `REQUIREMENT_TRACEABILITY.md`; Implementation Plan §10 specifies `REQUIREMENT_TRACEABILITY_MATRIX.xlsx` or CSV; P00 contract specifies `REQUIREMENT_TRACEABILITY.csv`. | Use `docs/00-governance/REQUIREMENT_TRACEABILITY.csv` as the single canonical version-controlled matrix (diffable in Git and parseable by scripts/spreadsheets). | Avoids dual-source drift between `.md`, `.xlsx`, and `.csv`. | `ACCEPTED` |
| `PDR-019` | 2026-12-20 | **Docs directory layout:** Blueprint §15 defines `00-governance`–`07-delivery` (including `THIRD_PARTY_LICENSE_REGISTER.md`); Implementation Plan §41 adds `08-research/` and `RELEASE_GATES.md`; Implementation Plan §15 repo sketch omits numeric prefixes. | Standardise on the numbered hierarchy `/docs/00-governance/` through `/docs/08-research/` (preserving `THIRD_PARTY_LICENSE_REGISTER.md` under `00-governance/` as a future P05/P20 deliverable, and `PHASE_DEPENDENCY_GRAPH.md` + `RELEASE_GATES.md` in `00-governance/`). | Deterministic ordering, clean navigation, and complete union of both specs. | `ACCEPTED` |
| `PDR-020` | 2026-12-20 | **Roadmap granularity:** Blueprint §14 uses 7 stages (`Stage A`–`Stage G`); Implementation Plan §9 defines 26 phases (`P00`–`P25`). | Use `P00`–`P25` as execution phases and maintain an explicit mapping table to `Stage A`–`Stage G` in `PHASE_DEPENDENCY_GRAPH.md`. | Stages communicate executive narrative; phases govern concrete dependencies and exit gates. | `ACCEPTED` |
| `PDR-021` | 2026-12-20 | **Baseline date:** Blueprint states `19 December 2026`; Implementation Plan states `20 December 2026`. | Preserve each document's original research date when citing it; set the P00 governance baseline date to `20 December 2026`. | Preserves factual research provenance without rewriting either source. | `ACCEPTED` |
| `PDR-022` | 2026-12-20 | **Future Developer Portal human access vs. 2-role rule:** Blueprint §1.2 notes the initial developer portal is Super Admin-managed; Implementation Plan §1.4 & P23 describe institutional integration engineers using sandbox credentials/portal. | Keep `CUSTOMER` and `SUPER_ADMIN` as the **only** human application roles in the platform. P23 initially uses scoped machine/client identities and Super Admin-managed onboarding; any future external human developer-portal identity model must be approved via a separate PDR before implementation. | Strictly protects `PDR-004`. | `ACCEPTED` |

---

## 4. Local Environment Alignment Decisions (from AC4 Audit)

Recorded from the verified local audit performed on 20 December 2026 on Apple M5 / 16 GiB RAM / macOS 27.3. These decisions are `PENDING_REVIEW` / `PROPOSED` for execution in `P05` (no tooling was installed or modified in `P00`).

| ID | Date | Finding / Decision Needed | Current Observed State | Proposed Resolution for P05 | Status |
|---|---|---|---|---|---|
| `PDR-023` | 2026-12-20 | **Java LTS baseline: pin Java 25 LTS** (Blueprint target for Spring Boot 4.2.x). | Confirmed by owner (20 Dec 2026). Currently `/usr/bin/java` stub is unset; Homebrew has 17, 21, and 26 (no 25). | Install/pin **OpenJDK 25 LTS** and export `JAVA_HOME` explicitly in `P05` local scripts. | `ACCEPTED` |
| `PDR-024` | 2026-12-20 | **Docker / container runtime** (Blueprint specifies Docker Compose for local dev). | `docker` CLI is missing from `PATH` and `/Applications/Docker.app` does not exist, even though `docker-desktop` appears in `brew list --cask`. Daemon is not running. | Reinstall/repair Docker Desktop cask (or approve Colima/OrbStack/Podman alternative) in P05 and verify `docker compose version`. | `PENDING_REVIEW` |
| `PDR-025` | 2026-12-20 | **PostgreSQL & Cache versions** (Blueprint suggests PostgreSQL 19 + Valkey). | Locally installed: `postgresql@17` (`17.10`, on `PATH`), `postgresql@18` (`18.6`), `redis-server` (`8.10.0`). `valkey-server` not installed. | Prefer running pinned PostgreSQL (validate `pgvector` compatibility on 17/18/19), **Valkey**, and **RabbitMQ 4.2** inside Docker Compose profiles once Docker is repaired, avoiding host version drift. | `PENDING_REVIEW` |
| `PDR-026` | 2026-12-20 | **Node.js & Python tooling pinning** (Admin/Web & AI/document services). | Default `node`/`npm` (`26.7.0`) fails due to missing `libllhttp.9.4.dylib` (Cellar has `llhttp/9.5.0`); `node@24` (`v24.20.0`) works directly. System `python3` is `3.9.6`; Homebrew has `python@3.12` (`3.12.14`) and `python@3.14` (`3.14.7`). | Repair Homebrew `node`/`llhttp` or pin **`node@24` LTS** for React/Next.js; pin **Python 3.12** venv for FastAPI/OCR/document pipelines (confirming PaddleOCR wheel compatibility). | `PENDING_REVIEW` |
| `PDR-027` | 2026-12-20 | **Local 16 GiB RAM service-profile strategy.** | Apple M5, 10 cores, 16 GiB RAM, 135 GiB free disk. | Define lightweight Docker Compose profiles (`core`, `integration`, `finance`, `ai`, `observability`) in P05 so developers never need to boot all 25+ logical services simultaneously. | `PROPOSED` |
| `PDR-028` | 2026-12-20 | **Lock Visual Territory B — Contemporary Institutional** (navy-ink `#0F1E30` + deep emerald/teal `#0B6B58`, light-first) using neutral placeholder codename until trademark/domain checks (`OQ-001`) complete. | Highest scorecard total (`29/30`) across Customer trust, Super Admin density, B2B credibility, white-label flexibility, and low-end Android clarity; all 17 WCAG 2.2 AA contrast pairs mathematically verified. | Territory A — Editorial Finance (`24/30`, weaker admin density); Territory C — Modern Utility (`24/30`, weaker B2B gravitas). | `ACCEPTED` |

---

## 5. Change-Control Policy

Any proposed change to the following requires a formal **Impact Assessment** and a new `PDR-XXX` entry **before** code or Figma work begins:

1. Human application roles (adding/splitting beyond `CUSTOMER` and `SUPER_ADMIN`).
2. Bounded contexts, microservice ownership, or database isolation boundaries.
3. External vs. internal source-of-truth authority (bank CBS, NPCI/PSP, card issuer, lender, KYC source, BBPS participant).
4. Financial state machines, idempotency, decimal precision, or refund/reversal semantics.
5. Operating-mode transitions (especially moving any feature toward `SANDBOX`, `PARTNER_UAT`, or `PRODUCTION`).
6. AI authority boundaries (any proposal beyond assistive human-reviewed usage).
7. Primary navigation architecture (Customer App 5-tab hypothesis or Super Admin core navigation groups).
8. Core technology stack, broker strategy (adding Kafka), orchestration (adding Kubernetes), or commercial licensing implications.

### Required PDR Entry Template

```markdown
| `PDR-XXX` | YYYY-MM-DD | **Short decision title.** Clear statement of what is decided. | Rationale and evidence links. | Alternatives considered and why rejected. | Owner | `PROPOSED` / `ACCEPTED` | `PDR-YYY` or None |
```

Impact assessments must name: affected requirement IDs (`REQUIREMENT_TRACEABILITY.csv`), affected phases (`P00`–`P25`), affected services/contracts, regulatory/security impact, UX/design impact, and rollback/migration cost.

---

## 6. Documentation Template & Versioning Policy

Every Markdown governance, product, regulatory, architecture, integration, security, design, delivery, and research document must include a controlled header block and follow these versioning rules (`P00` Work Package #9):

### Standard Document Header Template
```markdown
# <Document Title>

**Document ID:** `<AREA>-<SHORT>-<NNN>` (e.g., `GOV-PDR-001`, `PRD-JRN-001`, `REG-IND-001`, `ARC-CTX-001`, `INT-ADP-001`, `SEC-THR-001`, `DSN-TOK-001`, `DEL-TST-001`, `RES-SRC-001`)  
**Phase:** `PXX — <Phase name>`  
**Version:** `MAJOR.MINOR.PATCH`  
**Status:** `DRAFT` | `IN_REVIEW` | `APPROVED` | `SUPERSEDED`  
**Baseline / Last updated:** `YYYY-MM-DD`  
**Owner:** `<Role / team>`  
**Related PDRs / Requirements:** `PDR-XXX`, `DOM-XXX`
```

### Versioning Rules
- **MAJOR** (`2.0.0`): Breaking change to roles, bounded contexts, data authority, financial state machines, regulatory boundaries, or primary navigation (requires a new `PDR-XXX`).
- **MINOR** (`1.1.0`): Backward-compatible addition of requirements, risks, flows, terms, or phase details.
- **PATCH** (`1.0.1`): Typo, formatting, link, or clarification fix with no behavioural/scope change.
- **Supersession:** Do not delete superseded decisions or regulatory snapshots; mark `SUPERSEDED` and cross-link the replacement ID.
- **Git is the change history:** Commit doc updates with conventional prefixes (`docs(p00):`, `docs(p01):`, etc.) referencing affected IDs.
