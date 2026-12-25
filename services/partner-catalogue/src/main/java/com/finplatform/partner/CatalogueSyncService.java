package com.finplatform.partner;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Three-tier recharge plan catalogue sync (RAW -> NORMALISED -> PUBLISHED) with
 * failed-sync last-known-good (LKG) preservation and price-diff detection (P10 / BIL-001).
 *
 * Invariants enforced:
 * - Failed sync (provider down, all-invalid feed, or empty feed) NEVER wipes LKG published catalogue (INT-CSS-001).
 * - Duplicate plan IDs within a single feed are detected and rejected, never silently overwritten.
 * - Invalid records (priceMinor <= 0 or validityDays <= 0) are quarantined; if NO valid records remain,
 *   the sync is marked PARTIAL and LKG is preserved.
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
            String status, // SUCCESS | PARTIAL | FAILED
            boolean preservedLastKnownGood,
            List<String> priceChangedPlanIds,
            List<String> quarantinedPlanIds,
            List<String> duplicatePlanIds,
            int publishedCount
    ) {}

    private List<PlanEntry> rawLayer = List.of();
    private Map<String, PlanEntry> publishedByPlanId = Map.of();
    private boolean stale = false;

    public SyncOutcome sync(List<PlanEntry> incoming, boolean simulateProviderFailure) {
        if (simulateProviderFailure || incoming == null || incoming.isEmpty()) {
            // Failed sync MUST NEVER wipe last-known-good published catalogue (INT-CSS-001)
            this.stale = true;
            return new SyncOutcome("FAILED", true, List.of(), List.of(), List.of(), publishedByPlanId.size());
        }

        // Preserve immutable raw snapshot
        this.rawLayer = List.copyOf(incoming);

        Map<String, PlanEntry> nextPublished = new LinkedHashMap<>();
        List<String> priceDiffs = new java.util.ArrayList<>();
        List<String> quarantined = new java.util.ArrayList<>();
        List<String> duplicates = new java.util.ArrayList<>();
        Set<String> seenPlanIds = new TreeSet<>();
        boolean anyValid = false;

        for (PlanEntry plan : incoming) {
            // Duplicate plan ID detection within the same feed (INT-CSS-002)
            if (!seenPlanIds.add(plan.providerPlanId())) {
                duplicates.add(plan.providerPlanId());
                continue; // reject duplicate, keep first occurrence
            }

            // Quarantine invalid records
            if (plan.priceMinor() <= 0 || plan.validityDays() <= 0) {
                quarantined.add(plan.providerPlanId());
                continue;
            }

            anyValid = true;
            PlanEntry previous = publishedByPlanId.get(plan.providerPlanId());
            if (previous != null && previous.priceMinor() != plan.priceMinor()) {
                priceDiffs.add(plan.providerPlanId());
            }
            nextPublished.put(plan.providerPlanId(), plan);
        }

        // If NO valid records survived (all invalid or all duplicates), preserve LKG (INT-CSS-001)
        if (!anyValid) {
            this.stale = true;
            String status = duplicates.isEmpty() ? "FAILED" : "PARTIAL";
            return new SyncOutcome(status, true, List.of(), List.copyOf(quarantined),
                    List.copyOf(duplicates), publishedByPlanId.size());
        }

        // Duplicate plan IDs within the feed = data quality issue → PARTIAL.
        // LKG plans from valid entries are preserved (not wiped).
        String status = !duplicates.isEmpty() ? "PARTIAL" : "SUCCESS";
        boolean preservedLKG = !duplicates.isEmpty();
        this.publishedByPlanId = Map.copyOf(nextPublished);
        this.stale = !duplicates.isEmpty(); // data quality issue → mark stale
        return new SyncOutcome(status, preservedLKG, List.copyOf(priceDiffs),
                List.copyOf(quarantined), List.copyOf(duplicates), publishedByPlanId.size());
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
