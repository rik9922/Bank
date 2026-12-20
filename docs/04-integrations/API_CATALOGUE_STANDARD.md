# API Catalogue Standard

**Document ID:** `INT-ACS-001`  
**Phase:** `P08 — API management, adapter runtime and canonical mapping`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Integrations Lead  
**Related PDRs / Requirements:** `API-001`, `API-005`, `PRV-001`

Every outbound provider operation and inbound institutional API operation registered in `api_catalogue` must define all 16 metadata elements:

1. Provider, institution, tenant, environment & API product
2. API ID, operation ID, version, resource & business capability
3. Protocol (`REST`, `SOAP`, `GraphQL`, `SFTP`, `MQ`, file exchange, custom)
4. Endpoint, HTTP method/message type & required headers
5. Authentication mode (`OAuth2`, `mTLS`, API key, request signing/encryption, IP allowlist) + **vault secret ref**
6. Request/response schema & sanitised sample payloads
7. Required/optional fields, validation rules & `T1`–`T5` data classification
8. Canonical field mapping + enum/status mapping (`mappingVersion`)
9. Timeout, max concurrency, TPS/rate limit & circuit-breaker settings
10. Idempotency support & duplicate-handling limitations
11. Retry policy by error class (never auto-retry non-idempotent financial writes)
12. Webhook/callback schema, signature scheme & replay protection
13. Provider error codes, business outcomes & reconciliation path
14. Customer consent & step-up authentication requirements
15. Contract test cases, UAT evidence & approval status
16. Named owner, support escalation & deprecation/sunset date
