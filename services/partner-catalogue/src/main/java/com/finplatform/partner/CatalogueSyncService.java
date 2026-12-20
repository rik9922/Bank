package com.finplatform.partner;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Three-tier recharge plan catalogue sync (RAW -> NORMALISED -> PUBLISHED) with
 * failed-sync last-known-good (LKG) preservation and price-diff detection (P10 / BIL-001).
 */
public final class CatalogueSyncService {

    public record PlanEntry(
            String providerId,
            String providerPlanId,
            String operator,
            String circle,
            long priceMinor,
            int validityDays,
            String sourceVersion,
            Instant fetchedAtUtc
    ) {}

    public record SyncOutcome(
            String status, // SUCCESS | FAILED
            boolean preservedLastKnownGood,
            List<String> priceChangedPlanIds,
            int publishedCount
    ) {}

    private List<PlanEntry> rawLayer = List.of();
    private Map<String, PlanEntry> publishedByPlanId = Map.of();
    private boolean stale = false;

    public SyncOutcome sync(List<PlanEntry> incoming, boolean simulateProviderFailure) {
        if (simulateProviderFailure || incoming == null || incoming.isEmpty()) {
            // Failed sync MUST NEVER wipe last-known-good published catalogue (INT-CSS-001)
            this.stale = true;
            return new SyncOutcome("FAILED", true, List.of(), publishedByPlanId.size());
        }

        // Preserve immutable raw snapshot
        this.rawLayer = List.copyOf(incoming);

        Map<String, PlanEntry> nextPublished = new LinkedHashMap<>();
        List<String> priceDiffs = new java.util.ArrayList<>();
        for (PlanEntry plan : incoming) {
            if (plan.priceMinor() <= 0 || plan.validityDays() <= 0) {
                continue; // quarantine invalid records
            }
            PlanEntry previous = publishedByPlanId.get(plan.providerPlanId());
            if (previous != null && previous.priceMinor() != plan.priceMinor()) {
                priceDiffs.add(plan.providerPlanId());
            }
            nextPublished.put(plan.providerPlanId(), plan);
        }
        this.publishedByPlanId = Map.copyOf(nextPublished);
        this.stale = false;
        return new SyncOutcome("SUCCESS", false, List.copyOf(priceDiffs), publishedByPlanId.size());
    }

    public List<PlanEntry> publishedPlans() {
        return List.copyOf(publishedByPlanId.values());
    }

    public List<PlanEntry> rawLayer() {
        return rawLayer;
    }

    public boolean isStale() {
        return stale;
    }
}
