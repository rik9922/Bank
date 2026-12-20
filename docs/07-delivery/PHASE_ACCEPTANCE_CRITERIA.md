# Phase Acceptance Criteria Index (`P00`–`P25`)

**Document ID:** `DEL-PAC-001`  
**Phase:** `P05`+  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** QA & Delivery Lead  
**Related PDRs / Requirements:** `EXR-001`, `EXR-002`, [PHASE_DEPENDENCY_GRAPH.md](../00-governance/PHASE_DEPENDENCY_GRAPH.md), [RELEASE_GATES.md](../00-governance/RELEASE_GATES.md)

The authoritative per-phase exit criteria matrix across all **26 phases (`P00`–`P25`)** is maintained in [PHASE_DEPENDENCY_GRAPH.md](../00-governance/PHASE_DEPENDENCY_GRAPH.md) §3 (single source of truth to prevent drift).

## Verification Proof Rule per Phase Exit
- **Spec phases (`P00`–`P04`):** Deterministic file, schema, JSON/YAML/CSV, contrast, link, and ID cross-reference checks passing with zero errors; explicit `PENDING` marks for unexecuted external checks.
- **Platform & service phases (`P05`–`P23`):** Clean build, Testcontainers/DB integration, API/event contract tests, negative/failure injection, multi-tenant isolation tests, and log-redaction proof.
- **Release phases (`P24`–`P25`):** Zero critical/high security findings, all 12 financial invariants passing, restore/rollback drills recorded, WCAG 2.2 AA & device checks, and written `G7`/`G8` sign-offs for any `PRODUCTION` activation.
