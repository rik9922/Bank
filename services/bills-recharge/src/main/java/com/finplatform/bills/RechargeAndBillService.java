package com.finplatform.bills;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bills & Recharge orchestration core implementing BIL-002 & BIL-003 (P14):
 * - HTTP 200 acknowledgement != fulfilment (maps to PENDING, never fake SUCCESS)
 * - Timeout after submit maps to UNKNOWN (never blind retry)
 * - Price-match guard against published LKG catalogue snapshot
 * - Idempotent submission keyed by (tenantId, customerId, idempotencyKey)
 */
public final class RechargeAndBillService {

    public enum FulfilmentStatus {
        PENDING,
        UNKNOWN,
        SUCCESS,
        FAILED,
        REFUNDED
    }

    public record RechargePlanRef(
            String providerId,
            String providerPlanId,
            long priceMinor,
            String currency,
            String sourceVersion,
            boolean published,
            boolean stale,
            Instant fetchedAtUtc
    ) {}

    public record OrderRecord(
            String orderId,
            String tenantId,
            String customerId,
            String idempotencyKey,
            String kind,
            String providerId,
            String billerOrPlanRef,
            String consumerRefMasked,
            long amountMinor,
            String currency,
            String rawProviderStatus,
            FulfilmentStatus status,
            String catalogueVersion,
            boolean staleCatalogueUsed,
            Instant recordedAtUtc
    ) {}

    private final Map<String, OrderRecord> byIdemKey = new ConcurrentHashMap<>();

    public OrderRecord submitRecharge(
            String tenantId,
            String customerId,
            String idempotencyKey,
            String msisdnRaw,
            RechargePlanRef plan,
            long expectedPriceMinor,
            String rawProviderAck,
            boolean timedOutAfterSubmit,
            Instant nowUtc
    ) {
        Objects.requireNonNull(plan, "plan required");
        if (!plan.published()) {
            throw new IllegalStateException("Cannot recharge unpublished plan: " + plan.providerPlanId());
        }
        if (plan.priceMinor() != expectedPriceMinor) {
            throw new IllegalStateException(
                    "Catalogue price changed: expected=" + expectedPriceMinor + ", current=" + plan.priceMinor()
            );
        }
        if (!"INR".equals(plan.currency()) || plan.priceMinor() <= 0) {
            throw new IllegalArgumentException("Positive INR amount required");
        }
        String composite = compositeKey(tenantId, customerId, idempotencyKey);
        OrderRecord existing = byIdemKey.get(composite);
        if (existing != null) {
            return existing;
        }
        FulfilmentStatus status = timedOutAfterSubmit
                ? FulfilmentStatus.UNKNOWN
                : mapRawStatus(rawProviderAck);

        OrderRecord created = new OrderRecord(
                "rch_" + UUID.randomUUID().toString().substring(0, 8),
                tenantId,
                customerId,
                idempotencyKey,
                "RECHARGE",
                plan.providerId(),
                plan.providerPlanId(),
                BillerSchema.maskRef(msisdnRaw),
                plan.priceMinor(),
                plan.currency(),
                timedOutAfterSubmit ? "TIMEOUT_AFTER_SUBMIT" : rawProviderAck,
                status,
                plan.sourceVersion(),
                plan.stale(),
                nowUtc
        );
        OrderRecord raced = byIdemKey.putIfAbsent(composite, created);
        return raced != null ? raced : created;
    }

    public OrderRecord payBill(
            String tenantId,
            String customerId,
            String idempotencyKey,
            BillerSchema schema,
            Map<String, String> dynamicInputs,
            long amountMinor,
            String currency,
            String rawProviderAck,
            boolean timedOutAfterSubmit,
            Instant nowUtc
    ) {
        Objects.requireNonNull(schema, "schema required");
        if (!"INR".equals(currency) || amountMinor <= 0) {
            throw new IllegalArgumentException("Positive INR amount required");
        }
        String maskedRef = schema.validateAndMaskPrimaryRef(dynamicInputs);
        String composite = compositeKey(tenantId, customerId, idempotencyKey);
        OrderRecord existing = byIdemKey.get(composite);
        if (existing != null) {
            return existing;
        }
        FulfilmentStatus status = timedOutAfterSubmit
                ? FulfilmentStatus.UNKNOWN
                : mapRawStatus(rawProviderAck);
        OrderRecord created = new OrderRecord(
                "bill_" + UUID.randomUUID().toString().substring(0, 8),
                tenantId,
                customerId,
                idempotencyKey,
                "BILL_PAY",
                schema.providerId(),
                schema.billerId(),
                maskedRef,
                amountMinor,
                currency,
                timedOutAfterSubmit ? "TIMEOUT_AFTER_SUBMIT" : rawProviderAck,
                status,
                "biller-schema-v1",
                false,
                nowUtc
        );
        OrderRecord raced = byIdemKey.putIfAbsent(composite, created);
        return raced != null ? raced : created;
    }

    /** BIL-002: HTTP 200 ACK means provider accepted the request (PENDING), NOT fulfilled SUCCESS. */
    private static FulfilmentStatus mapRawStatus(String raw) {
        if (raw == null || raw.isBlank()) {
            return FulfilmentStatus.UNKNOWN;
        }
        return switch (raw.trim().toUpperCase()) {
            case "ACK_200", "ACCEPTED", "PENDING", "PROCESSING" -> FulfilmentStatus.PENDING;
            case "FULFILLED", "SETTLED", "SUCCESS" -> FulfilmentStatus.SUCCESS;
            case "FAILED", "REJECTED" -> FulfilmentStatus.FAILED;
            case "REFUNDED" -> FulfilmentStatus.REFUNDED;
            default -> FulfilmentStatus.UNKNOWN;
        };
    }

    private static String compositeKey(String tenantId, String customerId, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("idempotencyKey required");
        }
        return tenantId + ":" + customerId + ":" + idempotencyKey;
    }
}
