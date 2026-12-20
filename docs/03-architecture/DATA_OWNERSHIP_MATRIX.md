# Data Ownership & Authority Matrix

**Document ID:** `ARC-DAT-001`  
**Phase:** `P05`–`P06` (Architecture baseline)  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Architecture & Data Lead  
**Related PDRs / Requirements:** `PDR-003`, `PDR-006`, `PDR-007`, `PDR-013`, [01-schemas.sql](../../platform/postgres/init/01-schemas.sql)

---

## 1. Strict Single-Writer Ownership Table

**Rule (`PDR-003`):** Every table/entity belongs to **exactly one** schema/service. Cross-service reads occur through APIs or event-fed read models — **never** direct cross-schema SQL writes.

| Schema (`01-schemas.sql`) | Owning Domain Service | Core Owned Entities | External Source-of-Truth? |
|---|---|---|---|
| `identity_access` | Identity & Access | `UserIdentity`, `Session`, `Device`, `MachineClient` | No (backed by Keycloak) |
| `tenant_config` | Tenant & Brand Config | `Tenant`, `Institution`, `Brand` | No |
| `product_capability` | Product / Capability Config | `ProductCapability`, `FeatureFlag`, `PolicyVersion` | No (gated by contract evidence) |
| `customer_profile_consent` | Customer Profile & Consent | `Customer`, `CustomerProfile`, `Consent` | Bank-owned fields require partner approval |
| `audit_evidence` | Audit & Compliance Evidence | `AuditEvent`, `AdminApproval`, `RetentionPolicy`, `Incident` | Append-only immutable |
| `partner_registry` | Partner Registry & Onboarding | `Partner`, `Provider`, `ProviderAgreement`, `PartnerContact`, `ProviderCapability` | No |
| `api_catalogue` | API Catalogue & Schema Registry | `APIProduct`, `APIResource`, `APIOperation`, `APISchemaVersion` | Imported from partner specs |
| `integration_config` | Integration Config & Secrets Meta | `Integration`, `Environment`, `EndpointConfig`, `CredentialReference`, `Certificate` | Raw secrets live in external vault |
| `canonical_mapping` | Canonical Mapping & Tests | `MappingProfile`, `ContractTest`, `TestEvidence` | No |
| `webhook_gateway` | Webhook & Event Gateway | `WebhookEndpoint`, `WebhookSubscription`, `WebhookDelivery`, `ProviderEvent` | Inbound raw provenance |
| `product_catalogue` | Product Catalogue & Sync | `Operator`, `TelecomCircle`, `RechargePlan`, `PlanVersion`, `Biller`, `CatalogueSyncRun` | Raw layer = provider provenance |
| `onboarding_kyc` | Onboarding & KYC | `KycCase`, `VerificationResult` | **Outcome owned by regulated entity** |
| `document_ai` | Document Mgmt & AI Worker | `Document`, `ExtractedField` | Assistive only; human review required |
| `accounts` | Account & Statement | `ExternalAccountReference`, `AccountSnapshot`, `Statement` | **Balances owned by partner bank CBS** |
| `beneficiaries` | Beneficiary & Payee | `Beneficiary` | Bank cooling rules govern activation |
| `payments` | Payment Orchestration & Rails | `PaymentIntent`, `PaymentAttempt`, `PaymentEvent`, `ProviderTransactionReference`, `Refund`, `Reversal` | **Finality owned by PSP/NPCI/bank** |
| `cards` | Cards Service | `CardReference`, `CardControl`, `CardTokenReference`, `CardDispute` | **PAN/auth/ledger owned by issuer** |
| `bills_recharge` | Bill Payments & Recharge | `RechargeOrder`, `BillPayment` | **Fulfilment owned by provider/BBPOU** |
| `deposits_savings` | Deposits & Savings | `DepositReference`, `SavingsGoal` | FD/RD = bank; Goals = informational |
| `lending_origination` | Lending Origination | `LoanProduct`, `LoanApplication`, `KFS`, `LenderDecisionReference` | **Decision/APR/KFS owned by lender** |
| `loan_servicing` | Loan Servicing & Repayment | `LoanAccountReference`, `RepaymentSchedule`, `EMIInstallment`, `Repayment`, `ForeclosureRequest` | **Principal/interest owned by lender** |
| `mandates` | Mandate Service | `Mandate` | Partner/network registered |
| `risk_compliance` | Risk, Fraud & Compliance | `RiskAlert`, `FraudCase`, `ComplianceCase` | Deterministic + human disposition |
| `platform_subledger` | Platform Commercial Subledger | `PlatformFee`, `CommissionAgreement`, `Invoice`, `Receivable`, `Payable` | **Our commercial records ONLY (not CBS)** |
| `reconciliation` | Reconciliation & Settlement | `SettlementBatch`, `ReconciliationRun`, `ReconciliationItem`, `AdjustmentEvidence` | Matches internal vs external evidence |
| `disputes_support` | Disputes & Support | `DisputeCase`, `SupportCase` | Tracks SLA & evidence |
| `notifications_activity` | Notifications & Activity | `Notification`, `ActivityEvent` (read model) | Derived projection |
| `workflow` | Workflow & Scheduler | `WorkflowInstance` (state ref) | Orchestration only; domain owns money |
| `reporting` | Reporting & Analytics | Tenant-safe aggregates | Derived projection |
