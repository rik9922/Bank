# Release Gates, Definition of Done & Quality Standards

**Document ID:** `GOV-GATE-001`  
**Phase:** `P00 — Governance, scope lock and decision control`  
**Baseline date:** 20 December 2026

Every phase (`P00`–`P25`) and every feature passes through explicit evidence-backed gates. No capability moves to the next operating mode (`SIMULATED` → `SANDBOX` → `PARTNER_UAT` → `PRODUCTION`) merely because adapter code exists.

---

## 1. The Eight Release Gates

| Gate ID | Gate Name | Mandatory Evidence Before Passing | Blocking Phases / Transitions |
|---|---|---|---|
| `G1` | **Design Gate** | Approved IA, user flows, complete screen-state matrix (loading/empty/error/offline/pending/unknown/success/disabled/denied/unsupported), semantic token mapping, Figma components (variants, Auto Layout), and clickable prototype review. | Required before `P11`–`P23` UI implementation. |
| `G2` | **Architecture Gate** | Explicit bounded context & owning service, versioned OpenAPI/AsyncAPI contracts, data ownership & migration plan, failure/timeout/retry model, outbox/inbox & idempotency rules, tenant isolation design, and capability-record schema. | Required before coding each service/domain. |
| `G3` | **Implementation Gate** | Peer/code review complete, unit tests, DB/Testcontainers integration tests, contract tests, static analysis/lint clean, dependency/licence check, and clean build passing with zero broken existing journeys. | Required at every phase exit. |
| `G4` | **Integration Gate** | Official/current provider documentation captured, API catalogue & canonical mapping versioned, sandbox credentials via secret reference (never raw DB), positive + negative + timeout + replay contract tests passed, and environment approval recorded. | Required for `SANDBOX` / `PARTNER_UAT` and `P07`–`P10`, `P12`–`P17`, `P23`. |
| `G5` | **Security Gate** | Threat model reviewed against OWASP API Security Top 10, authentication/authorisation/BOLA/BFLA verified, tenant isolation tested, SSRF/egress controls verified, secret scanning clean, log redaction validated, data classification & retention tagged, PCI DSS v4.0.1 scoping assessed where cards apply. | Required before `P06`, `P24`, and any external exposure. |
| `G6` | **Operational Gate** | Structured logs with correlation/trace IDs, Prometheus metrics & Grafana dashboards, OpenTelemetry tracing, alerts, bounded retries + DLQ + controlled redrive, backup & restore tested, rollback/kill switch verified, and runbooks updated. | Required before `P09`, `P24`, and `P25`. |
| `G7` | **Commercial / Regulatory Gate** | Executed agreement, Indian legal/compliance applicability review (RBI/NPCI/DPDP/UIDAI/PCI/CERT-In as relevant), vendor due diligence, data-processing terms, customer disclosures (KFS/APR/consent), and written partner approval evidence. | Required before `PARTNER_UAT` / `PRODUCTION` activation (`P25`). |
| `G8` | **Production Gate** | Written go-live sign-off, named incident contacts & staffed support hours (no unstaffed 24/7 SLA claims), canary rollout limits, India data-residency check where applicable, DR/RPO/RTO agreed, live monitoring & reconciliation active, and rollback drill complete. | Required to set capability mode = `PRODUCTION` (`P25`). |

---

## 2. Feature Definition of Done (20-Point Checklist)

A feature is **never** done because a screen renders or an endpoint returns HTTP `200`. It is complete only when all applicable items are verified:

1. Stable Requirement ID (`REQUIREMENT_TRACEABILITY.csv`) and scope linked.
2. Business rules, edge cases, and unsupported conditions documented.
3. Complete user journey and all screen states designed (no happy-path-only screens).
4. API and/or event contract versioned (OpenAPI 3.2.1 / AsyncAPI 3.0).
5. Owning microservice and database schema ownership explicit (no cross-service writes).
6. Authentication and resource-level authorization enforced in the owning service (not gateway only).
7. Multi-tenant isolation verified (Tenant A cannot read or mutate Tenant B).
8. Input validation and output encoding implemented.
9. Idempotency, concurrency, and safe retry rules implemented where relevant.
10. Error taxonomy, raw-vs-normalised status mapping, and failure recovery defined.
11. Immutable audit events emitted for sensitive/privileged actions.
12. Structured logs emitted with strict schema-based redaction (zero OTP/PIN/CVV/token/key leakage).
13. Metrics, health/readiness checks, and distributed traces exposed.
14. Unit, repository/integration, and contract tests pass.
15. Negative, timeout, duplicate, out-of-order, and provider-outage tests pass.
16. Accessibility (WCAG 2.2 AA web / native mobile a11y) and responsive form factors checked.
17. Design QA completed against Figma (tokens, type, spacing, icons, motion, copy).
18. Documentation, API catalogue, and operational runbooks updated.
19. Feature flag / Capability Record configured with explicit operating mode.
20. Kill switch and rollback/disable path verified.

---

## 3. Mandatory Module Handoff Artefacts (15 Items Before Coding)

Before starting implementation of any major module (`P06`–`P23`), verify these 15 artefacts exist:
1. Product requirement and user story IDs
2. User journey and service blueprint
3. Screen list and screen-state matrix
4. Figma links and component references
5. Interaction specification
6. API contract and example payloads
7. Event contract and lifecycle
8. Service ownership and database model
9. Provider capability dependency
10. Security and privacy classification
11. Error and recovery behaviour
12. Test scenarios and acceptance criteria
13. Analytics and observability requirements
14. Feature flag and operating-mode configuration
15. Runbook and rollback plan

---

## 4. Critical Financial & Platform Invariants (Zero Tolerance)

Any failure of these invariants immediately blocks phase exit (`EXR-002`):

1. **No duplicate transfer on retry** (idempotency enforced end-to-end).
2. **No `SUCCESS` shown before authoritative confirmation** (provider ack / HTTP `200` != fulfilment).
3. **No `FAILED` inferred from an unknown post-submission timeout** (`UNKNOWN` / `PENDING` preserved).
4. **No refund/reversal erases or mutates the original transaction.**
5. **No provider event/webhook is processed twice for a state-changing side effect.**
6. **No amount or currency rounding/precision loss** (decimal-safe types only; never float/double).
7. **No cross-tenant customer, document, secret, or API access.**
8. **No unapproved provider route activated in `PRODUCTION`.**
9. **No secret, OTP, password, UPI PIN, CVV, access token, or private key in logs.**
10. **No bank balance, KYC outcome, or loan decision fabricated by local logic.**
11. **Reconciliation must detect unmatched, duplicate, delayed, and contradictory records.**
12. **No autonomous AI approval/decision on regulated or money-moving actions.**

---

## 5. Design & Asset Quality Gate (Anti-Generic-AI Criteria)

Reject a design iteration if it shows multiple of these defects:
- Generic purple/blue gradient background without product rationale
- Glassmorphism cards across every section
- Excessive rounded pills and identical card grids for every content type
- Decorative floating 3D shapes unrelated to financial tasks
- Generic robot/sparkle/brain icons or AI buzzword hero copy
- Fake charts, fake balances, fake bank/provider logos, or fabricated metrics/testimonials
- Inconsistent typography, thin numeric weights, or random font weights
- Icon-only controls missing accessible labels
- Excessive colours/shadows or colour-only status encoding
- Identical landing-page template across every module
- Missing density distinction between Customer App and Super Admin
- Animations delaying critical tasks or implying completion before confirmation

**Required instead:** distinctive layout rhythm, semantic tokens, variant-based Figma components, Auto Layout/responsive constraints, tabular numerals, bespoke coherent iconography & illustrations with recorded licence metadata, explicit pending/unknown/empty/error states, reduced-motion fallbacks, and real Android/iOS/desktop QA.

---

## 6. Quality Metrics Framework (Baselines First — No Invented Targets)

Target SLAs/SLOs must be derived from measured hardware baselines and contracted pilot partner requirements — never invented during `P00`.

| Category | Metrics to Track |
|---|---|
| **Customer Experience** | Task completion, abandonment, payment-review comprehension, error recovery, support contact rate, app startup & screen latency, crash-free sessions, accessibility defect count. |
| **Provider Platform** | Onboarding lead time, API contract test coverage, catalogue sync success & freshness, provider error rate, webhook delivery success, certificate/credential expiry coverage, integration incident MTTR. |
| **Financial Operations** | Pending/unknown ageing, duplicate-prevention rate, reconciliation match rate, exception ageing, refund/reversal resolution time, dispute SLA adherence. |
| **Admin Productivity** | Search time, case handling time, bulk-action safety, filter/saved-view usage, operator error rate, audit completeness. |
| **Engineering Delivery** | Deployment frequency, change failure rate, rollback time, test suite duration, defect escape rate, service availability, recovery time (RTO/RPO). |
