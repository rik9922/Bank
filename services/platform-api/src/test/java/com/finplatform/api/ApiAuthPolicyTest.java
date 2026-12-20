package com.finplatform.api;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ApiAuthPolicyTest {

    private static final Instant EXP = Instant.parse("2026-12-20T13:00:00Z");
    private static final String ISS = "http://localhost:8081/realms/finplatform-simulated";
    private static final String AUD = "finplatform-api";

    @Test
    void enforcesSuperAdminOnlyWebhookList() {
        var admin = new JwtVerifier.JwtClaims("admin_1", "t1", "SUPER_ADMIN", ISS, AUD, EXP, null);
        var cust = new JwtVerifier.JwtClaims("cust_1", "t1", "CUSTOMER", ISS, AUD, EXP, null);
        assertNull(ApiAuthPolicy.checkWebhookListAccess(admin));
        assertEquals("forbidden_role", ApiAuthPolicy.checkWebhookListAccess(cust));
    }

    @Test
    void enforcesTenantAndCustomerBolaIsolation() {
        var custA = new JwtVerifier.JwtClaims("cust_a", "t1", "CUSTOMER", ISS, AUD, EXP, null);
        var adminT1 = new JwtVerifier.JwtClaims("admin_1", "t1", "SUPER_ADMIN", ISS, AUD, EXP, null);

        assertNull(ApiAuthPolicy.checkPaymentAccess(custA, "t1", "cust_a"));
        assertEquals("customer_mismatch", ApiAuthPolicy.checkPaymentAccess(custA, "t1", "cust_b"));
        assertEquals("tenant_mismatch", ApiAuthPolicy.checkPaymentAccess(custA, "t2", "cust_a"));

        assertNull(ApiAuthPolicy.checkPaymentAccess(adminT1, "t1", "cust_b"));
        assertEquals("tenant_mismatch", ApiAuthPolicy.checkPaymentAccess(adminT1, "t2", "cust_b"));
    }

    @Test
    void enforcesBoundedPayloadSizes() {
        assertFalse(ApiAuthPolicy.isPayloadSizeAllowed(0, 65_536));
        assertTrue(ApiAuthPolicy.isPayloadSizeAllowed(65_536, 65_536));
        assertFalse(ApiAuthPolicy.isPayloadSizeAllowed(65_537, 65_536));
    }
}
