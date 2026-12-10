package q1_student_records;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Encapsulates a student's course grades (insertion-ordered) and academic tags.
 */
public class Student extends Person {

    private static final double MIN_GRADE = 0.0;
    private static final double MAX_GRADE = 4.0;

    // Preserves the exact order in which courses were enrolled for transcript generation.
    private final LinkedHashMap<String, Double> courseGrades = new LinkedHashMap<>();
    // Supports O(1) uniqueness checks for tags/clubs without storing duplicates.
    private final HashSet<String> academicTags = new HashSet<>();

    public Student(String id, String name) {
        super(id, name);
    }

    /**
     * Enrolls the student in a new course with an initial grade.
     *
     * @throws DuplicateEnrollmentException if the course is already enrolled
     */
    public void enrollCourse(String courseCode, double grade) {
        String normalizedCode = requireNonBlank(courseCode, "courseCode").toUpperCase();
        validateGrade(grade);
        if (courseGrades.containsKey(normalizedCode)) {
            throw new DuplicateEnrollmentException(getId(), normalizedCode);
        }
        courseGrades.put(normalizedCode, grade);
    }

    /**
     * Dynamically updates an existing course grade in O(1) without changing insertion order.
     */
    public void updateGrade(String courseCode, double newGrade) {
        String normalizedCode = requireNonBlank(courseCode, "courseCode").toUpperCase();
        validateGrade(newGrade);
        if (!courseGrades.containsKey(normalizedCode)) {
            throw new InvalidStudentRecordException(
                    "Course '" + normalizedCode + "' is not enrolled for student '" + getId() + "'");
        }
        courseGrades.put(normalizedCode, newGrade);
    }

    public boolean addAcademicTag(String tag) {
        return academicTags.add(requireNonBlank(tag, "tag").toUpperCase());
    }

    /**
     * Returns an unmodifiable snapshot preserving enrollment order to protect encapsulation.
     */
    public Map<String, Double> getCourseGrades() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(courseGrades));
    }

    public Set<String> getAcademicTags() {
        return Collections.unmodifiableSet(new HashSet<>(academicTags));
    }

    public double calculateWeightedGpa() {
        if (courseGrades.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (double grade : courseGrades.values()) {
            total += grade;
        }
        return total / courseGrades.size();
    }

    public String getAcademicStanding() {
        double gpa = calculateWeightedGpa();
        if (courseGrades.isEmpty()) {
            return "NO_ENROLLMENTS";
        }
        if (gpa >= 3.5) {
            return "DEANS_LIST";
        }
        if (gpa >= 2.0) {
            return "GOOD_STANDING";
        }
        return "ACADEMIC_PROBATION";
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }

    protected static void validateGrade(double grade) {
        if (Double.isNaN(grade) || Double.isInfinite(grade) || grade < MIN_GRADE || grade > MAX_GRADE) {
            throw new InvalidStudentRecordException(
                    "Grade must be finite and within [" + MIN_GRADE + ", " + MAX_GRADE + "], got: " + grade);
        }
    }
}
