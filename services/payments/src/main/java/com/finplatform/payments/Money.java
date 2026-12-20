package com.finplatform.payments;

import java.util.Objects;

/**
 * Decimal-safe monetary value in integer minor units (e.g. paise for INR).
 * Zero IEEE-754 float/double arithmetic permitted (PDR-013).
 */
public record Money(long amountMinor, String currency) {
    public Money {
        Objects.requireNonNull(currency, "currency");
        if (!currency.equals("INR")) {
            throw new IllegalArgumentException("Unsupported currency in baseline: " + currency);
        }
        if (amountMinor <= 0) {
            throw new IllegalArgumentException("amountMinor must be strictly positive");
        }
    }

    public static Money inrMinor(long paise) {
        return new Money(paise, "INR");
    }
}
