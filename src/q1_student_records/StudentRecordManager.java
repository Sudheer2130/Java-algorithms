package q1_student_records;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

/**
 * Central student directory backing O(1) ID lookups via HashMap and ordered traversal via ArrayList.
 */
public class StudentRecordManager {

    private final HashMap<String, Student> directory = new HashMap<>();
    private final ArrayList<Student> insertionOrderRoster = new ArrayList<>();

    public void registerStudent(Student student) {
        if (student == null) {
            throw new InvalidStudentRecordException("student must not be null");
        }
        if (directory.containsKey(student.getId())) {
            throw new InvalidStudentRecordException("Duplicate student ID: " + student.getId());
        }
        directory.put(student.getId(), student);
        insertionOrderRoster.add(student);
    }

    public Optional<Student> findById(String studentId) {
        if (studentId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(directory.get(studentId.trim()));
    }

    public List<Student> getAllStudents() {
        return List.copyOf(insertionOrderRoster);
    }

    /**
     * Applies batch grade updates safely using try-catch-finally so invalid records do not abort valid ones.
     */
    public BatchUpdateSummary applyBatchGradeUpdates(List<GradeUpdateCommand> commands) {
        if (commands == null) {
            throw new InvalidStudentRecordException("commands must not be null");
        }

        int succeeded = 0;
        int failed = 0;
        List<String> errorLogs = new ArrayList<>();
        boolean finalized = false;

        try {
            for (GradeUpdateCommand cmd : commands) {
                try {
                    if (cmd == null) {
                        throw new InvalidStudentRecordException("Null grade update command encountered");
                    }
                    Student student = directory.get(cmd.studentId());
                    if (student == null) {
                        throw new InvalidStudentRecordException("Unknown student ID: " + cmd.studentId());
                    }
                    student.updateGrade(cmd.courseCode(), cmd.newGrade());
                    succeeded++;
                } catch (InvalidStudentRecordException ex) {
                    failed++;
                    errorLogs.add(ex.getMessage());
                }
            }
        } finally {
            // Guarantees audit finalization state even if an unexpected RuntimeException occurs.
            finalized = true;
        }

        return new BatchUpdateSummary(succeeded, failed, List.copyOf(errorLogs), finalized);
    }

    public record GradeUpdateCommand(String studentId, String courseCode, double newGrade) {
    }

    public record BatchUpdateSummary(int succeeded, int failed, List<String> errorLogs, boolean finalized) {
    }
}
