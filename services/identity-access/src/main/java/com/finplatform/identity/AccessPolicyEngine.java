package com.finplatform.identity;

import java.util.Map;

/**
 * Deterministic authorisation, tenant-isolation, environment-separation, and dual-control policy engine (P06).
 * Enforced inside owning services — gateway checks are defence-in-depth only (PDR-003).
 */
public final class AccessPolicyEngine {

    public static final class AccessDeniedException extends RuntimeException {
        public AccessDeniedException(String message) {
            super(message);
        }
    }

    public void requireSameTenant(IdentityContext actor, String targetTenantId) {
        if (!actor.tenantId().equals(targetTenantId)) {
            throw new AccessDeniedException("Cross-tenant access denied");
        }
    }

    public void requireEnvironmentMatch(IdentityContext actor, EnvironmentMode targetEnvironment) {
        if (targetEnvironment == EnvironmentMode.PRODUCTION && actor.environment() != EnvironmentMode.PRODUCTION) {
            throw new AccessDeniedException("Non-production identity cannot access PRODUCTION");
        }
        if (actor.environment() != targetEnvironment) {
            throw new AccessDeniedException("Environment mismatch: " + actor.environment() + " vs " + targetEnvironment);
        }
    }

    public void requireCustomerOwnsResource(IdentityContext actor, String resourceTenantId, String resourceOwnerId) {
        requireSameTenant(actor, resourceTenantId);
        if (actor.actorType() != IdentityContext.ActorType.HUMAN || actor.role() != AppRole.CUSTOMER) {
            throw new AccessDeniedException("CUSTOMER human role required");
        }
        if (!actor.subjectId().equals(resourceOwnerId)) {
            throw new AccessDeniedException("BOLA denied: caller does not own resource");
        }
    }

    public void requireAdminScope(IdentityContext actor, String requiredScope, String targetTenantId) {
        requireSameTenant(actor, targetTenantId);
        if (actor.actorType() != IdentityContext.ActorType.HUMAN || actor.role() != AppRole.SUPER_ADMIN) {
            throw new AccessDeniedException("SUPER_ADMIN role required");
        }
        if (!actor.scopes().contains(requiredScope)) {
            throw new AccessDeniedException("Missing required policy scope: " + requiredScope);
        }
    }

    public void requireMachineClientScope(
            IdentityContext actor,
            String requiredScope,
            String targetTenantId,
            EnvironmentMode targetEnvironment
    ) {
        if (actor.actorType() != IdentityContext.ActorType.MACHINE_CLIENT) {
            throw new AccessDeniedException("MACHINE_CLIENT identity required");
        }
        requireSameTenant(actor, targetTenantId);
        requireEnvironmentMatch(actor, targetEnvironment);
        if (!actor.scopes().contains(requiredScope)) {
            throw new AccessDeniedException("Missing machine client scope: " + requiredScope);
        }
    }

    /**
     * Dual control (maker-checker) enforced inside SUPER_ADMIN without creating extra app roles (PDR-004).
     * Rejects self-approval (`approver.subjectId == initiatorId`) and cross-tenant approval.
     */
    public AuditEvent approveDualControl(
            IdentityContext approver,
            String initiatorId,
            String requiredApprovalScope,
            String approvalId,
            String targetTenantId,
            String action,
            String resourceType,
            String resourceId,
            String reasonCode,
            String correlationId
    ) {
        requireAdminScope(approver, requiredApprovalScope, targetTenantId);
        if (approver.subjectId().equals(initiatorId)) {
            throw new AccessDeniedException("Dual control violation: self-approval is forbidden");
        }
        return AuditEvent.create(
                approver,
                action,
                resourceType,
                resourceId,
                reasonCode,
                approvalId,
                correlationId,
                Map.of("initiatorId", initiatorId, "decision", "APPROVED")
        );
    }
}
