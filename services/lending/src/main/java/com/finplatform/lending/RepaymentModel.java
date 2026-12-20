package com.finplatform.lending;

/**
 * Four distinct repayment / savings domain models — NEVER merged into one generic EMI object (P16 / LND-003).
 */
public enum RepaymentModel {
    LOAN_EMI,
    CARD_EMI,
    MERCHANT_EMI,
    RECURRING_SAVINGS
}
