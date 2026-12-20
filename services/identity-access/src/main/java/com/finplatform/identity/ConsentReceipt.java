package com.finplatform.identity;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable DPDP Rules 2025-aligned purpose-specific consent receipt.
 */
public record ConsentReceipt(
        String consentId,
        String tenantId,
        String subjectId,
        String purpose,
        String noticeVersion,
        boolean granted,
        Instant recordedAtUtc
) {
    public ConsentReceipt {
        Objects.requireNonNull(consentId, "consentId");
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(subjectId, "subjectId");
        Objects.requireNonNull(purpose, "purpose");
        Objects.requireNonNull(noticeVersion, "noticeVersion");
        Objects.requireNonNull(recordedAtUtc, "recordedAtUtc");
        if (purpose.isBlank() || noticeVersion.isBlank()) {
            throw new IllegalArgumentException("purpose and noticeVersion must be non-blank");
        }
    }
}
