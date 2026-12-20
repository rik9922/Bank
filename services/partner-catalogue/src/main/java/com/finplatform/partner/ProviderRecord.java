package com.finplatform.partner;

import java.util.Objects;

/**
 * Four independent provider lifecycle axes (P07 / PRV-002).
 * Never compress a provider relationship into a single ACTIVE flag.
 */
public record ProviderRecord(
        String providerId,
        String tenantId,
        String category,
        BusinessStatus businessStatus,
        TechnicalStatus technicalStatus,
        ProductionAuthStatus productionAuthStatus,
        EnvironmentHealth simulatedHealth
) {
    public enum BusinessStatus { PROSPECT, DUE_DILIGENCE, CONTRACT_REVIEW, APPROVED, SUSPENDED, TERMINATED }
    public enum TechnicalStatus { NOT_CONFIGURED, DOCUMENTED, CONFIGURING, SANDBOX, TESTING, UAT, READY, DEGRADED, RETIRED }
    public enum ProductionAuthStatus { NOT_REQUESTED, PENDING, APPROVED, ACTIVE, PAUSED, REVOKED }
    public enum EnvironmentHealth { HEALTHY, DEGRADED, DOWN, UNKNOWN }

    public ProviderRecord {
        Objects.requireNonNull(providerId, "providerId");
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(businessStatus, "businessStatus");
        Objects.requireNonNull(technicalStatus, "technicalStatus");
        Objects.requireNonNull(productionAuthStatus, "productionAuthStatus");
        Objects.requireNonNull(simulatedHealth, "simulatedHealth");
    }

    /**
     * Production traffic is strictly gated on ALL THREE axes simultaneously.
     */
    public boolean canServeProduction() {
        return businessStatus == BusinessStatus.APPROVED
                && technicalStatus == TechnicalStatus.READY
                && productionAuthStatus == ProductionAuthStatus.ACTIVE;
    }

    public ProviderRecord activateProduction(boolean hasSignedLegalAndUatEvidence, boolean hasDualApproval) {
        if (!hasSignedLegalAndUatEvidence || !hasDualApproval) {
            throw new IllegalStateException("Production activation requires signed legal/UAT evidence and dual approval (G7/G8)");
        }
        if (businessStatus != BusinessStatus.APPROVED || technicalStatus != TechnicalStatus.READY) {
            throw new IllegalStateException("Provider must be business=APPROVED and technical=READY before production activation");
        }
        return new ProviderRecord(
                providerId, tenantId, category, businessStatus, technicalStatus,
                ProductionAuthStatus.ACTIVE, simulatedHealth
        );
    }
}
