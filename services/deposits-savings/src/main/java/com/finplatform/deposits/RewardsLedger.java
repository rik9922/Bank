package com.finplatform.deposits;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Idempotent integer-point rewards ledger for P17 (SIMULATED baseline).
 * Prevents duplicate awards on webhook/event retries and prevents spending below zero.
 */
public final class RewardsLedger {

    public record RewardEntry(
            String idempotencyKey,
            String tenantId,
            String customerId,
            String kind,
            long pointsDelta,
            String reasonCode,
            Instant recordedAtUtc
    ) {}

    private final Map<String, RewardEntry> byKey = new HashMap<>();
    private final List<RewardEntry> entries = new ArrayList<>();

    public synchronized RewardEntry earn(
            String idempotencyKey,
            String tenantId,
            String customerId,
            long points,
            String reasonCode,
            Instant recordedAtUtc
    ) {
        Objects.requireNonNull(idempotencyKey, "idempotencyKey required");
        if (points <= 0) {
            throw new IllegalArgumentException("Earned points must be > 0");
        }
        String composite = tenantId + ":" + customerId + ":" + idempotencyKey;
        RewardEntry existing = byKey.get(composite);
        if (existing != null) {
            return existing;
        }
        RewardEntry entry = new RewardEntry(idempotencyKey, tenantId, customerId, "EARN", points, reasonCode, recordedAtUtc);
        byKey.put(composite, entry);
        entries.add(entry);
        return entry;
    }

    public synchronized RewardEntry redeem(
            String idempotencyKey,
            String tenantId,
            String customerId,
            long points,
            String reasonCode,
            Instant recordedAtUtc
    ) {
        Objects.requireNonNull(idempotencyKey, "idempotencyKey required");
        if (points <= 0) {
            throw new IllegalArgumentException("Redeemed points must be > 0");
        }
        String composite = tenantId + ":" + customerId + ":" + idempotencyKey;
        RewardEntry existing = byKey.get(composite);
        if (existing != null) {
            return existing;
        }
        long current = balancePoints(tenantId, customerId);
        if (current < points) {
            throw new IllegalStateException("Insufficient reward points: have=" + current + ", need=" + points);
        }
        RewardEntry entry = new RewardEntry(idempotencyKey, tenantId, customerId, "REDEEM", -points, reasonCode, recordedAtUtc);
        byKey.put(composite, entry);
        entries.add(entry);
        return entry;
    }

    public synchronized long balancePoints(String tenantId, String customerId) {
        long sum = 0;
        for (RewardEntry e : entries) {
            if (e.tenantId().equals(tenantId) && e.customerId().equals(customerId)) {
                sum = Math.addExact(sum, e.pointsDelta());
            }
        }
        return sum;
    }
}
