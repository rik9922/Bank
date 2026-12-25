package com.finplatform.partner;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PartnerAndCatalogueTest {

    @Test
    void enforcesFourAxisProviderStatesAndProductionGate() {
        ProviderRecord sandboxBank = new ProviderRecord(
                "sim-bank-alpha", "tenant_a", "BANK",
                ProviderRecord.BusinessStatus.APPROVED,
                ProviderRecord.TechnicalStatus.SANDBOX,
                ProviderRecord.ProductionAuthStatus.NOT_REQUESTED,
                ProviderRecord.EnvironmentHealth.HEALTHY
        );
        assertFalse(sandboxBank.canServeProduction());
        assertThrows(IllegalStateException.class, () -> sandboxBank.activateProduction(true, true));

        ProviderRecord readyBank = new ProviderRecord(
                "sim-bank-alpha", "tenant_a", "BANK",
                ProviderRecord.BusinessStatus.APPROVED,
                ProviderRecord.TechnicalStatus.READY,
                ProviderRecord.ProductionAuthStatus.PENDING,
                ProviderRecord.EnvironmentHealth.HEALTHY
        );
        assertThrows(IllegalStateException.class, () -> readyBank.activateProduction(false, true));
        assertThrows(IllegalStateException.class, () -> readyBank.activateProduction(true, false));

        ProviderRecord live = readyBank.activateProduction(true, true);
        assertTrue(live.canServeProduction());
    }

    @Test
    void mapsTwoDifferentBankSchemasIntoOneCanonicalModel() {
        CanonicalAccountMapper mapper = new CanonicalAccountMapper();
        CanonicalAccountMapper.CanonicalAccount alpha = mapper.mapFromAlpha("tenant_a", Map.of(
                "acct_id", "a_1",
                "masked_no", "XXXX 4821",
                "avail_paise", "12450000",
                "acct_state", "ACT",
                "as_of_utc", "2026-12-20T12:00:00Z"
        ));
        CanonicalAccountMapper.CanonicalAccount beta = mapper.mapFromBeta("tenant_a", Map.of(
                "accountId", "b_2",
                "displayMask", "XXXX 9901",
                "balanceMinorUnits", "12450000",
                "statusCode", "OPEN_OK",
                "sourceTime", "2026-12-20T12:00:00Z"
        ));
        assertEquals(alpha.availableBalanceMinor(), beta.availableBalanceMinor());
        assertEquals("ACTIVE", alpha.normalisedStatus());
        assertEquals("ACTIVE", beta.normalisedStatus());
        assertEquals("ACT", alpha.rawStatus());
        assertEquals("OPEN_OK", beta.rawStatus());
        assertNotEquals(alpha.mappingVersion(), beta.mappingVersion());
    }

    @Test
    void preservesLastKnownGoodCatalogueOnFailedSyncAndDetectsPriceDiffs() {
        CatalogueSyncService sync = new CatalogueSyncService();
        Instant now = Instant.parse("2026-12-20T12:00:00Z");

        CatalogueSyncService.SyncOutcome first = sync.sync(List.of(
                new CatalogueSyncService.PlanEntry("sim-telco", "P299", "OP_A", "DL", 29900, 28, "v1", now),
                new CatalogueSyncService.PlanEntry("sim-telco", "BAD", "OP_A", "DL", 0, 28, "v1", now) // quarantined
        ), false);
        assertEquals("SUCCESS", first.status());
        assertEquals(1, first.publishedCount());
        assertFalse(sync.isStale());

        // Simulated sync failure MUST preserve last-known-good plan & mark stale
        CatalogueSyncService.SyncOutcome failed = sync.sync(List.of(), true);
        assertEquals("FAILED", failed.status());
        assertTrue(failed.preservedLastKnownGood());
        assertEquals(1, failed.publishedCount());
        assertTrue(sync.isStale());
        assertEquals("P299", sync.publishedPlans().getFirst().providerPlanId());

        // ALL-INVALID feed must NOT wipe LKG (INT-CSS-001, AUD-015)
        CatalogueSyncService.SyncOutcome allInvalid = sync.sync(List.of(
                new CatalogueSyncService.PlanEntry("sim-telco", "INV1", "OP_A", "DL", 0, 28, "v1", now),
                new CatalogueSyncService.PlanEntry("sim-telco", "INV2", "OP_A", "DL", 100, 0, "v1", now)
        ), false);
        assertEquals("FAILED", allInvalid.status());
        assertTrue(allInvalid.preservedLastKnownGood());
        assertEquals(2, allInvalid.quarantinedPlanIds().size());
        assertEquals(1, sync.publishedPlans().size());
        assertEquals("P299", sync.publishedPlans().getFirst().providerPlanId());
        assertTrue(sync.isStale());

        // Duplicate plan IDs must NOT silently overwrite (INT-CSS-002, AUD-015)
        CatalogueSyncService.SyncOutcome dupes = sync.sync(List.of(
                new CatalogueSyncService.PlanEntry("sim-telco", "P299", "OP_A", "DL", 29900, 28, "v1", now),
                new CatalogueSyncService.PlanEntry("sim-telco", "P299", "OP_A", "DL", 59900, 28, "v1", now) // duplicate
        ), false);
        assertEquals("PARTIAL", dupes.status());
        assertTrue(dupes.preservedLastKnownGood());
        assertEquals(1, dupes.duplicatePlanIds().size());
        assertEquals("P299", dupes.duplicatePlanIds().getFirst());
        assertTrue(sync.isStale());
        assertEquals(1, sync.publishedPlans().size());

        // Price change detected explicitly
        CatalogueSyncService.SyncOutcome updated = sync.sync(List.of(
                new CatalogueSyncService.PlanEntry("sim-telco", "P299", "OP_A", "DL", 34900, 28, "v2", now)
        ), false);
        assertEquals(List.of("P299"), updated.priceChangedPlanIds());
        assertFalse(sync.isStale());
    }
}
