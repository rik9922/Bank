package com.finplatform.lending;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LendingAndMandateTest {

    @Test
    void enforcesFourDistinctRepaymentModels() {
        assertEquals(
                Set.of(RepaymentModel.LOAN_EMI, RepaymentModel.CARD_EMI, RepaymentModel.MERCHANT_EMI, RepaymentModel.RECURRING_SAVINGS),
                Set.of(RepaymentModel.values())
        );
    }

    @Test
    void requiresKfsAndAprAcceptanceBeforeLenderSanction() {
        Instant now = Instant.parse("2026-12-20T12:00:00Z");

        // Cannot mix CARD_EMI into LoanApplication
        assertThrows(IllegalArgumentException.class, () -> new LoanApplication(
                "la_bad", "t1", "c1", "sim-nbfc-lender", 5000000, "INR",
                1450, "sha256_kfs", null, null, LoanApplication.Status.KFS_ISSUED, RepaymentModel.CARD_EMI
        ));

        LoanApplication issued = new LoanApplication(
                "la_1", "t1", "c1", "sim-nbfc-lender", 5000000, "INR",
                1450, "sha256_kfs", null, null, LoanApplication.Status.KFS_ISSUED, RepaymentModel.LOAN_EMI
        );
        // Sanction rejected prior to borrower KFS acceptance
        assertThrows(IllegalStateException.class, () -> issued.recordLenderSanction("LND_REF_1"));

        LoanApplication accepted = issued.acceptKfs(now);
        assertEquals(LoanApplication.Status.ACCEPTED_BY_BORROWER, accepted.status());

        // Blank lender reference rejected
        assertThrows(IllegalArgumentException.class, () -> accepted.recordLenderSanction(" "));

        LoanApplication sanctioned = accepted.recordLenderSanction("LND_REF_1");
        assertEquals(LoanApplication.Status.SANCTIONED_BY_LENDER, sanctioned.status());
        assertEquals("LND_REF_1", sanctioned.lenderDecisionRef());
    }

    @Test
    void enforcesMandateLimitsPauseAndIrreversibleRevocation() {
        Instant now = Instant.parse("2026-12-20T12:00:00Z");
        MandateRecord active = new MandateRecord("m_1", "t1", "c1", "cns_1", 500000, "INR", MandateRecord.Status.ACTIVE, now);
        assertTrue(active.canExecute(450000));
        assertFalse(active.canExecute(600000)); // exceeds cap

        MandateRecord paused = active.pause(now);
        assertFalse(paused.canExecute(10000));

        MandateRecord revoked = paused.revoke(now);
        assertFalse(revoked.canExecute(10000));
        assertThrows(IllegalStateException.class, () -> revoked.pause(now));
        // Original record unchanged
        assertEquals(MandateRecord.Status.ACTIVE, active.status());
    }
}
