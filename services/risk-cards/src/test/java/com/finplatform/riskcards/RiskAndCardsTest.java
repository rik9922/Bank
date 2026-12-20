package com.finplatform.riskcards;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RiskAndCardsTest {

    @Test
    void storesOnlyMaskedLast4AndHandlesIssuerFreezeTimeoutHonesty() {
        assertThrows(IllegalArgumentException.class, () -> new CardReference(
                "c_bad", "t1", "u1", "sim-issuer", "4111111111111111", "tok_1",
                CardReference.CardState.ACTIVE, true, false, 100000
        ));

        CardReference card = new CardReference(
                "c_1", "t1", "u1", "sim-issuer", "4821", "tok_abc",
                CardReference.CardState.ACTIVE, true, false, 500000
        );
        CardReference timedOut = card.applyFreezeOutcome(true, false);
        assertEquals(CardReference.CardState.FREEZE_UNKNOWN, timedOut.state());
        assertNotEquals(CardReference.CardState.FROZEN, timedOut.state());

        CardReference confirmed = card.applyFreezeOutcome(false, true);
        assertEquals(CardReference.CardState.FROZEN, confirmed.state());
    }

    @Test
    void evaluatesDeterministicRiskRulesWithReasonCodesAndKillSwitch() {
        RiskRuleEngine engine = new RiskRuleEngine(true);

        var cooling = engine.evaluate(new RiskRuleEngine.Context(50000, 1, false, true));
        assertEquals(RiskRuleEngine.Decision.MANUAL_REVIEW, cooling.decision());
        assertEquals("BENEFICIARY_IN_COOLING_PERIOD", cooling.reasonCode());

        var velocity = engine.evaluate(new RiskRuleEngine.Context(50000, 12, false, false));
        assertEquals(RiskRuleEngine.Decision.MANUAL_REVIEW, velocity.decision());
        assertEquals("HIGH_VELOCITY_OR_AMOUNT", velocity.reasonCode());

        var newDev = engine.evaluate(new RiskRuleEngine.Context(300000, 1, true, false));
        assertEquals(RiskRuleEngine.Decision.STEP_UP, newDev.decision());
        assertEquals("NEW_DEVICE_HIGH_VALUE", newDev.reasonCode());

        var ok = engine.evaluate(new RiskRuleEngine.Context(50000, 1, false, false));
        assertEquals(RiskRuleEngine.Decision.ALLOW, ok.decision());

        RiskRuleEngine disabled = new RiskRuleEngine(false);
        var bypassed = disabled.evaluate(new RiskRuleEngine.Context(99999999, 99, true, true));
        assertEquals("RISK_RULES_DISABLED_BY_OPERATOR", bypassed.reasonCode());
    }
}
