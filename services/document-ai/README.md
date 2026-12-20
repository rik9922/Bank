# Document Intelligence Worker (`services/document-ai` — `P20`)

Assistive Python `3.12` module enforcing `PDR-014` / `EXR-008`:
- Validates MIME allowlist (`PDF`, `JPEG`, `PNG`), non-empty body, and `10 MiB` size limit
- Computes **SHA-256 document lineage hash** and tags `engine_version` + `ai_generated = True`
- Flags low-confidence (`< 0.85`) and consequential fields (`name`, `pan`, `id_number`, `income`) for mandatory human review
- **Always** sets `autonomous_decision_permitted = False`
- Falls back to `FALLBACK_MANUAL_QUEUE` cleanly when OCR/model runtime is unavailable

*(Zero-dependency stdlib HTTP worker `server.py` included; licence-verified PaddleOCR weights connect in live worker rollout — `OQ-008`.)*

## Run & Test Locally
```bash
/opt/homebrew/opt/python@3.12/bin/python3.12 services/document-ai/server.py --port 8095
/opt/homebrew/opt/python@3.12/bin/python3.12 -m unittest discover -s services/document-ai -v
```
