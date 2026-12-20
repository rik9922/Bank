# Logical Microservice Catalogue

**Document ID:** `ARC-MSC-001`  
**Phase:** `P05`–`P06` (Architecture baseline)  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Architecture Lead  
**Related PDRs / Requirements:** `PDR-003`, `PDR-009`, [DATA_OWNERSHIP_MATRIX.md](DATA_OWNERSHIP_MATRIX.md)

> **Extraction rule (`PDR-003`):** Closely related services may share a deployable initially, while preserving independent PostgreSQL schemas, versioned contracts, and scaling boundaries. Never make every table a microservice.

## 1. Edge, Identity & Tenant Platform (§5.1)
| Service | Responsibility / Owned Data |
|---|---|
| Customer API Gateway + Customer BFF | Mobile shaping & composition; zero financial truth |
| Super Admin API Gateway + Admin BFF | Admin composition, scoped ops & read models |
| Partner API Gateway | Inbound institutional API products, quotas, mTLS, policy |
| Identity & Access Service | Identities, sessions, MFA/passkey metadata, devices, recovery |
| Policy / Authorisation Service | Fine-grained scopes, resource policies, dual approvals, step-up |
| Tenant & Brand Config Service | Tenant isolation, white-label settings, locale, lifecycle |
| Customer Profile & Consent Service | Profiles, prefs, consent receipts, purposes, revocation |
| Product / Capability Config Service | Entitlements, provider availability, flags, operating modes |
| Audit & Compliance Evidence Service | Immutable audit events, approvals, retention & exports |

## 2. Partner Ecosystem & Integration Platform (§5.2)
| Service | Responsibility / Owned Data |
|---|---|
| Partner Registry & Lifecycle | Partners, providers, categories, 4-axis states, capability records |
| Partner Onboarding & Agreement | Due-diligence cases, contracts, contacts, approvals, renewals |
| API Catalogue & Schema Registry | API products, resources, operations, versions, schemas, deprecations |
| Integration Configuration | Base URLs, endpoint maps, headers, protocols, env settings |
| Secrets & Certificate Service | Vault refs, cert metadata, expiry, rotation, access audit |
| Provider Adapter Runtime | Isolated REST/SOAP/SFTP/MQ/custom clients & bulkheads |
| Canonical Mapping Service | Field/enum/status transforms, versions, mapping fixtures |
| Webhook & Event Gateway | Signature verify, replay guard, normalisation, ack, event emit |
| Product Catalogue & Sync | 3-tier telecom/biller/product catalogues, sync jobs, provenance |
| Sandbox & Contract Test | Mock servers, schema/contract/negative tests, certification evidence |
| Integration Ops & SLA | Health probes, latency/error metrics, incidents, quotas, SLA reports |
| Developer Portal & API Product | Docs, client registration, sandbox keys, webhooks, usage *(later `P23`)* |

## 3. Customer Financial Services (§5.3)
| Service | Responsibility / Owned Data |
|---|---|
| Onboarding & KYC Orchestration | Journeys, checklists, verification routing, partner statuses |
| Document Mgmt & AI Intelligence | Python/FastAPI: scan, OCR, extract, confidence, lineage |
| Account & Statement | Partner-linked refs, snapshots w/ timestamps, statements |
| Beneficiary & Payee | Payees, validation, cooling period, risk signals, delete history |
| Payment Orchestration | Intents, state machine, idempotency, routing, retries, UTRs |
| Payment Rail Adapter Services | Isolated UPI & domestic rail connectors (`IMPS`/`NEFT`/`RTGS`/`DMT`) |
| Cards Service | Issuer-linked refs, controls, token refs, delivery, disputes |
| Bill Payments & Recharge | Dynamic param forms, plans, lifecycle, receipts, status |
| Deposits & Savings | Partner FD/RD refs + non-bank informational savings goals |
| Lending Origination | Catalogue, eligibility, app, docs, lender routing, KFS/APR |
| Loan Servicing & Repayment | Schedules, lender principal/interest, distinct EMIs, foreclosure |
| Mandate Service | Registration, consent, limits, notices, pause/revoke, runs |
| Risk & Fraud | Deterministic rules, velocity, device/payee signals, alerts |
| AML / Compliance Case | Screening/review dispositions, evidence, partner escalation |
| Platform Commercial Subledger | Own fees, invoices, commissions, receivables/payables (not CBS) |
| Reconciliation & Settlement | Matching vs bank/provider files, exceptions, adjustments, close |
| Disputes & Grievance | Complaints, chargebacks, refunds, SLA escalation, evidence |
| Customer Support | Tickets, secure messages, knowledge articles, assignment |
| Notification & Communication | Push/SMS/email/in-app, templates, prefs, delivery callbacks |
| Customer Activity Timeline | Unified CQRS read model w/ source & timestamp provenance |
| Workflow & Scheduler | Temporal/Spring Batch durable orchestration, timers, kill switch |
| Rewards & Benefits | Offers, accrual, redemption, expiry, partner settlement refs |
| Reporting & Analytics | Tenant-safe operational & commercial read models/exports |

## 4. Platform Infrastructure Capabilities (§5.4 — Not Banking Domains)
Config/feature-flag distribution · Service discovery & routing · RabbitMQ 4.2 broker + DLQ · OpenTelemetry/Prometheus/Grafana/Jaeger pipeline · Release/health control · Backup/restore & DR · Retention/archival jobs · SAST/SCA/secret scanning/vault · CI/CD & supply-chain evidence.
