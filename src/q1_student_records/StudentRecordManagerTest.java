package q1_student_records;

import common.TestRunner;
import java.util.ArrayList;
import java.util.List;

/**
 * Verifies OOP polymorphism, collection invariants, exception handling, and large-roster lookups.
 */
public class StudentRecordManagerTest {

    public static void runAll() {
        TestRunner runner = new TestRunner("Q1: StudentRecordManager");

        runner.check("Polymorphic GPA and academic standing across Student and HonorStudent", () -> {
            Student regular = new Student("S101", "Alice");
            regular.enrollCourse("CS101", 3.5);
            regular.enrollCourse("MA101", 3.5);

            Student honors = new HonorStudent("S102", "Bob", 0.3);
            honors.enrollCourse("CS101", 3.5);
            honors.enrollCourse("MA101", 3.5);

            List<Student> roster = List.of(regular, honors);
            TestRunner.assertDoubleEquals(3.5, roster.get(0).calculateWeightedGpa(), 1e-6, "Regular GPA");
            TestRunner.assertEquals("DEANS_LIST", roster.get(0).getAcademicStanding(), "Regular standing");
            TestRunner.assertDoubleEquals(3.8, roster.get(1).calculateWeightedGpa(), 1e-6, "Honor GPA with bonus");
            TestRunner.assertEquals("HONORS_DISTINCTION", roster.get(1).getAcademicStanding(), "Honor standing");
        });

        runner.check("LinkedHashMap preserves enrollment order across dynamic updates", () -> {
            Student s = new Student("S103", "Clara");
            s.enrollCourse("PHY101", 3.0);
            s.enrollCourse("CS102", 3.2);
            s.enrollCourse("ENG101", 3.9);
            s.updateGrade("CS102", 3.8);

            List<String> keys = new ArrayList<>(s.getCourseGrades().keySet());
            TestRunner.assertEquals(List.of("PHY101", "CS102", "ENG101"), keys, "Course order must stay intact");
            TestRunner.assertDoubleEquals(3.8, s.getCourseGrades().get("CS102"), 1e-6, "Updated grade");
        });

        runner.check("HashSet deduplicates tags and DuplicateEnrollmentException guards duplicate courses", () -> {
            Student s = new Student("S104", "Dev");
            TestRunner.assertTrue(s.addAcademicTag("robotics"), "First tag add succeeds");
            TestRunner.assertTrue(!s.addAcademicTag("ROBOTICS"), "Duplicate case-insensitive tag ignored");
            TestRunner.assertEquals(1, s.getAcademicTags().size(), "Only 1 unique tag stored");

            s.enrollCourse("CS201", 3.7);
            TestRunner.assertThrows(DuplicateEnrollmentException.class,
                    () -> s.enrollCourse("cs201", 4.0),
                    "Duplicate course enrollment must throw");
        });

        runner.check("Batch update handles malformed commands and finalizes summary", () -> {
            StudentRecordManager manager = new StudentRecordManager();
            Student s = new Student("S200", "Esha");
            s.enrollCourse("CS101", 3.0);
            manager.registerStudent(s);

            List<StudentRecordManager.GradeUpdateCommand> commands = new ArrayList<>();
            commands.add(new StudentRecordManager.GradeUpdateCommand("S200", "CS101", 3.9));
            commands.add(new StudentRecordManager.GradeUpdateCommand("UNKNOWN", "CS101", 3.5));
            commands.add(new StudentRecordManager.GradeUpdateCommand("S200", "CS101", 4.5));
            commands.add(null);

            StudentRecordManager.BatchUpdateSummary summary = manager.applyBatchGradeUpdates(commands);
            TestRunner.assertEquals(1, summary.succeeded(), "One valid update");
            TestRunner.assertEquals(3, summary.failed(), "Three invalid updates caught");
            TestRunner.assertTrue(summary.finalized(), "Finally block must mark finalized");
            TestRunner.assertDoubleEquals(3.9, manager.findById("S200").orElseThrow().calculateWeightedGpa(), 1e-6,
                    "Valid update persisted");
        });

        runner.check("Boundary conditions, null inputs, and 10,000-student dataset lookup", () -> {
            StudentRecordManager manager = new StudentRecordManager();
            TestRunner.assertThrows(InvalidStudentRecordException.class, () -> manager.registerStudent(null),
                    "Null student rejected");
            TestRunner.assertTrue(manager.findById(null).isEmpty(), "Null lookup returns empty");
            TestRunner.assertThrows(InvalidStudentRecordException.class, () -> new Student(" ", "Name"),
                    "Blank ID rejected");

            int count = 10_000;
            for (int i = 0; i < count; i++) {
                Student st = new Student("ID-" + i, "Student " + i);
                st.enrollCourse("CS101", (i % 40) / 10.0);
                manager.registerStudent(st);
            }
            TestRunner.assertEquals(count, manager.getAllStudents().size(), "All 10,000 students stored");
            TestRunner.assertEquals("Student 9999", manager.findById("ID-9999").orElseThrow().getName(),
                    "O(1) HashMap lookup on last record");
        });

        runner.finish();
    }

    public static void main(String[] args) {
        runAll();
    }
}
