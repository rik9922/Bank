# Operational Runbooks Baseline

**Document ID:** `DEL-RUN-001`  
**Phase:** `P05`–`P25`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(procedures will be drilled live during `P09`/`P24`/`P25`)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Operations & Reliability Lead  
**Related PDRs / Requirements:** `OPS-001`, `OPS-002`, `OPS-004`, `REG-015`, `G6`, `G8`

| Runbook ID | Scenario | First Safe Action | Never Do |
|---|---|---|---|
| `RB-001` | **Spike in `UNKNOWN` payments** | Enable provider kill switch/degrade route if error threshold breached; pull aged queue by correlation ID; run policy-bounded status enquiry. | Never auto-mark `FAILED`, auto-retry payment, or fabricate `SUCCESS`. |
| `RB-002` | **RabbitMQ outage / DLQ spike** | Confirm transactional outbox is accumulating safely (no lost domain writes); inspect DLQ redacted payload & fix root cause before audited redrive. | Never blind-redrive non-idempotent side effects or delete DLQ messages unlogged. |
| `RB-003` | **Failed / stale catalogue sync** | Verify LKG published catalogue remains active; inspect quarantined diff/error; alert operators; trigger manual sync only after provider recovers. | Never truncate/clear published plans on sync failure. |
| `RB-004` | **Certificate / secret expiry or leak** | Raise incident, rotate via vault + dual-control `SUPER_ADMIN` approval, revoke compromised credential immediately, preserve immutable audit. | Never paste replacement secrets into Git, chat, logs, or DB tables. |
| `RB-005` | **Suspected data breach / CERT-In incident** | Contain affected tenant/client/route via kill switch; preserve UTC logs & audit snapshots; execute legal/partner/CERT-In escalation matrix (`REG-015`). | Never alter or purge logs/evidence during investigation. |
| `RB-006` | **Backup & restore drill** | Restore encrypted snapshot into isolated env, verify schema & row checksums, record measured RTO/RPO evidence (`P24`/`G6`). | Never claim DR works without an executed restore drill. |
| `RB-007` | **Bad deployment rollback** | Disable new feature flag / capability gate, roll back image/deployment, verify health probes & `UNKNOWN` queue drain, record post-incident review. | Never deploy unreviewed hotfixes straight to `PRODUCTION`. |
