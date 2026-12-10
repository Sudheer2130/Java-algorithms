package q5_resilient_batch_parser;

import java.util.List;
import java.util.Map;

/**
 * Immutable summary of a batch parse run, preserving exact error order via LinkedHashMap.
 */
public record BatchAuditResult(
        List<ParsedTransaction> validTransactions,
        Map<Integer, String> errorsByLineOrder,
        int totalRowsSeen,
        boolean auditFinalized) {
}
