-- V4__add_mapping_versions.sql
-- Provider-to-canonical mapping version tracking (P08 / API-003).
-- Records which mapping version each provider uses, enabling schema evolution
-- and rollback without disrupting published catalogue data.
-- Service-owned schema: partner-catalogue service is the single writer.

CREATE SCHEMA IF NOT EXISTS partner_registry;

CREATE TABLE IF NOT EXISTS partner_registry.provider_mapping_versions (
    mapping_id         TEXT PRIMARY KEY,
    tenant_id          TEXT NOT NULL,
    provider_id        TEXT NOT NULL,
    mapping_version    TEXT NOT NULL,          -- e.g. "alpha-v1", "beta-v2"
    schema_variant     TEXT NOT NULL,          -- e.g. "alpha_snake_v1", "beta_camel_v2"
    is_active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at_utc     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    retired_at_utc     TIMESTAMPTZ,
    UNIQUE (tenant_id, provider_id, mapping_version)
);
