package com.finplatform.identity;

/**
 * Exactly two human application roles permitted across the platform (PDR-004).
 * Do NOT add BANK_ADMIN, PROVIDER_ADMIN, AGENT, MAKER, CHECKER without a PDR.
 */
public enum AppRole {
    CUSTOMER,
    SUPER_ADMIN
}
