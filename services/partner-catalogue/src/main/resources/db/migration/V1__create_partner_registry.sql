-- V1__create_partner_registry.sql
-- Creates the partner_registry.providers table with four-axis lifecycle model (P07 / PRV-002).
-- Service-owned schema: partner-catalogue service is the single writer.

CREATE SCHEMA IF NOT EXISTS partner_registry;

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
