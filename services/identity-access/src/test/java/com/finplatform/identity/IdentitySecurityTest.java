package com.finplatform.identity;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class IdentitySecurityTest {

    private final AccessPolicyEngine policy = new AccessPolicyEngine();

    private final IdentityContext custTenantA = new IdentityContext(
            "usr_cust_a", "tenant_a", IdentityContext.ActorType.HUMAN,
            AppRole.CUSTOMER, Set.of("accounts:read"), EnvironmentMode.SIMULATED
    );
    private final IdentityContext adminMaker = new IdentityContext(
            "usr_admin_1", "tenant_a", IdentityContext.ActorType.HUMAN,
            AppRole.SUPER_ADMIN, Set.of("providers:write", "recon:maker"), EnvironmentMode.SIMULATED
    );
    private final IdentityContext adminApprover = new IdentityContext(
            "usr_admin_2", "tenant_a", IdentityContext.ActorType.HUMAN,
            AppRole.SUPER_ADMIN, Set.of("providers:approve", "recon:checker"), EnvironmentMode.SIMULATED
    );
    private final IdentityContext sandboxMachine = new IdentityContext(
            "cli_partner_alpha", "tenant_a", IdentityContext.ActorType.MACHINE_CLIENT,
            null, Set.of("payments:inquire"), EnvironmentMode.SANDBOX
    );

    @Test
    void enforcesExactlyTwoHumanRoles() {
        assertEquals(Set.of(AppRole.CUSTOMER, AppRole.SUPER_ADMIN), Set.of(AppRole.values()));
    }

    @Test
    void rejectsMachineClientWithHumanRoleAndHumanWithoutRole() {
        assertThrows(IllegalArgumentException.class, () -> new IdentityContext(
                "cli_bad", "tenant_a", IdentityContext.ActorType.MACHINE_CLIENT,
                AppRole.CUSTOMER, Set.of(), EnvironmentMode.SANDBOX
        ));
        assertThrows(IllegalArgumentException.class, () -> new IdentityContext(
                "usr_bad", "tenant_a", IdentityContext.ActorType.HUMAN,
                null, Set.of(), EnvironmentMode.SIMULATED
        ));
    }

    @Test
    void blocksCrossTenantAndBolaCustomerAccess() {
        assertDoesNotThrow(() -> policy.requireCustomerOwnsResource(custTenantA, "tenant_a", "usr_cust_a"));
        assertThrows(AccessPolicyEngine.AccessDeniedException.class,
                () -> policy.requireCustomerOwnsResource(custTenantA, "tenant_b", "usr_cust_a"));
        assertThrows(AccessPolicyEngine.AccessDeniedException.class,
                () -> policy.requireCustomerOwnsResource(custTenantA, "tenant_a", "usr_cust_other"));
    }

    @Test
    void blocksCustomerFromAdminRoutesAndScopes() {
        assertThrows(AccessPolicyEngine.AccessDeniedException.class,
                () -> policy.requireAdminScope(custTenantA, "providers:write", "tenant_a"));
        assertThrows(AccessPolicyEngine.AccessDeniedException.class,
                () -> policy.requireAdminScope(adminMaker, "providers:approve", "tenant_a"));
        assertDoesNotThrow(() -> policy.requireAdminScope(adminMaker, "providers:write", "tenant_a"));
    }

    @Test
    void blocksSandboxMachineClientFromProductionOrOtherTenant() {
        assertDoesNotThrow(() -> policy.requireMachineClientScope(
                sandboxMachine, "payments:inquire", "tenant_a", EnvironmentMode.SANDBOX));
        assertThrows(AccessPolicyEngine.AccessDeniedException.class,
                () -> policy.requireMachineClientScope(
                        sandboxMachine, "payments:inquire", "tenant_a", EnvironmentMode.PRODUCTION));
        assertThrows(AccessPolicyEngine.AccessDeniedException.class,
                () -> policy.requireMachineClientScope(
                        sandboxMachine, "payments:inquire", "tenant_b", EnvironmentMode.SANDBOX));
    }

    @Test
    void enforcesDualControlAndRejectsSelfApproval() {
        IdentityContext sameAdminWithBoth = new IdentityContext(
                "usr_admin_1", "tenant_a", IdentityContext.ActorType.HUMAN,
                AppRole.SUPER_ADMIN, Set.of("providers:write", "providers:approve"), EnvironmentMode.SIMULATED
        );
        assertThrows(AccessPolicyEngine.AccessDeniedException.class,
                () -> policy.approveDualControl(
                        sameAdminWithBoth, "usr_admin_1", "providers:approve",
                        "apr_1", "tenant_a", "CAPABILITY_PROD_ACTIVATE",
                        "ProductCapability", "cap_1", "UAT_PASS", "trace_1"
                ));

        AuditEvent event = policy.approveDualControl(
                adminApprover, "usr_admin_1", "providers:approve",
                "apr_2", "tenant_a", "CAPABILITY_PROD_ACTIVATE",
                "ProductCapability", "cap_1", "UAT_PASS", "trace_2"
        );
        assertEquals("usr_admin_2", event.actorId());
        assertEquals("tenant_a", event.tenantId());
        assertEquals("apr_2", event.approvalId());
        assertEquals("usr_admin_1", event.metadataRedacted().get("initiatorId"));
    }

    @Test
    void redactsAllSensitiveT5SecretsInAuditEvents() {
        AuditEvent ev = AuditEvent.create(
                adminMaker, "TEST_OP", "Integration", "int_1", "CHECK", null, "trace_3",
                Map.of(
                        "otp", "123456",
                        "upiPin", "9999",
                        "cvv", "123",
                        "access_token", "eyJsecret",
                        "clientSecret", "supersecret",
                        "providerId", "sim-bank-alpha"
                )
        );
        assertEquals("[REDACTED_T5]", ev.metadataRedacted().get("otp"));
        assertEquals("[REDACTED_T5]", ev.metadataRedacted().get("upiPin"));
        assertEquals("[REDACTED_T5]", ev.metadataRedacted().get("cvv"));
        assertEquals("[REDACTED_T5]", ev.metadataRedacted().get("access_token"));
        assertEquals("[REDACTED_T5]", ev.metadataRedacted().get("clientSecret"));
        assertEquals("sim-bank-alpha", ev.metadataRedacted().get("providerId"));
    }

    @Test
    void constructsValidConsentReceipt() {
        ConsentReceipt r = new ConsentReceipt(
                "cns_1", "tenant_a", "usr_cust_a", "OPTIONAL_OFFERS", "v1.0", true, Instant.now()
        );
        assertTrue(r.granted());
        assertThrows(IllegalArgumentException.class, () -> new ConsentReceipt(
                "cns_2", "tenant_a", "usr_cust_a", " ", "v1.0", true, Instant.now()
        ));
    }
}
