#!/usr/bin/env python3
"""Fault-injecting local HTTP simulator for all 7 SIMULATED providers (P07–P10, P13–P16).

Stdlib only (Python 3.12+). Zero real PII, PAN, CVV, PIN, funds, or partner credentials.
Every HTTP response includes header ``X-Platform-Mode: SIMULATED``.

Usage:
    python3 platform/local-simulators/simulator_server.py --port 8099
"""
from __future__ import annotations

import argparse
import hashlib
import json
import re
import threading
import time
import uuid
from dataclasses import dataclass, field
from datetime import datetime, timezone
from http import HTTPStatus
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from typing import Any
from urllib.parse import urlparse

VALID_FAULTS = frozenset({
    "none",
    "timeout_before_submit",
    "timeout_after_submit",
    "http_429",
    "http_503",
    "duplicate_callback",
    "out_of_order",
    "stale_catalogue",
    "price_change",
})

PROVIDERS = (
    "sim-bank-alpha",
    "sim-bank-beta",
    "sim-upi-psp",
    "sim-telecom-airtel-style",
    "sim-biller-bbps-style",
    "sim-card-issuer",
    "sim-nbfc-lender",
)

BASELINE_TS = "2026-12-20T00:00:00Z"
STALE_TS = "2026-12-18T00:00:00Z"
LAST4_RE = re.compile(r"^[0-9]{4}$")


def _now_iso() -> str:
    return datetime.now(timezone.utc).replace(microsecond=0).isoformat().replace("+00:00", "Z")


@dataclass
class SimulatorState:
    lock: threading.Lock = field(default_factory=threading.Lock)
    faults: dict[str, dict[str, Any]] = field(default_factory=dict)
    payments: dict[str, dict[str, Any]] = field(default_factory=dict)
    payment_idem: dict[str, str] = field(default_factory=dict)
    bills_paid: dict[str, dict[str, Any]] = field(default_factory=dict)
    callbacks: list[dict[str, Any]] = field(default_factory=list)
    cards: dict[str, dict[str, Any]] = field(default_factory=dict)
    loans: dict[str, dict[str, Any]] = field(default_factory=dict)

    def __post_init__(self) -> None:
        self.reset()

    def reset(self) -> None:
        with self.lock:
            self.faults = {p: {"fault": "none", "delay_ms": 0} for p in PROVIDERS}
            self.payments = {}
            self.payment_idem = {}
            self.bills_paid = {}
            self.callbacks = []
            self.cards = {
                "card_sim_001": {
                    "card_ref": "card_sim_001",
                    "issuer_provider_id": "sim-card-issuer",
                    "masked_last4": "4821",
                    "token_ref": "tok_sim_card_001",
                    "state": "ACTIVE",
                    "mode": "SIMULATED",
                    "synthetic": True,
                }
            }
            self.loans = {}

    def set_fault(self, provider_id: str, fault: str, delay_ms: int = 0) -> dict[str, Any]:
        if provider_id not in PROVIDERS:
            raise ValueError(f"Unknown provider_id: {provider_id}")
        if fault not in VALID_FAULTS:
            raise ValueError(f"Unknown fault: {fault}")
        capped_delay = max(0, min(int(delay_ms), 500))
        cfg = {"fault": fault, "delay_ms": capped_delay}
        with self.lock:
            self.faults[provider_id] = cfg
        return cfg

    def get_fault(self, provider_id: str) -> dict[str, Any]:
        with self.lock:
            return dict(self.faults.get(provider_id, {"fault": "none", "delay_ms": 0}))


def _wrap(payload: dict[str, Any]) -> dict[str, Any]:
    out = dict(payload)
    out.setdefault("mode", "SIMULATED")
    out.setdefault("synthetic", True)
    return out


def make_handler(state: SimulatorState) -> type[BaseHTTPRequestHandler]:
    class SimulatorHandler(BaseHTTPRequestHandler):
        protocol_version = "HTTP/1.1"

        def log_message(self, format: str, *args: Any) -> None:  # noqa: A002
            return  # Keep test output quiet; override if verbose logging needed.

        def _send_json(
            self,
            status: int,
            body: dict[str, Any],
            extra_headers: dict[str, str] | None = None,
        ) -> None:
            raw = (json.dumps(_wrap(body)) + "\n").encode("utf-8")
            self.send_response(status)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(raw)))
            self.send_header("X-Platform-Mode", "SIMULATED")
            if extra_headers:
                for k, v in extra_headers.items():
                    self.send_header(k, v)
            self.end_headers()
            self.wfile.write(raw)

        def _read_json(self) -> dict[str, Any]:
            length = int(self.headers.get("Content-Length", "0"))
            if length <= 0:
                return {}
            if length > 1_048_576:
                raise ValueError("Payload exceeds 1 MiB limit")
            data = self.rfile.read(length)
            parsed = json.loads(data.decode("utf-8"))
            if not isinstance(parsed, dict):
                raise ValueError("Expected JSON object")
            return parsed

        def _apply_common_fault(self, provider_id: str) -> str:
            cfg = state.get_fault(provider_id)
            delay_ms = cfg.get("delay_ms", 0)
            if delay_ms > 0:
                time.sleep(delay_ms / 1000.0)
            return cfg.get("fault", "none")

        def do_GET(self) -> None:  # noqa: N802
            path = urlparse(self.path).path.rstrip("/") or "/"

            if path == "/_sim/health":
                with state.lock:
                    faults_copy = dict(state.faults)
                self._send_json(HTTPStatus.OK, {
                    "status": "ok",
                    "providers": list(PROVIDERS),
                    "faults": faults_copy,
                })
                return

            if path == "/_sim/faults":
                with state.lock:
                    faults_copy = dict(state.faults)
                self._send_json(HTTPStatus.OK, {"faults": faults_copy})
                return

            if path == "/_sim/callbacks":
                with state.lock:
                    cb_copy = list(state.callbacks)
                self._send_json(HTTPStatus.OK, {"callbacks": cb_copy, "count": len(cb_copy)})
                return

            if path == "/providers/sim-bank-alpha/accounts":
                fault = self._apply_common_fault("sim-bank-alpha")
                if fault in ("http_429", "http_503"):
                    self._send_fault_response(fault)
                    return
                # Intentionally snake_case matching CanonicalAccountMapper.mapFromAlpha
                self._send_json(HTTPStatus.OK, {
                    "provider_id": "sim-bank-alpha",
                    "schema_variant": "alpha_snake_v1",
                    "accounts": [
                        {
                            "acct_id": "acct_sim_alpha_001",
                            "masked_no": "XXXX 4821",
                            "avail_paise": "4250050",
                            "ccy": "INR",
                            "acct_state": "ACT",
                            "as_of_utc": BASELINE_TS,
                        }
                    ],
                })
                return

            if path == "/providers/sim-bank-beta/accounts":
                fault = self._apply_common_fault("sim-bank-beta")
                if fault in ("http_429", "http_503"):
                    self._send_fault_response(fault)
                    return
                # Intentionally camelCase matching CanonicalAccountMapper.mapFromBeta
                self._send_json(HTTPStatus.OK, {
                    "providerId": "sim-bank-beta",
                    "schemaVariant": "beta_camel_v2",
                    "accounts": [
                        {
                            "accountId": "acct_sim_beta_001",
                            "displayMask": "XXXX 9012",
                            "balanceMinorUnits": "1875000",
                            "currencyCode": "INR",
                            "statusCode": "OPEN_OK",
                            "sourceTime": BASELINE_TS,
                        }
                    ],
                })
                return

            m_pay = re.fullmatch(r"/providers/sim-upi-psp/payments/([A-Za-z0-9_-]+)", path)
            if m_pay:
                pay_id = m_pay.group(1)
                with state.lock:
                    rec = state.payments.get(pay_id)
                if not rec:
                    self._send_json(HTTPStatus.NOT_FOUND, {"error": "payment_not_found"})
                    return
                self._send_json(HTTPStatus.OK, rec)
                return

            if path == "/providers/sim-telecom-airtel-style/plans":
                fault = self._apply_common_fault("sim-telecom-airtel-style")
                if fault in ("http_429", "http_503"):
                    self._send_fault_response(fault)
                    return
                if fault == "stale_catalogue":
                    version, fetched_at, stale, price_299 = "sim-v1", STALE_TS, True, 29900
                elif fault == "price_change":
                    version, fetched_at, stale, price_299 = "sim-v3", _now_iso(), False, 34900
                else:
                    version, fetched_at, stale, price_299 = "sim-v2", BASELINE_TS, False, 29900
                self._send_json(HTTPStatus.OK, {
                    "provider_id": "sim-telecom-airtel-style",
                    "source_version": version,
                    "fetched_at_utc": fetched_at,
                    "stale": stale,
                    "plans": [
                        {
                            "provider_plan_id": "SIM_PRE_299",
                            "operator": "SIM_OP_A",
                            "circle": "DL",
                            "price_minor": price_299,
                            "currency": "INR",
                            "validity_days": 28,
                        },
                        {
                            "provider_plan_id": "SIM_PRE_719",
                            "operator": "SIM_OP_A",
                            "circle": "MH",
                            "price_minor": 71900,
                            "currency": "INR",
                            "validity_days": 84,
                        },
                    ],
                })
                return

            if path == "/providers/sim-card-issuer/cards":
                with state.lock:
                    cards_list = list(state.cards.values())
                for c in cards_list:
                    if not LAST4_RE.match(str(c["masked_last4"])):
                        self._send_json(HTTPStatus.INTERNAL_SERVER_ERROR, {"error": "mask_invariant_violation"})
                        return
                self._send_json(HTTPStatus.OK, {"provider_id": "sim-card-issuer", "cards": cards_list})
                return

            self._send_json(HTTPStatus.NOT_FOUND, {"error": "not_found", "path": path})

        def do_POST(self) -> None:  # noqa: N802
            path = urlparse(self.path).path.rstrip("/") or "/"
            try:
                body = self._read_json()
            except (ValueError, json.JSONDecodeError) as exc:
                self._send_json(HTTPStatus.BAD_REQUEST, {"error": "invalid_json", "detail": str(exc)})
                return

            if path == "/_sim/reset":
                state.reset()
                self._send_json(HTTPStatus.OK, {"status": "reset"})
                return

            if path == "/_sim/faults":
                provider_id = str(body.get("provider_id", ""))
                fault = str(body.get("fault", "none"))
                delay_ms = body.get("delay_ms", 0)
                try:
                    cfg = state.set_fault(provider_id, fault, delay_ms)
                except ValueError as exc:
                    self._send_json(HTTPStatus.BAD_REQUEST, {"error": str(exc)})
                    return
                self._send_json(HTTPStatus.OK, {"provider_id": provider_id, **cfg})
                return

            if path == "/providers/sim-upi-psp/payments":
                self._handle_upi_payment(body)
                return

            if path == "/providers/sim-biller-bbps-style/bills/fetch":
                fault = self._apply_common_fault("sim-biller-bbps-style")
                if fault in ("http_429", "http_503"):
                    self._send_fault_response(fault)
                    return
                self._send_json(HTTPStatus.OK, {
                    "provider_id": "sim-biller-bbps-style",
                    "biller_id": str(body.get("biller_id", "SIM_ELEC_01")),
                    "consumer_ref_masked": "XXXX 3310",
                    "bill_ref": "bill_sim_202612",
                    "amount_minor": 145000,
                    "currency": "INR",
                    "due_date": "2026-12-28",
                })
                return

            if path == "/providers/sim-biller-bbps-style/bills/pay":
                fault = self._apply_common_fault("sim-biller-bbps-style")
                if fault in ("http_429", "http_503"):
                    self._send_fault_response(fault)
                    return
                idem = str(body.get("idempotency_key", "")).strip()
                if not idem:
                    self._send_json(HTTPStatus.BAD_REQUEST, {"error": "idempotency_key_required"})
                    return
                with state.lock:
                    existing = state.bills_paid.get(idem)
                    if existing:
                        self._send_json(HTTPStatus.OK, {**existing, "idempotent_replay": True})
                        return
                    rec = {
                        "provider_id": "sim-biller-bbps-style",
                        "bill_payment_id": f"bp_{uuid.uuid4().hex[:10]}",
                        "bill_ref": str(body.get("bill_ref", "bill_sim_202612")),
                        "amount_minor": int(body.get("amount_minor", 145000)),
                        "currency": "INR",
                        "status": "SUCCESS",
                        "utr_ref": f"SIMBBPS{uuid.uuid4().hex[:8].upper()}",
                        "idempotent_replay": False,
                    }
                    state.bills_paid[idem] = rec
                self._send_json(HTTPStatus.CREATED, rec)
                return

            m_freeze = re.fullmatch(r"/providers/sim-card-issuer/cards/([A-Za-z0-9_-]+)/freeze", path)
            if m_freeze:
                card_ref = m_freeze.group(1)
                fault = self._apply_common_fault("sim-card-issuer")
                with state.lock:
                    card = state.cards.get(card_ref)
                    if not card:
                        self._send_json(HTTPStatus.NOT_FOUND, {"error": "card_not_found"})
                        return
                    if fault == "timeout_after_submit":
                        # Never fake FROZEN when issuer timed out!
                        card["state"] = "FREEZE_UNKNOWN"
                        self._send_json(HTTPStatus.GATEWAY_TIMEOUT, {
                            "error": "issuer_timeout_after_submit",
                            "card_ref": card_ref,
                            "state": "FREEZE_UNKNOWN",
                            "outcome": "UNKNOWN",
                        })
                        return
                    if fault in ("http_429", "http_503"):
                        self._send_fault_response(fault)
                        return
                    card["state"] = "FROZEN"
                    snapshot = dict(card)
                self._send_json(HTTPStatus.OK, snapshot)
                return

            if path == "/providers/sim-nbfc-lender/applications":
                amount_minor = body.get("requested_minor")
                if not isinstance(amount_minor, int) or isinstance(amount_minor, bool) or amount_minor <= 0:
                    self._send_json(HTTPStatus.BAD_REQUEST, {"error": "positive_int_requested_minor_required"})
                    return
                app_id = f"loan_{uuid.uuid4().hex[:10]}"
                kfs_hash = hashlib.sha256(f"{app_id}:{amount_minor}:1450".encode("utf-8")).hexdigest()
                rec = {
                    "application_id": app_id,
                    "lender_provider_id": "sim-nbfc-lender",
                    "requested_minor": amount_minor,
                    "currency": "INR",
                    "apr_bps": 1450,
                    "repayment_model": "LOAN_EMI",
                    "kfs_document_hash": kfs_hash,
                    "status": "KFS_ISSUED",
                }
                with state.lock:
                    state.loans[app_id] = rec
                self._send_json(HTTPStatus.CREATED, rec)
                return

            m_sanction = re.fullmatch(r"/providers/sim-nbfc-lender/applications/([A-Za-z0-9_-]+)/sanction", path)
            if m_sanction:
                app_id = m_sanction.group(1)
                if body.get("kfs_accepted") is not True:
                    self._send_json(HTTPStatus.CONFLICT, {"error": "kfs_acceptance_required"})
                    return
                with state.lock:
                    loan = state.loans.get(app_id)
                    if not loan:
                        self._send_json(HTTPStatus.NOT_FOUND, {"error": "application_not_found"})
                        return
                    loan["status"] = "SANCTIONED_BY_LENDER"
                    loan["lender_decision_ref"] = f"SIMLND{uuid.uuid4().hex[:6].upper()}"
                    snapshot = dict(loan)
                self._send_json(HTTPStatus.OK, snapshot)
                return

            self._send_json(HTTPStatus.NOT_FOUND, {"error": "not_found", "path": path})

        def _send_fault_response(self, fault: str) -> None:
            if fault == "http_429":
                self._send_json(
                    HTTPStatus.TOO_MANY_REQUESTS,
                    {"error": "rate_limited", "retryable": True},
                    extra_headers={"Retry-After": "2"},
                )
            else:
                self._send_json(
                    HTTPStatus.SERVICE_UNAVAILABLE,
                    {"error": "provider_unavailable", "retryable": True},
                )

        def _handle_upi_payment(self, body: dict[str, Any]) -> None:
            idem = str(body.get("idempotency_key", "")).strip()
            amount_minor = body.get("amount_minor")
            currency = body.get("currency", "INR")
            if not idem:
                self._send_json(HTTPStatus.BAD_REQUEST, {"error": "idempotency_key_required"})
                return
            if not isinstance(amount_minor, int) or isinstance(amount_minor, bool) or amount_minor <= 0:
                self._send_json(HTTPStatus.BAD_REQUEST, {"error": "positive_int_amount_minor_required"})
                return
            if currency != "INR":
                self._send_json(HTTPStatus.BAD_REQUEST, {"error": "unsupported_currency"})
                return

            fault = self._apply_common_fault("sim-upi-psp")
            if fault in ("http_429", "http_503"):
                self._send_fault_response(fault)
                return
            if fault == "timeout_before_submit":
                self._send_json(HTTPStatus.GATEWAY_TIMEOUT, {
                    "error": "timeout_before_submit",
                    "submitted": False,
                    "safe_to_retry": True,
                })
                return

            with state.lock:
                existing_id = state.payment_idem.get(idem)
                if existing_id:
                    self._send_json(HTTPStatus.OK, {**state.payments[existing_id], "idempotent_replay": True})
                    return

                pay_id = f"pay_sim_{uuid.uuid4().hex[:10]}"
                if fault == "timeout_after_submit":
                    rec = {
                        "payment_id": pay_id,
                        "provider_id": "sim-upi-psp",
                        "idempotency_key": idem,
                        "amount_minor": amount_minor,
                        "currency": "INR",
                        "status": "PENDING",
                        "outcome": "UNKNOWN",
                        "state_version": 1,
                        "utr_ref": None,
                        "idempotent_replay": False,
                    }
                    state.payments[pay_id] = rec
                    state.payment_idem[idem] = pay_id
                    self._send_json(HTTPStatus.GATEWAY_TIMEOUT, {
                        "error": "timeout_after_submit",
                        "submitted": True,
                        "safe_to_retry": False,
                        "payment_id": pay_id,
                        "outcome": "UNKNOWN",
                    })
                    return

                rec = {
                    "payment_id": pay_id,
                    "provider_id": "sim-upi-psp",
                    "idempotency_key": idem,
                    "amount_minor": amount_minor,
                    "currency": "INR",
                    "status": "SUCCESS",
                    "state_version": 2,
                    "utr_ref": f"SIMUTR{uuid.uuid4().hex[:8].upper()}",
                    "idempotent_replay": False,
                }
                state.payments[pay_id] = rec
                state.payment_idem[idem] = pay_id

                evt_id = f"evt_{uuid.uuid4().hex[:10]}"
                evt_success = {
                    "provider_id": "sim-upi-psp",
                    "provider_event_id": evt_id,
                    "payment_id": pay_id,
                    "status": "SUCCESS",
                    "state_version": 2,
                    "emitted_at_utc": _now_iso(),
                }
                if fault == "duplicate_callback":
                    state.callbacks.append(evt_success)
                    state.callbacks.append(dict(evt_success))
                elif fault == "out_of_order":
                    state.callbacks.append(evt_success)
                    state.callbacks.append({
                        "provider_id": "sim-upi-psp",
                        "provider_event_id": f"evt_stale_{uuid.uuid4().hex[:6]}",
                        "payment_id": pay_id,
                        "status": "PENDING",
                        "state_version": 1,
                        "emitted_at_utc": BASELINE_TS,
                    })
                else:
                    state.callbacks.append(evt_success)

            self._send_json(HTTPStatus.CREATED, rec)

    return SimulatorHandler


def create_server(host: str = "127.0.0.1", port: int = 8099) -> tuple[ThreadingHTTPServer, SimulatorState]:
    state = SimulatorState()
    server = ThreadingHTTPServer((host, port), make_handler(state))
    return server, state


def main() -> None:
    parser = argparse.ArgumentParser(description="Run SIMULATED fault-injecting local partner simulators.")
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=8099)
    args = parser.parse_args()
    server, _ = create_server(args.host, args.port)
    print(f"SIMULATED partner simulator server listening on http://{args.host}:{args.port}")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
