package q3_matrix_boundary;

import common.TestRunner;
import java.util.List;

/**
 * Verifies O(R + C) boundary extraction, spiral order, overflow safety, and malformed matrix rejection.
 */
public class MatrixAnalyzerTest {

    public static void runAll() {
        TestRunner runner = new TestRunner("Q3: MatrixAnalyzer");

        runner.check("Rectangular 3x4 boundary ignores interior values in O(R + C)", () -> {
            int[][] matrix = {
                    { 1, 2, 3, 4 },
                    { 10, 999, -999, 5 },
                    { 9, 8, 7, 6 }
            };
            MatrixAnalyzer.BoundaryStats stats = MatrixAnalyzer.analyzeBoundary(matrix);
            TestRunner.assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10), stats.clockwiseElements(),
                    "Clockwise perimeter");
            TestRunner.assertEquals(55L, stats.sum(), "Boundary sum excludes interior 999 and -999");
            TestRunner.assertEquals(1, stats.min(), "Boundary min");
            TestRunner.assertEquals(10, stats.max(), "Boundary max");
        });

        runner.check("Degenerate shapes: 1x1, 1x4, and 4x1 avoid corner double-counting", () -> {
            MatrixAnalyzer.BoundaryStats single = MatrixAnalyzer.analyzeBoundary(new int[][] { { 42 } });
            TestRunner.assertEquals(List.of(42), single.clockwiseElements(), "1x1 perimeter");
            TestRunner.assertEquals(42L, single.sum(), "1x1 sum");

            MatrixAnalyzer.BoundaryStats row = MatrixAnalyzer.analyzeBoundary(new int[][] { { 1, 2, 3, 4 } });
            TestRunner.assertEquals(List.of(1, 2, 3, 4), row.clockwiseElements(), "1x4 perimeter");
            TestRunner.assertEquals(10L, row.sum(), "1x4 sum");

            MatrixAnalyzer.BoundaryStats col = MatrixAnalyzer.analyzeBoundary(new int[][] { { 1 }, { 2 }, { 3 }, { 4 } });
            TestRunner.assertEquals(List.of(1, 2, 3, 4), col.clockwiseElements(), "4x1 perimeter");
            TestRunner.assertEquals(10L, col.sum(), "4x1 sum");
        });

        runner.check("Spiral traversal on rectangular matrix", () -> {
            int[][] matrix = {
                    { 1, 2, 3, 4 },
                    { 10, 11, 12, 5 },
                    { 9, 8, 7, 6 }
            };
            TestRunner.assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12),
                    MatrixAnalyzer.spiralOrder(matrix),
                    "Spiral order");
        });

        runner.check("Overflow prevention, malformed inputs, and try-catch-finally CSV parsing", () -> {
            int[][] largeValues = {
                    { Integer.MAX_VALUE, Integer.MAX_VALUE },
                    { Integer.MAX_VALUE, Integer.MAX_VALUE }
            };
            TestRunner.assertEquals(4L * Integer.MAX_VALUE, MatrixAnalyzer.analyzeBoundary(largeValues).sum(),
                    "Long sum prevents 32-bit overflow");

            TestRunner.assertThrows(MalformedMatrixException.class, () -> MatrixAnalyzer.analyzeBoundary(null),
                    "Null matrix rejected");
            TestRunner.assertThrows(MalformedMatrixException.class, () -> MatrixAnalyzer.analyzeBoundary(new int[0][0]),
                    "Empty matrix rejected");
            TestRunner.assertThrows(MalformedMatrixException.class,
                    () -> MatrixAnalyzer.analyzeBoundary(new int[][] { { 1, 2 }, { 3 } }),
                    "Jagged matrix rejected");

            MatrixAnalyzer.ParseOutcome badCsv = MatrixAnalyzer.safeParseAndAnalyze(new String[] { "1,2", "3,abc" });
            TestRunner.assertTrue(!badCsv.success(), "Malformed number fails cleanly");
            TestRunner.assertTrue(badCsv.telemetryFinalized(), "Finally block runs on exception");
        });

        runner.check("Large 1000x1000 matrix boundary test", () -> {
            int n = 1000;
            int[][] grid = new int[n][n];
            for (int r = 0; r < n; r++) {
                for (int c = 0; c < n; c++) {
                    grid[r][c] = (r == 0 || r == n - 1 || c == 0 || c == n - 1) ? 1 : 99;
                }
            }
            MatrixAnalyzer.BoundaryStats stats = MatrixAnalyzer.analyzeBoundary(grid);
            long expectedPerimeterCount = 4L * n - 4L;
            TestRunner.assertEquals((int) expectedPerimeterCount, stats.clockwiseElements().size(),
                    "Exact perimeter cell count");
            TestRunner.assertEquals(expectedPerimeterCount, stats.sum(), "All perimeter cells equal 1");
        });

        runner.finish();
    }

    public static void main(String[] args) {
        runAll();
    }
}
