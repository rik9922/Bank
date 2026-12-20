package com.finplatform.lending;

import java.time.Instant;
import java.util.Objects;

/**
 * E-mandate / UPI AutoPay lifecycle aligned to RBI E-mandate Framework, 2026 (P16 / LND-004).
 * Revocation blocks future executions while keeping the historical record immutable.
 */
public record MandateRecord(
        String mandateId,
        String tenantId,
        String customerId,
        String consentId,
        long maxAmountMinor,
        String currency,
        Status status,
        Instant updatedAtUtc
) {
    public enum Status { ACTIVE, PAUSED, REVOKED }

    public MandateRecord {
        Objects.requireNonNull(mandateId, "mandateId");
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(customerId, "customerId");
        Objects.requireNonNull(consentId, "consentId");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(updatedAtUtc, "updatedAtUtc");
        if (!"INR".equals(currency) || maxAmountMinor <= 0) {
            throw new IllegalArgumentException("Positive INR maxAmountMinor required");
        }
    }

    public boolean canExecute(long debitAmountMinor) {
        return status == Status.ACTIVE && debitAmountMinor > 0 && debitAmountMinor <= maxAmountMinor;
    }

    public MandateRecord revoke(Instant atUtc) {
        return new MandateRecord(
                mandateId, tenantId, customerId, consentId, maxAmountMinor, currency,
                Status.REVOKED, Objects.requireNonNull(atUtc)
        );
    }

    public MandateRecord pause(Instant atUtc) {
        if (status == Status.REVOKED) {
            throw new IllegalStateException("Cannot pause a REVOKED mandate");
        }
        return new MandateRecord(
                mandateId, tenantId, customerId, consentId, maxAmountMinor, currency,
                Status.PAUSED, Objects.requireNonNull(atUtc)
        );
    }
}
