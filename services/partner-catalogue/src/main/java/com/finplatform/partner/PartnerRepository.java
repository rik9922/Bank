package com.finplatform.partner;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.sql.DataSource;

/**
 * JDBC repository for partner_registry.providers (P07 / PRV-002).
 * Service-owned: partner-catalogue service is the single writer of this schema.
 * Implements least-privilege DB access: only its own schema tables.
 */
public final class PartnerRepository {

    private final DataSource dataSource;

    public PartnerRepository(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource required");
    }

    public void upsert(ProviderRecord record) throws SQLException {
        Objects.requireNonNull(record, "record required");
        String sql = "INSERT INTO partner_registry.providers " +
                "(provider_id, tenant_id, category, business_status, technical_status, " +
                "production_auth_status, simulated_health, updated_at_utc) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, NOW()) " +
                "ON CONFLICT (tenant_id, provider_id) DO UPDATE SET " +
                "category=EXCLUDED.category, business_status=EXCLUDED.business_status, " +
                "technical_status=EXCLUDED.technical_status, " +
                "production_auth_status=EXCLUDED.production_auth_status, " +
                "simulated_health=EXCLUDED.simulated_health, updated_at_utc=NOW()";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, record.providerId());
            ps.setString(2, record.tenantId());
            ps.setString(3, record.category());
            ps.setString(4, record.businessStatus().name());
            ps.setString(5, record.technicalStatus().name());
            ps.setString(6, record.productionAuthStatus().name());
            ps.setString(7, record.simulatedHealth().name());
            ps.executeUpdate();
        }
    }

    public Optional<ProviderRecord> findById(String tenantId, String providerId) throws SQLException {
        Objects.requireNonNull(tenantId, "tenantId required");
        Objects.requireNonNull(providerId, "providerId required");
        String sql = "SELECT provider_id, tenant_id, category, business_status, technical_status, " +
                "production_auth_status, simulated_health FROM partner_registry.providers " +
                "WHERE tenant_id=? AND provider_id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenantId);
            ps.setString(2, providerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<ProviderRecord> findByTenant(String tenantId) throws SQLException {
        Objects.requireNonNull(tenantId, "tenantId required");
        String sql = "SELECT provider_id, tenant_id, category, business_status, technical_status, " +
                "production_auth_status, simulated_health FROM partner_registry.providers " +
                "WHERE tenant_id=? ORDER BY provider_id";
        List<ProviderRecord> records = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(mapRow(rs));
                }
            }
        }
        return records;
    }

    public void delete(String tenantId, String providerId) throws SQLException {
        Objects.requireNonNull(tenantId, "tenantId required");
        Objects.requireNonNull(providerId, "providerId required");
        String sql = "DELETE FROM partner_registry.providers WHERE tenant_id=? AND provider_id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenantId);
            ps.setString(2, providerId);
            ps.executeUpdate();
        }
    }

    private ProviderRecord mapRow(ResultSet rs) throws SQLException {
        return new ProviderRecord(
                rs.getString("provider_id"),
                rs.getString("tenant_id"),
                rs.getString("category"),
                ProviderRecord.BusinessStatus.valueOf(rs.getString("business_status")),
                ProviderRecord.TechnicalStatus.valueOf(rs.getString("technical_status")),
                ProviderRecord.ProductionAuthStatus.valueOf(rs.getString("production_auth_status")),
                ProviderRecord.EnvironmentHealth.valueOf(rs.getString("simulated_health"))
        );
    }
}
