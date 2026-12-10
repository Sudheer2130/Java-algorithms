package q3_matrix_boundary;

/**
 * Thrown when a matrix is null, empty, jagged, or contains unparseable entries.
 */
public class MalformedMatrixException extends RuntimeException {

    public MalformedMatrixException(String message) {
        super(message);
    }

    public MalformedMatrixException(String message, Throwable cause) {
        super(message, cause);
    }
}
