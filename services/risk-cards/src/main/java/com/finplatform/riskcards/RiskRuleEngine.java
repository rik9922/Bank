package com.finplatform.riskcards;

import java.util.Objects;

/**
 * Deterministic, versioned risk rule evaluator with reversible kill switch (P18 / RISK-001).
 * Outputs explainable reason codes (`ALLOW`, `STEP_UP`, `MANUAL_REVIEW`).
 * Never autonomously freezes accounts, rejects KYC, or moves money.
 */
public final class RiskRuleEngine {

    public enum Decision { ALLOW, STEP_UP, MANUAL_REVIEW }

    public record Context(
            long amountMinor,
            int txnsLastHour,
            boolean newDevice,
            boolean beneficiaryCoolingActive
    ) {}

    public record Evaluation(
            String ruleId,
            String ruleVersion,
            Decision decision,
            String reasonCode
    ) {}

    private final boolean enabled;

    public RiskRuleEngine(boolean enabled) {
        this.enabled = enabled;
    }

    public Evaluation evaluate(Context ctx) {
        Objects.requireNonNull(ctx, "ctx");
        if (!enabled) {
            return new Evaluation("KILL_SWITCH", "v1", Decision.ALLOW, "RISK_RULES_DISABLED_BY_OPERATOR");
        }
        if (ctx.beneficiaryCoolingActive()) {
            return new Evaluation("R_COOLING", "v1", Decision.MANUAL_REVIEW, "BENEFICIARY_IN_COOLING_PERIOD");
        }
        if (ctx.txnsLastHour() >= 10 || ctx.amountMinor() >= 5_000_000L) {
            return new Evaluation("R_VELOCITY_LIMIT", "v1", Decision.MANUAL_REVIEW, "HIGH_VELOCITY_OR_AMOUNT");
        }
        if (ctx.newDevice() && ctx.amountMinor() >= 200_000L) {
            return new Evaluation("R_NEW_DEVICE", "v1", Decision.STEP_UP, "NEW_DEVICE_HIGH_VALUE");
        }
        return new Evaluation("R_BASELINE", "v1", Decision.ALLOW, "WITHIN_POLICY_LIMITS");
    }
}
