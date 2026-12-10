package q2_top_k_leaderboard;

import common.TestRunner;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Verifies Top-K min-heap accuracy, tie-breaking, audit order, boundary inputs, and 100k dataset scale.
 */
public class LeaderboardEngineTest {

    public static void runAll() {
        TestRunner runner = new TestRunner("Q2: Top-K LeaderboardEngine");

        runner.check("Top-K ranking with deterministic tie-breaking and dynamic updates", () -> {
            LeaderboardEngine engine = new LeaderboardEngine(10);
            engine.upsertScore("S02", 95.0);
            engine.upsertScore("S01", 95.0);
            engine.upsertScore("S03", 88.5);
            engine.upsertScore("S04", 99.0);
            engine.upsertScore("S03", 99.0); // Dynamic update promotes S03

            List<StudentScore> top3 = engine.getTopK(3);
            TestRunner.assertEquals(
                    List.of(
                            new StudentScore("S03", 99.0),
                            new StudentScore("S04", 99.0),
                            new StudentScore("S01", 95.0)),
                    top3,
                    "Top 3 should rank by score desc then studentId asc");
        });

        runner.check("LinkedHashMap recent update log preserves latest update order with cap", () -> {
            LeaderboardEngine engine = new LeaderboardEngine(3);
            engine.upsertScore("A", 10);
            engine.upsertScore("B", 20);
            engine.upsertScore("C", 30);
            engine.upsertScore("A", 40); // Refreshes A to most recent
            engine.upsertScore("D", 50); // Evicts B (eldest)

            TestRunner.assertEquals(List.of("C", "A", "D"),
                    new ArrayList<>(engine.getRecentUpdateLog().keySet()),
                    "Bounded audit log must preserve latest update sequence");
        });

        runner.check("Boundary conditions: empty engine, k=0, k>size, invalid inputs", () -> {
            LeaderboardEngine engine = new LeaderboardEngine(5);
            TestRunner.assertEquals(List.of(), engine.getTopK(5), "Empty engine returns empty");

            engine.upsertScore("S1", 50.0);
            engine.upsertScore("S2", 80.0);
            TestRunner.assertEquals(List.of(), engine.getTopK(0), "k=0 returns empty");
            TestRunner.assertEquals(2, engine.getTopK(100).size(), "k > size returns all elements");

            TestRunner.assertThrows(IllegalArgumentException.class, () -> engine.getTopK(-1), "Negative k rejected");
            TestRunner.assertThrows(IllegalArgumentException.class, () -> engine.upsertScore(null, 10), "Null ID rejected");
            TestRunner.assertThrows(IllegalArgumentException.class, () -> engine.upsertScore("S3", -5.0),
                    "Negative score rejected");
            TestRunner.assertThrows(IllegalArgumentException.class, () -> engine.upsertScore("S3", Double.NaN),
                    "NaN score rejected");
        });

        runner.check("Large dataset (100,000 scores): min-heap Top-10 matches full sort", () -> {
            LeaderboardEngine engine = new LeaderboardEngine(100);
            List<StudentScore> all = new ArrayList<>(100_000);
            Random random = new Random(42L);

            for (int i = 0; i < 100_000; i++) {
                String id = String.format("STU-%06d", i);
                double score = Math.round(random.nextDouble() * 10_000.0) / 100.0;
                engine.upsertScore(id, score);
                all.add(new StudentScore(id, score));
            }

            all.sort(LeaderboardEngine.RANK_COMPARATOR);
            List<StudentScore> expectedTop10 = all.subList(0, 10);
            List<StudentScore> actualTop10 = engine.getTopK(10);

            TestRunner.assertEquals(expectedTop10, actualTop10, "Min-heap Top-10 must match full sort exactly");
        });

        runner.finish();
    }

    public static void main(String[] args) {
        runAll();
    }
}
