# Failure, Resilience & Recovery Design

**Document ID:** `ARC-RES-001`  
**Phase:** `P09 — Webhooks, events, workflow and provider observability`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Platform Reliability Lead  
**Related PDRs / Requirements:** `PDR-009`, `PDR-013`, `OPS-001`, `OPS-002`, `G6`

---

## 1. Failure-Mode Handling Matrix

| Failure Scenario | Expected Behaviour | Guardrail |
|---|---|---|
| **Timeout *before* provider submit** | Fail safely; customer may retry cleanly | No provider call dispatched; release reservation |
| **Timeout *after* provider submit** | Mark `UNKNOWN` / `PENDING`; schedule bounded status enquiry | **Never** auto-fail or duplicate payment |
| **Duplicate / replayed webhook** | `2xx` ack, no-op via consumer inbox dedup | Zero duplicate side effects |
| **Out-of-order callback** | Ignore stale regression using `state_version` / source timestamp | Authoritative `SUCCESS` never overwritten |
| **RabbitMQ broker outage** | Domain writes commit normally + remain in transactional **outbox** table | Relay publishes on recovery; zero lost events |
| **Single provider outage / 5xx / 429** | Open per-provider circuit breaker & bulkhead; degrade only affected capability | Unrelated providers & services keep serving |
| **Failed catalogue sync** | Preserve last-known-good (LKG) published catalogue; raise stale alert | Freshness disclosed to customers |
| **AI / OCR worker down** | Route document to manual human review queue | Core payment/account/security unaffected |
| **Database failover / corruption** | Restore from verified backup; RPO/RTO set per contracted institution (`P25`) | Periodic restore drills (`P24`/`G6`) |
| **Poison / failing async message** | Bounded exponential backoff w/ jitter → **DLQ** → audited `SUPER_ADMIN` redrive | Never infinite retry storms |

## 2. Mandatory Kill Switches
Every external provider route, automated workflow, retry schedule, AI pipeline, and customer-visible capability must expose an auditable kill switch (`ADM-005`) enabling instant safe disablement without redeploy.
