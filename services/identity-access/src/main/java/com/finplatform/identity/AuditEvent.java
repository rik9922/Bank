package com.finplatform.identity;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Immutable append-only audit record (`audit_evidence` schema) with T5 schema-key redaction.
 */
public record AuditEvent(
        String auditId,
        String tenantId,
        String actorId,
        IdentityContext.ActorType actorType,
        AppRole role,
        String action,
        String resourceType,
        String resourceId,
        String reasonCode,
        String approvalId,
        String correlationId,
        EnvironmentMode environment,
        Instant timestampUtc,
        Map<String, String> metadataRedacted
) {
    private static final Set<String> REDACTED_KEYS = Set.of(
            "password", "otp", "upipin", "upi_pin", "pin", "cvv",
            "fullpan", "full_pan", "pan", "accesstoken", "access_token",
            "refreshtoken", "refresh_token", "clientsecret", "client_secret",
            "privatekey", "private_key", "authorization", "secret"
    );

    public AuditEvent {
        Objects.requireNonNull(auditId, "auditId");
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(actorId, "actorId");
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(environment, "environment");
        Objects.requireNonNull(timestampUtc, "timestampUtc");
        metadataRedacted = redactMap(metadataRedacted);
    }

    public static AuditEvent create(
            IdentityContext actor,
            String action,
            String resourceType,
            String resourceId,
            String reasonCode,
            String approvalId,
            String correlationId,
            Map<String, String> metadata
    ) {
        return new AuditEvent(
                "aud_" + UUID.randomUUID(),
                actor.tenantId(),
                actor.subjectId(),
                actor.actorType(),
                actor.role(),
                action,
                resourceType,
                resourceId,
                reasonCode,
                approvalId,
                correlationId,
                actor.environment(),
                Instant.now(),
                metadata
        );
    }

    public static Map<String, String> redactMap(Map<String, String> input) {
        if (input == null || input.isEmpty()) {
            return Map.of();
        }
        Map<String, String> out = new LinkedHashMap<>();
        input.forEach((k, v) -> {
            String keyNorm = k.toLowerCase(Locale.ROOT).trim();
            out.put(k, REDACTED_KEYS.contains(keyNorm) ? "[REDACTED_T5]" : v);
        });
        return Map.copyOf(out);
    }
}
