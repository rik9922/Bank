package com.finplatform.lending;

import java.time.Instant;
import java.util.Objects;

/**
 * Lender-backed loan application enforcing Digital Lending Directions 2025 boundaries (P16 / LND-001/002):
 * - Platform NEVER makes the credit/sanction decision
 * - KFS/APR acknowledgement MUST be captured before agreement acceptance or disbursal
 * - Decimal-safe minor units & basis points (`aprBps`) only
 */
public record LoanApplication(
        String applicationId,
        String tenantId,
        String customerId,
        String lenderProviderId,
        long requestedMinor,
        String currency,
        Integer aprBps,
        String kfsDocumentHash,
        Instant kfsAcceptedAtUtc,
        String lenderDecisionRef,
        Status status,
        RepaymentModel repaymentModel
) {
    public enum Status {
        DRAFT,
        SUBMITTED_TO_LENDER,
        KFS_ISSUED,
        ACCEPTED_BY_BORROWER,
        SANCTIONED_BY_LENDER,
        REJECTED_BY_LENDER,
        DISBURSED
    }

    public LoanApplication {
        Objects.requireNonNull(applicationId, "applicationId");
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(customerId, "customerId");
        Objects.requireNonNull(lenderProviderId, "lenderProviderId");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(repaymentModel, "repaymentModel");
        if (!"INR".equals(currency) || requestedMinor <= 0) {
            throw new IllegalArgumentException("Positive INR amount required");
        }
        if (repaymentModel != RepaymentModel.LOAN_EMI) {
            throw new IllegalArgumentException("LoanApplication must use LOAN_EMI, never " + repaymentModel);
        }
    }

    public LoanApplication acceptKfs(Instant acceptedAtUtc) {
        if (status != Status.KFS_ISSUED || kfsDocumentHash == null || kfsDocumentHash.isBlank() || aprBps == null) {
            throw new IllegalStateException("KFS document and APR must be issued by lender before borrower acceptance");
        }
        return new LoanApplication(
                applicationId, tenantId, customerId, lenderProviderId, requestedMinor, currency,
                aprBps, kfsDocumentHash, Objects.requireNonNull(acceptedAtUtc), lenderDecisionRef,
                Status.ACCEPTED_BY_BORROWER, repaymentModel
        );
    }

    public LoanApplication recordLenderSanction(String decisionRef) {
        if (kfsAcceptedAtUtc == null || status != Status.ACCEPTED_BY_BORROWER) {
            throw new IllegalStateException("Cannot record sanction without borrower KFS acceptance");
        }
        if (decisionRef == null || decisionRef.isBlank()) {
            throw new IllegalArgumentException("Regulated lender decision reference is required");
        }
        return new LoanApplication(
                applicationId, tenantId, customerId, lenderProviderId, requestedMinor, currency,
                aprBps, kfsDocumentHash, kfsAcceptedAtUtc, decisionRef,
                Status.SANCTIONED_BY_LENDER, repaymentModel
        );
    }
}
