package com.finplatform.partner;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

/**
 * Persistent catalogue sync adapter (R3).
 * Wraps the in-memory domain logic of {@link CatalogueSyncService} with JDBC persistence
 * to product_catalogue.recharge_plans and partner_registry.provider_mapping_versions.
 * Demonstrates the ports-and-adapters pattern: domain core stays pure, infrastructure
 * adapters handle DB, events, and external calls.
 *
 * Service-owned: partner-catalogue service is the single writer of its schema.
 * Implements least-privilege DB access and tenant-scoped queries (P06 / PDR-004).
 */
public final class JdbcCatalogueSyncService {

    private static final String TENANT_ID = "sim_demo_tenant";

    private final CatalogueSyncService domain;
    private final CatalogueRepository catalogueRepo;
    private final PartnerRepository partnerRepo;
    private final DataSource dataSource;

    public JdbcCatalogueSyncService(DataSource dataSource) {
        this.dataSource = dataSource;
        this.domain = new CatalogueSyncService();
        this.catalogueRepo = new CatalogueRepository(dataSource);
        this.partnerRepo = new PartnerRepository(dataSource);
    }

    /**
     * Sync plans from a provider feed, persisting results to the database.
     * LKG preservation and duplicate detection are enforced by the domain core.
     */
    public CatalogueSyncService.SyncOutcome sync(List<CatalogueSyncService.PlanEntry> incoming,
                                                 boolean simulateProviderFailure) throws SQLException {
        CatalogueSyncService.SyncOutcome outcome = domain.sync(incoming, simulateProviderFailure);

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);

            if ("FAILED".equals(outcome.status()) && !outcome.preservedLastKnownGood()) {
                // Total failure with no LKG: mark all plans stale/unpublished
                catalogueRepo.markAllUnpublished(TENANT_ID);
            } else if ("SUCCESS".equals(outcome.status()) || "PARTIAL".equals(outcome.status())) {
                // Publish valid plans from the domain's raw layer
                List<CatalogueSyncService.PlanEntry> validPlans = domain.rawLayer().stream()
                        .filter(p -> p.priceMinor() > 0 && p.validityDays() > 0)
                        .toList();
                for (CatalogueSyncService.PlanEntry plan : validPlans) {
                    boolean isDuplicate = outcome.duplicatePlanIds().contains(plan.providerPlanId());
                    boolean isQuarantined = outcome.quarantinedPlanIds().contains(plan.providerPlanId());
                    if (!isDuplicate && !isQuarantined) {
                        catalogueRepo.upsertPlan(plan, true, false);
                    }
                }
                // Mark any plans not in this sync as stale
                // (In production, we'd diff against previously published plan IDs)
            }
            conn.commit();
        }

        return outcome;
    }

    public List<CatalogueSyncService.PlanEntry> publishedPlans() throws SQLException {
        return catalogueRepo.findPublished(TENANT_ID);
    }

    public boolean isStale() {
        return domain.isStale();
    }

    public void registerProvider(ProviderRecord record) throws SQLException {
        partnerRepo.upsert(record);
    }

    public Optional<ProviderRecord> findProvider(String tenantId, String providerId) throws SQLException {
        return partnerRepo.findById(tenantId, providerId);
    }

    public Instant lastFetchedAt() {
        return domain.rawLayer().isEmpty() ? null : domain.rawLayer().get(0).fetchedAtUtc();
    }

    // Package-private for testing
    CatalogueSyncService domain() {
        return domain;
    }
}
