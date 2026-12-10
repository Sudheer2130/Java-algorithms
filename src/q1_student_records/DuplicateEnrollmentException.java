package q1_student_records;

/**
 * Thrown when attempting to enroll a student in a course they are already registered for.
 */
public class DuplicateEnrollmentException extends RuntimeException {

    public DuplicateEnrollmentException(String studentId, String courseCode) {
        super("Student '" + studentId + "' is already enrolled in course '" + courseCode + "'");
    }
}
