package com.finplatform.recon;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Reconciliation matching engine detecting missing, duplicate, late-arriving, amount-mismatch,
 * and status-mismatch breaks without mutating original source records (P19 / REC-002).
 */
public final class ReconciliationEngine {

    public record ReconRecord(
            String referenceId,
            String tenantId,
            long amountMinor,
            String currency,
            String status,
            Instant occurredAtUtc
    ) {}

    public enum MatchClassification {
        MATCHED,
        MISSING_EXTERNAL,
        MISSING_INTERNAL,
        DUPLICATE_EXTERNAL,
        AMOUNT_MISMATCH,
        STATUS_MISMATCH,
        LATE_ARRIVING
    }

    public record ReconResult(
            String referenceId,
            MatchClassification classification,
            String detail
    ) {}

    public record AdjustmentEvidence(
            String adjustmentId,
            String referenceId,
            String initiatorId,
            String approverId,
            String reasonCode,
            String note,
            Instant approvedAtUtc
    ) {
        public AdjustmentEvidence {
            Objects.requireNonNull(adjustmentId, "adjustmentId");
            Objects.requireNonNull(referenceId, "referenceId");
            Objects.requireNonNull(initiatorId, "initiatorId");
            Objects.requireNonNull(approverId, "approverId");
            Objects.requireNonNull(reasonCode, "reasonCode");
            if (initiatorId.equals(approverId)) {
                throw new SecurityException("Dual control violation: adjustment approver must differ from initiator");
            }
        }
    }

    private static final long LATE_THRESHOLD_SECONDS = 24L * 3600L;

    public List<ReconResult> reconcile(List<ReconRecord> internal, List<ReconRecord> external) {
        Map<String, ReconRecord> internalByRef = new LinkedHashMap<>();
        for (ReconRecord r : internal) {
            internalByRef.put(r.referenceId(), r);
        }

        Map<String, List<ReconRecord>> externalByRef = new LinkedHashMap<>();
        for (ReconRecord r : external) {
            externalByRef.computeIfAbsent(r.referenceId(), _ -> new ArrayList<>()).add(r);
        }

        List<ReconResult> results = new ArrayList<>();
        for (ReconRecord intRec : internalByRef.values()) {
            List<ReconRecord> extMatches = externalByRef.get(intRec.referenceId());
            if (extMatches == null || extMatches.isEmpty()) {
                results.add(new ReconResult(intRec.referenceId(), MatchClassification.MISSING_EXTERNAL,
                        "Present internally; missing from partner statement"));
                continue;
            }
            if (extMatches.size() > 1) {
                results.add(new ReconResult(intRec.referenceId(), MatchClassification.DUPLICATE_EXTERNAL,
                        "External statement contains " + extMatches.size() + " rows"));
                continue;
            }
            ReconRecord extRec = extMatches.getFirst();
            if (intRec.amountMinor() != extRec.amountMinor() || !intRec.currency().equals(extRec.currency())) {
                results.add(new ReconResult(intRec.referenceId(), MatchClassification.AMOUNT_MISMATCH,
                        "Internal=" + intRec.amountMinor() + " vs External=" + extRec.amountMinor()));
            } else if (!intRec.status().equals(extRec.status())) {
                results.add(new ReconResult(intRec.referenceId(), MatchClassification.STATUS_MISMATCH,
                        "Internal=" + intRec.status() + " vs External=" + extRec.status()));
            } else if (Math.abs(extRec.occurredAtUtc().getEpochSecond() - intRec.occurredAtUtc().getEpochSecond())
                    > LATE_THRESHOLD_SECONDS) {
                results.add(new ReconResult(intRec.referenceId(), MatchClassification.LATE_ARRIVING,
                        "Settlement timestamp lagged >24h"));
            } else {
                results.add(new ReconResult(intRec.referenceId(), MatchClassification.MATCHED, "Exact match"));
            }
        }

        for (String extRef : externalByRef.keySet()) {
            if (!internalByRef.containsKey(extRef)) {
                results.add(new ReconResult(extRef, MatchClassification.MISSING_INTERNAL,
                        "Present in partner statement; missing internally"));
            }
        }
        return List.copyOf(results);
    }
}
