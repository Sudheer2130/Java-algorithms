import q1_student_records.StudentRecordManagerTest;
import q2_top_k_leaderboard.LeaderboardEngineTest;
import q3_matrix_boundary.MatrixAnalyzerTest;
import q4_memory_pass_by_value.PassByValueLabTest;
import q5_resilient_batch_parser.ResilientBatchProcessorTest;

/**
 * Executes all five Java concept verification suites sequentially.
 */
public class RunAllTests {

    public static void main(String[] args) {
        System.out.println("=== Running Java OOP, Collections & Algorithms Verification Suites ===");
        StudentRecordManagerTest.runAll();
        LeaderboardEngineTest.runAll();
        MatrixAnalyzerTest.runAll();
        PassByValueLabTest.runAll();
        ResilientBatchProcessorTest.runAll();
        System.out.println("=== All 5 Java test suites passed! ===");
    }
}
