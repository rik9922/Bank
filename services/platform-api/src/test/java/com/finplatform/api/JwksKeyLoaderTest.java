package com.finplatform.api;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwksKeyLoaderTest {

    private static String toBase64UrlUnsigned(BigInteger value) {
        byte[] bytes = value.toByteArray();
        if (bytes.length > 1 && bytes[0] == 0) {
            byte[] stripped = new byte[bytes.length - 1];
            System.arraycopy(bytes, 1, stripped, 0, stripped.length);
            bytes = stripped;
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Test
    void parsesRs256KeyFromMultiKeyJwksIgnoringOtherAlgs() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        KeyPair kp = kpg.generateKeyPair();
        RSAPublicKey pub = (RSAPublicKey) kp.getPublic();

        String jwks = "{\"keys\":["
                + "{\"kty\":\"RSA\",\"alg\":\"RSA-OAEP\",\"n\":\"ignored\",\"e\":\"AQAB\"},"
                + "{\"kty\":\"RSA\",\"alg\":\"RS256\",\"n\":\"" + toBase64UrlUnsigned(pub.getModulus())
                + "\",\"e\":\"" + toBase64UrlUnsigned(pub.getPublicExponent()) + "\"}"
                + "]}";

        RSAPublicKey parsed = JwksKeyLoader.parseRs256PublicKeyFromJwks(jwks);
        assertEquals(pub.getModulus(), parsed.getModulus());
        assertEquals(pub.getPublicExponent(), parsed.getPublicExponent());
    }

    @Test
    void rejectsJwksWithoutRs256Key() {
        assertThrows(IllegalArgumentException.class, () ->
                JwksKeyLoader.parseRs256PublicKeyFromJwks("{\"keys\":[{\"kty\":\"RSA\",\"alg\":\"RSA-OAEP\"}]}")
        );
    }
}
