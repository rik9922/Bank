# Audit Events & Dual-Control Policy

**Document ID:** `SEC-AUD-001`  
**Phase:** `P06 — Security, identity, tenant and access foundation`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Security & Compliance Lead  
**Related PDRs / Requirements:** `PDR-004`, `ADM-003`, `ADM-004`, `ADM-006`, `REC-002`, `REG-015`

---

## 1. Immutable Audit Event Schema (`audit_evidence` schema)
Every security-relevant or privileged action writes an **append-only** record (no `UPDATE` / `DELETE` permitted by application role):

```json
{
  "audit_id": "aud_uuid",
  "tenant_id": "tenant_sim_demo_in",
  "actor_id": "usr_sim_admin_001",
  "actor_type": "HUMAN_SUPER_ADMIN | HUMAN_CUSTOMER | MACHINE_CLIENT | SYSTEM",
  "role": "SUPER_ADMIN",
  "scopes": ["providers:approve"],
  "action": "CAPABILITY_PRODUCTION_ACTIVATED",
  "resource_type": "ProductCapability",
  "resource_id": "cap_upi_p2p",
  "reason_code": "UAT_SIGN_OFF",
  "approval_id": "apr_uuid",
  "correlation_id": "trace_id",
  "environment": "SIMULATED",
  "timestamp_utc": "2026-12-20T12:00:00Z",
  "before_redacted": {},
  "after_redacted": {}
}
```

## 2. Actions Requiring Dual Control (Two Distinct `SUPER_ADMIN` Identities)
Enforced server-side via `approver_id != initiator_id` (no new app roles beyond `CUSTOMER` and `SUPER_ADMIN`):
1. Activating any provider or capability in `PRODUCTION` (`G8`)
2. Suspending or restoring a tenant (`ADM-004`)
3. Rotating or revoking production credentials/mTLS certificates (`PRV-004`)
4. Posting reconciliation adjustment evidence (`REC-002`)
5. Modifying risk velocity/limit rules affecting live money movement (`RISK-001`)
6. Granting/revoking privileged `SUPER_ADMIN` policy scopes (`ADM-006`)
7. Exporting unmasked or bulk `T4` audit/customer packages
