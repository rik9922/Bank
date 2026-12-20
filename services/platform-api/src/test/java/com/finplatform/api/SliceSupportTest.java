package com.finplatform.api;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class SliceSupportTest {

    @Test
    void mapsAlphaSnakeCaseAndBetaCamelCaseIntoIdenticalCanonicalShape() {
        String alpha = "{\"acct_id\":\"a1\",\"masked_no\":\"XXXX 4821\",\"avail_paise\":\"4250050\",\"ccy\":\"INR\",\"acct_state\":\"ACT\",\"as_of_utc\":\"2026-12-20T00:00:00Z\"}";
        String beta = "{\"accountId\":\"b1\",\"displayMask\":\"XXXX 9012\",\"balanceMinorUnits\":\"1875000\",\"currencyCode\":\"INR\",\"statusCode\":\"OPEN_OK\",\"sourceTime\":\"2026-12-20T00:00:00Z\"}";

        String aOut = SliceSupport.canonicalizeAlphaAccount(alpha);
        String bOut = SliceSupport.canonicalizeBetaAccount(beta);

        assertTrue(aOut.contains("\"available_balance_minor\":4250050"));
        assertTrue(aOut.contains("\"status\":\"ACTIVE\""));
        assertTrue(bOut.contains("\"available_balance_minor\":1875000"));
        assertTrue(bOut.contains("\"status\":\"ACTIVE\""));
    }

    @Test
    void verifiesConstantTimeHmacSignatureAndRejectsTampering() {
        Instant ts = Instant.parse("2026-12-20T12:00:00Z");
        byte[] body = "{\"event_id\":\"evt_1\"}".getBytes(StandardCharsets.UTF_8);
        String sig = SliceSupport.signHmacHex("sim_secret", ts, body);

        assertTrue(SliceSupport.verifyHmacConstantTime("sim_secret", ts, body, sig));
        assertFalse(SliceSupport.verifyHmacConstantTime("sim_secret", ts, body, sig.substring(0, 62) + "ff"));
        assertFalse(SliceSupport.verifyHmacConstantTime("wrong", ts, body, sig));
    }

    @Test
    void allowsOnlyLocalhostDevOriginsForCors() {
        assertTrue(SliceSupport.isAllowedLocalOrigin("http://localhost:5173"));
        assertTrue(SliceSupport.isAllowedLocalOrigin("http://127.0.0.1:5175"));
        assertFalse(SliceSupport.isAllowedLocalOrigin("https://evil.example"));
        assertFalse(SliceSupport.isAllowedLocalOrigin("http://localhost:8080"));
    }
}
