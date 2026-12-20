package com.finplatform.deposits;

import java.time.Instant;
import java.util.Objects;

/**
 * Customer savings goal backed by a partner institution reference (P17).
 * Uses strict integer minor units (paise) — zero floating-point math (PDR-013).
 * Platform never holds customer funds directly (platformHoldsFunds must be false).
 */
public record SavingsGoal(
        String goalId,
        String tenantId,
        String customerId,
        String providerId,
        String title,
        long targetMinor,
        long contributedMinor,
        String currency,
        String status,
        boolean platformHoldsFunds,
        Instant sourceTimestampUtc
) {
    public SavingsGoal {
        Objects.requireNonNull(goalId, "goalId required");
        Objects.requireNonNull(tenantId, "tenantId required");
        Objects.requireNonNull(customerId, "customerId required");
        Objects.requireNonNull(providerId, "providerId required");
        Objects.requireNonNull(title, "title required");
        Objects.requireNonNull(sourceTimestampUtc, "sourceTimestampUtc required");
        if (targetMinor <= 0) {
            throw new IllegalArgumentException("targetMinor must be > 0");
        }
        if (contributedMinor < 0) {
            throw new IllegalArgumentException("contributedMinor must be >= 0");
        }
        if (!"INR".equals(currency)) {
            throw new IllegalArgumentException("Only INR currency is supported in P17 baseline");
        }
        if (platformHoldsFunds) {
            throw new IllegalArgumentException("Platform must never hold customer savings funds directly (PDR-002)");
        }
        if (!"ACTIVE".equals(status) && !"PAUSED".equals(status) && !"ACHIEVED".equals(status) && !"CLOSED".equals(status)) {
            throw new IllegalArgumentException("Invalid goal status: " + status);
        }
    }

    public SavingsGoal recordContribution(long amountMinor, Instant asOfUtc) {
        if (amountMinor <= 0) {
            throw new IllegalArgumentException("Contribution amountMinor must be > 0");
        }
        if (!"ACTIVE".equals(status)) {
            throw new IllegalStateException("Cannot contribute to goal in status: " + status);
        }
        long updated = Math.addExact(contributedMinor, amountMinor);
        String nextStatus = updated >= targetMinor ? "ACHIEVED" : "ACTIVE";
        return new SavingsGoal(
                goalId, tenantId, customerId, providerId, title,
                targetMinor, updated, currency, nextStatus, false, asOfUtc
        );
    }

    public int progressBps() {
        long clamped = Math.min(contributedMinor, targetMinor);
        return (int) ((clamped * 10_000L) / targetMinor);
    }
}
