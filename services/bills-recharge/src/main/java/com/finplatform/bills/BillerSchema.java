package com.finplatform.bills;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Schema-driven biller definition (BIL-003).
 * Prevents hardcoded single-provider forms; validates and masks dynamic parameters.
 */
public record BillerSchema(
        String billerId,
        String providerId,
        String category,
        boolean enabled,
        List<ParamSpec> params
) {
    public record ParamSpec(String name, boolean required, String regex, boolean sensitive) {}

    public BillerSchema {
        Objects.requireNonNull(billerId, "billerId required");
        Objects.requireNonNull(providerId, "providerId required");
        Objects.requireNonNull(category, "category required");
        params = List.copyOf(Objects.requireNonNull(params, "params required"));
    }

    public String validateAndMaskPrimaryRef(Map<String, String> inputs) {
        if (!enabled) {
            throw new IllegalStateException("Biller is disabled/unsupported: " + billerId);
        }
        String maskedPrimary = null;
        for (ParamSpec spec : params) {
            String value = inputs.get(spec.name());
            if (spec.required() && (value == null || value.isBlank())) {
                throw new IllegalArgumentException("Missing required biller param: " + spec.name());
            }
            if (value != null && !value.isBlank() && spec.regex() != null && !Pattern.matches(spec.regex(), value)) {
                throw new IllegalArgumentException("Invalid format for param: " + spec.name());
            }
            if (maskedPrimary == null && value != null && !value.isBlank()) {
                maskedPrimary = maskRef(value);
            }
        }
        if (maskedPrimary == null) {
            throw new IllegalArgumentException("No consumer reference provided for biller: " + billerId);
        }
        return maskedPrimary;
    }

    public static String maskRef(String raw) {
        String trimmed = raw.trim();
        String tail = trimmed.length() <= 4 ? trimmed : trimmed.substring(trimmed.length() - 4);
        return "XXXX " + tail;
    }
}
