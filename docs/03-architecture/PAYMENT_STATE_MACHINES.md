# Payment & Fulfilment State Machines

**Document ID:** `ARC-PSM-001`  
**Phase:** `P09` / `P13` (Architecture & Payment Core)  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Payments & Architecture Lead  
**Related PDRs / Requirements:** `PDR-013`, `PAY-001`–`PAY-006`, `BIL-002`–`BIL-003`

---

## 1. Core Payment State Machine

```mermaid
stateDiagram-v2
    [*] --> CREATED
    CREATED --> VALIDATED
    CREATED --> FAILED
    VALIDATED --> AUTHORISED
    VALIDATED --> FAILED
    AUTHORISED --> SUBMITTED
    AUTHORISED --> EXPIRED
    SUBMITTED --> PENDING
    SUBMITTED --> UNKNOWN
    SUBMITTED --> SUCCESS
    SUBMITTED --> FAILED
    PENDING --> SUCCESS
    PENDING --> FAILED
    PENDING --> UNKNOWN
    UNKNOWN --> SUCCESS
    UNKNOWN --> FAILED
    UNKNOWN --> MANUAL_REVIEW
    MANUAL_REVIEW --> SUCCESS
    MANUAL_REVIEW --> FAILED
    SUCCESS --> REVERSAL_PENDING
    SUCCESS --> REFUND_PENDING
    SUCCESS --> DISPUTED
    REVERSAL_PENDING --> REVERSED
    REFUND_PENDING --> REFUNDED
```

## 2. Hard Transition Invariants
1. **Idempotency key** unique per `(tenant_id, customer_id, idempotency_key)` prevents duplicate submission.
2. **HTTP `200` ack != `SUCCESS`** — moves to `SUBMITTED`/`PENDING` until authoritative confirmation.
3. **Post-submit timeout → `UNKNOWN` (never auto-`FAILED`)** — never auto-create a second payment.
4. **Refund / reversal** creates a **separate linked lifecycle**; original payment record is immutable.
5. **Preserve both** `rawStatus` (provider string) and `normalisedStatus` (internal enum) with `mappingVersion`.
6. **Decimal-safe money only** (integer minor units or `DECIMAL(19,4)` + explicit ISO currency `INR`); zero floats/doubles.
7. Status enquiry runs strictly within provider/NPCI quota policies (`REG-011`).
