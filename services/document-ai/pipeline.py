"""Assistive Document Intelligence & Lineage Core (P20 / AI-001).

Hard guardrails (PDR-014 / EXR-008):
- Pretrained/local assistive extraction ONLY (zero custom training/fine-tuning)
- NEVER autonomously approves KYC, clears AML, sanctions loans, or moves money
- Mandatory human review for low-confidence or consequential fields
- Graceful fallback to manual review queue when OCR/model runtime is unavailable
- Full document lineage: SHA-256 hash, engine/model version, confidence, review flag
"""
from __future__ import annotations

import hashlib
from dataclasses import dataclass

ALLOWED_MIME_TYPES = frozenset({"application/pdf", "image/jpeg", "image/png"})
MAX_FILE_BYTES = 10 * 1024 * 1024  # 10 MiB
CONFIDENCE_REVIEW_THRESHOLD = 0.85


class DocumentValidationError(ValueError):
    """Raised when an uploaded document fails type or size inspection."""


@dataclass(frozen=True)
class ExtractedField:
    name: str
    value: str
    confidence: float
    needs_human_review: bool
    ai_generated: bool = True


@dataclass(frozen=True)
class ExtractionResult:
    tenant_id: str
    document_sha256: str
    mime_type: str
    size_bytes: int
    engine_version: str
    status: str  # EXTRACTED_REVIEW_REQUIRED | FALLBACK_MANUAL_QUEUE
    fields: tuple[ExtractedField, ...]
    autonomous_decision_permitted: bool = False  # ALWAYS False (PDR-014)


def inspect_and_hash(content: bytes, mime_type: str) -> tuple[str, int]:
    """Validate MIME allowlist, size limit, and compute SHA-256 lineage hash."""
    if mime_type not in ALLOWED_MIME_TYPES:
        raise DocumentValidationError(f"Unsupported MIME type: {mime_type}")
    size = len(content)
    if size == 0:
        raise DocumentValidationError("Empty document rejected")
    if size > MAX_FILE_BYTES:
        raise DocumentValidationError(f"Document exceeds {MAX_FILE_BYTES} bytes limit")
    digest = hashlib.sha256(content).hexdigest()
    return digest, size


def extract_assistive(
    tenant_id: str,
    content: bytes,
    mime_type: str,
    *,
    model_available: bool,
    simulated_ocr_fields: list[tuple[str, str, float]] | None = None,
    engine_version: str = "paddleocr-sim-v0",
) -> ExtractionResult:
    """Run assistive extraction with mandatory human review & model-outage fallback."""
    if not tenant_id or not tenant_id.strip():
        raise ValueError("tenant_id must be non-blank")
    digest, size = inspect_and_hash(content, mime_type)

    if not model_available:
        return ExtractionResult(
            tenant_id=tenant_id,
            document_sha256=digest,
            mime_type=mime_type,
            size_bytes=size,
            engine_version=engine_version,
            status="FALLBACK_MANUAL_QUEUE",
            fields=(),
            autonomous_decision_permitted=False,
        )

    raw_fields = simulated_ocr_fields or []
    fields = tuple(
        ExtractedField(
            name=name,
            value=value,
            confidence=conf,
            needs_human_review=conf < CONFIDENCE_REVIEW_THRESHOLD
            or name.strip().lower() in {"pan", "id_number", "income", "name"},
            ai_generated=True,
        )
        for name, value, conf in raw_fields
    )
    return ExtractionResult(
        tenant_id=tenant_id,
        document_sha256=digest,
        mime_type=mime_type,
        size_bytes=size,
        engine_version=engine_version,
        status="EXTRACTED_REVIEW_REQUIRED",
        fields=fields,
        autonomous_decision_permitted=False,
    )
