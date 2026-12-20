package com.finplatform.payments;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory domain orchestrator demonstrating core financial invariants (P13 / PDR-013):
 * - Idempotent creation (`(tenant, customer, idempotencyKey)`)
 * - HTTP 200 ack moves to SUBMITTED/PENDING, never SUCCESS
 * - Post-submit timeout moves to UNKNOWN (never FAILED)
 * - Out-of-order / duplicate callbacks are safely ignored
 * - Refunds create a new linked lifecycle preserving the original SUCCESS record
 */
public final class PaymentOrchestrator {
    private record IdemKey(String tenantId, String customerId, String key) {}

    private final Map<String, PaymentIntent> byId = new ConcurrentHashMap<>();
    private final Map<IdemKey, String> byIdem = new ConcurrentHashMap<>();
    private final Set<String> processedCallbacks = ConcurrentHashMap.newKeySet();

    public PaymentIntent createOrGet(
            String tenantId,
            String customerId,
            String idempotencyKey,
            String providerId,
            Money money
    ) {
        IdemKey key = new IdemKey(tenantId, customerId, idempotencyKey);
        String existingId = byIdem.get(key);
        if (existingId != null) {
            return byId.get(existingId);
        }
        String id = "pay_" + UUID.randomUUID();
        PaymentIntent created = new PaymentIntent(
                id, tenantId, customerId, idempotencyKey, providerId, money,
                PaymentStatus.CREATED, null, "v1", 1, null, null, Instant.now()
        );
        String raceWinner = byIdem.putIfAbsent(key, id);
        if (raceWinner != null) {
            return byId.get(raceWinner);
        }
        byId.put(id, created);
        return created;
    }

    public PaymentIntent advance(String tenantId, String paymentId, PaymentStatus next, String rawStatus) {
        PaymentIntent current = requireOwned(tenantId, paymentId);
        PaymentIntent updated = current.transitionTo(next, rawStatus, "v1", null);
        byId.put(paymentId, updated);
        return updated;
    }

    /**
     * HTTP 200 acknowledgement after provider submit MUST NOT jump to SUCCESS.
     */
    public PaymentIntent acknowledgeSubmission(String tenantId, String paymentId, String rawAckStatus) {
        return advance(tenantId, paymentId, PaymentStatus.PENDING, rawAckStatus);
    }

    /**
     * Timeout AFTER submission MUST become UNKNOWN — never auto-FAILED (PDR-013).
     */
    public PaymentIntent handlePostSubmitTimeout(String tenantId, String paymentId) {
        return advance(tenantId, paymentId, PaymentStatus.UNKNOWN, "HTTP_TIMEOUT_AFTER_SUBMIT");
    }

    /**
     * Idempotent & monotonic webhook/callback handler: duplicate event IDs and stale regressions are ignored.
     */
    public PaymentIntent applyProviderCallback(
            String tenantId,
            String paymentId,
            String providerEventId,
            PaymentStatus mappedStatus,
            String rawStatus,
            String utr
    ) {
        PaymentIntent current = requireOwned(tenantId, paymentId);
        String dedupKey = current.providerId() + ":" + providerEventId;
        if (!processedCallbacks.add(dedupKey)) {
            return current; // duplicate callback ignored safely
        }
        if (!PaymentStateMachine.canTransition(current.status(), mappedStatus)) {
            return current; // out-of-order / regressive callback ignored safely
        }
        PaymentIntent updated = current.transitionTo(mappedStatus, rawStatus, "v1", utr);
        byId.put(paymentId, updated);
        return updated;
    }

    /**
     * Creates a separate linked REFUND lifecycle while preserving the original SUCCESS payment immutably.
     */
    public PaymentIntent initiateRefund(String tenantId, String originalPaymentId, String refundIdempotencyKey) {
        PaymentIntent original = requireOwned(tenantId, originalPaymentId);
        if (original.status() != PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Refund requires original status SUCCESS, got: " + original.status());
        }
        IdemKey key = new IdemKey(tenantId, original.customerId(), refundIdempotencyKey);
        String existing = byIdem.get(key);
        if (existing != null) {
            return byId.get(existing);
        }
        String refundId = "ref_" + UUID.randomUUID();
        PaymentIntent refund = new PaymentIntent(
                refundId, original.tenantId(), original.customerId(), refundIdempotencyKey,
                original.providerId(), original.money(), PaymentStatus.REFUND_PENDING,
                "REFUND_INITIATED", "v1", 1, null, original.paymentId(), Instant.now()
        );
        String raceWinner = byIdem.putIfAbsent(key, refundId);
        if (raceWinner != null) {
            return byId.get(raceWinner);
        }
        byId.put(refundId, refund);
        return refund;
    }

    public Optional<PaymentIntent> find(String tenantId, String paymentId) {
        PaymentIntent p = byId.get(paymentId);
        if (p == null || !p.tenantId().equals(tenantId)) {
            return Optional.empty();
        }
        return Optional.of(p);
    }

    private PaymentIntent requireOwned(String tenantId, String paymentId) {
        return find(tenantId, paymentId)
                .orElseThrow(() -> new SecurityException("Payment not found in tenant scope"));
    }
}
