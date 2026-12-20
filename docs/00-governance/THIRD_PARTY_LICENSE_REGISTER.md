# Third-Party & Open-Source Licence Register

**Document ID:** `GOV-LIC-001`  
**Phase:** `P05 — Repository, developer platform and local environment`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(living register — re-verify exact versions & licences before commercial distribution or `P25`)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Engineering / Legal Lead  
**Related PDRs / Requirements:** `PDR-009`, `PDR-010`, `RSK-007`, `DEP-004`

> **Caveat (`PDR-010`):** Repository code licences do **not** automatically cover pre-trained model weights, fonts, container base images, or transitive dependencies. Audit every shipped artefact before commercial release.

| Component | Target Role | Known Licence / Distribution Check | Verification Status |
|---|---|---|---|
| **Flutter & Dart** | Customer mobile app | BSD-3-Clause (verify bundled plugins) | `VERIFY_AT_BUILD` |
| **React / Vite / Next.js / TypeScript** | Super Admin / Website | MIT / Apache-2.0 | `VERIFY_AT_BUILD` |
| **Java 25 LTS (OpenJDK)** | Core backend runtime | GPLv2 w/ Classpath Exception (verify vendor distribution terms — `OQ-005`) | `PENDING_VENDOR_CHOICE` |
| **Spring Boot 4.2.x** | Backend framework | Apache-2.0 (verify transitive deps) | `VERIFY_AT_BUILD` |
| **Python / FastAPI** | AI/document worker | PSF / MIT | `VERIFY_AT_BUILD` |
| **Apache APISIX** | API gateway | Apache-2.0 | `BASELINE_CHECKED` |
| **Keycloak** | Identity provider | Apache-2.0 | `BASELINE_CHECKED` |
| **OPA / Rego** | Declarative policy | Apache-2.0 | `VERIFY_AT_BUILD` |
| **PostgreSQL** | Primary DB | PostgreSQL Licence | `BASELINE_CHECKED` |
| **pgvector** | Vector extension | PostgreSQL Licence | `VERIFY_AT_BUILD` |
| **Valkey** | Cache | BSD-3-Clause | `BASELINE_CHECKED` |
| **RabbitMQ 4.2** | Messaging broker | MPL-2.0 | `VERIFY_AT_BUILD` |
| **Temporal** | Durable workflows | MIT | `BASELINE_CHECKED` |
| **SeaweedFS** | Dev/eval S3 storage | Apache-2.0 | `BASELINE_CHECKED` |
| **OpenTelemetry / Prometheus / Jaeger** | Observability | Apache-2.0 | `VERIFY_AT_BUILD` |
| **Grafana** | Dashboards | AGPL-3.0 (check commercial/SaaS obligations before redistribution!) | `LEGAL_REVIEW_FLAG` |
| **Mailpit** | Local dev mail simulator | MIT (dev only — never prod) | `DEV_ONLY` |
| **PaddleOCR / Compact VLMs (Ollama)** | Assistive OCR / AI | Repo Apache-2.0; **verify EACH model weight licence separately (`OQ-008`)** | `PENDING_P20` |
| **Fonts (`Inter`, `Noto Sans Devanagari`, `IBM Plex Mono`)** | UI Typography | SIL OFL 1.1 (verify exact bundle terms) | `VERIFY_AT_BUILD` |
