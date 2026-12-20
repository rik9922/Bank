# Canonical Data Models Specification

**Document ID:** `INT-CDM-001`  
**Phase:** `P08 — API management, adapter runtime and canonical mapping`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Architecture & Integrations Lead  
**Related PDRs / Requirements:** `PDR-006`, `PDR-013`, `API-003`, `BIL-001`

---

## 1. Common Provenance Header (Embedded in Every Canonical Object)
```json
{
  "providerId": "sim-bank-alpha",
  "tenantId": "tenant_sim_demo_in",
  "environment": "SIMULATED",
  "providerReference": "ext_ref_123",
  "sourceTimestamp": "2026-12-20T12:00:00Z",
  "receivedTimestamp": "2026-12-20T12:00:01Z",
  "schemaVersion": "1.0.0",
  "mappingVersion": "alpha-v1",
  "rawStatus": "PROC",
  "normalisedStatus": "PENDING",
  "freshness": "FRESH"
}
```

## 2. Core Canonical Entities
| Model | Key Fields (Beyond Common Header) | Invariant |
|---|---|---|
| `CustomerReference` | `customerId`, `partnerCustomerRef`, `maskedContact`, `kycState` | Outcome owned by regulated entity |
| `AccountReference` | `accountRef`, `maskedNumber`, `ifsc`, `currency`, `availableBalanceMinor`, `ledgerBalanceMinor` | Balance requires `sourceTimestamp` |
| `PaymentIntent` | `paymentId`, `idempotencyKey`, `rail`, `amountMinor`, `currency`, `utr`, `stateVersion` | Minor units string; `UNKNOWN` preserved |
| `Biller` | `billerId`, `category`, `parameterSchemas[]`, `fetchSupported`, `bbpsParticipantFlag` | Drives dynamic UI forms |
| `RechargePlan` | `providerPlanId`, `operator`, `circle`, `priceMinor`, `validityDays`, `dataBenefit`, `effectiveFrom/To`, `published` | Preserves raw plan provenance |
| `LoanApplication` | `applicationId`, `lenderId`, `requestedMinor`, `kfsAcceptedAtUtc`, `aprBps`, `decisionRef` | Lender owns sanction & KFS/APR |
| `Mandate` | `mandateId`, `maxAmountMinor`, `frequency`, `consentId`, `status` | Pause/revoke tracked immutably |
| `ProviderCapability` | `capabilityKey`, `operatingMode`, `supported`, `contractRef`, `approvalRef`, `killSwitchEnabled` | Never auto-enable `PRODUCTION` |

**Distinct repayment types (never merged):** `LOAN_EMI`, `CARD_EMI`, `MERCHANT_EMI`, `RECURRING_SAVINGS`.
