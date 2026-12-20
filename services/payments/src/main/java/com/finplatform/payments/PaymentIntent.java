package com.finplatform.payments;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable payment record preserving raw provider status, normalised status, mapping version,
 * and optional link to an original payment (for separate refund/reversal lifecycles).
 */
public record PaymentIntent(
        String paymentId,
        String tenantId,
        String customerId,
        String idempotencyKey,
        String providerId,
        Money money,
        PaymentStatus status,
        String rawProviderStatus,
        String mappingVersion,
        int stateVersion,
        String utrRef,
        String linkedOriginalPaymentId,
        Instant updatedAtUtc
) {
    public PaymentIntent {
        Objects.requireNonNull(paymentId, "paymentId");
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(customerId, "customerId");
        Objects.requireNonNull(idempotencyKey, "idempotencyKey");
        Objects.requireNonNull(providerId, "providerId");
        Objects.requireNonNull(money, "money");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(updatedAtUtc, "updatedAtUtc");
        if (stateVersion < 1) {
            throw new IllegalArgumentException("stateVersion must be >= 1");
        }
    }

    public PaymentIntent transitionTo(
            PaymentStatus nextStatus,
            String nextRawStatus,
            String nextMappingVersion,
            String nextUtr
    ) {
        PaymentStateMachine.assertCanTransition(this.status, nextStatus);
        return new PaymentIntent(
                paymentId,
                tenantId,
                customerId,
                idempotencyKey,
                providerId,
                money,
                nextStatus,
                nextRawStatus,
                nextMappingVersion,
                stateVersion + 1,
                nextUtr != null ? nextUtr : utrRef,
                linkedOriginalPaymentId,
                Instant.now()
        );
    }
}
