package com.finplatform.recon;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ReconciliationAndSubledgerTest {

    @Test
    void detectsAllSeededMismatchTypes() {
        ReconciliationEngine engine = new ReconciliationEngine();
        Instant t0 = Instant.parse("2026-12-20T10:00:00Z");
        Instant tLate = Instant.parse("2026-12-22T12:00:00Z");

        List<ReconciliationEngine.ReconRecord> internal = List.of(
                new ReconciliationEngine.ReconRecord("R_OK", "t1", 50000, "INR", "SUCCESS", t0),
                new ReconciliationEngine.ReconRecord("R_MISS_EXT", "t1", 10000, "INR", "SUCCESS", t0),
                new ReconciliationEngine.ReconRecord("R_DUP", "t1", 20000, "INR", "SUCCESS", t0),
                new ReconciliationEngine.ReconRecord("R_AMT", "t1", 30000, "INR", "SUCCESS", t0),
                new ReconciliationEngine.ReconRecord("R_STS", "t1", 40000, "INR", "PENDING", t0),
                new ReconciliationEngine.ReconRecord("R_LATE", "t1", 60000, "INR", "SUCCESS", t0)
        );

        List<ReconciliationEngine.ReconRecord> external = List.of(
                new ReconciliationEngine.ReconRecord("R_OK", "t1", 50000, "INR", "SUCCESS", t0),
                new ReconciliationEngine.ReconRecord("R_DUP", "t1", 20000, "INR", "SUCCESS", t0),
                new ReconciliationEngine.ReconRecord("R_DUP", "t1", 20000, "INR", "SUCCESS", t0),
                new ReconciliationEngine.ReconRecord("R_AMT", "t1", 29900, "INR", "SUCCESS", t0),
                new ReconciliationEngine.ReconRecord("R_STS", "t1", 40000, "INR", "SUCCESS", t0),
                new ReconciliationEngine.ReconRecord("R_LATE", "t1", 60000, "INR", "SUCCESS", tLate),
                new ReconciliationEngine.ReconRecord("R_MISS_INT", "t1", 70000, "INR", "SUCCESS", t0)
        );

        Map<String, ReconciliationEngine.MatchClassification> byRef = engine.reconcile(internal, external).stream()
                .collect(Collectors.toMap(ReconciliationEngine.ReconResult::referenceId, ReconciliationEngine.ReconResult::classification));

        assertEquals(ReconciliationEngine.MatchClassification.MATCHED, byRef.get("R_OK"));
        assertEquals(ReconciliationEngine.MatchClassification.MISSING_EXTERNAL, byRef.get("R_MISS_EXT"));
        assertEquals(ReconciliationEngine.MatchClassification.MISSING_INTERNAL, byRef.get("R_MISS_INT"));
        assertEquals(ReconciliationEngine.MatchClassification.DUPLICATE_EXTERNAL, byRef.get("R_DUP"));
        assertEquals(ReconciliationEngine.MatchClassification.AMOUNT_MISMATCH, byRef.get("R_AMT"));
        assertEquals(ReconciliationEngine.MatchClassification.STATUS_MISMATCH, byRef.get("R_STS"));
        assertEquals(ReconciliationEngine.MatchClassification.LATE_ARRIVING, byRef.get("R_LATE"));
    }

    @Test
    void enforcesDualControlOnAdjustmentEvidence() {
        Instant now = Instant.now();
        assertThrows(SecurityException.class, () -> new ReconciliationEngine.AdjustmentEvidence(
                "adj_1", "R_AMT", "admin_1", "admin_1", "FEE_ROUND", "self attempt", now
        ));
        ReconciliationEngine.AdjustmentEvidence ok = new ReconciliationEngine.AdjustmentEvidence(
                "adj_2", "R_AMT", "admin_1", "admin_2", "FEE_ROUND", "verified w/ partner", now
        );
        assertEquals("admin_2", ok.approverId());
    }

    @Test
    void enforcesBalancedDoubleEntryOnCommercialSubledger() {
        Instant now = Instant.now();
        CommercialSubledgerEntry.Journal balanced = new CommercialSubledgerEntry.Journal(
                "jrn_1", "tenant_a", "Annual platform licence fee invoice (not bank CBS)", now,
                List.of(
                        new CommercialSubledgerEntry.Line("AR_PARTNER", CommercialSubledgerEntry.Direction.DEBIT, 10000000, "INR"),
                        new CommercialSubledgerEntry.Line("REV_LICENCE", CommercialSubledgerEntry.Direction.CREDIT, 10000000, "INR")
                )
        );
        assertEquals(2, balanced.lines().size());

        assertThrows(IllegalStateException.class, () -> new CommercialSubledgerEntry.Journal(
                "jrn_bad", "tenant_a", "Unbalanced", now,
                List.of(
                        new CommercialSubledgerEntry.Line("AR_PARTNER", CommercialSubledgerEntry.Direction.DEBIT, 10000, "INR"),
                        new CommercialSubledgerEntry.Line("REV_LICENCE", CommercialSubledgerEntry.Direction.CREDIT, 9999, "INR")
                )
        ));
    }
}
