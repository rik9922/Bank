package com.finplatform.identity;

import java.util.Objects;
import java.util.Set;

/**
 * Immutable authenticated identity context verified from signed OIDC/mTLS tokens.
 * Human identities MUST carry CUSTOMER or SUPER_ADMIN. Machine identities MUST NOT carry a human role.
 */
public record IdentityContext(
        String subjectId,
        String tenantId,
        ActorType actorType,
        AppRole role,
        Set<String> scopes,
        EnvironmentMode environment
) {
    public enum ActorType {
        HUMAN,
        MACHINE_CLIENT
    }

    public IdentityContext {
        requireNonBlank(subjectId, "subjectId");
        requireNonBlank(tenantId, "tenantId");
        Objects.requireNonNull(actorType, "actorType");
        Objects.requireNonNull(environment, "environment");
        scopes = scopes == null ? Set.of() : Set.copyOf(scopes);

        if (actorType == ActorType.HUMAN && role == null) {
            throw new IllegalArgumentException("Human identity must declare CUSTOMER or SUPER_ADMIN role");
        }
        if (actorType == ActorType.MACHINE_CLIENT && role != null) {
            throw new IllegalArgumentException("Machine client identity must not carry a human application role");
        }
    }

    private static void requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must be non-blank");
        }
    }
}
