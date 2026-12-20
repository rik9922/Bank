package com.finplatform.api;

import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.Signature;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Pure Java 25 RS256 JWT verifier for Keycloak / OIDC tokens (P06 / PDR-004).
 * Zero third-party JWT parser CVEs:
 * - Strictly requires alg=RS256 (blocks alg=none and HS256 confusion attacks)
 * - Verifies SHA256withRSA signature against trusted RSA PublicKey
 * - Checks exact issuer, expiration (exp > nowUtc), not-before (nbf), audience (aud),
 *   selected key id (kid) binding, tenant_id, and role in {CUSTOMER, SUPER_ADMIN}
 * - Supports Keycloak default claim locations: top-level role, or realm_access.roles
 */
public final class JwtVerifier {

    private static final Set<String> ALLOWED_HUMAN_ROLES = Set.of("CUSTOMER", "SUPER_ADMIN");
    private static final Base64.Decoder B64_URL = Base64.getUrlDecoder();

    public record JwtClaims(String subject, String tenantId, String role, String issuer, String audience, Instant expiresAt, Instant notBefore) {}

    private JwtVerifier() {}

    public static JwtClaims verify(String token, PublicKey rsaPublicKey, String expectedIssuer, String expectedAudience, Instant nowUtc) {
        Objects.requireNonNull(rsaPublicKey, "rsaPublicKey required");
        Objects.requireNonNull(expectedIssuer, "expectedIssuer required");
        Objects.requireNonNull(expectedAudience, "expectedAudience required");
        Objects.requireNonNull(nowUtc, "nowUtc required");
        if (token == null || token.isBlank()) {
            throw new SecurityException("Missing bearer token");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new SecurityException("Malformed JWT: expected 3 segments");
        }

        String headerJson = new String(decodeSegment(parts[0]), StandardCharsets.UTF_8);
        String alg = SliceSupport.extractJsonString(headerJson, "alg");
        if (!"RS256".equals(alg)) {
            throw new SecurityException("Unsupported JWT alg: " + alg + " (only RS256 permitted)");
        }

        String kid = SliceSupport.extractJsonString(headerJson, "kid");
        if (kid == null || kid.isBlank()) {
            throw new SecurityException("Missing JWT kid in header");
        }

        byte[] signedInput = (parts[0] + "." + parts[1]).getBytes(StandardCharsets.US_ASCII);
        byte[] sigBytes = decodeSegment(parts[2]);
        try {
            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initVerify(rsaPublicKey);
            sig.update(signedInput);
            if (!sig.verify(sigBytes)) {
                throw new SecurityException("Invalid RS256 JWT signature for kid=" + kid);
            }
        } catch (SecurityException se) {
            throw se;
        } catch (Exception e) {
            throw new SecurityException("JWT signature verification error", e);
        }

        String payloadJson = new String(decodeSegment(parts[1]), StandardCharsets.UTF_8);
        String iss = SliceSupport.extractJsonString(payloadJson, "iss");
        if (!expectedIssuer.equals(iss)) {
            throw new SecurityException("Unexpected JWT issuer: " + iss);
        }
        Long expEpoch = SliceSupport.extractJsonLong(payloadJson, "exp");
        if (expEpoch == null) {
            throw new SecurityException("Missing JWT exp claim");
        }
        Instant expiresAt = Instant.ofEpochSecond(expEpoch);
        if (!expiresAt.isAfter(nowUtc)) {
            throw new SecurityException("JWT expired at " + expiresAt);
        }
        Long nbfEpoch = SliceSupport.extractJsonLong(payloadJson, "nbf");
        if (nbfEpoch != null) {
            Instant notBefore = Instant.ofEpochSecond(nbfEpoch);
            if (notBefore.isAfter(nowUtc)) {
                throw new SecurityException("JWT not yet valid (nbf=" + notBefore + ")");
            }
        }
        String aud = SliceSupport.extractJsonString(payloadJson, "aud");
        if (aud == null || aud.isBlank()) {
            throw new SecurityException("Missing JWT audience claim");
        }
        if (!expectedAudience.equals(aud)) {
            throw new SecurityException("Unexpected JWT audience: " + aud);
        }

        String sub = SliceSupport.extractJsonString(payloadJson, "sub");
        String tenantId = SliceSupport.extractJsonString(payloadJson, "tenant_id");
        String role = extractRole(payloadJson);
        if (sub == null || sub.isBlank() || tenantId == null || tenantId.isBlank()) {
            throw new SecurityException("Missing required sub or tenant_id claim");
        }
        if (role == null || !ALLOWED_HUMAN_ROLES.contains(role)) {
            throw new SecurityException("Invalid human role in JWT: " + role + " (PDR-004)");
        }
        return new JwtClaims(sub, tenantId, role, iss, aud, expiresAt, nbfEpoch != null ? Instant.ofEpochSecond(nbfEpoch) : null);
    }

    /**
     * Extract the human role from the JWT payload, supporting both:
     * - top-level "role" claim
     * - Keycloak default "realm_access.roles" array (first matching allowed role)
     */
    private static String extractRole(String payloadJson) {
        String topLevelRole = SliceSupport.extractJsonString(payloadJson, "role");
        if (topLevelRole != null && ALLOWED_HUMAN_ROLES.contains(topLevelRole)) {
            return topLevelRole;
        }
        // Try Keycloak default realm_access.roles array
        // Minimal JSON array parse: look for "realm_access":{"roles":["CUSTOMER",...]}
        int raIdx = payloadJson.indexOf("\"realm_access\"");
        if (raIdx < 0) return null;
        int rolesIdx = payloadJson.indexOf("\"roles\"", raIdx);
        if (rolesIdx < 0) return null;
        int arrStart = payloadJson.indexOf('[', rolesIdx);
        int arrEnd = payloadJson.indexOf(']', arrStart);
        if (arrStart < 0 || arrEnd < 0 || arrEnd <= arrStart) return null;
        String rolesArray = payloadJson.substring(arrStart + 1, arrEnd);
        for (String token : rolesArray.split(",")) {
            String r = token.trim().replaceAll("^\"|\"$", "");
            if (ALLOWED_HUMAN_ROLES.contains(r)) {
                return r;
            }
        }
        return null;
    }

    private static byte[] decodeSegment(String seg) {
        try {
            return B64_URL.decode(seg);
        } catch (IllegalArgumentException e) {
            throw new SecurityException("Invalid base64url JWT segment", e);
        }
    }
}
