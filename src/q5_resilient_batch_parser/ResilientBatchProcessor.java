package q5_resilient_batch_parser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Processes raw CSV lines defensively, isolating malformed rows and guaranteeing audit finalization.
 */
public final class ResilientBatchProcessor {

    private ResilientBatchProcessor() {
    }

    public static BatchAuditResult process(List<String> rawLines) {
        List<ParsedTransaction> valid = new ArrayList<>();
        // LinkedHashMap keeps line-by-line error reporting in exact input order.
        LinkedHashMap<Integer, String> errorsInOrder = new LinkedHashMap<>();
        // HashSet enables O(1) duplicate transactionId detection.
        HashSet<String> seenTransactionIds = new HashSet<>();

        int totalRows = 0;
        boolean finalized = false;

        try {
            if (rawLines == null) {
                throw new InvalidBatchRowException(0, "Input batch list must not be null");
            }
            totalRows = rawLines.size();

            for (int i = 0; i < rawLines.size(); i++) {
                int lineNumber = i + 1;
                try {
                    ParsedTransaction txn = parseRow(lineNumber, rawLines.get(i), seenTransactionIds);
                    valid.add(txn);
                } catch (InvalidBatchRowException ex) {
                    errorsInOrder.put(lineNumber, ex.getMessage());
                }
            }
        } catch (InvalidBatchRowException fatalBatchEx) {
            errorsInOrder.put(fatalBatchEx.getLineNumber(), fatalBatchEx.getMessage());
        } finally {
            // Always runs whether the batch succeeded, hit row errors, or received null input.
            finalized = true;
        }

        return new BatchAuditResult(
                Collections.unmodifiableList(valid),
                Collections.unmodifiableMap(errorsInOrder),
                totalRows,
                finalized);
    }

    private static ParsedTransaction parseRow(int lineNumber, String rawLine, HashSet<String> seenIds)
            throws InvalidBatchRowException {
        if (rawLine == null || rawLine.trim().isEmpty()) {
            throw new InvalidBatchRowException(lineNumber, "Blank or null row");
        }

        String[] parts = rawLine.split(",", -1);
        if (parts.length != 3) {
            throw new InvalidBatchRowException(lineNumber, "Expected 3 columns, found " + parts.length);
        }

        String txnId = parts[0].trim();
        String studentId = parts[1].trim();
        String amountStr = parts[2].trim();

        if (txnId.isEmpty() || studentId.isEmpty()) {
            throw new InvalidBatchRowException(lineNumber, "Transaction ID and Student ID must be non-blank");
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException ex) {
            throw new InvalidBatchRowException(lineNumber, "Invalid numeric amount '" + amountStr + "'");
        }

        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0.0) {
            throw new InvalidBatchRowException(lineNumber, "Amount must be finite and > 0, got: " + amount);
        }

        if (!seenIds.add(txnId)) {
            throw new InvalidBatchRowException(lineNumber, "Duplicate transaction ID '" + txnId + "'");
        }

        return new ParsedTransaction(txnId, studentId, amount);
    }
}
