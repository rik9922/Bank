# Provider Onboarding Lifecycle & 4-Axis State Model

**Document ID:** `INT-ONB-001`  
**Phase:** `P07 — Provider registry and partner lifecycle`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Integrations Lead  
**Related PDRs / Requirements:** `PDR-002`, `PDR-005`, `PRV-001`–`PRV-003`, `G4`, `G7`, `G8`

Never compress a provider relationship into a single `ACTIVE` field. Track **four independent state axes**:

| Axis | Allowed States | Gate / Rule |
|---|---|---|
| **Business Relationship** | `PROSPECT` → `DUE_DILIGENCE` → `CONTRACT_REVIEW` → `APPROVED` \| `SUSPENDED` \| `TERMINATED` | Contract/DPA/due-diligence docs required for `APPROVED` |
| **Technical Integration** | `NOT_CONFIGURED` → `DOCUMENTED` → `CONFIGURING` → `SANDBOX` → `TESTING` → `UAT` → `READY` \| `DEGRADED` \| `RETIRED` | Contract & negative tests required for `UAT`/`READY` |
| **Production Authorisation** | `NOT_REQUESTED` → `PENDING` → `APPROVED` → `ACTIVE` \| `PAUSED` \| `REVOKED` | Dual `SUPER_ADMIN` approval + `G7`/`G8` evidence for `ACTIVE` |
| **Environment Health** | Independent health per `SIMULATED` / `SANDBOX` / `PARTNER_UAT` / `PRODUCTION` | Derived from active probes & error/latency thresholds |

All state transitions emit immutable `AuditEvent` records (`audit_evidence`). Supports many-to-many provider ↔ capability and tenant ↔ provider availability matrices.
