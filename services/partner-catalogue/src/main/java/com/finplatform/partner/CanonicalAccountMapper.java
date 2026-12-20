package com.finplatform.partner;

import java.time.Instant;
import java.util.Map;

/**
 * Canonical account snapshot + mapper demonstrating two intentionally different provider schemas
 * (`sim-bank-alpha` snake_case vs `sim-bank-beta` camelCase) mapping into one canonical model (P08 / API-003).
 */
public final class CanonicalAccountMapper {

    public record CanonicalAccount(
            String providerId,
            String tenantId,
            String accountRef,
            String maskedNumber,
            long availableBalanceMinor,
            String currency,
            String rawStatus,
            String normalisedStatus,
            String mappingVersion,
            Instant sourceTimestampUtc
    ) {}

    public CanonicalAccount mapFromAlpha(String tenantId, Map<String, String> alphaPayload) {
        String rawStatus = alphaPayload.getOrDefault("acct_state", "UNKNOWN");
        String norm = switch (rawStatus) {
            case "ACT" -> "ACTIVE";
            case "FRZ" -> "FROZEN";
            default -> "UNKNOWN";
        };
        return new CanonicalAccount(
                "sim-bank-alpha",
                tenantId,
                alphaPayload.get("acct_id"),
                alphaPayload.get("masked_no"),
                Long.parseLong(alphaPayload.get("avail_paise")),
                alphaPayload.getOrDefault("ccy", "INR"),
                rawStatus,
                norm,
                "alpha-v1",
                Instant.parse(alphaPayload.get("as_of_utc"))
        );
    }

    public CanonicalAccount mapFromBeta(String tenantId, Map<String, String> betaPayload) {
        String rawStatus = betaPayload.getOrDefault("statusCode", "UNKNOWN");
        String norm = switch (rawStatus) {
            case "OPEN_OK" -> "ACTIVE";
            case "HOLD_LOCK" -> "FROZEN";
            default -> "UNKNOWN";
        };
        return new CanonicalAccount(
                "sim-bank-beta",
                tenantId,
                betaPayload.get("accountId"),
                betaPayload.get("displayMask"),
                Long.parseLong(betaPayload.get("balanceMinorUnits")),
                betaPayload.getOrDefault("currencyCode", "INR"),
                rawStatus,
                norm,
                "beta-v2",
                Instant.parse(betaPayload.get("sourceTime"))
        );
    }
}
