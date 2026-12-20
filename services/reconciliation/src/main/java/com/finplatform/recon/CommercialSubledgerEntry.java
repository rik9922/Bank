package com.finplatform.recon;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Separate Platform Commercial Subledger strictly for our own licence fees, commissions,
 * invoices, receivables, and payables — NEVER a bank Core Banking System (PDR-007 / REC-001).
 */
public final class CommercialSubledgerEntry {

    public enum Direction { DEBIT, CREDIT }

    public record Line(String accountCode, Direction direction, long amountMinor, String currency) {
        public Line {
            Objects.requireNonNull(accountCode, "accountCode");
            Objects.requireNonNull(direction, "direction");
            if (!"INR".equals(currency)) {
                throw new IllegalArgumentException("Only INR supported in baseline");
            }
            if (amountMinor <= 0) {
                throw new IllegalArgumentException("amountMinor must be > 0");
            }
        }
    }

    public record Journal(
            String journalId,
            String tenantId,
            String description,
            Instant postedAtUtc,
            List<Line> lines
    ) {
        public Journal {
            Objects.requireNonNull(journalId, "journalId");
            Objects.requireNonNull(tenantId, "tenantId");
            Objects.requireNonNull(postedAtUtc, "postedAtUtc");
            lines = List.copyOf(lines);
            long debits = lines.stream().filter(l -> l.direction() == Direction.DEBIT).mapToLong(Line::amountMinor).sum();
            long credits = lines.stream().filter(l -> l.direction() == Direction.CREDIT).mapToLong(Line::amountMinor).sum();
            if (lines.size() < 2 || debits != credits) {
                throw new IllegalStateException("Unbalanced subledger journal: debits=" + debits + " credits=" + credits);
            }
        }
    }

    private CommercialSubledgerEntry() {}
}
