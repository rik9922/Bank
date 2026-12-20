package com.finplatform.api;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Minimal stdlib JSON/HMAC/canonical-mapping helpers for the live vertical slice (zero reflection/CVE surface).
 */
public final class SliceSupport {

    private SliceSupport() {}

    public static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static String extractJsonString(String json, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1).replace("\\\"", "\"").replace("\\\\", "\\") : null;
    }

    public static Long extractJsonLong(String json, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?[0-9]+)");
        Matcher m = p.matcher(json);
        if (m.find()) {
            return Long.parseLong(m.group(1));
        }
        String asStr = extractJsonString(json, key);
        if (asStr != null && asStr.matches("^-?[0-9]+$")) {
            return Long.parseLong(asStr);
        }
        return null;
    }

    public static String signHmacHex(String secret, Instant ts, byte[] body) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            mac.update((ts.toString() + ".").getBytes(StandardCharsets.UTF_8));
            mac.update(body);
            return HexFormat.of().formatHex(mac.doFinal());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC-SHA256 unavailable", e);
        }
    }

    public static boolean verifyHmacConstantTime(String secret, Instant ts, byte[] body, String providedHex) {
        if (providedHex == null || providedHex.isBlank()) return false;
        String expected = signHmacHex(secret, ts, body);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.US_ASCII),
                providedHex.trim().toLowerCase().getBytes(StandardCharsets.US_ASCII)
        );
    }

    /** Maps sim-bank-alpha (snake_case) account JSON fragment into canonical JSON object. */
    public static String canonicalizeAlphaAccount(String json) {
        String rawState = extractJsonString(json, "acct_state");
        String normState = "ACT".equals(rawState) ? "ACTIVE" : "FRZ".equals(rawState) ? "FROZEN" : "UNKNOWN";
        long minor = extractJsonLong(json, "avail_paise") == null ? 0L : extractJsonLong(json, "avail_paise");
        return String.format(
                "{\"provider_id\":\"sim-bank-alpha\",\"account_ref\":\"%s\",\"masked_number\":\"%s\",\"available_balance_minor\":%d,\"currency\":\"%s\",\"raw_status\":\"%s\",\"status\":\"%s\",\"mapping_version\":\"alpha-v1\",\"source_timestamp_utc\":\"%s\",\"mode\":\"SIMULATED\"}",
                escapeJson(extractJsonString(json, "acct_id")),
                escapeJson(extractJsonString(json, "masked_no")),
                minor,
                escapeJson(extractJsonString(json, "ccy")),
                escapeJson(rawState),
                normState,
                escapeJson(extractJsonString(json, "as_of_utc"))
        );
    }

    public static boolean isAllowedLocalOrigin(String origin) {
        if (origin == null || origin.isBlank()) return false;
        return origin.matches("^http://(localhost|127\\.0\\.0\\.1):517[0-9]$");
    }

    /** Maps sim-bank-beta (camelCase) account JSON fragment into identical canonical JSON object. */
    public static String canonicalizeBetaAccount(String json) {
        String rawState = extractJsonString(json, "statusCode");
        String normState = "OPEN_OK".equals(rawState) ? "ACTIVE" : "HOLD_LOCK".equals(rawState) ? "FROZEN" : "UNKNOWN";
        long minor = extractJsonLong(json, "balanceMinorUnits") == null ? 0L : extractJsonLong(json, "balanceMinorUnits");
        return String.format(
                "{\"provider_id\":\"sim-bank-beta\",\"account_ref\":\"%s\",\"masked_number\":\"%s\",\"available_balance_minor\":%d,\"currency\":\"%s\",\"raw_status\":\"%s\",\"status\":\"%s\",\"mapping_version\":\"beta-v2\",\"source_timestamp_utc\":\"%s\",\"mode\":\"SIMULATED\"}",
                escapeJson(extractJsonString(json, "accountId")),
                escapeJson(extractJsonString(json, "displayMask")),
                minor,
                escapeJson(extractJsonString(json, "currencyCode")),
                escapeJson(rawState),
                normState,
                escapeJson(extractJsonString(json, "sourceTime"))
        );
    }
}
