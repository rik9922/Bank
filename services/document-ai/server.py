#!/usr/bin/env python3
"""Isolated HTTP worker wrapper for P20 assistive document-AI (stdlib Python 3.12+).

Keeps AI workloads strictly isolated from payment-critical Java services (PDR-009).
Zero unapproved OCR model weights loaded pending OQ-008; defaults to FALLBACK_MANUAL_QUEUE
or synthetic simulation when requested explicitly in SIMULATED mode.

Usage:
    python3 services/document-ai/server.py --port 8095
"""
from __future__ import annotations

import argparse
import base64
import json
from dataclasses import asdict
from http import HTTPStatus
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from typing import Any
from urllib.parse import urlparse

from pipeline import (
    ALLOWED_MIME_TYPES,
    MAX_FILE_BYTES,
    DocumentValidationError,
    extract_assistive,
)

# Max JSON envelope bytes (base64 expands 10 MiB binary by ~4/3 + metadata)
MAX_JSON_ENVELOPE_BYTES = int(MAX_FILE_BYTES * 4 / 3) + 65_536


def make_handler() -> type[BaseHTTPRequestHandler]:
    class DocumentAiHandler(BaseHTTPRequestHandler):
        protocol_version = "HTTP/1.1"

        def log_message(self, format: str, *args: Any) -> None:  # noqa: A002
            return

        def _send_json(self, status: int, body: dict[str, Any]) -> None:
            raw = (json.dumps({**body, "mode": "SIMULATED"}) + "\n").encode("utf-8")
            self.send_response(status)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(raw)))
            self.send_header("X-Platform-Mode", "SIMULATED")
            self.end_headers()
            self.wfile.write(raw)

        def do_GET(self) -> None:  # noqa: N802
            path = urlparse(self.path).path.rstrip("/") or "/"
            if path == "/health":
                self._send_json(HTTPStatus.OK, {
                    "status": "ok",
                    "service": "document-ai",
                    "engine_version": "paddleocr-sim-v0",
                    "weights_loaded": False,
                    "autonomous_decision_permitted": False,
                    "allowed_mime_types": sorted(ALLOWED_MIME_TYPES),
                })
                return
            self._send_json(HTTPStatus.NOT_FOUND, {"error": "not_found"})

        def do_POST(self) -> None:  # noqa: N802
            path = urlparse(self.path).path.rstrip("/") or "/"
            if path != "/v1/extract":
                self._send_json(HTTPStatus.NOT_FOUND, {"error": "not_found"})
                return
            length = int(self.headers.get("Content-Length", "0"))
            if length <= 0 or length > MAX_JSON_ENVELOPE_BYTES:
                self._send_json(HTTPStatus.REQUEST_ENTITY_TOO_LARGE, {"error": "invalid_payload_size"})
                return
            try:
                body = json.loads(self.rfile.read(length).decode("utf-8"))
                if not isinstance(body, dict):
                    raise ValueError("JSON object required")
                tenant_id = str(body.get("tenant_id", "")).strip()
                mime_type = str(body.get("mime_type", "")).strip()
                content_b64 = body.get("content_base64")
                if not isinstance(content_b64, str):
                    raise ValueError("content_base64 string required")
                content = base64.b64decode(content_b64, validate=True)
            except (ValueError, json.JSONDecodeError) as exc:
                self._send_json(HTTPStatus.BAD_REQUEST, {"error": "invalid_request", "detail": str(exc)})
                return

            model_available = bool(body.get("model_available", False))
            raw_fields = body.get("simulated_ocr_fields")
            parsed_fields = None
            if isinstance(raw_fields, list):
                parsed_fields = [
                    (str(f["name"]), str(f["value"]), float(f["confidence"]))
                    for f in raw_fields
                    if isinstance(f, dict) and {"name", "value", "confidence"} <= f.keys()
                ]

            try:
                result = extract_assistive(
                    tenant_id=tenant_id,
                    content=content,
                    mime_type=mime_type,
                    model_available=model_available,
                    simulated_ocr_fields=parsed_fields,
                )
            except (DocumentValidationError, ValueError) as exc:
                self._send_json(HTTPStatus.BAD_REQUEST, {"error": "validation_failed", "detail": str(exc)})
                return

            self._send_json(HTTPStatus.OK, asdict(result))

    return DocumentAiHandler


def create_server(host: str = "127.0.0.1", port: int = 8095) -> ThreadingHTTPServer:
    return ThreadingHTTPServer((host, port), make_handler())


def main() -> None:
    parser = argparse.ArgumentParser(description="Run isolated P20 document-AI HTTP worker (SIMULATED).")
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=8095)
    args = parser.parse_args()
    srv = create_server(args.host, args.port)
    print(f"document-ai (SIMULATED) listening on http://{args.host}:{args.port}")
    try:
        srv.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        srv.server_close()


if __name__ == "__main__":
    main()
