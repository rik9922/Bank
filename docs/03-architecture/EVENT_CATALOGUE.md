# Domain Event Catalogue (RabbitMQ 4.2 + Outbox/Inbox)

**Document ID:** `ARC-EVT-001`  
**Phase:** `P09 — Webhooks, events, workflow and provider observability`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(machine contract: [platform-events-v1.yaml](../../contracts/asyncapi/platform-events-v1.yaml))*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Architecture & Messaging Lead  
**Related PDRs / Requirements:** `PDR-003`, `PDR-009`, `PDR-013`, `OPS-001`

---

## 1. Standard Event Envelope
Every event carries: `event_id` (UUID, inbox dedup key), `event_type`, `schema_version`, `tenant_id`, `environment` (`SIMULATED`/`SANDBOX`/`PARTNER_UAT`/`PRODUCTION`), `correlation_id`, `causation_id`, `occurred_at_utc`, `source_service`, and redacted `payload`.

## 2. Core Events

| Event Name | Producer | Primary Consumers | Idempotency Key |
|---|---|---|---|
| `identity.consent.recorded.v1` | `customer-profile-consent` | `audit-evidence`, `notifications-activity` | `event_id` |
| `provider.state.changed.v1` | `partner-registry` | `product-capability`, `audit-evidence`, `reporting` | `event_id` |
| `webhook.provider.normalized.v1` | `webhook-gateway` | `payments`, `bills-recharge`, `cards`, `mandates` | `(provider_id, provider_event_id)` |
| `catalogue.sync.completed.v1` | `product-catalogue` | `notifications-activity`, `reporting` | `sync_run_id` |
| `payment.state.changed.v1` | `payments` | `reconciliation`, `notifications-activity`, `reporting` | `(payment_id, state_version)` |
| `payment.refund.updated.v1` | `payments` | `reconciliation`, `disputes-support`, `notifications-activity` | `(refund_id, state_version)` |
| `kyc.case.updated.v1` | `onboarding-kyc` | `risk-compliance`, `notifications-activity`, `audit-evidence` | `(kyc_case_id, state_version)` |
| `lending.application.updated.v1` | `lending-origination` | `notifications-activity`, `reporting` | `(app_id, state_version)` |
| `recon.exception.detected.v1` | `reconciliation` | `disputes-support`, `notifications-activity`, `reporting` | `recon_item_id` |
| `dispute.sla.escalated.v1` | `disputes-support` | `notifications-activity`, `reporting` | `(dispute_id, escalation_level)` |

*Add Apache Kafka only in `Stage G` when measured replay/retention/fan-out throughput justifies operating two brokers (`ASM-004`).*
