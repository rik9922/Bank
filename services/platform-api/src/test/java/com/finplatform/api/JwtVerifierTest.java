package com.finplatform.api;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.time.Instant;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtVerifierTest {

    private static final String ISS = "http://localhost:8081/realms/finplatform-simulated";
    private static final String AUD = "finplatform-api";
    private static final Instant NOW = Instant.parse("2026-12-20T12:00:00Z");

    private static KeyPair genRsa() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        return kpg.generateKeyPair();
    }

    private static String signJwt(KeyPair kp, String headerJson, String payloadJson) throws Exception {
        var enc = Base64.getUrlEncoder().withoutPadding();
        String h = enc.encodeToString(headerJson.getBytes(StandardCharsets.UTF_8));
        String p = enc.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(kp.getPrivate());
        sig.update((h + "." + p).getBytes(StandardCharsets.US_ASCII));
        return h + "." + p + "." + enc.encodeToString(sig.sign());
    }

    @Test
    void acceptsValidRs256SuperAdminJwt() throws Exception {
        KeyPair kp = genRsa();
        String jwt = signJwt(
                kp,
                "{\"alg\":\"RS256\",\"typ\":\"JWT\",\"kid\":\"test-key-1\"}",
                "{\"iss\":\"" + ISS + "\",\"aud\":\"" + AUD + "\",\"sub\":\"usr_admin_1\",\"tenant_id\":\"tenant_sim_demo_in\",\"role\":\"SUPER_ADMIN\",\"exp\":" + NOW.plusSeconds(300).getEpochSecond() + "}"
        );
        JwtVerifier.JwtClaims claims = JwtVerifier.verify(jwt, kp.getPublic(), ISS, AUD, NOW);
        assertEquals("usr_admin_1", claims.subject());
        assertEquals("tenant_sim_demo_in", claims.tenantId());
        assertEquals("SUPER_ADMIN", claims.role());
    }

    @Test
    void rejectsTamperedAlgNoneExpiredWrongIssuerAndExtraRole() throws Exception {
        KeyPair kp = genRsa();
        String validPayload = "{\"iss\":\"" + ISS + "\",\"aud\":\"" + AUD + "\",\"sub\":\"u1\",\"tenant_id\":\"t1\",\"role\":\"CUSTOMER\",\"exp\":" + NOW.plusSeconds(300).getEpochSecond() + "}";
        String valid = signJwt(kp, "{\"alg\":\"RS256\",\"typ\":\"JWT\",\"kid\":\"test-key-1\"}", validPayload);

        // Tampered payload
        String[] parts = valid.split("\\.");
        String forged = parts[0] + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(validPayload.replace("CUSTOMER", "SUPER_ADMIN").getBytes(StandardCharsets.UTF_8)) + "." + parts[2];
        assertThrows(SecurityException.class, () -> JwtVerifier.verify(forged, kp.getPublic(), ISS, AUD, NOW));

        // alg=none
        String algNone = signJwt(kp, "{\"alg\":\"none\",\"typ\":\"JWT\",\"kid\":\"test-key-1\"}", validPayload);
        assertThrows(SecurityException.class, () -> JwtVerifier.verify(algNone, kp.getPublic(), ISS, AUD, NOW));

        // Expired
        String expired = signJwt(kp, "{\"alg\":\"RS256\",\"kid\":\"test-key-1\"}", "{\"iss\":\"" + ISS + "\",\"aud\":\"" + AUD + "\",\"sub\":\"u1\",\"tenant_id\":\"t1\",\"role\":\"CUSTOMER\",\"exp\":" + NOW.minusSeconds(10).getEpochSecond() + "}");
        assertThrows(SecurityException.class, () -> JwtVerifier.verify(expired, kp.getPublic(), ISS, AUD, NOW));

        // Wrong issuer
        String wrongIss = signJwt(kp, "{\"alg\":\"RS256\",\"kid\":\"test-key-1\"}", "{\"iss\":\"https://evil.example\",\"aud\":\"" + AUD + "\",\"sub\":\"u1\",\"tenant_id\":\"t1\",\"role\":\"CUSTOMER\",\"exp\":" + NOW.plusSeconds(300).getEpochSecond() + "}");
        assertThrows(SecurityException.class, () -> JwtVerifier.verify(wrongIss, kp.getPublic(), ISS, AUD, NOW));

        // Extra human role forbidden by PDR-004
        String badRole = signJwt(kp, "{\"alg\":\"RS256\",\"kid\":\"test-key-1\"}", "{\"iss\":\"" + ISS + "\",\"aud\":\"" + AUD + "\",\"sub\":\"u1\",\"tenant_id\":\"t1\",\"role\":\"BANK_ADMIN\",\"exp\":" + NOW.plusSeconds(300).getEpochSecond() + "}");
        assertThrows(SecurityException.class, () -> JwtVerifier.verify(badRole, kp.getPublic(), ISS, AUD, NOW));
    }
}
