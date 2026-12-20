# Service & Event Contracts (`/contracts`)

Canonical home for machine-readable interface specifications (`P05` baseline):

- `openapi/` — HTTP REST contracts targeting **OpenAPI 3.2.1**
- `asyncapi/` — Event & webhook contracts targeting **AsyncAPI 3.0**
- `schemas/` — Shared canonical JSON schemas (money decimal strings, UTC timestamps, `providerId`, `tenantId`, `rawStatus`, `normalisedStatus`, `mappingVersion`)

**Rules:** Every contract change is versioned, linted, and linked to a `Requirement_ID` in [REQUIREMENT_TRACEABILITY.csv](../docs/00-governance/REQUIREMENT_TRACEABILITY.csv). Never use floating-point types for monetary fields.
