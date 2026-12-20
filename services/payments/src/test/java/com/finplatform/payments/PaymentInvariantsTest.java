package com.finplatform.payments;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentInvariantsTest {

    private final PaymentOrchestrator orchestrator = new PaymentOrchestrator();

    private PaymentIntent submitPayment(String idemKey, long paise) {
        PaymentIntent p = orchestrator.createOrGet("tenant_a", "cust_1", idemKey, "sim-upi-psp", Money.inrMinor(paise));
        p = orchestrator.advance("tenant_a", p.paymentId(), PaymentStatus.VALIDATED, "OK");
        p = orchestrator.advance("tenant_a", p.paymentId(), PaymentStatus.AUTHORISED, "AUTH_OK");
        return orchestrator.advance("tenant_a", p.paymentId(), PaymentStatus.SUBMITTED, "SENT");
    }

    @Test
    void enforcesDecimalSafePositiveMoney() {
        assertEquals(50000L, Money.inrMinor(50000).amountMinor());
        assertThrows(IllegalArgumentException.class, () -> Money.inrMinor(0));
        assertThrows(IllegalArgumentException.class, () -> Money.inrMinor(-100));
        assertThrows(IllegalArgumentException.class, () -> new Money(100, "USD"));
    }

    @Test
    void preventsDuplicatePaymentOnRetryWithSameIdempotencyKey() {
        PaymentIntent first = orchestrator.createOrGet("tenant_a", "cust_1", "idem_001", "sim-upi-psp", Money.inrMinor(50000));
        PaymentIntent retry = orchestrator.createOrGet("tenant_a", "cust_1", "idem_001", "sim-upi-psp", Money.inrMinor(50000));
        assertEquals(first.paymentId(), retry.paymentId());
    }

    @Test
    void httpAckStaysPendingAndPostSubmitTimeoutBecomesUnknownNotFailed() {
        PaymentIntent submitted = submitPayment("idem_ack", 10000);
        PaymentIntent acked = orchestrator.acknowledgeSubmission("tenant_a", submitted.paymentId(), "HTTP_200_ACK");
        assertEquals(PaymentStatus.PENDING, acked.status());
        assertNotEquals(PaymentStatus.SUCCESS, acked.status());

        PaymentIntent timedOut = orchestrator.handlePostSubmitTimeout("tenant_a", submitted.paymentId());
        assertEquals(PaymentStatus.UNKNOWN, timedOut.status());
        assertNotEquals(PaymentStatus.FAILED, timedOut.status());
    }

    @Test
    void handlesDuplicateAndOutOfOrderCallbacksSafely() {
        PaymentIntent submitted = submitPayment("idem_cb", 25000);
        PaymentIntent ok = orchestrator.applyProviderCallback(
                "tenant_a", submitted.paymentId(), "evt_1", PaymentStatus.SUCCESS, "SETTLED", "SIMUTR99");
        assertEquals(PaymentStatus.SUCCESS, ok.status());
        assertEquals("SIMUTR99", ok.utrRef());
        assertEquals("SETTLED", ok.rawProviderStatus());

        // Duplicate event ID ignored
        PaymentIntent dup = orchestrator.applyProviderCallback(
                "tenant_a", submitted.paymentId(), "evt_1", PaymentStatus.SUCCESS, "SETTLED", "SIMUTR99");
        assertEquals(ok.stateVersion(), dup.stateVersion());

        // Late out-of-order PENDING/FAILED callback ignored — never regresses SUCCESS
        PaymentIntent stale = orchestrator.applyProviderCallback(
                "tenant_a", submitted.paymentId(), "evt_old", PaymentStatus.PENDING, "PROC", null);
        assertEquals(PaymentStatus.SUCCESS, stale.status());
        assertEquals(ok.stateVersion(), stale.stateVersion());
    }

    @Test
    void refundCreatesSeparateLinkedLifecyclePreservingOriginalPayment() {
        PaymentIntent submitted = submitPayment("idem_ref", 75000);
        PaymentIntent paid = orchestrator.applyProviderCallback(
                "tenant_a", submitted.paymentId(), "evt_pay", PaymentStatus.SUCCESS, "OK", "SIMUTR10");

        PaymentIntent refund = orchestrator.initiateRefund("tenant_a", paid.paymentId(), "idem_refund_1");
        assertNotEquals(paid.paymentId(), refund.paymentId());
        assertEquals(paid.paymentId(), refund.linkedOriginalPaymentId());
        assertEquals(PaymentStatus.REFUND_PENDING, refund.status());

        // Original payment remains immutable SUCCESS
        assertEquals(PaymentStatus.SUCCESS, orchestrator.find("tenant_a", paid.paymentId()).orElseThrow().status());

        // Refund cannot be initiated on non-SUCCESS payment
        PaymentIntent pending = submitPayment("idem_ref_bad", 5000);
        assertThrows(IllegalStateException.class,
                () -> orchestrator.initiateRefund("tenant_a", pending.paymentId(), "idem_bad_ref"));
    }

    @Test
    void blocksCrossTenantAccessAndIllegalStateTransitions() {
        PaymentIntent submitted = submitPayment("idem_sec", 12000);
        assertTrue(orchestrator.find("tenant_b", submitted.paymentId()).isEmpty());
        assertThrows(SecurityException.class,
                () -> orchestrator.advance("tenant_b", submitted.paymentId(), PaymentStatus.SUCCESS, "SPOOF"));

        PaymentIntent failed = orchestrator.advance("tenant_a", submitted.paymentId(), PaymentStatus.FAILED, "DECLINED");
        assertThrows(IllegalStateException.class,
                () -> orchestrator.advance("tenant_a", failed.paymentId(), PaymentStatus.SUCCESS, "RECOVER"));
    }
}
