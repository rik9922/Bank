# Partner Onboarding & Approval Checklists

**Document ID:** `REG-PAC-001`  
**Phase:** `P01 — Market, user, provider and regulatory discovery`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Partner Operations & Compliance Lead  
**Related PDRs / Requirements:** `PDR-002`, `PDR-005`, `PRV-001`–`PRV-003`, `G4`, `G5`, `G7`, `G8`

Operational checklist executing the 12-stage provider onboarding lifecycle (Product Blueprint §4.3). Every real partner/provider must complete each stage with stored evidence before moving its capability mode from `SANDBOX` → `PARTNER_UAT` → `PRODUCTION`.

---

## 1. Twelve-Stage Onboarding & Gate Checklist

| Stage | Activity | Required Evidence | Linked Gate |
|---|---|---|---|
| **1. Prospect & Classify** | Legal/commercial category from 18-category matrix (`PRD-PRV-001`) | Provider registry record (`PROSPECT`) | — |
| **2. Business & Legal Identity** | Legal entity, GST/CIN/regulatory licence ref (if regulated), contracting entity | Verified entity profile & escalation contacts | `G7` |
| **3. Due Diligence & Contract** | Security/privacy review, DPA, India residency terms, SLA, commercial fees, exit/portability | Signed agreement + DPA + due-diligence checklist | `G7` |
| **4. API Docs Intake** | Official current OpenAPI/AsyncAPI or manual SOAP/SFTP/MQ spec + data dictionary | Immutable spec attachment + version tag | `G4` |
| **5. API Discovery** | Resources, ops, auth/mTLS, rate/TPS quotas, errors, webhooks, idempotency, unsupported ops | Populated API catalogue & capability map | `G4` |
| **6. Canonical Mapping Design** | Field/enum/status/error mapping, raw vs normalised preservation, reconciliation key | Reviewed `MappingProfile` + transformation fixtures | `G2`, `G4` |
| **7. Credential & Env Config** | Separate sandbox/UAT/prod URLs, IP allowlist, OAuth/mTLS, **secret vault refs** | Secret metadata record (zero raw keys in DB) | `G4`, `G5` |
| **8. Sandbox Contract Tests** | Automated positive & schema tests against partner sandbox using test creds | Passing test run evidence (`TestEvidence`) | `G4` |
| **9. Negative, Security & UAT** | Timeout (`UNKNOWN`), duplicate/replayed webhook, 429 rate-limit, SSRF, malformed payload, UAT | Signed UAT checklist + security scan report | `G4`, `G5` |
| **10. Certification & Approvals** | Partner certification (if required), Indian legal sign-off, dual `SUPER_ADMIN` approval | Written approval artefacts attached | `G7`, `G8` |
| **11. Production Activation** | Canary limits, India-region hosting, monitoring/alerts, kill switch, rollback drill, named on-call | Go-live checklist + active health probe | `G8` |
| **12. Ongoing Lifecycle** | Version upgrades, deprecation notices, key/cert rotation, SLA review, recon, retirement | Renewal alerts + rotation audit + incident log | `G6`, `G8` |

---

## 2. Hard Disqualifiers (Block `PRODUCTION` Immediately)

- Missing written partner contract or regulatory applicability review (`G7`)
- Sandbox credentials reused for production or raw secrets stored in app DB/logs
- Unverified webhook signatures or missing replay/idempotency protection
- Missing India data-residency confirmation where `REG-010` applies
- Post-submit timeout mapped to `FAILED` or HTTP `200` ack mapped to `SUCCESS`
- Unstaffed incident ownership or unverified rollback / kill switch
