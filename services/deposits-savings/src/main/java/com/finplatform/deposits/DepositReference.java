package com.finplatform.deposits;

import java.time.Instant;
import java.util.Objects;

/**
 * Partner-issued fixed/recurring deposit reference (P17).
 * Discloses issuer provenance, basis-point APR/rate, and explicit non-platform-custody invariant.
 */
public record DepositReference(
        String depositRef,
        String tenantId,
        String customerId,
        String issuerProviderId,
        String depositType,
        long principalMinor,
        String currency,
        int interestRateBps,
        int tenureDays,
        boolean platformHoldsFunds,
        String earlyWithdrawalDisclosure,
        String operatingMode,
        Instant sourceTimestampUtc
) {
    public DepositReference {
        Objects.requireNonNull(depositRef, "depositRef required");
        Objects.requireNonNull(tenantId, "tenantId required");
        Objects.requireNonNull(customerId, "customerId required");
        Objects.requireNonNull(issuerProviderId, "issuerProviderId required");
        Objects.requireNonNull(earlyWithdrawalDisclosure, "earlyWithdrawalDisclosure required");
        Objects.requireNonNull(operatingMode, "operatingMode required");
        Objects.requireNonNull(sourceTimestampUtc, "sourceTimestampUtc required");
        if (!"FD".equals(depositType) && !"RD".equals(depositType) && !"PARTNER_SAVINGS".equals(depositType)) {
            throw new IllegalArgumentException("Unsupported depositType: " + depositType);
        }
        if (principalMinor <= 0) {
            throw new IllegalArgumentException("principalMinor must be > 0");
        }
        if (!"INR".equals(currency)) {
            throw new IllegalArgumentException("Only INR currency is supported");
        }
        if (interestRateBps <= 0 || interestRateBps > 3000) {
            throw new IllegalArgumentException("interestRateBps out of sane bounds (1..3000)");
        }
        if (tenureDays <= 0) {
            throw new IllegalArgumentException("tenureDays must be > 0");
        }
        if (platformHoldsFunds) {
            throw new IllegalArgumentException("Platform must never claim custody of partner deposits (PDR-002)");
        }
        if (earlyWithdrawalDisclosure.isBlank()) {
            throw new IllegalArgumentException("earlyWithdrawalDisclosure must be non-blank");
        }
    }

    /** Simple indicative interest in integer minor units (rounded down, never float). */
    public long indicativeSimpleInterestMinor() {
        return (principalMinor * interestRateBps * tenureDays) / (10_000L * 365L);
    }
}
