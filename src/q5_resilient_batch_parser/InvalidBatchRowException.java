package q5_resilient_batch_parser;

/**
 * Custom checked exception carrying row context for malformed or duplicate batch entries.
 */
public class InvalidBatchRowException extends Exception {

    private final int lineNumber;

    public InvalidBatchRowException(int lineNumber, String message) {
        super("Line " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
