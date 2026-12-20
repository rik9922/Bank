-- P05 Local PostgreSQL Init: Create isolated schemas per bounded context
-- (No cross-service writes permitted per PDR-003. Single local server process only.)
-- Synthetic SIMULATED mode only.

CREATE EXTENSION IF NOT EXISTS vector;

CREATE SCHEMA IF NOT EXISTS identity_access;
CREATE SCHEMA IF NOT EXISTS tenant_config;
CREATE SCHEMA IF NOT EXISTS customer_profile_consent;
CREATE SCHEMA IF NOT EXISTS product_capability;
CREATE SCHEMA IF NOT EXISTS audit_evidence;
CREATE SCHEMA IF NOT EXISTS partner_registry;
CREATE SCHEMA IF NOT EXISTS api_catalogue;
CREATE SCHEMA IF NOT EXISTS integration_config;
CREATE SCHEMA IF NOT EXISTS canonical_mapping;
CREATE SCHEMA IF NOT EXISTS webhook_gateway;
CREATE SCHEMA IF NOT EXISTS product_catalogue;
CREATE SCHEMA IF NOT EXISTS onboarding_kyc;
CREATE SCHEMA IF NOT EXISTS accounts;
CREATE SCHEMA IF NOT EXISTS beneficiaries;
CREATE SCHEMA IF NOT EXISTS payments;
CREATE SCHEMA IF NOT EXISTS cards;
CREATE SCHEMA IF NOT EXISTS bills_recharge;
CREATE SCHEMA IF NOT EXISTS deposits_savings;
CREATE SCHEMA IF NOT EXISTS lending_origination;
CREATE SCHEMA IF NOT EXISTS loan_servicing;
CREATE SCHEMA IF NOT EXISTS mandates;
CREATE SCHEMA IF NOT EXISTS risk_compliance;
CREATE SCHEMA IF NOT EXISTS platform_subledger;
CREATE SCHEMA IF NOT EXISTS reconciliation;
CREATE SCHEMA IF NOT EXISTS disputes_support;
CREATE SCHEMA IF NOT EXISTS notifications_activity;
CREATE SCHEMA IF NOT EXISTS workflow;
CREATE SCHEMA IF NOT EXISTS document_ai;
CREATE SCHEMA IF NOT EXISTS reporting;
