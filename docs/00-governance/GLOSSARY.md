# Domain & Technical Glossary

**Document ID:** `GOV-GLO-001`  
**Phase:** `P00 — Governance, scope lock and decision control`  
**Baseline date:** 20 December 2026

This glossary establishes one shared vocabulary across product, regulatory, architecture, integration, security, and design documents. Avoid overloading terms across domains (for example, do not conflate *Loan EMI*, *Card EMI*, *Merchant EMI*, and *Recurring Savings*).

---

## 1. Platform, Product & Governance Terms

| Term | Definition |
|---|---|
| **Multi-Institution Platform** | A reusable financial-services software platform that banks, NBFCs, payment partners, and service providers can license, white-label, integrate with, or adopt module by module. It is not itself a bank. |
| **Tenant** | An isolated institutional deployment/configuration boundary (e.g., a bank, NBFC, or demo institution) with its own brand settings, product entitlements, provider connections, quotas, keys, and strict data partitioning. |
| **Institution** | The legal or commercial entity (bank, small finance bank, cooperative bank, NBFC, fintech, issuer, or aggregator) represented by one or more tenants. |
| **White-Label Deployment** | Configuring the platform's visual brand, domain, copy, product entitlements, and provider integrations for a contracting institution while keeping the core platform codebase reusable. |
| **`CUSTOMER`** | One of exactly two human application roles. Represents an end-user accessing banking, payment, card, lending, bill, recharge, savings, activity, consent, and support journeys. |
| **`SUPER_ADMIN`** | The second of exactly two human application roles. Represents authorised platform operators performing customer operations, provider onboarding, API management, payment investigation, reconciliation, risk/compliance review, configuration, and governance under fine-grained policy scopes and dual approvals. |
| **Machine Identity / API Client** | A non-human scoped credential (OAuth client, mTLS cert, signed API client) issued to an institutional partner or internal service. Never represented as a human `CUSTOMER` or `SUPER_ADMIN` account. |
| **Capability Record** | A registry entry gating every customer-visible feature by operating mode, tenant/provider eligibility, regulatory/contractual basis, approvals, API/webhook readiness, consent/step-up requirements, limits, effective dates, kill switch, and fallback behaviour. |
| **Dual Control / Maker-Checker** | A policy requiring two distinct authorised `SUPER_ADMIN` identities (initiator and approver) for sensitive actions such as production activation, secret rotation, tenant suspension, or financial adjustment evidence. Enforced via policy scopes, not new app roles. |
| **Traceability ID** | Stable domain-prefixed requirement identifier (`CUS`, `ADM`, `WEB`, `PRV`, `API`, `PAY`, `ACC`, `CRD`, `LND`, `BIL`, `RISK`, `REC`, `AI`, `SEC`, `OPS`, `DSN`) linking requirements across journeys, screens, APIs, events, services, entities, controls, tests, and phases. |
| **Kill Switch** | An auditable control to immediately disable a feature, provider route, automated workflow, or integration without deploying new code. |
| **Operating Mode** | Runtime activation mode of a capability/integration: `SIMULATED`, `SANDBOX`, `PARTNER_UAT`, or `PRODUCTION`. |
| **Activation Label** | Backlog delivery/dependency classification: `LOCAL-SIMULATION`, `SANDBOX-DEPENDENT`, `CONTRACT-AND-APPROVAL-DEPENDENT`, or `LATER-CAPABILITY`. |

---

## 2. Banking, Payments & Financial Terms

| Term | Definition |
|---|---|
| **CBS (Core Banking System)** | A partner bank's authoritative system of record for deposit accounts, balances, interest, and postings. Our platform displays/caches permitted CBS data with source timestamps and never acts as a bank CBS. |
| **UPI (Unified Payments Interface)** | India's instant real-time payment rail operated by NPCI. Access requires authorised PSP/sponsor bank relationships (e.g., TPAP via sponsor bank, merchant acceptance via acquiring bank). |
| **VPA (Virtual Payment Address)** | A UPI identifier (e.g., `name@psp`) mapped to an underlying bank account by an authorised PSP bank. |
| **PSP Bank / Sponsor Bank** | A regulated bank participating in UPI that sponsors and governs TPAP/application access and API usage under NPCI rules. |
| **TPAP (Third-Party Application Provider)** | An entity offering a UPI-facing app through an authorised sponsor PSP bank under NPCI onboarding rules. |
| **IMPS / NEFT / RTGS** | Authorised Indian domestic bank transfer rails (Immediate Payment Service, National Electronic Funds Transfer, Real-Time Gross Settlement), usable only via authorised bank/rail partner integrations. |
| **DMT (Domestic Money Transfer)** | Regulated domestic remittance service governed by RBI Domestic Money Transfer Directions, 2026 (where applicable). |
| **UTR (Unique Transaction Reference)** | Authoritative bank/network reference identifier used to track, investigate, and reconcile a transfer or payment. |
| **Payment Intent** | Our platform's durable record representing a customer's authorised request to move money, including idempotency key, amount/currency, rail/provider route, masked references, state history, and timestamps. |
| **Payment Attempt** | An individual submission attempt tied to a `PaymentIntent`, preserving provider request reference, raw response status, mapped internal status, timing, and error taxonomy. |
| **Idempotency Key** | A client/command-unique key ensuring repeated retries of the same logical financial request cannot execute duplicate money movement. |
| **`UNKNOWN` State** | Mandatory payment/fulfilment state when a timeout or ambiguous failure occurs *after* submission to a provider. Never auto-mapped to `FAILED` or `SUCCESS` without authoritative status enquiry or reconciliation. |
| **Refund / Reversal** | Distinct post-transaction financial lifecycles returning funds or unwinding a payment. Always recorded as linked new lifecycles — never by deleting or mutating the original transaction. |
| **E-Mandate / UPI AutoPay** | Customer-authorised recurring debit instruction with registration, consent, limits, pre/post notifications, pause/revoke, execution history, and dispute handling (aligned to RBI E-mandate Framework, 2026). |
| **PA / PG (Payment Aggregator / Payment Gateway)** | Payment collection/processing roles; PA is a regulated authorisation category under RBI Payment Aggregator Master Direction (updated Nov 2026). |
| **BBPS / BBPOU / Agent Institution** | Bharat Bill Payment System (NBBL as authorised Payment System Provider). Bill payment participation occurs only through authorised BBPOU/Agent Institution relationships under RBI BBPS Directions, 2024. |
| **NBFC (Non-Banking Financial Company)** | Regulated lending institution (distinct from a deposit-taking bank). Underwrites, sanctions, and owns loan balances and APR/KFS terms. |
| **RE / LSP (Regulated Entity / Lending Service Provider)** | Under RBI Digital Lending Directions, 2025, the regulated lender (RE) performs underwriting/sanction/disbursal; a technology vendor/LSP operates strictly under a documented RE-LSP contract and disclosure rules. |
| **KFS / APR** | Key Fact Statement and Annual Percentage Rate — mandatory lender-issued borrower disclosures presented before loan acceptance where required. |
| **Loan EMI / Card EMI / Merchant EMI / Recurring Savings** | Four **distinct** domain models that must never be merged into a single generic EMI object: (1) amortised lender loan instalment, (2) issuer card balance conversion instalment, (3) merchant-financed instalment, and (4) non-debt recurring deposit/savings goal. |
| **NOC (No Objection Certificate)** | Lender-issued document confirming full closure of a loan account. |
| **FD / RD** | Fixed Deposit and Recurring Deposit products owned and booked by partner banks. Non-bank *savings goals* are informational tools, not FD/RD deposits. |
| **PPI (Prepaid Payment Instrument)** | Stored-value wallet/instrument regulated under RBI PPI Directions (relevant only if a PPI issuer relationship is in scope). |
| **AA (Account Aggregator) / FIP / FIU** | Consent-based financial-information sharing framework (Financial Information Provider / Financial Information User). Used for data sharing with consent — not payment initiation. |
| **CIC (Credit Information Company)** | Authorised credit bureau supplying credit scores/reports strictly with valid legal purpose and explicit customer consent. |
| **PCI DSS v4.0.1** | Payment Card Industry Data Security Standard governing storage, processing, and transmission of cardholder data; scope minimised via issuer/processor-hosted flows and network tokenisation. |
| **Platform Commercial Subledger** | Separate accounting record strictly for our platform's own licence fees, invoices, commissions, receivables, and payables — never a replacement for partner CBS ledgers. |
| **Reconciliation & Settlement** | Independent verification matching platform records against authoritative bank/provider/processor files or APIs to detect unmatched, duplicate, delayed, or contradictory items, and manage settlement batches and authorised adjustment evidence. |
| **Chargeback / Dispute / Grievance** | Formal customer or issuer challenge/complaint lifecycle with attached evidence, reason codes, SLA tracking, escalation, and regulator/partner timelines. |

---

## 3. KYC, Privacy, Security & Compliance Terms

| Term | Definition |
|---|---|
| **KYC / Re-KYC / CKYCR** | Know Your Customer verification, periodic refresh, and Central KYC Registry processes. Outcomes belong to the authorised regulated entity/verification source; our app assists collection and OCR. |
| **Offline e-KYC (UIDAI)** | Voluntary, user-shared, digitally signed Aadhaar XML with privacy-preserving reference ID; availability does not imply broad permission to use every Aadhaar authentication mode. |
| **DPDP Rules, 2025** | India's Digital Personal Data Protection Rules notified by MeitY governing notices, purpose-specific consent, retention, deletion, data-subject requests, and phased enforcement timelines. |
| **Data Classification** | Five-tier sensitivity scale: `Public`, `Internal`, `Confidential`, `Restricted Personal/Financial`, and `Secret/Cryptographic`. |
| **Redaction vs. Masking** | *Masking* hides partial identifiers in UI/logs (e.g., `XXXX1234`). *Redaction* strips sensitive fields (OTPs, PINs, CVV, tokens, private keys) completely at the schema level before logging or diagnostic storage. |
| **FAPI 2.0** | High-security OAuth 2.0 / OpenID Connect profile for financial APIs, adopted where counterparties support or require it. |
| **mTLS (Mutual TLS)** | Bidirectional TLS certificate authentication for service-to-service or partner API channels. |
| **SSRF (Server-Side Request Forgery)** | Security threat where attacker-supplied URLs force outbound adapters/consoles to call internal/unapproved hosts; mitigated via strict allowlists, DNS/IP checks, and egress controls. |
| **OWASP API Security Top 10** | Baseline API threat-model checklist (BOLA, broken auth, property-level auth, resource consumption, BFLA, business-flow abuse, SSRF, misconfiguration, inventory, unsafe API consumption). |
| **CERT-In** | Indian Computer Emergency Response Team; source of cyber incident reporting, log preservation, and escalation obligations where applicable. |
| **Immutable Audit Event** | Append-only evidence record capturing actor, role/scope, tenant, action, resource, timestamp (UTC), reason, approval reference, and correlation ID. |

---

## 4. Provider Ecosystem, API & Integration Terms

| Term | Definition |
|---|---|
| **Provider** | An external institution, network participant, aggregator, utility, telco, lender, issuer, bureau, or vendor supplying APIs/files/events to the platform (or receiving inbound platform services). |
| **Outbound Integration** | Our platform calls a provider's API, SFTP/MQ endpoint, or consumes its events/files. |
| **Inbound Integration** | An authorised institutional client calls APIs exposed by our Partner API Gateway or subscribes to our webhooks/events. |
| **Provider States (4 Separate Axes)** | Never compressed into one `ACTIVE` flag: (1) *Business Relationship* (`PROSPECT` → `TERMINATED`), (2) *Technical Integration* (`NOT_CONFIGURED` → `RETIRED`), (3) *Production Authorisation* (`NOT_REQUESTED` → `REVOKED`), (4) *Environment Status* (independent health per `SIMULATED`/`SANDBOX`/`UAT`/`PRODUCTION`). |
| **Provider Adapter** | Isolated runtime component translating between a provider's protocol/auth/schema/error semantics and our platform's internal canonical model. |
| **Canonical Data Model** | Platform-standard internal schema (e.g., `PaymentIntent`, `Biller`, `RechargePlan`, `AccountReference`) carrying `providerId`, `tenantId`, `environment`, `providerReference`, `sourceTimestamp`, `receivedTimestamp`, `schemaVersion`, `rawStatus`, `normalisedStatus`, `mappingVersion`, and freshness metadata without flattening meaningful provider differences. |
| **Catalogue Layers (3-Tier)** | (1) *Raw Provider Catalogue* (immutable source evidence), (2) *Normalised Internal Catalogue* (validated/deduplicated/mapped), (3) *Customer-Published Catalogue* (approved visibility, effective dates, freshness disclosed). |
| **Stale Catalogue** | A published product/plan catalogue whose last successful sync exceeds freshness policy; preserved as last-known-good while alerting operators and disclosing freshness to customers. |
| **Schema-Driven Biller Form** | Dynamic customer-input form rendered from provider/biller parameter definitions (label, type, validation, required flag, masking, helper text) rather than hardcoded per biller. |
| **OpenAPI 3.2.1 / AsyncAPI 3.0** | Machine-readable interface specifications for HTTP APIs and event-driven/webhook contracts, respectively. |
| **Webhook & Replay Protection** | Inbound asynchronous callback verified via cryptographic signature, timestamp tolerance window, and event-ID deduplication so replayed/duplicate callbacks cannot re-trigger side effects. |
| **Contract Test** | Automated verification proving a provider adapter or API endpoint conforms to its declared schema, error taxonomy, status mapping, and negative/timeout expectations. |

---

## 5. Architecture, Messaging & AI Terms

| Term | Definition |
|---|---|
| **Bounded Context (DDD)** | Explicit domain boundary owning its ubiquitous language, business invariants, APIs, events, and database schema. |
| **BFF (Backend for Frontend)** | Surface-specific API composition layer (`Customer BFF`, `Admin BFF`) shaping responses for clients without owning core financial truth. |
| **Transactional Outbox** | Pattern writing business state and an event record in the same local database transaction so a relay publishes reliably even if the broker is temporarily unavailable. |
| **Consumer Inbox / Deduplication** | Table/store tracking processed event IDs per consumer so redelivered events produce at-most-once state-changing side effects. |
| **Saga Orchestration** | Coordination of multi-service workflows with explicit compensating actions (acknowledging that submitted bank transfers cannot be undone via DB rollback). |
| **CQRS / Read Model** | Separation of write-side owning services from query-optimised projections (e.g., Customer Activity Timeline, Super Admin control-room dashboards). |
| **DLQ (Dead-Letter Queue)** | Holding queue for messages exhausting bounded retries; inspected and redriven only via permission-controlled, audited operations. |
| **Circuit Breaker / Bulkhead** | Resilience patterns isolating failing or slow providers so one degraded integration cannot cascade across unrelated services. |
| **Correlation / Trace ID** | End-to-end identifier propagated across gateway, BFF, domain services, events, adapters, and webhooks for OpenTelemetry observability. |
| **Document Lineage** | Traceable chain linking original document hash, malware/type validation result, OCR/model name & version, field confidence scores, customer/admin corrections, and reviewer evidence. |
| **RAG (Support Knowledge Retrieval)** | Retrieval-augmented search over approved help/policy content only; must cite sources and must not fabricate policy or regulatory answers. |

---

## 6. Experience, Design System & Asset Terms

| Term | Definition |
|---|---|
| **Design Token** | Semantically named design variable (`Color / Brand / Primary / 700`, `Type / Mobile / Amount / Large`) mapped consistently across Figma, CSS, and Dart rather than hardcoded hex/pixel values. |
| **Progressive Disclosure** | UX pattern keeping primary navigation and Home focused on immediate tasks while placing secondary products and deep configuration in structured sub-pages. |
| **Tabular Numerals** | Fixed-width numeric glyph alignment so amounts, balances, dates, and rates align vertically in financial tables and statements. |
| **Screen-State Matrix** | Required variant matrix per designed screen: default, loading, empty, error, offline, pending, unknown, success, disabled, permission denied, expired, unsupported, access denied, high contrast, and reduced motion. |
| **WCAG 2.2 AA** | W3C Web Content Accessibility Guidelines target covering contrast, focus visibility, target size, keyboard operability, semantic markup, and error identification. |
| **Brand Territory** | Coherent visual direction explored during P02 (Editorial Finance, Contemporary Institutional, or Modern Utility) evaluated via scorecard before logo/UI production. |
| **Trade Dress** | Distinctive overall visual appearance of another product (e.g., Slice); must never be copied. |
