"""Unit tests enforcing P20 assistive AI, validation, lineage, and outage fallback rules."""
import unittest

from pipeline import (
    MAX_FILE_BYTES,
    DocumentValidationError,
    extract_assistive,
)


class DocumentAiPipelineTests(unittest.TestCase):
    def test_rejects_bad_mime_empty_and_oversized_files(self) -> None:
        with self.assertRaises(DocumentValidationError):
            extract_assistive("t1", b"hello", "application/x-executable", model_available=True)
        with self.assertRaises(DocumentValidationError):
            extract_assistive("t1", b"", "application/pdf", model_available=True)
        with self.assertRaises(DocumentValidationError):
            extract_assistive("t1", b"x" * (MAX_FILE_BYTES + 1), "image/png", model_available=True)

    def test_flags_low_confidence_and_consequential_fields_for_human_review(self) -> None:
        res = extract_assistive(
            "tenant_sim_demo_in",
            b"%PDF-1.4 synthetic doc",
            "application/pdf",
            model_available=True,
            simulated_ocr_fields=[
                ("name", "Aarav Sample", 0.99),   # consequential -> MUST review
                ("doc_type", "DEMO_ID", 0.96),    # high confidence non-consequential
                ("address", "12 Sample Rd", 0.62),  # low confidence -> MUST review
            ],
        )
        self.assertEqual(res.status, "EXTRACTED_REVIEW_REQUIRED")
        self.assertFalse(res.autonomous_decision_permitted)
        self.assertEqual(len(res.document_sha256), 64)
        by_name = {f.name: f for f in res.fields}
        self.assertTrue(by_name["name"].needs_human_review)
        self.assertFalse(by_name["doc_type"].needs_human_review)
        self.assertTrue(by_name["address"].needs_human_review)
        self.assertTrue(all(f.ai_generated for f in res.fields))

    def test_gracefully_falls_back_to_manual_queue_when_model_unavailable(self) -> None:
        res = extract_assistive(
            "tenant_sim_demo_in",
            b"\x89PNG synthetic",
            "image/png",
            model_available=False,
        )
        self.assertEqual(res.status, "FALLBACK_MANUAL_QUEUE")
        self.assertEqual(res.fields, ())
        self.assertFalse(res.autonomous_decision_permitted)


if __name__ == "__main__":
    unittest.main()
