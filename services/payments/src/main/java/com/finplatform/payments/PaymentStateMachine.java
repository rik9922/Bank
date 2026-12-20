package com.finplatform.payments;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * Explicit allowlist payment state machine (`PAYMENT_STATE_MACHINES.md`).
 * Illegal regressions (e.g. SUCCESS -> PENDING, FAILED -> SUCCESS) are rejected.
 */
public final class PaymentStateMachine {
    private static final Map<PaymentStatus, Set<PaymentStatus>> ALLOWED = new EnumMap<>(PaymentStatus.class);

    static {
        ALLOWED.put(PaymentStatus.CREATED, Set.of(PaymentStatus.VALIDATED, PaymentStatus.FAILED));
        ALLOWED.put(PaymentStatus.VALIDATED, Set.of(PaymentStatus.AUTHORISED, PaymentStatus.FAILED));
        ALLOWED.put(PaymentStatus.AUTHORISED, Set.of(PaymentStatus.SUBMITTED, PaymentStatus.EXPIRED));
        ALLOWED.put(PaymentStatus.SUBMITTED, Set.of(
                PaymentStatus.PENDING, PaymentStatus.UNKNOWN, PaymentStatus.SUCCESS, PaymentStatus.FAILED));
        ALLOWED.put(PaymentStatus.PENDING, Set.of(
                PaymentStatus.SUCCESS, PaymentStatus.FAILED, PaymentStatus.UNKNOWN));
        ALLOWED.put(PaymentStatus.UNKNOWN, Set.of(
                PaymentStatus.SUCCESS, PaymentStatus.FAILED, PaymentStatus.MANUAL_REVIEW));
        ALLOWED.put(PaymentStatus.MANUAL_REVIEW, Set.of(PaymentStatus.SUCCESS, PaymentStatus.FAILED));
        ALLOWED.put(PaymentStatus.SUCCESS, Set.of(
                PaymentStatus.REVERSAL_PENDING, PaymentStatus.REFUND_PENDING, PaymentStatus.DISPUTED));
        ALLOWED.put(PaymentStatus.REVERSAL_PENDING, Set.of(PaymentStatus.REVERSED));
        ALLOWED.put(PaymentStatus.REFUND_PENDING, Set.of(PaymentStatus.REFUNDED));
        ALLOWED.put(PaymentStatus.FAILED, Set.of());
        ALLOWED.put(PaymentStatus.REVERSED, Set.of());
        ALLOWED.put(PaymentStatus.REFUNDED, Set.of());
        ALLOWED.put(PaymentStatus.DISPUTED, Set.of());
        ALLOWED.put(PaymentStatus.EXPIRED, Set.of());
    }

    private PaymentStateMachine() {}

    public static boolean canTransition(PaymentStatus from, PaymentStatus to) {
        return ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }

    public static void assertCanTransition(PaymentStatus from, PaymentStatus to) {
        if (!canTransition(from, to)) {
            throw new IllegalStateException("Illegal payment transition: " + from + " -> " + to);
        }
    }
}
