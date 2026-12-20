package com.finplatform.api;

/**
 * Pure authorization policy enforcing multi-tenant & OWASP API1 (BOLA) isolation (P06 / PDR-004).
 * Returns null when permitted, or a stable error code when denied.
 */
public final class ApiAuthPolicy {

    private ApiAuthPolicy() {}

    public static String checkWebhookListAccess(JwtVerifier.JwtClaims claims) {
        if (claims == null) return null; // LOCAL_SIMULATED mode only
        return "SUPER_ADMIN".equals(claims.role()) ? null : "forbidden_role";
    }

    public static String checkPaymentAccess(JwtVerifier.JwtClaims claims, String targetTenantId, String targetCustomerId) {
        if (claims == null) return null; // LOCAL_SIMULATED mode only
        if (!claims.tenantId().equals(targetTenantId)) {
            return "tenant_mismatch";
        }
        if ("CUSTOMER".equals(claims.role()) && !claims.subject().equals(targetCustomerId)) {
            return "customer_mismatch";
        }
        return null;
    }

    public static boolean isPayloadSizeAllowed(int byteLength, int maxBytes) {
        return byteLength > 0 && byteLength <= maxBytes;
    }
}
