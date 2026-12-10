package q1_student_records;

/**
 * Thrown when student identity fields or grade values fail domain validation.
 */
public class InvalidStudentRecordException extends RuntimeException {

    public InvalidStudentRecordException(String message) {
        super(message);
    }
}
