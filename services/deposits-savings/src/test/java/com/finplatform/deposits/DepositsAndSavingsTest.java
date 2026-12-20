package com.finplatform.deposits;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class DepositsAndSavingsTest {

    private static final Instant NOW = Instant.parse("2026-12-20T12:00:00Z");

    @Test
    void savingsGoalUsesIntegerMinorUnitsAndBlocksPlatformCustody() {
        assertThrows(IllegalArgumentException.class, () -> new SavingsGoal(
                "g_bad", "t1", "c1", "sim-bank-alpha", "Bad",
                100_000L, 0L, "INR", "ACTIVE", true, NOW
        ));

        SavingsGoal g = new SavingsGoal(
                "g_1", "t1", "c1", "sim-bank-alpha", "Emergency Fund",
                100_000L, 25_000L, "INR", "ACTIVE", false, NOW
        );
        assertEquals(2500, g.progressBps());

        SavingsGoal achieved = g.recordContribution(75_000L, NOW.plusSeconds(60));
        assertEquals(100_000L, achieved.contributedMinor());
        assertEquals("ACHIEVED", achieved.status());
        assertEquals(10_000, achieved.progressBps());
        assertThrows(IllegalStateException.class, () -> achieved.recordContribution(100L, NOW.plusSeconds(120)));
    }

    @Test
    void depositReferenceEnforcesIssuerProvenanceAndIntegerInterestMath() {
        assertThrows(IllegalArgumentException.class, () -> new DepositReference(
                "d_bad", "t1", "c1", "sim-bank-beta", "FD",
                500_000L, "INR", 725, 365, true,
                "Premature closure penalty 1%", "SIMULATED", NOW
        ));
        assertThrows(IllegalArgumentException.class, () -> new DepositReference(
                "d_bad2", "t1", "c1", "sim-bank-beta", "FD",
                500_000L, "INR", 725, 365, false,
                "   ", "SIMULATED", NOW
        ));

        DepositReference fd = new DepositReference(
                "d_1", "t1", "c1", "sim-bank-beta", "FD",
                10_000_000L, "INR", 725, 365, false,
                "Premature closure incurs 1% penalty per partner terms", "SIMULATED", NOW
        );
        assertEquals(725_000L, fd.indicativeSimpleInterestMinor());
    }

    @Test
    void rewardsLedgerIsIdempotentAndPreventsOverRedemption() {
        RewardsLedger ledger = new RewardsLedger();
        ledger.earn("evt_1", "t1", "c1", 250L, "BILL_PAY_BONUS", NOW);
        ledger.earn("evt_1", "t1", "c1", 250L, "BILL_PAY_BONUS", NOW); // duplicate retry
        assertEquals(250L, ledger.balancePoints("t1", "c1"));

        assertThrows(IllegalStateException.class, () ->
                ledger.redeem("red_too_big", "t1", "c1", 300L, "VOUCHER", NOW)
        );

        ledger.redeem("red_1", "t1", "c1", 100L, "VOUCHER", NOW);
        ledger.redeem("red_1", "t1", "c1", 100L, "VOUCHER", NOW); // idempotent replay
        assertEquals(150L, ledger.balancePoints("t1", "c1"));
    }
}
