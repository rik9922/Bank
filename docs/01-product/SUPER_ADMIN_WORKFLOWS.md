# Super Admin Personas & Operational Workflows

**Document ID:** `PRD-ADM-001`  
**Phase:** `P01 — Market, user, provider and regulatory discovery`  
**Version:** `1.0.0`  
**Status:** `APPROVED` (target-state workflows — prototype validation pending `P04`)  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Product & Operations Lead  
**Related PDRs / Requirements:** `PDR-002`, `PDR-004`, `PDR-005`, `ADM-001`–`ADM-007`, `PRV-001`–`PRV-004`, `API-001`–`API-007`, `PAY-006`, `REC-001`–`REC-003`

> **Role rule (`PDR-004`):** Provider personas and internal operator responsibilities below are **research personas and scoped `SUPER_ADMIN` duties**, **not** additional application roles. Human access inside the admin console uses `SUPER_ADMIN` only, enforced via fine-grained policy scopes, MFA/step-up, and dual approvals.

---

## 1. Internal Operations & Provider Research Personas (Not App Roles)

| Persona | Primary Responsibilities | Critical Information Needed |
|---|---|---|
| **Platform Operator** | Control room monitoring, incidents, pending/unknown queues, SLA tracking | Real-time health, tenant context, aged queues, one-click drill-down to traces |
| **Integration Engineer** | Provider onboarding, API catalogue import, endpoint/auth config, canonical mapping, contract testing | OpenAPI/AsyncAPI specs, schema diffs, raw vs mapped payload, redacted request logs, test runner |
| **Partner Operations Contact** | Agreements, due diligence, renewal reminders, certification evidence, contact escalation trees | 4-axis provider states, contract expiry dates, environment readiness, UAT checklist |
| **Product / Catalogue Owner** | Telecom plans, biller schemas, product availability, price-diff review, publication approval | 3-tier catalogue diff, stale-sync alerts, tenant eligibility, effective dates |
| **Settlement / Recon Contact** | File/API intake, matching exceptions, maker/checker adjustments, dispute SLA, invoices | Unmatched/duplicate/late/contradictory breaks, checksums, audit evidence |
| **Risk / KYC / Compliance Operator** | Deterministic alerts, KYC document review, screening dispositions, DSRs, dual approvals | Masked defaults, audited reason-coded reveal, rule versions, evidence export |
| **Support Lead** | Customer 360, ticket triage, dispute timelines, escalation SLAs | Unified activity timeline, linked UTRs/provider refs, masked contact details |

---

## 2. Core Super Admin Operational Workflows

### WF-ADM-01: Provider Onboarding & 4-Axis Activation (`PRV-001`–`PRV-003`, `P07`)
1. Prospect classified by category → Legal entity, contracting relationship, contacts & escalation tree captured.
2. Due-diligence checklist, privacy/security review, DPA/SLA & agreements attached.
3. Separate states tracked independently (never compressed into one `ACTIVE` flag):
   - **Business:** `PROSPECT → DUE_DILIGENCE → CONTRACT_REVIEW → APPROVED | SUSPENDED | TERMINATED`
   - **Technical:** `NOT_CONFIGURED → DOCUMENTED → CONFIGURING → SANDBOX → TESTING → UAT → READY | DEGRADED | RETIRED`
   - **Production auth:** `NOT_REQUESTED → PENDING → APPROVED → ACTIVE | PAUSED | REVOKED`
   - **Environment health:** separate per `SIMULATED` / `SANDBOX` / `PARTNER_UAT` / `PRODUCTION`.
4. Production activation requires signed UAT + security + legal evidence and **second `SUPER_ADMIN` approval** (`G4`, `G5`, `G7`, `G8`).
5. Ongoing version changes, cert rotation, SLA review, suspension, and retirement are fully audited.

### WF-ADM-02: API Documentation Intake, Mapping & Contract Testing (`API-001`–`API-003`, `P08`)
1. Ingest OpenAPI 3.2.1 / AsyncAPI 3.0 — or define SOAP/SFTP/MQ/custom operations manually.
2. Configure environment URLs (SSRF-allowlisted), protocol, auth/OAuth/mTLS, secret **references** (never raw secrets in DB), timeouts, concurrency, TPS quotas, circuit breaker, retry class, and idempotency.
3. Build canonical field mappings, enum/status mappings, and error taxonomy with transformation preview.
4. Run sandbox/simulation contract tests (positive, negative, timeout, malformed payload, rate limit).
5. **Safety guardrail:** Sandbox test console supports diagnostics only; production financial commands must flow through domain services with validation, consent, idempotency, and audit — never arbitrary raw production payloads.

### WF-ADM-03: Catalogue Sync & Plan Publication (Airtel-Style Example, `BIL-001`, `P10`)
1. Manual trigger, schedule, or provider event invokes secure adapter → stores **raw provider catalogue** (immutable provenance) → schema validation → normalisation → deduplication & **price/benefit diff**.
2. Failed sync **never erases** last-known-good catalogue; raises stale-catalogue alert and marks freshness.
3. Operator reviews invalid/duplicate/price-changed records → approves publication → sets tenant/operator/circle visibility and effective dates.

### WF-ADM-04: Payment Investigation & `UNKNOWN` Queue Resolution (`PAY-006`, `P13`, `P21`)
1. Filter aged `PENDING` / `UNKNOWN` / `FAILED` payments by internal ID, UTR, provider reference, tenant, or customer.
2. Inspect full correlated timeline: customer intent → validation/risk decision → adapter attempt(s) → raw provider response → webhook callback(s) → reconciliation match.
3. Trigger policy-bounded status enquiry (respecting provider/NPCI rate limits) — never manually fabricate `SUCCESS` or edit a customer's bank balance.
4. Escalate unresolved breaks to linked dispute/refund/reversal or partner incident workflow.

### WF-ADM-05: Reconciliation, Exceptions & Dual-Control Adjustments (`REC-001`–`REC-002`, `P19`)
1. Bank/provider settlement file or API intake → checksum, schema, date, and currency validation.
2. Execute matching rules (reference, amount, currency, date, provider-specific tolerances).
3. Classify breaks: matched, unmatched, duplicate, late-arriving, amount/status mismatch, contradictory.
4. Exception resolution requires maker review + **checker (`SUPER_ADMIN` dual-control)** approval where policy dictates → append **adjustment evidence** without mutating original source records.
5. Close period checklist, platform commercial subledger invoices/receivables (distinct from bank CBS), and audit export.

### WF-ADM-06: Webhook / DLQ / Incident Operations (`API-004`, `API-007`, `OPS-001`, `P09`)
1. Monitor webhook signature failures, replay rejections, latency percentiles, error spikes, and cert expiry.
2. Inspect DLQ items with redacted payloads and correlation/trace links.
3. Execute permission-controlled, audited redrive/replay (idempotent consumers prevent double side effects).
4. Open incident record, trigger provider kill switch / traffic disablement if thresholds breach, preserve CERT-In evidence if applicable, and run post-incident review.

### WF-ADM-07: KYC, Risk, Compliance & Sensitive Data Reveal (`ADM-003`, `RISK-001`–`RISK-003`, `P18`, `P20`)
1. Queue displays masked PII by default. Unmask requires explicit scope, reason code, time-limited session reveal, and immutable audit event.
2. Review KYC docs with OCR field confidence + optional AI-labelled case summary linking directly to source evidence.
3. Deterministic risk rule alerts show triggered rule version and reason codes; human disposition/override recorded with audit trail.
4. Manage DSR queue, retention holds, and breach/incident logs.
