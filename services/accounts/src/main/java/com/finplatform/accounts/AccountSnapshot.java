package com.finplatform.accounts;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Partner-sourced account snapshot enforcing ACC-001..003 (P12):
 * - Masked account number only (never full account number)
 * - Mandatory source timestamp + stale detection (&gt; 5 min)
 * - Never claims platform is the authoritative CBS balance source
 * - Owner+tenant scoped statement access
 * - Freeze/closure requests require step-up auth and never originate from AI
 */
public record AccountSnapshot(
        String accountRef,
        String tenantId,
        String ownerId,
        String providerId,
        String maskedNumber,
        long availableBalanceMinor,
        String currency,
        String status,
        boolean platformAuthoritativeBalance,
        Instant sourceTimestampUtc
) {
    public static final Duration STALE_THRESHOLD = Duration.ofMinutes(5);

    public AccountSnapshot {
        Objects.requireNonNull(accountRef, "accountRef required");
        Objects.requireNonNull(tenantId, "tenantId required");
        Objects.requireNonNull(ownerId, "ownerId required");
        Objects.requireNonNull(providerId, "providerId required");
        Objects.requireNonNull(maskedNumber, "maskedNumber required");
        Objects.requireNonNull(sourceTimestampUtc, "sourceTimestampUtc required");
        if (!maskedNumber.startsWith("XXXX ")) {
            throw new IllegalArgumentException("maskedNumber must be masked as 'XXXX ****'");
        }
        if (!"INR".equals(currency)) {
            throw new IllegalArgumentException("Only INR currency is supported");
        }
        if (platformAuthoritativeBalance) {
            throw new IllegalArgumentException("Platform must never claim to be the authoritative CBS balance (ACC-001)");
        }
        if (!"ACTIVE".equals(status) && !"FROZEN".equals(status) && !"CLOSURE_REQUESTED".equals(status) && !"CLOSED".equals(status)) {
            throw new IllegalArgumentException("Invalid account status: " + status);
        }
    }

    public boolean isStale(Instant nowUtc) {
        return Duration.between(sourceTimestampUtc, nowUtc).compareTo(STALE_THRESHOLD) > 0;
    }

    public void assertStatementAccess(String callerTenantId, String callerSubjectId) {
        if (!tenantId.equals(callerTenantId) || !ownerId.equals(callerSubjectId)) {
            throw new SecurityException("Statement access denied: owner/tenant mismatch (ACC-002)");
        }
    }

    public AccountSnapshot requestBankClosure(boolean stepUpVerified, boolean initiatedByAi, Instant nowUtc) {
        if (initiatedByAi) {
            throw new SecurityException("Account freeze/closure must never be AI-driven (ACC-003 / PDR-014)");
        }
        if (!stepUpVerified) {
            throw new SecurityException("Step-up authentication required for account closure request (ACC-003)");
        }
        return new AccountSnapshot(
                accountRef, tenantId, ownerId, providerId, maskedNumber,
                availableBalanceMinor, currency, "CLOSURE_REQUESTED", false, nowUtc
        );
    }
}
