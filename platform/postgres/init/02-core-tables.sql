-- P06–P19 Core Domain Tables (SIMULATED local baseline — synthetic data only)
-- Enforces critical invariants at the DATABASE layer as defence-in-depth alongside Java domain rules:
--   * Exactly two human app roles: CUSTOMER, SUPER_ADMIN (PDR-004)
--   * Unique (tenant_id, customer_id, idempotency_key) prevents duplicate payments (PDR-013)
--   * Dual control CHECK (initiator_id <> approver_id) on approvals & adjustments
--   * Decimal-safe integer minor units (BIGINT amount_minor > 0), zero floats
--   * Separate transactional outbox & consumer inbox tables (PDR-013 / OPS-001)
--   * Distinct LOAN_EMI enforcement on loan_applications (PDR-006 / LND-003)

CREATE TABLE IF NOT EXISTS identity_access.identities (
    subject_id       TEXT PRIMARY KEY,
    tenant_id        TEXT NOT NULL,
    actor_type       TEXT NOT NULL CHECK (actor_type IN ('HUMAN', 'MACHINE_CLIENT')),
    role             TEXT CHECK (role IN ('CUSTOMER', 'SUPER_ADMIN')),
    environment      TEXT NOT NULL CHECK (environment IN ('SIMULATED', 'SANDBOX', 'PARTNER_UAT', 'PRODUCTION')),
    created_at_utc   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK ((actor_type = 'HUMAN' AND role IS NOT NULL) OR (actor_type = 'MACHINE_CLIENT' AND role IS NULL))
);

CREATE TABLE IF NOT EXISTS customer_profile_consent.consent_receipts (
    consent_id       TEXT PRIMARY KEY,
    tenant_id        TEXT NOT NULL,
    subject_id       TEXT NOT NULL,
    purpose          TEXT NOT NULL,
    notice_version   TEXT NOT NULL,
    granted          BOOLEAN NOT NULL,
    recorded_at_utc  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS audit_evidence.audit_events (
    audit_id         TEXT PRIMARY KEY,
    tenant_id        TEXT NOT NULL,
    actor_id         TEXT NOT NULL,
    actor_type       TEXT NOT NULL,
    role             TEXT CHECK (role IS NULL OR role IN ('CUSTOMER', 'SUPER_ADMIN')),
    action           TEXT NOT NULL,
    resource_type    TEXT NOT NULL,
    resource_id      TEXT NOT NULL,
    reason_code      TEXT,
    approval_id      TEXT,
    correlation_id   TEXT,
    environment      TEXT NOT NULL,
    metadata_redacted JSONB NOT NULL DEFAULT '{}'::jsonb,
    timestamp_utc    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS audit_evidence.admin_approvals (
    approval_id      TEXT PRIMARY KEY,
    tenant_id        TEXT NOT NULL,
    action           TEXT NOT NULL,
    resource_id      TEXT NOT NULL,
    initiator_id     TEXT NOT NULL,
    approver_id      TEXT NOT NULL,
    reason_code      TEXT NOT NULL,
    decided_at_utc   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (initiator_id <> approver_id)
);

CREATE TABLE IF NOT EXISTS partner_registry.providers (
    provider_id            TEXT NOT NULL,
    tenant_id              TEXT NOT NULL,
    category               TEXT NOT NULL,
    business_status        TEXT NOT NULL CHECK (business_status IN ('PROSPECT','DUE_DILIGENCE','CONTRACT_REVIEW','APPROVED','SUSPENDED','TERMINATED')),
    technical_status       TEXT NOT NULL CHECK (technical_status IN ('NOT_CONFIGURED','DOCUMENTED','CONFIGURING','SANDBOX','TESTING','UAT','READY','DEGRADED','RETIRED')),
    production_auth_status TEXT NOT NULL CHECK (production_auth_status IN ('NOT_REQUESTED','PENDING','APPROVED','ACTIVE','PAUSED','REVOKED')),
    simulated_health       TEXT NOT NULL CHECK (simulated_health IN ('HEALTHY','DEGRADED','DOWN','UNKNOWN')),
    updated_at_utc         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (tenant_id, provider_id)
);

CREATE TABLE IF NOT EXISTS product_catalogue.recharge_plans (
    tenant_id        TEXT NOT NULL,
    provider_id      TEXT NOT NULL,
    provider_plan_id TEXT NOT NULL,
    operator         TEXT NOT NULL,
    circle           TEXT NOT NULL,
    price_minor      BIGINT NOT NULL CHECK (price_minor > 0),
    validity_days    INT NOT NULL CHECK (validity_days > 0),
    source_version   TEXT NOT NULL,
    published        BOOLEAN NOT NULL DEFAULT FALSE,
    fetched_at_utc   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (tenant_id, provider_id, provider_plan_id)
);

CREATE TABLE IF NOT EXISTS payments.payment_intents (
    payment_id                TEXT PRIMARY KEY,
    tenant_id                 TEXT NOT NULL,
    customer_id               TEXT NOT NULL,
    idempotency_key           TEXT NOT NULL,
    provider_id               TEXT NOT NULL,
    amount_minor              BIGINT NOT NULL CHECK (amount_minor > 0),
    currency                  TEXT NOT NULL CHECK (currency = 'INR'),
    status                    TEXT NOT NULL CHECK (status IN (
        'CREATED','VALIDATED','AUTHORISED','SUBMITTED','PENDING','UNKNOWN','SUCCESS',
        'FAILED','REVERSAL_PENDING','REVERSED','REFUND_PENDING','REFUNDED','DISPUTED',
        'EXPIRED','MANUAL_REVIEW'
    )),
    raw_provider_status       TEXT,
    mapping_version           TEXT NOT NULL,
    state_version             INT NOT NULL CHECK (state_version >= 1),
    utr_ref                   TEXT,
    linked_original_payment_id TEXT REFERENCES payments.payment_intents(payment_id),
    updated_at_utc            TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, customer_id, idempotency_key)
);

CREATE TABLE IF NOT EXISTS payments.outbox_events (
    event_id         TEXT PRIMARY KEY,
    tenant_id        TEXT NOT NULL,
    event_type       TEXT NOT NULL,
    payload          JSONB NOT NULL,
    published_at_utc TIMESTAMPTZ,
    created_at_utc   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS payments.inbox_events (
    provider_id       TEXT NOT NULL,
    provider_event_id TEXT NOT NULL,
    processed_at_utc  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (provider_id, provider_event_id)
);

CREATE TABLE IF NOT EXISTS reconciliation.adjustment_evidence (
    adjustment_id    TEXT PRIMARY KEY,
    tenant_id        TEXT NOT NULL,
    reference_id     TEXT NOT NULL,
    initiator_id     TEXT NOT NULL,
    approver_id      TEXT NOT NULL,
    reason_code      TEXT NOT NULL,
    note             TEXT,
    approved_at_utc  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (initiator_id <> approver_id)
);

CREATE TABLE IF NOT EXISTS platform_subledger.journal_entries (
    journal_id       TEXT PRIMARY KEY,
    tenant_id        TEXT NOT NULL,
    description      TEXT NOT NULL,
    posted_at_utc    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS platform_subledger.journal_lines (
    line_id          TEXT PRIMARY KEY,
    journal_id       TEXT NOT NULL REFERENCES platform_subledger.journal_entries(journal_id),
    account_code     TEXT NOT NULL,
    direction        TEXT NOT NULL CHECK (direction IN ('DEBIT','CREDIT')),
    amount_minor     BIGINT NOT NULL CHECK (amount_minor > 0),
    currency         TEXT NOT NULL CHECK (currency = 'INR')
);

CREATE TABLE IF NOT EXISTS lending_origination.loan_applications (
    application_id      TEXT PRIMARY KEY,
    tenant_id           TEXT NOT NULL,
    customer_id         TEXT NOT NULL,
    lender_provider_id  TEXT NOT NULL,
    requested_minor     BIGINT NOT NULL CHECK (requested_minor > 0),
    currency            TEXT NOT NULL CHECK (currency = 'INR'),
    apr_bps             INT,
    kfs_document_hash   TEXT,
    kfs_accepted_at_utc TIMESTAMPTZ,
    lender_decision_ref TEXT,
    repayment_model     TEXT NOT NULL CHECK (repayment_model = 'LOAN_EMI'),
    status              TEXT NOT NULL CHECK (status IN (
        'DRAFT','SUBMITTED_TO_LENDER','KFS_ISSUED','ACCEPTED_BY_BORROWER',
        'SANCTIONED_BY_LENDER','REJECTED_BY_LENDER','DISBURSED'
    ))
);

CREATE TABLE IF NOT EXISTS mandates.mandates (
    mandate_id       TEXT PRIMARY KEY,
    tenant_id        TEXT NOT NULL,
    customer_id      TEXT NOT NULL,
    consent_id       TEXT NOT NULL,
    max_amount_minor BIGINT NOT NULL CHECK (max_amount_minor > 0),
    currency         TEXT NOT NULL CHECK (currency = 'INR'),
    status           TEXT NOT NULL CHECK (status IN ('ACTIVE','PAUSED','REVOKED')),
    updated_at_utc   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- P15 Cards (masked/tokenised issuer refs ONLY — ZERO PAN/CVV/PIN columns!)
CREATE TABLE IF NOT EXISTS cards.card_references (
    card_ref            TEXT PRIMARY KEY,
    tenant_id           TEXT NOT NULL,
    customer_id         TEXT NOT NULL,
    issuer_provider_id  TEXT NOT NULL,
    masked_last4        TEXT NOT NULL CHECK (masked_last4 ~ '^[0-9]{4}$'),
    token_ref           TEXT NOT NULL,
    state               TEXT NOT NULL CHECK (state IN ('ACTIVE','FROZEN','FREEZE_UNKNOWN','REPLACED','CLOSED')),
    online_enabled      BOOLEAN NOT NULL DEFAULT FALSE,
    international_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    channel_limit_minor BIGINT NOT NULL CHECK (channel_limit_minor >= 0),
    updated_at_utc      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- P18 Deterministic Risk Alerts (explainable rule version + reason code; zero autonomous AI blocks)
CREATE TABLE IF NOT EXISTS risk_compliance.risk_alerts (
    alert_id         TEXT PRIMARY KEY,
    tenant_id        TEXT NOT NULL,
    subject_id       TEXT NOT NULL,
    rule_id          TEXT NOT NULL,
    rule_version     TEXT NOT NULL,
    reason_code      TEXT NOT NULL,
    decision         TEXT NOT NULL CHECK (decision IN ('ALLOW','STEP_UP','MANUAL_REVIEW')),
    disposition      TEXT CHECK (disposition IS NULL OR disposition IN ('CLEARED_BY_HUMAN','ESCALATED','CONFIRMED_RISK')),
    created_at_utc   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- P17 Deposits & Savings Goals (partner-held funds ONLY; platform_holds_funds MUST be FALSE per PDR-002)
CREATE TABLE IF NOT EXISTS deposits_savings.savings_goals (
    goal_id              TEXT PRIMARY KEY,
    tenant_id            TEXT NOT NULL,
    customer_id          TEXT NOT NULL,
    provider_id          TEXT NOT NULL,
    title                TEXT NOT NULL,
    target_minor         BIGINT NOT NULL CHECK (target_minor > 0),
    contributed_minor    BIGINT NOT NULL CHECK (contributed_minor >= 0),
    currency             TEXT NOT NULL CHECK (currency = 'INR'),
    status               TEXT NOT NULL CHECK (status IN ('ACTIVE','PAUSED','ACHIEVED','CLOSED')),
    platform_holds_funds BOOLEAN NOT NULL CHECK (platform_holds_funds = FALSE),
    source_timestamp_utc TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS deposits_savings.deposit_references (
    deposit_ref                 TEXT PRIMARY KEY,
    tenant_id                   TEXT NOT NULL,
    customer_id                 TEXT NOT NULL,
    issuer_provider_id          TEXT NOT NULL,
    deposit_type                TEXT NOT NULL CHECK (deposit_type IN ('FD','RD','PARTNER_SAVINGS')),
    principal_minor             BIGINT NOT NULL CHECK (principal_minor > 0),
    currency                    TEXT NOT NULL CHECK (currency = 'INR'),
    interest_rate_bps           INT NOT NULL CHECK (interest_rate_bps BETWEEN 1 AND 3000),
    tenure_days                 INT NOT NULL CHECK (tenure_days > 0),
    platform_holds_funds        BOOLEAN NOT NULL CHECK (platform_holds_funds = FALSE),
    early_withdrawal_disclosure TEXT NOT NULL CHECK (length(trim(early_withdrawal_disclosure)) > 0),
    operating_mode              TEXT NOT NULL CHECK (operating_mode IN ('SIMULATED','SANDBOX','PARTNER_UAT','PRODUCTION')),
    source_timestamp_utc        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- P09 Webhook Gateway Deliveries (inbox dedup + size cap + disposition audit)
CREATE TABLE IF NOT EXISTS webhook_gateway.webhook_deliveries (
    provider_id         TEXT NOT NULL,
    event_id            TEXT NOT NULL,
    resource_id         TEXT NOT NULL,
    state_version       INT NOT NULL CHECK (state_version >= 1),
    payload_bytes       INT NOT NULL CHECK (payload_bytes > 0 AND payload_bytes <= 262144),
    disposition         TEXT NOT NULL CHECK (disposition IN (
        'ACCEPTED','DUPLICATE_IGNORED','OUT_OF_ORDER_IGNORED',
        'REJECTED_SIZE','REJECTED_SIGNATURE','REJECTED_STALE',
        'DLQ_ROUTED','REPLAYED'
    )),
    event_timestamp_utc TIMESTAMPTZ NOT NULL,
    received_at_utc     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (provider_id, event_id)
);

-- P14 Bills & Recharge (masked consumer refs ONLY, idempotent orders, BIL-002/BIL-003)
CREATE TABLE IF NOT EXISTS bills_recharge.bill_payments (
    order_id             TEXT PRIMARY KEY,
    tenant_id            TEXT NOT NULL,
    customer_id          TEXT NOT NULL,
    idempotency_key      TEXT NOT NULL,
    kind                 TEXT NOT NULL CHECK (kind IN ('RECHARGE','BILL_PAY')),
    provider_id          TEXT NOT NULL,
    biller_or_plan_ref   TEXT NOT NULL,
    consumer_ref_masked  TEXT NOT NULL CHECK (consumer_ref_masked LIKE 'XXXX %'),
    amount_minor         BIGINT NOT NULL CHECK (amount_minor > 0),
    currency             TEXT NOT NULL CHECK (currency = 'INR'),
    raw_provider_status  TEXT NOT NULL,
    status               TEXT NOT NULL CHECK (status IN ('PENDING','UNKNOWN','SUCCESS','FAILED','REFUNDED')),
    catalogue_version    TEXT NOT NULL,
    stale_catalogue_used BOOLEAN NOT NULL DEFAULT FALSE,
    recorded_at_utc      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, customer_id, idempotency_key)
);

-- P12 Accounts & Beneficiaries (masked refs, non-platform CBS authority, cooling history)
CREATE TABLE IF NOT EXISTS accounts.account_snapshots (
    account_ref                    TEXT PRIMARY KEY,
    tenant_id                      TEXT NOT NULL,
    owner_id                       TEXT NOT NULL,
    provider_id                    TEXT NOT NULL,
    masked_number                  TEXT NOT NULL CHECK (masked_number LIKE 'XXXX %'),
    available_balance_minor        BIGINT NOT NULL,
    currency                       TEXT NOT NULL CHECK (currency = 'INR'),
    status                         TEXT NOT NULL CHECK (status IN ('ACTIVE','FROZEN','CLOSURE_REQUESTED','CLOSED')),
    platform_authoritative_balance BOOLEAN NOT NULL CHECK (platform_authoritative_balance = FALSE),
    source_timestamp_utc           TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS beneficiaries.beneficiaries (
    beneficiary_id      TEXT PRIMARY KEY,
    tenant_id           TEXT NOT NULL,
    owner_id            TEXT NOT NULL,
    display_name        TEXT NOT NULL,
    masked_account_ref  TEXT NOT NULL CHECK (masked_account_ref LIKE 'XXXX %'),
    ifsc_or_vpa         TEXT NOT NULL,
    status              TEXT NOT NULL CHECK (status IN ('COOLING','ACTIVE','DELETED')),
    created_at_utc      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    cooling_ends_at_utc TIMESTAMPTZ NOT NULL,
    deleted_at_utc      TIMESTAMPTZ,
    CHECK (status <> 'DELETED' OR deleted_at_utc IS NOT NULL)
);
