-- V2__create_product_catalogue.sql
-- Creates the product_catalogue.recharge_plans table (P10 / BIL-001).
-- Three-tier catalogue: RAW (ingested) -> NORMALISED (mapped) -> PUBLISHED (customer-visible).
-- Service-owned schema: partner-catalogue service is the single writer.

CREATE SCHEMA IF NOT EXISTS product_catalogue;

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
    stale            BOOLEAN NOT NULL DEFAULT FALSE,
    fetched_at_utc   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (tenant_id, provider_id, provider_plan_id)
);
