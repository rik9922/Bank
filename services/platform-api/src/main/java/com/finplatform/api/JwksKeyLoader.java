package com.finplatform.api;

import java.math.BigInteger;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.time.Duration;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure Java 25 loader for Keycloak/OIDC RSA JWKS keys (alg=RS256) with zero third-party deps.
 */
public final class JwksKeyLoader {

    private static final Pattern KEY_OBJ_PATTERN = Pattern.compile("\\{[^{}]*\"alg\"\\s*:\\s*\"RS256\"[^{}]*\\}");
    private static final Base64.Decoder B64_URL = Base64.getUrlDecoder();

    private JwksKeyLoader() {}

    public static RSAPublicKey parseRs256PublicKeyFromJwks(String jwksJson) {
        if (jwksJson == null || jwksJson.isBlank()) {
            throw new IllegalArgumentException("JWKS JSON is empty");
        }
        Matcher m = KEY_OBJ_PATTERN.matcher(jwksJson);
        if (!m.find()) {
            throw new IllegalArgumentException("No RS256 key found in JWKS");
        }
        String keyObj = m.group();
        String kty = SliceSupport.extractJsonString(keyObj, "kty");
        String nStr = SliceSupport.extractJsonString(keyObj, "n");
        String eStr = SliceSupport.extractJsonString(keyObj, "e");
        if (!"RSA".equals(kty) || nStr == null || eStr == null) {
            throw new IllegalArgumentException("Invalid RSA RS256 JWK fields");
        }
        try {
            BigInteger modulus = new BigInteger(1, B64_URL.decode(nStr));
            BigInteger exponent = new BigInteger(1, B64_URL.decode(eStr));
            RSAPublicKeySpec spec = new RSAPublicKeySpec(modulus, exponent);
            return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(spec);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to construct RSAPublicKey from JWKS", ex);
        }
    }

    public static RSAPublicKey fetchFromKeycloak(String jwksUri) {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .version(HttpClient.Version.HTTP_1_1)
                    .connectTimeout(Duration.ofSeconds(3))
                    .build();
            HttpRequest req = HttpRequest.newBuilder(URI.create(jwksUri))
                    .timeout(Duration.ofSeconds(3))
                    .GET()
                    .build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) {
                throw new IllegalStateException("JWKS fetch failed with HTTP " + resp.statusCode());
            }
            return parseRs256PublicKeyFromJwks(resp.body());
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("JWKS fetch interrupted", ie);
        } catch (IllegalStateException ise) {
            throw ise;
        } catch (Exception ex) {
            throw new IllegalStateException("JWKS fetch failed", ex);
        }
    }
}
