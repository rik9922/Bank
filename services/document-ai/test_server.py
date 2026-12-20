#!/usr/bin/env python3
"""HTTP integration tests for isolated P20 document-AI worker."""
from __future__ import annotations

import base64
import json
import threading
import unittest
from urllib.error import HTTPError
from urllib.request import Request, urlopen

from server import create_server


class DocumentAiServerTests(unittest.TestCase):
    def setUp(self) -> None:
        self.server = create_server("127.0.0.1", 0)
        self.port = self.server.server_address[1]
        self.base = f"http://127.0.0.1:{self.port}"
        self.thread = threading.Thread(target=self.server.serve_forever, daemon=True)
        self.thread.start()

    def tearDown(self) -> None:
        self.server.shutdown()
        self.server.server_close()
        self.thread.join(timeout=2)

    def _req(self, method: str, path: str, body: dict | None = None) -> tuple[int, dict]:
        data = json.dumps(body).encode("utf-8") if body is not None else None
        headers = {"Content-Type": "application/json"} if data is not None else {}
        req = Request(self.base + path, data=data, headers=headers, method=method)
        try:
            with urlopen(req, timeout=5) as resp:
                return resp.status, json.loads(resp.read().decode("utf-8"))
        except HTTPError as err:
            return err.code, json.loads(err.read().decode("utf-8"))

    def test_health_discloses_no_weights_and_no_autonomous_decisions(self) -> None:
        code, body = self._req("GET", "/health")
        self.assertEqual(code, 200)
        self.assertFalse(body["weights_loaded"])
        self.assertFalse(body["autonomous_decision_permitted"])
        self.assertEqual(body["mode"], "SIMULATED")

    def test_extract_defaults_to_manual_queue_and_flags_uppercase_pan(self) -> None:
        sample_b64 = base64.b64encode(b"%PDF-1.4 synthetic").decode("ascii")
        c_fb, b_fb = self._req("POST", "/v1/extract", {
            "tenant_id": "t_sim",
            "mime_type": "application/pdf",
            "content_base64": sample_b64,
        })
        self.assertEqual(c_fb, 200)
        self.assertEqual(b_fb["status"], "FALLBACK_MANUAL_QUEUE")
        self.assertFalse(b_fb["autonomous_decision_permitted"])

        c_ok, b_ok = self._req("POST", "/v1/extract", {
            "tenant_id": "t_sim",
            "mime_type": "application/pdf",
            "content_base64": sample_b64,
            "model_available": True,
            "simulated_ocr_fields": [{"name": "PAN", "value": "ABCDE1234F", "confidence": 0.99}],
        })
        self.assertEqual(c_ok, 200)
        self.assertEqual(b_ok["status"], "EXTRACTED_REVIEW_REQUIRED")
        self.assertTrue(b_ok["fields"][0]["needs_human_review"])
        self.assertFalse(b_ok["autonomous_decision_permitted"])

    def test_rejects_bad_mime_and_missing_tenant(self) -> None:
        sample_b64 = base64.b64encode(b"data").decode("ascii")
        c1, _ = self._req("POST", "/v1/extract", {
            "tenant_id": "t_sim",
            "mime_type": "text/html",
            "content_base64": sample_b64,
        })
        self.assertEqual(c1, 400)
        c2, _ = self._req("POST", "/v1/extract", {
            "tenant_id": "   ",
            "mime_type": "application/pdf",
            "content_base64": sample_b64,
        })
        self.assertEqual(c2, 400)


if __name__ == "__main__":
    unittest.main()
