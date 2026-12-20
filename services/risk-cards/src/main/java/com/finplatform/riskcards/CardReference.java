package com.finplatform.riskcards;

import java.util.Objects;

/**
 * Masked/tokenised issuer card reference (P15 / CRD-001/002).
 * NEVER stores full PAN, CVV, or card PIN. Issuer timeout transitions to FREEZE_UNKNOWN (not assumed FROZEN).
 */
public record CardReference(
        String cardRef,
        String tenantId,
        String customerId,
        String issuerProviderId,
        String maskedLast4,
        String tokenRef,
        CardState state,
        boolean onlineEnabled,
        boolean internationalEnabled,
        long channelLimitMinor
) {
    public enum CardState { ACTIVE, FROZEN, FREEZE_UNKNOWN, REPLACED, CLOSED }

    public CardReference {
        Objects.requireNonNull(cardRef, "cardRef");
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(customerId, "customerId");
        Objects.requireNonNull(issuerProviderId, "issuerProviderId");
        Objects.requireNonNull(tokenRef, "tokenRef");
        Objects.requireNonNull(state, "state");
        if (maskedLast4 == null || !maskedLast4.matches("^[0-9]{4}$")) {
            throw new IllegalArgumentException("Store masked last 4 digits only — never full PAN or CVV");
        }
        if (channelLimitMinor < 0) {
            throw new IllegalArgumentException("channelLimitMinor must be >= 0");
        }
    }

    public CardReference applyFreezeOutcome(boolean issuerTimedOut, boolean issuerConfirmedFrozen) {
        CardState next = issuerTimedOut ? CardState.FREEZE_UNKNOWN : (issuerConfirmedFrozen ? CardState.FROZEN : CardState.ACTIVE);
        return new CardReference(cardRef, tenantId, customerId, issuerProviderId, maskedLast4, tokenRef,
                next, onlineEnabled, internationalEnabled, channelLimitMinor);
    }
}
