# System Context & High-Level Architecture

**Document ID:** `ARC-CTX-001`  
**Phase:** `P05 — Repository, developer platform and local environment`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(detailed bounded-context & API/event contracts authored in `P06`–`P09`)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Architecture Lead  
**Related PDRs / Requirements:** `PDR-001`–`PDR-009`, `PDR-013`, `OPS-001`, `OPS-002`

---

## 1. High-Level System Context

```mermaid
flowchart TB
    CUST["Customer Mobile App (Flutter / CUSTOMER)"]
    ADMIN["Super Admin Console (React+TS / SUPER_ADMIN)"]
    WEB["Public Website (Next.js)"]
    PARTNER["Institutional Clients (Machine Identities)"]

    GW["API / Edge Gateways (Apache APISIX + BFFs)"]
    DOM["Domain Microservices (Java 25 + Spring Boot; AI in Python)"]
    BUS["Messaging & Workflows (RabbitMQ 4.2 + Temporal)"]
    DATA["Service-Owned PostgreSQL Schemas + Valkey Cache"]
    OBJ["Object / Document Store (SeaweedFS Dev / S3 Prod)"]
    OBS["Observability (OTel + Prometheus + Grafana + Jaeger)"]
    EXT["External / Simulated Providers (Banks, UPI, Telcos, Billers, NBFCs, Cards, KYC)"]

    CUST --> GW
    ADMIN --> GW
    WEB --> GW
    PARTNER --> GW
    GW --> DOM
    DOM --> BUS
    DOM --> DATA
    DOM --> OBJ
    DOM --> OBS
    DOM --> EXT
    EXT --> GW
```

## 2. Non-Negotiable Architectural Principles
1. **Independent service data ownership:** One PostgreSQL server locally with **29 isolated schemas** ([01-schemas.sql](../../platform/postgres/init/01-schemas.sql)); zero cross-service direct DB writes.
2. **Gateway is not business authorisation:** Apache APISIX enforces edge policy, TLS, quotas; **every service** verifies resource-level ownership & tenant isolation.
3. **Transactional outbox/inbox:** State + event committed locally; consumers deduplicate by event ID.
4. **Provider isolation:** External protocol/schema/error quirks stay behind adapters & canonical mappings.
5. **Graceful degradation:** AI/reporting outages never block payments, accounts, or security controls.
6. **Multi-tenancy from day one:** Tenant ID propagated and enforced across gateway, token, service, DB, storage, events, and audit logs.
