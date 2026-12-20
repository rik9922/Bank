# Multi-Tenancy Isolation Design

**Document ID:** `ARC-MTN-001`  
**Phase:** `P05`–`P06` (Architecture & security foundation)  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Architecture & Security Lead  
**Related PDRs / Requirements:** `PDR-001`, `PDR-003`, `PDR-004`, `ADM-004`, `SEC-001`, `REG-010`

---

## 1. Isolation Layers (Defence in Depth)

Every request, event, file, cache key, and audit record is scoped to an immutable `tenant_id`. Missing or mismatched `tenant_id` **fails closed (`403` / reject)**.

| Layer | Enforcement Control |
|---|---|
| **Edge / API Gateway** | Extract & verify `tenant_id` claim against client/host binding; reject spoofed `X-Tenant-Id` headers unless backed by signed JWT/mTLS identity. |
| **Identity Token (Keycloak)** | `tenant_id` claim embedded via protocol mapper; partner machine clients bound to exactly 1 tenant (or explicit allowlist) + 1 environment. |
| **Owning Service** | Enforce `tenant_id` on every repository query (never rely on caller-supplied filters); support PostgreSQL Row-Level Security (RLS) where high assurance is required. |
| **Cache (Valkey)** | Prefix every key `t:{tenant_id}:{domain}:{key}`. Never store financial source-of-truth state in cache. |
| **Messaging (RabbitMQ)** | Carry `tenant_id` in message header + envelope; consumer verifies tenant matches target record before mutating state. |
| **Object / Document Storage** | Prefix path `{tenant_id}/{domain}/{doc_id}` with per-tenant encryption context/keys in production (`P25`). |
| **Secrets & Providers** | Provider credentials & capability records are scoped per `(tenant_id, provider_id, environment)`. |
| **Enterprise Deployment Option** | Support dedicated database/schema or dedicated cluster deployment in `Stage G` for institutions requiring physical isolation. |

## 2. Mandatory Multi-Tenant Negative Tests (`P06` / `P24`)
- Tenant A `CUSTOMER` cannot read/list/mutate Tenant B resources (ID guessing, BOLA, export).
- Tenant A partner machine client cannot call Tenant B provider config or webhook replay.
- `SUPER_ADMIN` tenant switcher strictly scopes queries & records `tenant_id` inside every audit event.
