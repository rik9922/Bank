package com.finplatform.accounts;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Beneficiary/payee lifecycle enforcing ACC-004 (P12):
 * - Mandatory cooling period before transfer is permitted
 * - Soft deletion retains audit/history timestamp (never silent hard delete)
 */
public record Beneficiary(
        String beneficiaryId,
        String tenantId,
        String ownerId,
        String displayName,
        String maskedAccountRef,
        String ifscOrVpa,
        String status,
        Instant createdAtUtc,
        Instant coolingEndsAtUtc,
        Instant deletedAtUtc
) {
    public static final Duration DEFAULT_COOLING = Duration.ofHours(24);

    public Beneficiary {
        Objects.requireNonNull(beneficiaryId, "beneficiaryId required");
        Objects.requireNonNull(tenantId, "tenantId required");
        Objects.requireNonNull(ownerId, "ownerId required");
        Objects.requireNonNull(displayName, "displayName required");
        Objects.requireNonNull(maskedAccountRef, "maskedAccountRef required");
        Objects.requireNonNull(ifscOrVpa, "ifscOrVpa required");
        Objects.requireNonNull(createdAtUtc, "createdAtUtc required");
        Objects.requireNonNull(coolingEndsAtUtc, "coolingEndsAtUtc required");
        if (!maskedAccountRef.startsWith("XXXX ")) {
            throw new IllegalArgumentException("maskedAccountRef must be masked as 'XXXX ****'");
        }
        if (!"COOLING".equals(status) && !"ACTIVE".equals(status) && !"DELETED".equals(status)) {
            throw new IllegalArgumentException("Invalid beneficiary status: " + status);
        }
        if ("DELETED".equals(status) && deletedAtUtc == null) {
            throw new IllegalArgumentException("deletedAtUtc required when status is DELETED");
        }
    }

    public static Beneficiary register(
            String beneficiaryId,
            String tenantId,
            String ownerId,
            String displayName,
            String maskedAccountRef,
            String ifscOrVpa,
            Instant nowUtc
    ) {
        return new Beneficiary(
                beneficiaryId, tenantId, ownerId, displayName, maskedAccountRef, ifscOrVpa,
                "COOLING", nowUtc, nowUtc.plus(DEFAULT_COOLING), null
        );
    }

    public boolean canTransferAt(Instant nowUtc) {
        if ("DELETED".equals(status)) {
            return false;
        }
        return !nowUtc.isBefore(coolingEndsAtUtc);
    }

    public Beneficiary activateIfCoolingComplete(Instant nowUtc) {
        if ("DELETED".equals(status)) {
            throw new IllegalStateException("Cannot activate deleted beneficiary");
        }
        if (nowUtc.isBefore(coolingEndsAtUtc)) {
            throw new IllegalStateException("Beneficiary still in cooling window until " + coolingEndsAtUtc);
        }
        return new Beneficiary(
                beneficiaryId, tenantId, ownerId, displayName, maskedAccountRef, ifscOrVpa,
                "ACTIVE", createdAtUtc, coolingEndsAtUtc, null
        );
    }

    public Beneficiary softDelete(Instant nowUtc) {
        return new Beneficiary(
                beneficiaryId, tenantId, ownerId, displayName, maskedAccountRef, ifscOrVpa,
                "DELETED", createdAtUtc, coolingEndsAtUtc, nowUtc
        );
    }
}
