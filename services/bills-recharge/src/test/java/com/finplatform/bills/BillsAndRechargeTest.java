package com.finplatform.bills;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BillsAndRechargeTest {

    private static final Instant NOW = Instant.parse("2026-12-20T12:00:00Z");

    @Test
    void rechargeHttp200AckIsPendingNotSuccessAndTimeoutIsUnknown() {
        var svc = new RechargeAndBillService();
        var plan = new RechargeAndBillService.RechargePlanRef(
                "sim-telecom-airtel-style", "SIM_PRE_299", 29_900L, "INR",
                "sim-v2", true, false, NOW
        );

        var r1 = svc.submitRecharge("t1", "c1", "idem_r1", "9876543210", plan, 29_900L, "ACK_200", false, NOW);
        var r1Dup = svc.submitRecharge("t1", "c1", "idem_r1", "9876543210", plan, 29_900L, "SUCCESS", false, NOW);
        assertEquals(RechargeAndBillService.FulfilmentStatus.PENDING, r1.status());
        assertEquals("ACK_200", r1.rawProviderStatus());
        assertEquals("XXXX 3210", r1.consumerRefMasked());
        assertEquals(r1.orderId(), r1Dup.orderId());

        var rTimeout = svc.submitRecharge("t1", "c1", "idem_r2", "9876543210", plan, 29_900L, "ACK_200", true, NOW);
        assertEquals(RechargeAndBillService.FulfilmentStatus.UNKNOWN, rTimeout.status());
    }

    @Test
    void rechargeRejectsUnpublishedPlanAndPriceMismatch() {
        var svc = new RechargeAndBillService();
        var unpublished = new RechargeAndBillService.RechargePlanRef(
                "sim-telecom-airtel-style", "SIM_PRE_OLD", 19_900L, "INR",
                "sim-v1", false, true, NOW
        );
        assertThrows(IllegalStateException.class, () ->
                svc.submitRecharge("t1", "c1", "idem_u", "9876543210", unpublished, 19_900L, "ACK_200", false, NOW)
        );

        var changed = new RechargeAndBillService.RechargePlanRef(
                "sim-telecom-airtel-style", "SIM_PRE_299", 34_900L, "INR",
                "sim-v3", true, false, NOW
        );
        assertThrows(IllegalStateException.class, () ->
                svc.submitRecharge("t1", "c1", "idem_p", "9876543210", changed, 29_900L, "ACK_200", false, NOW)
        );
    }

    @Test
    void schemaDrivenBillerValidatesDynamicParamsMasksRefAndRejectsDisabled() {
        var svc = new RechargeAndBillService();
        var elecSchema = new BillerSchema(
                "SIM_ELEC_01", "sim-biller-bbps-style", "ELECTRICITY", true,
                List.of(new BillerSchema.ParamSpec("consumer_number", true, "^[0-9]{8,12}$", true))
        );
        assertThrows(IllegalArgumentException.class, () ->
                svc.payBill("t1", "c1", "idem_b0", elecSchema, Map.of("consumer_number", "ABC"), 145_000L, "INR", "ACK_200", false, NOW)
        );

        var ok = svc.payBill("t1", "c1", "idem_b1", elecSchema, Map.of("consumer_number", "1234567890"), 145_000L, "INR", "ACK_200", false, NOW);
        assertEquals("XXXX 7890", ok.consumerRefMasked());
        assertEquals(RechargeAndBillService.FulfilmentStatus.PENDING, ok.status());

        var disabled = new BillerSchema(
                "SIM_GAS_OFF", "sim-biller-bbps-style", "GAS", false,
                List.of(new BillerSchema.ParamSpec("ca_no", true, "^[0-9]{6}$", true))
        );
        assertThrows(IllegalStateException.class, () ->
                svc.payBill("t1", "c1", "idem_b2", disabled, Map.of("ca_no", "123456"), 50_000L, "INR", "ACK_200", false, NOW)
        );
    }
}
