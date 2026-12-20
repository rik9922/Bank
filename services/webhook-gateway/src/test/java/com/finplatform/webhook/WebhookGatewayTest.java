package com.finplatform.webhook;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class WebhookGatewayTest {

    private static final String SECRET = "sim_only_hmac_secret_v1";
    private static final Instant NOW = Instant.parse("2026-12-20T12:00:00Z");

    private WebhookGateway gateway;

    @BeforeEach
    void setup() {
        gateway = new WebhookGateway();
        gateway.registerProviderSecret("sim-upi-psp", SECRET);
    }

    private WebhookGateway.InboundWebhook signed(String eventId, String resourceId, int ver, Instant ts, byte[] body) {
        String sig = WebhookGateway.signPayloadHex(SECRET, ts, body);
        return new WebhookGateway.InboundWebhook("sim-upi-psp", eventId, resourceId, ver, ts, body, sig);
    }

    @Test
    void rejectsOversizedBadSignatureAndStaleTimestamp() {
        byte[] big = new byte[WebhookGateway.MAX_PAYLOAD_BYTES + 1];
        assertEquals(
                WebhookGateway.Disposition.REJECTED_SIZE,
                gateway.ingest(signed("e_big", "p1", 1, NOW, big), NOW)
        );

        byte[] body = "{\"status\":\"SUCCESS\"}".getBytes(StandardCharsets.UTF_8);
        var tampered = new WebhookGateway.InboundWebhook("sim-upi-psp", "e_bad", "p1", 1, NOW, body, "0000deadbeef");
        assertEquals(WebhookGateway.Disposition.REJECTED_SIGNATURE, gateway.ingest(tampered, NOW));

        Instant stale = NOW.minus(Duration.ofMinutes(10));
        assertEquals(
                WebhookGateway.Disposition.REJECTED_STALE,
                gateway.ingest(signed("e_old", "p1", 1, stale, body), NOW)
        );
    }

    @Test
    void deduplicatesInboxAndIgnoresOutOfOrderStateVersion() {
        byte[] body = "{\"status\":\"SUCCESS\"}".getBytes(StandardCharsets.UTF_8);
        var e2 = signed("evt_2", "pay_1", 2, NOW, body);
        assertEquals(WebhookGateway.Disposition.ACCEPTED, gateway.ingest(e2, NOW));
        assertEquals(WebhookGateway.Disposition.DUPLICATE_IGNORED, gateway.ingest(e2, NOW));

        var e1Late = signed("evt_1_late", "pay_1", 1, NOW, body);
        assertEquals(WebhookGateway.Disposition.OUT_OF_ORDER_IGNORED, gateway.ingest(e1Late, NOW));
    }

    @Test
    void dlqRequiresBoundedRetriesAndSuperAdminAuditedReplay() {
        byte[] body = "{\"status\":\"PENDING\"}".getBytes(StandardCharsets.UTF_8);
        var hook = signed("evt_dlq", "pay_2", 1, NOW, body);

        assertThrows(IllegalArgumentException.class, () -> gateway.routeToDlqAfterRetries(hook, 2, 3));
        assertEquals(WebhookGateway.Disposition.DLQ_ROUTED, gateway.routeToDlqAfterRetries(hook, 3, 3));
        assertEquals(1, gateway.dlqSize());

        assertThrows(SecurityException.class, () ->
                gateway.replayFromDlq("sim-upi-psp", "evt_dlq", "cust_1", "CUSTOMER", "RETRY", NOW)
        );
        assertThrows(IllegalArgumentException.class, () ->
                gateway.replayFromDlq("sim-upi-psp", "evt_dlq", "admin_1", "SUPER_ADMIN", "  ", NOW)
        );

        var audit = gateway.replayFromDlq("sim-upi-psp", "evt_dlq", "admin_1", "SUPER_ADMIN", "PROVIDER_OUTAGE_CLEARED", NOW);
        assertEquals("SUPER_ADMIN", audit.actorRole());
        assertEquals("PROVIDER_OUTAGE_CLEARED", audit.reasonCode());
        assertEquals(0, gateway.dlqSize());
    }
}
