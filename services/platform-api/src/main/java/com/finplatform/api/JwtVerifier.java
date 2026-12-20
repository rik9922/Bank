package com.finplatform.api;

import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.Signature;
import java.time.Instant;
import java.util.Base64;
import java.util.Objects;
import java.util.Set;

/**
 * Pure Java 25 RS256 JWT verifier for Keycloak / OIDC tokens (P06 / PDR-004).
 * Zero third-party JWT parser CVEs:
 * - Strictly requires alg=RS256 (blocks alg=none and HS256 confusion attacks)
 * - Verifies SHA256withRSA signature against trusted RSA PublicKey
 * - Checks exact issuer, expiration (exp > nowUtc), non-blank tenant_id, and role in {CUSTOMER, SUPER_ADMIN}
 */
public final class JwtVerifier {

    private static final Set<String> ALLOWED_HUMAN_ROLES = Set.of("CUSTOMER", "SUPER_ADMIN");
    private static final Base64.Decoder B64_URL = Base64.getUrlDecoder();

    public record JwtClaims(String subject, String tenantId, String role, String issuer, Instant expiresAt) {}

    private JwtVerifier() {}

    public static JwtClaims verify(String token, PublicKey rsaPublicKey, String expectedIssuer, Instant nowUtc) {
        Objects.requireNonNull(rsaPublicKey, "rsaPublicKey required");
        Objects.requireNonNull(expectedIssuer, "expectedIssuer required");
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

        byte[] signedInput = (parts[0] + "." + parts[1]).getBytes(StandardCharsets.US_ASCII);
        byte[] sigBytes = decodeSegment(parts[2]);
        try {
            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initVerify(rsaPublicKey);
            sig.update(signedInput);
            if (!sig.verify(sigBytes)) {
                throw new SecurityException("Invalid RS256 JWT signature");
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

        String sub = SliceSupport.extractJsonString(payloadJson, "sub");
        String tenantId = SliceSupport.extractJsonString(payloadJson, "tenant_id");
        String role = SliceSupport.extractJsonString(payloadJson, "role");
        if (sub == null || sub.isBlank() || tenantId == null || tenantId.isBlank()) {
            throw new SecurityException("Missing required sub or tenant_id claim");
        }
        if (role == null || !ALLOWED_HUMAN_ROLES.contains(role)) {
            throw new SecurityException("Invalid human role in JWT: " + role + " (PDR-004)");
        }
        return new JwtClaims(sub, tenantId, role, iss, expiresAt);
    }

    private static byte[] decodeSegment(String seg) {
        try {
            return B64_URL.decode(seg);
        } catch (IllegalArgumentException e) {
            throw new SecurityException("Invalid base64url JWT segment", e);
        }
    }
}
