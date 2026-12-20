#!/usr/bin/env python3
"""Integration tests for fault-injecting local partner simulators (stdlib unittest)."""
from __future__ import annotations

import json
import threading
import unittest
from urllib.error import HTTPError
from urllib.request import Request, urlopen

from simulator_server import PROVIDERS, create_server


class SimulatorServerTests(unittest.TestCase):
    def setUp(self) -> None:
        self.server, self.state = create_server("127.0.0.1", 0)
        self.port = self.server.server_address[1]
        self.base = f"http://127.0.0.1:{self.port}"
        self.thread = threading.Thread(target=self.server.serve_forever, daemon=True)
        self.thread.start()

    def tearDown(self) -> None:
        self.server.shutdown()
        self.server.server_close()
        self.thread.join(timeout=2)

    def _req(self, method: str, path: str, body: dict | None = None) -> tuple[int, dict, dict]:
        data = json.dumps(body).encode("utf-8") if body is not None else None
        headers = {"Content-Type": "application/json"} if data is not None else {}
        req = Request(self.base + path, data=data, headers=headers, method=method)
        try:
            with urlopen(req, timeout=5) as resp:
                return resp.status, json.loads(resp.read().decode("utf-8")), dict(resp.headers)
        except HTTPError as err:
            return err.code, json.loads(err.read().decode("utf-8")), dict(err.headers)

    def test_health_lists_all_seven_providers_and_simulated_header(self) -> None:
        code, body, hdrs = self._req("GET", "/_sim/health")
        self.assertEqual(code, 200)
        self.assertEqual(hdrs.get("X-Platform-Mode"), "SIMULATED")
        self.assertEqual(body["mode"], "SIMULATED")
        self.assertEqual(set(body["providers"]), set(PROVIDERS))
        self.assertEqual(len(body["providers"]), 7)

    def test_alpha_snake_case_vs_beta_camel_case_canonical_difference(self) -> None:
        _, alpha, _ = self._req("GET", "/providers/sim-bank-alpha/accounts")
        _, beta, _ = self._req("GET", "/providers/sim-bank-beta/accounts")
        a0 = alpha["accounts"][0]
        b0 = beta["accounts"][0]
        self.assertIn("acct_id", a0)
        self.assertIn("avail_paise", a0)
        self.assertIn("acct_state", a0)
        self.assertIn("accountId", b0)
        self.assertIn("balanceMinorUnits", b0)
        self.assertIn("statusCode", b0)

    def test_upi_idempotency_and_timeout_after_submit_returns_unknown(self) -> None:
        payload = {"idempotency_key": "idem-1", "amount_minor": 50000, "currency": "INR"}
        c1, b1, _ = self._req("POST", "/providers/sim-upi-psp/payments", payload)
        c2, b2, _ = self._req("POST", "/providers/sim-upi-psp/payments", payload)
        self.assertEqual(c1, 201)
        self.assertEqual(c2, 200)
        self.assertEqual(b1["payment_id"], b2["payment_id"])
        self.assertTrue(b2["idempotent_replay"])

        self._req("POST", "/_sim/faults", {"provider_id": "sim-upi-psp", "fault": "timeout_after_submit"})
        c3, b3, _ = self._req("POST", "/providers/sim-upi-psp/payments", {"idempotency_key": "idem-2", "amount_minor": 25000, "currency": "INR"})
        self.assertEqual(c3, 504)
        self.assertTrue(b3["submitted"])
        self.assertFalse(b3["safe_to_retry"])
        self.assertEqual(b3["outcome"], "UNKNOWN")

        c4, b4, _ = self._req("GET", f"/providers/sim-upi-psp/payments/{b3['payment_id']}")
        self.assertEqual(c4, 200)
        self.assertEqual(b4["status"], "PENDING")

        self._req("POST", "/_sim/faults", {"provider_id": "sim-upi-psp", "fault": "timeout_before_submit"})
        c5, b5, _ = self._req("POST", "/providers/sim-upi-psp/payments", {"idempotency_key": "idem-3", "amount_minor": 15000, "currency": "INR"})
        self.assertEqual(c5, 504)
        self.assertFalse(b5["submitted"])
        self.assertTrue(b5["safe_to_retry"])

        self._req("POST", "/_sim/faults", {"provider_id": "sim-upi-psp", "fault": "http_503"})
        c6, b6, _ = self._req("POST", "/providers/sim-upi-psp/payments", {"idempotency_key": "idem-4", "amount_minor": 15000, "currency": "INR"})
        self.assertEqual(c6, 503)
        self.assertTrue(b6["retryable"])

    def test_duplicate_and_out_of_order_callbacks(self) -> None:
        self._req("POST", "/_sim/faults", {"provider_id": "sim-upi-psp", "fault": "duplicate_callback"})
        self._req("POST", "/providers/sim-upi-psp/payments", {"idempotency_key": "idem-dup", "amount_minor": 10000, "currency": "INR"})
        _, cb1, _ = self._req("GET", "/_sim/callbacks")
        self.assertEqual(cb1["count"], 2)
        self.assertEqual(cb1["callbacks"][0]["provider_event_id"], cb1["callbacks"][1]["provider_event_id"])

        self._req("POST", "/_sim/reset")
        self._req("POST", "/_sim/faults", {"provider_id": "sim-upi-psp", "fault": "out_of_order"})
        self._req("POST", "/providers/sim-upi-psp/payments", {"idempotency_key": "idem-ooo", "amount_minor": 10000, "currency": "INR"})
        _, cb2, _ = self._req("GET", "/_sim/callbacks")
        self.assertEqual(cb2["count"], 2)
        self.assertGreater(cb2["callbacks"][0]["state_version"], cb2["callbacks"][1]["state_version"])

    def test_telecom_catalogue_stale_and_price_change(self) -> None:
        _, norm, _ = self._req("GET", "/providers/sim-telecom-airtel-style/plans")
        self.assertEqual(norm["source_version"], "sim-v2")
        self.assertFalse(norm["stale"])

        self._req("POST", "/_sim/faults", {"provider_id": "sim-telecom-airtel-style", "fault": "stale_catalogue"})
        _, stale, _ = self._req("GET", "/providers/sim-telecom-airtel-style/plans")
        self.assertTrue(stale["stale"])

        self._req("POST", "/_sim/faults", {"provider_id": "sim-telecom-airtel-style", "fault": "price_change"})
        _, diff, _ = self._req("GET", "/providers/sim-telecom-airtel-style/plans")
        self.assertEqual(diff["plans"][0]["price_minor"], 34900)

    def test_biller_429_card_freeze_unknown_and_lender_kfs_gate(self) -> None:
        self._req("POST", "/_sim/faults", {"provider_id": "sim-biller-bbps-style", "fault": "http_429"})
        c429, _, hdrs = self._req("POST", "/providers/sim-biller-bbps-style/bills/fetch", {"biller_id": "SIM_ELEC_01"})
        self.assertEqual(c429, 429)
        self.assertEqual(hdrs.get("Retry-After"), "2")

        _, cards, _ = self._req("GET", "/providers/sim-card-issuer/cards")
        self.assertRegex(cards["cards"][0]["masked_last4"], r"^[0-9]{4}$")
        self.assertNotIn("pan", cards["cards"][0])

        self._req("POST", "/_sim/faults", {"provider_id": "sim-card-issuer", "fault": "timeout_after_submit"})
        cf, bf, _ = self._req("POST", "/providers/sim-card-issuer/cards/card_sim_001/freeze", {})
        self.assertEqual(cf, 504)
        self.assertEqual(bf["state"], "FREEZE_UNKNOWN")

        cl, loan, _ = self._req("POST", "/providers/sim-nbfc-lender/applications", {"requested_minor": 10000000})
        self.assertEqual(cl, 201)
        self.assertEqual(loan["repayment_model"], "LOAN_EMI")
        c_block, _, _ = self._req("POST", f"/providers/sim-nbfc-lender/applications/{loan['application_id']}/sanction", {"kfs_accepted": False})
        self.assertEqual(c_block, 409)
        c_ok, ok_loan, _ = self._req("POST", f"/providers/sim-nbfc-lender/applications/{loan['application_id']}/sanction", {"kfs_accepted": True})
        self.assertEqual(c_ok, 200)
        self.assertEqual(ok_loan["status"], "SANCTIONED_BY_LENDER")


if __name__ == "__main__":
    unittest.main()
