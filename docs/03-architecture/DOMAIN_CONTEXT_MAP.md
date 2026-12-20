# Domain Context Map (DDD Bounded Contexts)

**Document ID:** `ARC-DDD-001`  
**Phase:** `P05`–`P06` (Architecture baseline)  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Architecture Lead  
**Related PDRs / Requirements:** `PDR-002`, `PDR-003`, `PDR-004`, `PDR-006`, `PDR-007`

---

## 1. Context Map Relationships

```mermaid
flowchart LR
    ID["Identity, Policy & Tenant"]
    PRV["Partner Ecosystem & API Platform"]
    CAT["Product Catalogue & Sync"]
    PAY["Payment Orchestration & Rails"]
    ACC["Accounts, Beneficiaries & Deposits"]
    CRD["Cards"]
    LND["Lending, Servicing & Mandates"]
    BIL["Bills & Recharge"]
    RSK["Risk, Fraud, KYC & Compliance"]
    REC["Reconciliation, Subledger & Disputes"]
    AI["Document AI (Assistive Python)"]
    OPS["Notifications, Activity & Workflow"]

    ID -->|"AuthZ + tenant context"| PAY
    ID -->|"AuthZ + tenant context"| ACC
    ID -->|"AuthZ + tenant context"| PRV
    PRV -->|"Canonical Adapter ACL"| PAY
    PRV -->|"Canonical Adapter ACL"| ACC
    PRV -->|"Canonical Adapter ACL"| CRD
    PRV -->|"Canonical Adapter ACL"| LND
    PRV -->|"Canonical Adapter ACL"| BIL
    CAT -->|"Published plans & schemas"| BIL
    PAY -->|"Events (Outbox)"| REC
    BIL -->|"Events (Outbox)"| REC
    LND -->|"Events (Outbox)"| REC
    PAY -->|"Risk eval (sync)"| RSK
    RSK -->|"Assistive OCR"| AI
    PAY -->|"Activity events"| OPS
    BIL -->|"Activity events"| OPS
    LND -->|"Activity events"| OPS
```

## 2. Strategic Pattern Legend
- **ACL (Anti-Corruption Layer):** Provider Adapter Runtime + Canonical Mapping isolate external schemas, raw statuses, and protocols from domain invariants.
- **Published Language:** OpenAPI 3.2.1 (HTTP) & AsyncAPI 3.0 (events/webhooks) under `/contracts/`.
- **CQRS / Projections:** Customer Activity Timeline & Super Admin Reporting consume domain events asynchronously — zero writes back into owning schemas.
- **Deployable rule:** Closely related contexts may share a deployable initially while preserving separate PostgreSQL schemas and APIs; extract when scaling, fault, or security isolation justifies it.
