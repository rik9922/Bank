package com.finplatform.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.Executors;

/**
 * Runnable Java 25 LTS vertical slice connecting:
 *   HTTP API (:8088) -> PostgreSQL (platform_dev) -> RabbitMQ 4.2 HTTP API -> Local Simulators (:8099)
 *
 * Strictly SIMULATED mode; zero real PII, funds, or production credentials.
 */
public final class PlatformApiServer {

    private final String dbUrl;
    private final String dbUser;
    private final String dbPass;
    private final String simBaseUrl;
    private final String rmqMgmtUrl;
    private final String rmqAuthHeader;
    private final String webhookSecret;
    private final boolean strictJwt;
    private final String oidcIssuer;
    private final String oidcAudience;
    private final String jwksUri;
    private volatile java.security.interfaces.RSAPublicKey cachedJwksKey;
    private volatile Instant jwksFetchedAt = Instant.EPOCH;
    private final HttpClient httpClient;

    public PlatformApiServer() {
        this.dbUrl = env("DB_URL", "jdbc:postgresql://127.0.0.1:5433/platform_dev");
        this.dbUser = env("DB_USER", "platform_local");
        this.dbPass = env("DB_PASS", "change_me_local_only_pg");
        this.simBaseUrl = env("SIM_BASE_URL", "http://127.0.0.1:8099");
        this.rmqMgmtUrl = env("RMQ_MGMT_URL", "http://127.0.0.1:15672");
        String rmqUser = env("RABBITMQ_DEFAULT_USER", "platform_local");
        String rmqPass = env("RABBITMQ_DEFAULT_PASS", "change_me_local_only_rmq");
        this.rmqAuthHeader = "Basic " + Base64.getEncoder()
                .encodeToString((rmqUser + ":" + rmqPass).getBytes(StandardCharsets.UTF_8));
        this.webhookSecret = env("SIM_WEBHOOK_SECRET", "sim_only_hmac_secret_v1");
        this.strictJwt = "STRICT_JWT".equalsIgnoreCase(env("AUTH_MODE", "LOCAL_SIMULATED"));
        this.oidcIssuer = env("OIDC_ISSUER", "http://localhost:8081/realms/finplatform-simulated");
        this.oidcAudience = env("OIDC_AUDIENCE", "finplatform-api");
        this.jwksUri = env("OIDC_JWKS_URI", oidcIssuer + "/protocol/openid-connect/certs");
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(3))
                .build();
    }

    private JwtVerifier.JwtClaims enforceAuthIfStrict(HttpExchange ex) throws IOException {
        if (!strictJwt) return null;
        String auth = ex.getRequestHeaders().getFirst("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            sendJson(ex, 401, "{\"error\":\"missing_bearer_token\",\"auth_mode\":\"STRICT_JWT\"}");
            return null;
        }
        String token = auth.substring("Bearer ".length()).trim();
        try {
            if (cachedJwksKey == null) {
                refreshJwksKey();
            }
            return JwtVerifier.verify(token, cachedJwksKey, oidcIssuer, oidcAudience, Instant.now());
        } catch (SecurityException firstErr) {
            // Bounded refresh (max once per 30s) to support Keycloak RS256 key rotation safely.
            if (Duration.between(jwksFetchedAt, Instant.now()).compareTo(Duration.ofSeconds(30)) > 0) {
                try {
                    refreshJwksKey();
                    return JwtVerifier.verify(token, cachedJwksKey, oidcIssuer, oidcAudience, Instant.now());
                } catch (Exception retryErr) {
                    sendJson(ex, 401, "{\"error\":\"invalid_jwt\",\"detail\":\"" + SliceSupport.escapeJson(retryErr.getMessage()) + "\"}");
                    return null;
                }
            }
            sendJson(ex, 401, "{\"error\":\"invalid_jwt\",\"detail\":\"" + SliceSupport.escapeJson(firstErr.getMessage()) + "\"}");
            return null;
        } catch (Exception e) {
            sendJson(ex, 401, "{\"error\":\"invalid_jwt\",\"detail\":\"" + SliceSupport.escapeJson(e.getMessage()) + "\"}");
            return null;
        }
    }

    private synchronized void refreshJwksKey() {
        cachedJwksKey = JwksKeyLoader.fetchFromKeycloak(jwksUri);
        jwksFetchedAt = Instant.now();
    }

    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? fallback : v;
    }

    private Connection openDb() throws SQLException {
        return DriverManager.getConnection(dbUrl, dbUser, dbPass);
    }

    private void applyCors(HttpExchange ex) {
        String origin = ex.getRequestHeaders().getFirst("Origin");
        if (SliceSupport.isAllowedLocalOrigin(origin)) {
            ex.getResponseHeaders().set("Access-Control-Allow-Origin", origin);
            ex.getResponseHeaders().set("Vary", "Origin");
            ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, X-Event-Timestamp, X-Signature-256");
        }
    }

    private boolean handlePreflight(HttpExchange ex) throws IOException {
        applyCors(ex);
        if ("OPTIONS".equals(ex.getRequestMethod())) {
            ex.sendResponseHeaders(204, -1);
            ex.close();
            return true;
        }
        return false;
    }

    private void sendJson(HttpExchange ex, int status, String json) throws IOException {
        applyCors(ex);
        byte[] out = (json + "\n").getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().set("X-Platform-Mode", "SIMULATED");
        ex.sendResponseHeaders(status, out.length);
        try (var os = ex.getResponseBody()) {
            os.write(out);
        }
    }

    private void handleHealth(HttpExchange ex) throws IOException {
        if (handlePreflight(ex)) return;
        try (Connection c = openDb();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT count(*) FROM information_schema.tables WHERE table_schema NOT IN ('pg_catalog','information_schema','public')"
             );
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            int tables = rs.getInt(1);
            sendJson(ex, 200, "{\"status\":\"ok\",\"mode\":\"SIMULATED\",\"db_tables\":" + tables + "}");
        } catch (SQLException e) {
            sendJson(ex, 503, "{\"status\":\"degraded\",\"mode\":\"SIMULATED\",\"error\":\"" + SliceSupport.escapeJson(e.getMessage()) + "\"}");
        }
    }

    private void handleSimAccounts(HttpExchange ex) throws IOException {
        if (handlePreflight(ex)) return;
        if (strictJwt && enforceAuthIfStrict(ex) == null) return;
        try {
            var alphaReq = HttpRequest.newBuilder(URI.create(simBaseUrl + "/providers/sim-bank-alpha/accounts"))
                    .timeout(Duration.ofSeconds(3)).GET().build();
            var betaReq = HttpRequest.newBuilder(URI.create(simBaseUrl + "/providers/sim-bank-beta/accounts"))
                    .timeout(Duration.ofSeconds(3)).GET().build();
            var alphaResp = httpClient.send(alphaReq, HttpResponse.BodyHandlers.ofString());
            var betaResp = httpClient.send(betaReq, HttpResponse.BodyHandlers.ofString());
            if (alphaResp.statusCode() != 200 || betaResp.statusCode() != 200) {
                sendJson(ex, 502, "{\"error\":\"simulator_upstream_error\",\"mode\":\"SIMULATED\"}");
                return;
            }
            String aCanon = SliceSupport.canonicalizeAlphaAccount(alphaResp.body());
            String bCanon = SliceSupport.canonicalizeBetaAccount(betaResp.body());
            sendJson(ex, 200, "{\"mode\":\"SIMULATED\",\"accounts\":[" + aCanon + "," + bCanon + "]}");
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            sendJson(ex, 504, "{\"error\":\"interrupted\",\"mode\":\"SIMULATED\"}");
        }
    }

    private void handlePayments(HttpExchange ex) throws IOException {
        if (handlePreflight(ex)) return;
        JwtVerifier.JwtClaims claims = strictJwt ? enforceAuthIfStrict(ex) : null;
        if (strictJwt && claims == null) return;
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        if ("GET".equals(method) && "/api/v1/payments".equals(path)) {
            handleListPayments(ex, claims);
            return;
        }
        if ("GET".equals(method) && path.startsWith("/api/v1/payments/")) {
            String paymentId = path.substring("/api/v1/payments/".length());
            handleGetPayment(ex, paymentId, claims);
            return;
        }
        if (!"POST".equals(method)) {
            sendJson(ex, 405, "{\"error\":\"method_not_allowed\"}");
            return;
        }

        byte[] bodyBytes = ex.getRequestBody().readNBytes(65_537);
        if (!ApiAuthPolicy.isPayloadSizeAllowed(bodyBytes.length, 65_536)) {
            sendJson(ex, 413, "{\"error\":\"payload_too_large\"}");
            return;
        }
        String body = new String(bodyBytes, StandardCharsets.UTF_8);
        String tenantId = SliceSupport.extractJsonString(body, "tenant_id");
        String customerId = SliceSupport.extractJsonString(body, "customer_id");
        String idemKey = SliceSupport.extractJsonString(body, "idempotency_key");
        Long amountMinor = SliceSupport.extractJsonLong(body, "amount_minor");
        if (tenantId == null || customerId == null || idemKey == null || amountMinor == null || amountMinor <= 0) {
            sendJson(ex, 400, "{\"error\":\"invalid_payment_request\"}");
            return;
        }
        String authErr = ApiAuthPolicy.checkPaymentAccess(claims, tenantId, customerId);
        if (authErr != null) {
            sendJson(ex, 403, "{\"error\":\"" + authErr + "\"}");
            return;
        }

        String paymentId = "pay_" + UUID.randomUUID().toString().substring(0, 10);
        String eventId = "evt_" + UUID.randomUUID().toString().substring(0, 10);

        try (Connection conn = openDb()) {
            conn.setAutoCommit(false);

            // STEP 1: Reserve idempotency durably BEFORE any external provider call (AUD-003).
            // INSERT ... ON CONFLICT guarantees exactly-one reservation even under
            // concurrent duplicate-key submits.
            String insertSql = "INSERT INTO payments.payment_intents " +
                    "(payment_id, tenant_id, customer_id, idempotency_key, provider_id, " +
                    "amount_minor, currency, status, raw_provider_status, mapping_version, state_version) " +
                    "VALUES (?, ?, ?, ?, ?, ?, 'INR', 'SUBMITTED', 'RESERVED_IDEMPOTENT', 'upi-sim-v1', 1) " +
                    "ON CONFLICT (tenant_id, customer_id, idempotency_key) DO NOTHING";
            boolean reserved;
            try (PreparedStatement ins = conn.prepareStatement(insertSql)) {
                ins.setString(1, paymentId);
                ins.setString(2, tenantId);
                ins.setString(3, customerId);
                ins.setString(4, idemKey);
                ins.setString(5, "sim-upi-psp");
                ins.setLong(6, amountMinor);
                reserved = ins.executeUpdate() == 1;
            }

            if (!reserved) {
                // Idempotency replay — return the existing record, never submit again (AUD-003).
                try (PreparedStatement find = conn.prepareStatement(
                        "SELECT payment_id, status, amount_minor, utr_ref FROM payments.payment_intents WHERE tenant_id=? AND customer_id=? AND idempotency_key=?")) {
                    find.setString(1, tenantId);
                    find.setString(2, customerId);
                    find.setString(3, idemKey);
                    try (ResultSet rs = find.executeQuery()) {
                        if (rs.next()) {
                            conn.commit();
                            String utr = rs.getString("utr_ref");
                            sendJson(ex, 200, String.format(
                                    "{\"payment_id\":\"%s\",\"status\":\"%s\",\"amount_minor\":%d,\"utr_ref\":%s,\"idempotent_replay\":true,\"mode\":\"SIMULATED\"}",
                                    SliceSupport.escapeJson(rs.getString("payment_id")),
                                    SliceSupport.escapeJson(rs.getString("status")),
                                    rs.getLong("amount_minor"),
                                    utr == null ? "null" : "\"" + SliceSupport.escapeJson(utr) + "\""
                            ));
                            return;
                        }
                    }
                }
                sendJson(ex, 409, "{\"error\":\"idempotency_conflict\"}");
                return;
            }

            // Call live sim-upi-psp simulator.
            // AUD-004: provider HTTP 200/201 is an acknowledgement → PENDING, never SUCCESS.
            String simPayload = String.format(
                    "{\"idempotency_key\":\"%s\",\"amount_minor\":%d,\"currency\":\"INR\"}",
                    SliceSupport.escapeJson(idemKey), amountMinor
            );
            String finalStatus;
            String rawStatus;
            String utrRef = null;
            int httpOut;
            try {
                var req = HttpRequest.newBuilder(URI.create(simBaseUrl + "/providers/sim-upi-psp/payments"))
                        .header("Content-Type", "application/json")
                        .timeout(Duration.ofSeconds(3))
                        .POST(HttpRequest.BodyPublishers.ofString(simPayload))
                        .build();
                var resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() == 201 || resp.statusCode() == 200) {
                    finalStatus = "PENDING";
                    rawStatus = "HTTP_" + resp.statusCode() + "_ACK";
                    utrRef = SliceSupport.extractJsonString(resp.body(), "utr_ref");
                    httpOut = 202;
                } else if (resp.statusCode() == 504) {
                    finalStatus = "UNKNOWN";
                    rawStatus = "TIMEOUT_AFTER_SUBMIT";
                    httpOut = 202;
                } else {
                    finalStatus = "FAILED";
                    rawStatus = "HTTP_" + resp.statusCode();
                    httpOut = 502;
                }
            } catch (Exception netErr) {
                finalStatus = "UNKNOWN";
                rawStatus = "NETWORK_TIMEOUT";
                httpOut = 202;
            }

            // STEP 3: Advance payment state via the tested state machine (AUD-002).
            // SUBMITTED -> PENDING/UNKNOWN/FAILED (never SUCCESS from an ACK).
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE payments.payment_intents SET status=?, raw_provider_status=?, state_version=state_version+1, utr_ref=?, updated_at_utc=NOW() WHERE payment_id=?"
            )) {
                upd.setString(1, finalStatus);
                upd.setString(2, rawStatus);
                upd.setString(3, utrRef);
                upd.setString(4, paymentId);
                upd.executeUpdate();
            }

            String eventPayload = String.format(
                    "{\"eventId\":\"%s\",\"paymentId\":\"%s\",\"tenantId\":\"%s\",\"status\":\"%s\",\"mode\":\"SIMULATED\"}",
                    eventId, paymentId, SliceSupport.escapeJson(tenantId), finalStatus
            );
            try (PreparedStatement outbox = conn.prepareStatement(
                    "INSERT INTO payments.outbox_events (event_id,tenant_id,event_type,payload) VALUES (?,?,?,?::jsonb)"
            )) {
                outbox.setString(1, eventId);
                outbox.setString(2, tenantId);
                outbox.setString(3, "payment.state.changed.v1");
                outbox.setString(4, eventPayload);
                outbox.executeUpdate();
            }
            conn.commit();

            // Best-effort outbox relay to RabbitMQ 4.2 (row remains in outbox_events if RMQ unavailable)
            boolean published = tryPublishToRabbitMq("payment.state.changed.v1", eventPayload);
            if (published) {
                try (PreparedStatement mark = conn.prepareStatement(
                        "UPDATE payments.outbox_events SET published_at_utc = NOW() WHERE event_id = ?"
                )) {
                    mark.setString(1, eventId);
                    mark.executeUpdate();
                    conn.commit();
                }
            }

            sendJson(ex, httpOut, String.format(
                    "{\"payment_id\":\"%s\",\"status\":\"%s\",\"amount_minor\":%d,\"utr_ref\":%s,\"outbox_event_id\":\"%s\",\"rmq_published\":%s,\"idempotent_replay\":false,\"mode\":\"SIMULATED\"}",
                    paymentId, finalStatus, amountMinor,
                    utrRef == null ? "null" : "\"" + SliceSupport.escapeJson(utrRef) + "\"",
                    eventId, published
            ));
        } catch (SQLException e) {
            sendJson(ex, 500, "{\"error\":\"db_error\",\"detail\":\"" + SliceSupport.escapeJson(e.getMessage()) + "\"}");
        }
    }

    private void handleGetPayment(HttpExchange ex, String paymentId, JwtVerifier.JwtClaims claims) throws IOException {
        try (Connection conn = openDb();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT payment_id, tenant_id, customer_id, status, raw_provider_status, amount_minor, utr_ref FROM payments.payment_intents WHERE payment_id = ?"
             )) {
            ps.setString(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    sendJson(ex, 404, "{\"error\":\"not_found\"}");
                    return;
                }
                String rowTenant = rs.getString("tenant_id");
                String rowCustomer = rs.getString("customer_id");
                String authErr = ApiAuthPolicy.checkPaymentAccess(claims, rowTenant, rowCustomer);
                if (authErr != null) {
                    sendJson(ex, 403, "{\"error\":\"" + authErr + "\"}");
                    return;
                }
                String utr = rs.getString("utr_ref");
                sendJson(ex, 200, String.format(
                        "{\"payment_id\":\"%s\",\"tenant_id\":\"%s\",\"status\":\"%s\",\"raw_provider_status\":\"%s\",\"amount_minor\":%d,\"utr_ref\":%s,\"mode\":\"SIMULATED\"}",
                        SliceSupport.escapeJson(rs.getString("payment_id")),
                        SliceSupport.escapeJson(rowTenant),
                        SliceSupport.escapeJson(rs.getString("status")),
                        SliceSupport.escapeJson(rs.getString("raw_provider_status")),
                        rs.getLong("amount_minor"),
                        utr == null ? "null" : "\"" + SliceSupport.escapeJson(utr) + "\""
                ));
            }
        } catch (SQLException e) {
            sendJson(ex, 500, "{\"error\":\"db_error\"}");
        }
    }

    private void handleListPayments(HttpExchange ex, JwtVerifier.JwtClaims claims) throws IOException {
        StringBuilder sb = new StringBuilder("{\"mode\":\"SIMULATED\",\"payments\":[");
        boolean first = true;
        boolean customerScoped = claims != null && "CUSTOMER".equals(claims.role());
        String sql = claims == null
                ? "SELECT payment_id, tenant_id, status, raw_provider_status, amount_minor, utr_ref FROM payments.payment_intents ORDER BY updated_at_utc DESC LIMIT 50"
                : customerScoped
                    ? "SELECT payment_id, tenant_id, status, raw_provider_status, amount_minor, utr_ref FROM payments.payment_intents WHERE tenant_id = ? AND customer_id = ? ORDER BY updated_at_utc DESC LIMIT 50"
                    : "SELECT payment_id, tenant_id, status, raw_provider_status, amount_minor, utr_ref FROM payments.payment_intents WHERE tenant_id = ? ORDER BY updated_at_utc DESC LIMIT 50";
        try (Connection conn = openDb();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (claims != null) {
                ps.setString(1, claims.tenantId());
                if (customerScoped) {
                    ps.setString(2, claims.subject());
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if (!first) sb.append(',');
                first = false;
                String utr = rs.getString("utr_ref");
                sb.append(String.format(
                        "{\"payment_id\":\"%s\",\"tenant_id\":\"%s\",\"status\":\"%s\",\"raw_provider_status\":\"%s\",\"amount_minor\":%d,\"utr_ref\":%s}",
                        SliceSupport.escapeJson(rs.getString("payment_id")),
                        SliceSupport.escapeJson(rs.getString("tenant_id")),
                        SliceSupport.escapeJson(rs.getString("status")),
                        SliceSupport.escapeJson(rs.getString("raw_provider_status")),
                        rs.getLong("amount_minor"),
                        utr == null ? "null" : "\"" + SliceSupport.escapeJson(utr) + "\""
                ));
            }
            sb.append("]}");
            sendJson(ex, 200, sb.toString());
            }
        } catch (SQLException e) {
            sendJson(ex, 500, "{\"error\":\"db_error\"}");
        }
    }

    private void handleWebhookDeliveries(HttpExchange ex) throws IOException {
        if (handlePreflight(ex)) return;
        JwtVerifier.JwtClaims claims = strictJwt ? enforceAuthIfStrict(ex) : null;
        if (strictJwt && claims == null) return;
        String whErr = ApiAuthPolicy.checkWebhookListAccess(claims);
        if (whErr != null) {
            sendJson(ex, 403, "{\"error\":\"" + whErr + "\",\"required\":\"SUPER_ADMIN\"}");
            return;
        }
        StringBuilder sb = new StringBuilder("{\"mode\":\"SIMULATED\",\"deliveries\":[");
        boolean first = true;
        try (Connection conn = openDb();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT provider_id, event_id, resource_id, state_version, disposition FROM webhook_gateway.webhook_deliveries ORDER BY received_at_utc DESC LIMIT 50"
             );
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if (!first) sb.append(',');
                first = false;
                sb.append(String.format(
                        "{\"provider_id\":\"%s\",\"event_id\":\"%s\",\"resource_id\":\"%s\",\"state_version\":%d,\"disposition\":\"%s\"}",
                        SliceSupport.escapeJson(rs.getString("provider_id")),
                        SliceSupport.escapeJson(rs.getString("event_id")),
                        SliceSupport.escapeJson(rs.getString("resource_id")),
                        rs.getInt("state_version"),
                        SliceSupport.escapeJson(rs.getString("disposition"))
                ));
            }
            sb.append("]}");
            sendJson(ex, 200, sb.toString());
        } catch (SQLException e) {
            sendJson(ex, 500, "{\"error\":\"db_error\"}");
        }
    }

    private void handleWebhook(HttpExchange ex) throws IOException {
        if (handlePreflight(ex)) return;
        if (!"POST".equals(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"error\":\"method_not_allowed\"}");
            return;
        }
        byte[] raw = ex.getRequestBody().readNBytes(262_145);
        if (!ApiAuthPolicy.isPayloadSizeAllowed(raw.length, 262_144)) {
            sendJson(ex, 413, "{\"disposition\":\"REJECTED_SIZE\"}");
            return;
        }
        String tsHdr = ex.getRequestHeaders().getFirst("X-Event-Timestamp");
        String sigHdr = ex.getRequestHeaders().getFirst("X-Signature-256");
        if (tsHdr == null || sigHdr == null) {
            sendJson(ex, 401, "{\"disposition\":\"REJECTED_SIGNATURE\"}");
            return;
        }
        Instant ts;
        try {
            ts = Instant.parse(tsHdr);
        } catch (Exception e) {
            sendJson(ex, 400, "{\"disposition\":\"REJECTED_STALE\"}");
            return;
        }
        if (!SliceSupport.verifyHmacConstantTime(webhookSecret, ts, raw, sigHdr)) {
            sendJson(ex, 401, "{\"disposition\":\"REJECTED_SIGNATURE\"}");
            return;
        }
        if (Duration.between(ts, Instant.now()).abs().compareTo(Duration.ofMinutes(5)) > 0) {
            sendJson(ex, 400, "{\"disposition\":\"REJECTED_STALE\"}");
            return;
        }

        String json = new String(raw, StandardCharsets.UTF_8);
        String eventId = SliceSupport.extractJsonString(json, "event_id");
        String resourceId = SliceSupport.extractJsonString(json, "resource_id");
        Long stateVersion = SliceSupport.extractJsonLong(json, "state_version");
        String mappedStatus = SliceSupport.extractJsonString(json, "status");
        String utrRef = SliceSupport.extractJsonString(json, "utr_ref");
        if (eventId == null || resourceId == null || stateVersion == null || stateVersion < 1) {
            sendJson(ex, 400, "{\"error\":\"invalid_webhook_payload\"}");
            return;
        }

        try (Connection conn = openDb()) {
            conn.setAutoCommit(false);
            // Check duplicate first
            try (PreparedStatement dup = conn.prepareStatement(
                    "SELECT 1 FROM webhook_gateway.webhook_deliveries WHERE provider_id='sim-upi-psp' AND event_id=?"
            )) {
                dup.setString(1, eventId);
                try (ResultSet rs = dup.executeQuery()) {
                    if (rs.next()) {
                        conn.commit();
                        sendJson(ex, 200, "{\"disposition\":\"DUPLICATE_IGNORED\",\"mode\":\"SIMULATED\"}");
                        return;
                    }
                }
            }
            // Enforce monotonic state_version per (provider_id, resource_id) per INT-WHK-001
            int maxVer = 0;
            try (PreparedStatement maxQ = conn.prepareStatement(
                    "SELECT COALESCE(MAX(state_version), 0) FROM webhook_gateway.webhook_deliveries WHERE provider_id='sim-upi-psp' AND resource_id=? AND disposition='ACCEPTED'"
            )) {
                maxQ.setString(1, resourceId);
                try (ResultSet rs = maxQ.executeQuery()) {
                    if (rs.next()) maxVer = rs.getInt(1);
                }
            }
            String disp = stateVersion.intValue() <= maxVer ? "OUT_OF_ORDER_IGNORED" : "ACCEPTED";
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO webhook_gateway.webhook_deliveries (provider_id,event_id,resource_id,state_version,payload_bytes,disposition,event_timestamp_utc) " +
                    "VALUES ('sim-upi-psp',?,?,?,?,?,?) ON CONFLICT (provider_id,event_id) DO NOTHING"
            )) {
                ins.setString(1, eventId);
                ins.setString(2, resourceId);
                ins.setInt(3, stateVersion.intValue());
                ins.setInt(4, raw.length);
                ins.setString(5, disp);
                ins.setTimestamp(6, Timestamp.from(ts));
                int updated = ins.executeUpdate();
                conn.commit();
                if (updated == 0) disp = "DUPLICATE_IGNORED";
            }

            // AUD-010: When accepted, persist callback inbox + update payment state atomically,
            // then publish the domain event.
            if ("ACCEPTED".equals(disp) && mappedStatus != null) {
                // Consumer inbox dedup (payments.inbox_events)
                try (PreparedStatement inboxIns = conn.prepareStatement(
                        "INSERT INTO payments.inbox_events (provider_id, provider_event_id) VALUES (?,?) ON CONFLICT DO NOTHING"
                )) {
                    inboxIns.setString(1, "sim-upi-psp");
                    inboxIns.setString(2, eventId);
                    inboxIns.executeUpdate();
                }

                // Advance payment state via state machine (only forward transitions)
                if ("SUCCESS".equals(mappedStatus)) {
                    try (PreparedStatement upd = conn.prepareStatement(
                            "UPDATE payments.payment_intents SET status='SUCCESS', raw_provider_status=COALESCE(?, raw_provider_status), state_version=state_version+1, utr_ref=COALESCE(?, utr_ref), updated_at_utc=NOW() " +
                                    "WHERE payment_id=? AND status IN ('PENDING','UNKNOWN','SUBMITTED')"
                    )) {
                        upd.setString(1, utrRef != null ? utrRef : "WEBHOOK_CALLBACK");
                        upd.setString(2, utrRef);
                        upd.setString(3, resourceId);
                        upd.executeUpdate();
                    }
                } else if ("FAILED".equals(mappedStatus)) {
                    try (PreparedStatement upd = conn.prepareStatement(
                            "UPDATE payments.payment_intents SET status='FAILED', raw_provider_status=COALESCE(?, raw_provider_status), state_version=state_version+1, updated_at_utc=NOW() " +
                                    "WHERE payment_id=? AND status IN ('PENDING','UNKNOWN','SUBMITTED')"
                    )) {
                        upd.setString(1, utrRef != null ? utrRef : "WEBHOOK_CALLBACK");
                        upd.setString(2, resourceId);
                        upd.executeUpdate();
                    }
                }

                // Publish outbox event for the state change
                String stateEventPayload = String.format(
                        "{\"eventId\":\"evt_%s\",\"paymentId\":\"%s\",\"tenantId\":\"%s\",\"status\":\"%s\",\"mode\":\"SIMULATED\"}",
                        UUID.randomUUID().toString().substring(0, 10), resourceId, "sim_demo_tenant", mappedStatus
                );
                try (PreparedStatement outbox = conn.prepareStatement(
                        "INSERT INTO payments.outbox_events (event_id, tenant_id, event_type, payload) VALUES (?,?,?,?::jsonb)"
                )) {
                    outbox.setString(1, "evt_" + UUID.randomUUID().toString().substring(0, 10));
                    outbox.setString(2, "sim_demo_tenant");
                    outbox.setString(3, "payment.state.changed.v1");
                    outbox.setString(4, stateEventPayload);
                    outbox.executeUpdate();
                }
                conn.commit();

                // Best-effort RabbitMQ publish
                boolean published = tryPublishToRabbitMq("payment.state.changed.v1", stateEventPayload);
                if (published) {
                    try (PreparedStatement mark = conn.prepareStatement(
                            "UPDATE payments.outbox_events SET published_at_utc = NOW() WHERE payload LIKE ?"
                    )) {
                        mark.setString(1, "%\"paymentId\":\"" + resourceId + "%\"");
                        mark.executeUpdate();
                        conn.commit();
                    }
                }
            }

            sendJson(ex, 200, "{\"disposition\":\"" + disp + "\",\"mode\":\"SIMULATED\"}");
        } catch (SQLException e) {
            sendJson(ex, 500, "{\"error\":\"db_error\",\"detail\":\"" + SliceSupport.escapeJson(e.getMessage()) + "\"}");
        }
    }

    private boolean tryPublishToRabbitMq(String routingKey, String payloadJson) {
        try {
            String rmqBody = "{\"properties\":{},\"routing_key\":\"" + SliceSupport.escapeJson(routingKey)
                    + "\",\"payload\":\"" + SliceSupport.escapeJson(payloadJson)
                    + "\",\"payload_encoding\":\"string\"}";
            var req = HttpRequest.newBuilder(URI.create(rmqMgmtUrl + "/api/exchanges/%2f/finplatform.events/publish"))
                    .header("Authorization", rmqAuthHeader)
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(2))
                    .POST(HttpRequest.BodyPublishers.ofString(rmqBody))
                    .build();
            var resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            return resp.statusCode() == 200 && resp.body().contains("\"routed\":true");
        } catch (Exception ignored) {
            return false;
        }
    }

    public static void main(String[] args) throws IOException {
        String bindHost = env("BIND_HOST", "127.0.0.1");
        int port = Integer.parseInt(env("PORT", "8088"));
        PlatformApiServer app = new PlatformApiServer();
        HttpServer server = HttpServer.create(new InetSocketAddress(bindHost, port), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/api/v1/health", app::handleHealth);
        server.createContext("/api/v1/sim/accounts", app::handleSimAccounts);
        server.createContext("/api/v1/payments", app::handlePayments);
        server.createContext("/api/v1/webhooks/sim-upi-psp", app::handleWebhook);
        server.createContext("/api/v1/webhooks/deliveries", app::handleWebhookDeliveries);
        server.start();
        System.out.println("PlatformApiServer (SIMULATED) listening on http://" + bindHost + ":" + port);
    }
}
