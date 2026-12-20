package com.finplatform.payments;

/**
 * Exact 15 payment lifecycle states matching `PAYMENT_STATE_MACHINES.md` and `platform-events-v1.yaml`.
 */
public enum PaymentStatus {
    CREATED,
    VALIDATED,
    AUTHORISED,
    SUBMITTED,
    PENDING,
    UNKNOWN,
    SUCCESS,
    FAILED,
    REVERSAL_PENDING,
    REVERSED,
    REFUND_PENDING,
    REFUNDED,
    DISPUTED,
    EXPIRED,
    MANUAL_REVIEW
}
