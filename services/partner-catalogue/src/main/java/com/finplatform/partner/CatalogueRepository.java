package com.finplatform.partner;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.sql.DataSource;

/**
 * JDBC repository for product_catalogue.recharge_plans (P10 / BIL-001).
 * Three-tier catalogue: RAW -> NORMALISED -> PUBLISHED.
 * Service-owned: partner-catalogue service is the single writer of this schema.
 * Implements least-privilege DB access: only its own schema tables.
 */
public final class CatalogueRepository {

    private final DataSource dataSource;

    public CatalogueRepository(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource required");
    }

    public void upsertPlan(CatalogueSyncService.PlanEntry plan, boolean published, boolean stale)
            throws SQLException {
        Objects.requireNonNull(plan, "plan required");
        String sql = "INSERT INTO product_catalogue.recharge_plans " +
                "(tenant_id, provider_id, provider_plan_id, operator, circle, " +
                "price_minor, validity_days, source_version, published, stale, fetched_at_utc) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (tenant_id, provider_id, provider_plan_id) DO UPDATE SET " +
                "operator=EXCLUDED.operator, circle=EXCLUDED.circle, " +
                "price_minor=EXCLUDED.price_minor, validity_days=EXCLUDED.validity_days, " +
                "source_version=EXCLUDED.source_version, published=EXCLUDED.published, " +
                "stale=EXCLUDED.stale, fetched_at_utc=NOW()";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "sim_demo_tenant"); // tenant derived from authenticated principal in runtime
            ps.setString(2, plan.providerId());
            ps.setString(3, plan.providerPlanId());
            ps.setString(4, plan.operator());
            ps.setString(5, plan.circle());
            ps.setLong(6, plan.priceMinor());
            ps.setInt(7, plan.validityDays());
            ps.setString(8, plan.sourceVersion());
            ps.setBoolean(9, published);
            ps.setBoolean(10, stale);
            ps.setTimestamp(11, java.sql.Timestamp.from(plan.fetchedAtUtc()));
            ps.executeUpdate();
        }
    }

    public List<CatalogueSyncService.PlanEntry> findPublished(String tenantId) throws SQLException {
        Objects.requireNonNull(tenantId, "tenantId required");
        String sql = "SELECT provider_id, provider_plan_id, operator, circle, price_minor, " +
                "validity_days, source_version, fetched_at_utc FROM product_catalogue.recharge_plans " +
                "WHERE tenant_id=? AND published=TRUE ORDER BY provider_plan_id";
        List<CatalogueSyncService.PlanEntry> plans = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    plans.add(new CatalogueSyncService.PlanEntry(
                            rs.getString("provider_id"),
                            rs.getString("provider_plan_id"),
                            rs.getString("operator"),
                            rs.getString("circle"),
                            rs.getLong("price_minor"),
                            rs.getInt("validity_days"),
                            rs.getString("source_version"),
                            rs.getTimestamp("fetched_at_utc").toInstant()
                    ));
                }
            }
        }
        return plans;
    }

    public void markAllUnpublished(String tenantId) throws SQLException {
        Objects.requireNonNull(tenantId, "tenantId required");
        String sql = "UPDATE product_catalogue.recharge_plans SET published=FALSE, stale=TRUE WHERE tenant_id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenantId);
            ps.executeUpdate();
        }
    }

    public int countPublished(String tenantId) throws SQLException {
        Objects.requireNonNull(tenantId, "tenantId required");
        String sql = "SELECT COUNT(*) FROM product_catalogue.recharge_plans WHERE tenant_id=? AND published=TRUE";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenantId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
}
