package q5_resilient_batch_parser;

/**
 * Validated immutable transaction parsed from a batch input row.
 */
public record ParsedTransaction(String transactionId, String studentId, double amount) {
}
