-- V3__add_provider_credentials.sql
-- Per-provider credential references (P08 / API-002).
-- Secrets are stored as references only (never plaintext secrets in DB rows).
-- The actual secret values are resolved at runtime from a secrets manager / env.
-- Service-owned schema: partner-catalogue service is the single writer.

CREATE SCHEMA IF NOT EXISTS partner_registry;

CREATE TABLE IF NOT EXISTS partner_registry.provider_credentials (
    credential_id       TEXT PRIMARY KEY,
    tenant_id           TEXT NOT NULL,
    provider_id         TEXT NOT NULL,
    credential_type     TEXT NOT NULL CHECK (credential_type IN ('API_KEY','OAUTH_CLIENT_SECRET','HMAC_KEY','CERTIFICATE_REF','BASIC_AUTH')),
    secret_ref          TEXT NOT NULL,          -- reference to secret in vault/env, never the secret itself
    secret_version      TEXT NOT NULL DEFAULT '1',
    expires_at_utc      TIMESTAMPTZ,
    created_at_utc      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at_utc      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, provider_id, credential_type)
);
