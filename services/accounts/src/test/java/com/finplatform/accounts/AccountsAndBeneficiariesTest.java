package com.finplatform.accounts;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class AccountsAndBeneficiariesTest {

    private static final Instant NOW = Instant.parse("2026-12-20T12:00:00Z");

    @Test
    void accountSnapshotEnforcesMaskingSourceAuthorityAndStaleness() {
        assertThrows(IllegalArgumentException.class, () -> new AccountSnapshot(
                "a1", "t1", "u1", "sim-bank-alpha", "123456789012",
                500_000L, "INR", "ACTIVE", false, NOW
        ));
        assertThrows(IllegalArgumentException.class, () -> new AccountSnapshot(
                "a2", "t1", "u1", "sim-bank-alpha", "XXXX 4821",
                500_000L, "INR", "ACTIVE", true, NOW
        ));

        var snap = new AccountSnapshot(
                "a3", "t1", "u1", "sim-bank-alpha", "XXXX 4821",
                500_000L, "INR", "ACTIVE", false, NOW.minus(Duration.ofMinutes(10))
        );
        assertTrue(snap.isStale(NOW));
        assertDoesNotThrow(() -> snap.assertStatementAccess("t1", "u1"));
        assertThrows(SecurityException.class, () -> snap.assertStatementAccess("t2", "u1"));
        assertThrows(SecurityException.class, () -> snap.assertStatementAccess("t1", "u2"));
    }

    @Test
    void closureRequestRequiresStepUpAndBlocksAiOrigin() {
        var snap = new AccountSnapshot(
                "a3", "t1", "u1", "sim-bank-alpha", "XXXX 4821",
                500_000L, "INR", "ACTIVE", false, NOW
        );
        assertThrows(SecurityException.class, () -> snap.requestBankClosure(true, true, NOW));
        assertThrows(SecurityException.class, () -> snap.requestBankClosure(false, false, NOW));

        var req = snap.requestBankClosure(true, false, NOW.plusSeconds(30));
        assertEquals("CLOSURE_REQUESTED", req.status());
    }

    @Test
    void beneficiaryEnforcesCoolingWindowAndRetainsDeleteHistory() {
        var b = Beneficiary.register(
                "ben_1", "t1", "u1", "Sample Payee", "XXXX 9012", "SIMB0000123", NOW
        );
        assertFalse(b.canTransferAt(NOW.plus(Duration.ofHours(1))));
        assertThrows(IllegalStateException.class, () -> b.activateIfCoolingComplete(NOW.plus(Duration.ofHours(1))));

        var afterCooling = NOW.plus(Duration.ofHours(24));
        assertTrue(b.canTransferAt(afterCooling));
        var active = b.activateIfCoolingComplete(afterCooling);
        assertEquals("ACTIVE", active.status());

        var deleted = active.softDelete(afterCooling.plusSeconds(60));
        assertEquals("DELETED", deleted.status());
        assertNotNull(deleted.deletedAtUtc());
        assertFalse(deleted.canTransferAt(afterCooling.plusSeconds(120)));
    }
}
