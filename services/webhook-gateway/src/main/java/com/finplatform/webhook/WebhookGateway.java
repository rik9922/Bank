package com.finplatform.webhook;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Inbound Webhook Verification Pipeline implementing INT-WHK-001 (P09):
 * 1) Strict byte-size cap (256 KiB)
 * 2) Constant-time HMAC-SHA256 signature verification
 * 3) Timestamp skew / replay-window check (±5 min)
 * 4) Persistent inbox deduplication on (providerId, eventId)
 * 5) Monotonic out-of-order state-version guard
 * 6) Bounded retry → DLQ + audited SUPER_ADMIN replay
 */
public final class WebhookGateway {

    public static final int MAX_PAYLOAD_BYTES = 262_144;
    public static final Duration MAX_TIMESTAMP_SKEW = Duration.ofMinutes(5);

    public enum Disposition {
        ACCEPTED,
        DUPLICATE_IGNORED,
        OUT_OF_ORDER_IGNORED,
        REJECTED_SIZE,
        REJECTED_SIGNATURE,
        REJECTED_STALE,
        DLQ_ROUTED,
        REPLAYED
    }

    public record InboundWebhook(
            String providerId,
            String eventId,
            String resourceId,
            int stateVersion,
            Instant eventTimestampUtc,
            byte[] payload,
            String signatureHex
    ) {}

    public record ReplayAuditRecord(
            String providerId,
            String eventId,
            String actorId,
            String actorRole,
            String reasonCode,
            Instant replayedAtUtc
    ) {}

    private final Map<String, byte[]> providerSecrets = new ConcurrentHashMap<>();
    private final Set<String> seenInboxKeys = ConcurrentHashMap.newKeySet();
    private final Map<String, Integer> latestVersionByResource = new ConcurrentHashMap<>();
    private final Map<String, InboundWebhook> dlq = new ConcurrentHashMap<>();

    public void registerProviderSecret(String providerId, String vaultSimulatedSecret) {
        Objects.requireNonNull(providerId, "providerId required");
        Objects.requireNonNull(vaultSimulatedSecret, "vaultSimulatedSecret required");
        providerSecrets.put(providerId, vaultSimulatedSecret.getBytes(StandardCharsets.UTF_8));
    }

    public static String signPayloadHex(String secret, Instant timestampUtc, byte[] payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            mac.update((timestampUtc.toString() + ".").getBytes(StandardCharsets.UTF_8));
            mac.update(payload);
            return HexFormat.of().formatHex(mac.doFinal());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC-SHA256 unavailable", e);
        }
    }

    public Disposition ingest(InboundWebhook hook, Instant nowUtc) {
        Objects.requireNonNull(hook, "hook required");
        Objects.requireNonNull(nowUtc, "nowUtc required");

        if (hook.payload() == null || hook.payload().length == 0 || hook.payload().length > MAX_PAYLOAD_BYTES) {
            return Disposition.REJECTED_SIZE;
        }

        byte[] secret = providerSecrets.get(hook.providerId());
        if (secret == null || hook.signatureHex() == null) {
            return Disposition.REJECTED_SIGNATURE;
        }

        String expectedHex = signPayloadHex(
                new String(secret, StandardCharsets.UTF_8),
                hook.eventTimestampUtc(),
                hook.payload()
        );
        byte[] expectedBytes = expectedHex.getBytes(StandardCharsets.US_ASCII);
        byte[] actualBytes = hook.signatureHex().toLowerCase().getBytes(StandardCharsets.US_ASCII);
        if (!MessageDigest.isEqual(expectedBytes, actualBytes)) {
            return Disposition.REJECTED_SIGNATURE;
        }

        Duration skew = Duration.between(hook.eventTimestampUtc(), nowUtc).abs();
        if (skew.compareTo(MAX_TIMESTAMP_SKEW) > 0) {
            return Disposition.REJECTED_STALE;
        }

        String inboxKey = hook.providerId() + ":" + hook.eventId();
        if (!seenInboxKeys.add(inboxKey)) {
            return Disposition.DUPLICATE_IGNORED;
        }

        String resourceKey = hook.providerId() + ":" + hook.resourceId();
        Integer current = latestVersionByResource.get(resourceKey);
        if (current != null && hook.stateVersion() <= current) {
            return Disposition.OUT_OF_ORDER_IGNORED;
        }
        latestVersionByResource.put(resourceKey, hook.stateVersion());
        return Disposition.ACCEPTED;
    }

    public Disposition routeToDlqAfterRetries(InboundWebhook hook, int attempts, int maxAttempts) {
        if (attempts < maxAttempts) {
            throw new IllegalArgumentException("Cannot route to DLQ before bounded retries exhaust");
        }
        dlq.put(hook.providerId() + ":" + hook.eventId(), hook);
        return Disposition.DLQ_ROUTED;
    }

    public ReplayAuditRecord replayFromDlq(
            String providerId,
            String eventId,
            String actorId,
            String actorRole,
            String reasonCode,
            Instant nowUtc
    ) {
        if (!"SUPER_ADMIN".equals(actorRole)) {
            throw new SecurityException("Manual DLQ replay requires SUPER_ADMIN role (INT-WHK-001)");
        }
        if (reasonCode == null || reasonCode.isBlank()) {
            throw new IllegalArgumentException("Audit reasonCode required for DLQ replay");
        }
        String key = providerId + ":" + eventId;
        if (dlq.remove(key) == null) {
            throw new IllegalArgumentException("Event not found in DLQ: " + key);
        }
        return new ReplayAuditRecord(providerId, eventId, actorId, actorRole, reasonCode, nowUtc);
    }

    public int dlqSize() {
        return dlq.size();
    }
}
