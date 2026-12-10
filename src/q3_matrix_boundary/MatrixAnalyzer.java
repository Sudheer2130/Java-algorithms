package q3_matrix_boundary;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Optimal matrix boundary and spiral traversal routines with strict rectangular validation.
 */
public final class MatrixAnalyzer {

    private MatrixAnalyzer() {
    }

    public record BoundaryStats(
            long sum,
            int min,
            int max,
            List<Integer> clockwiseElements) {
    }

    public record ParseOutcome(
            boolean success,
            BoundaryStats stats,
            String errorMessage,
            boolean telemetryFinalized) {
    }

    /**
     * Computes outer boundary statistics in O(R + C) time without scanning interior cells.
     */
    public static BoundaryStats analyzeBoundary(int[][] matrix) {
        validateRectangular(matrix);
        int rows = matrix.length;
        int cols = matrix[0].length;

        List<Integer> perimeter = new ArrayList<>(rows == 1 ? cols : (cols == 1 ? rows : 2 * (rows + cols) - 4));
        long sum = 0L;
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;

        // Top row (left -> right)
        for (int c = 0; c < cols; c++) {
            int val = matrix[0][c];
            perimeter.add(val);
            sum += val;
            min = Math.min(min, val);
            max = Math.max(max, val);
        }

        // Right column (top+1 -> bottom-1)
        for (int r = 1; r < rows; r++) {
            int val = matrix[r][cols - 1];
            perimeter.add(val);
            sum += val;
            min = Math.min(min, val);
            max = Math.max(max, val);
        }

        // Bottom row (right-1 -> left), only if more than 1 row and more than 1 column
        if (rows > 1 && cols > 1) {
            for (int c = cols - 2; c >= 0; c--) {
                int val = matrix[rows - 1][c];
                perimeter.add(val);
                sum += val;
                min = Math.min(min, val);
                max = Math.max(max, val);
            }
            // Left column (bottom-1 -> top+1)
            for (int r = rows - 2; r >= 1; r--) {
                int val = matrix[r][0];
                perimeter.add(val);
                sum += val;
                min = Math.min(min, val);
                max = Math.max(max, val);
            }
        }

        return new BoundaryStats(sum, min, max, Collections.unmodifiableList(perimeter));
    }

    /**
     * Traverses the entire matrix in clockwise spiral order in O(R * C) time.
     */
    public static List<Integer> spiralOrder(int[][] matrix) {
        validateRectangular(matrix);
        int rows = matrix.length;
        int cols = matrix[0].length;
        List<Integer> result = new ArrayList<>(rows * cols);

        int top = 0;
        int bottom = rows - 1;
        int left = 0;
        int right = cols - 1;

        while (top <= bottom && left <= right) {
            for (int c = left; c <= right; c++) {
                result.add(matrix[top][c]);
            }
            top++;

            for (int r = top; r <= bottom; r++) {
                result.add(matrix[r][right]);
            }
            right--;

            if (top <= bottom) {
                for (int c = right; c >= left; c--) {
                    result.add(matrix[bottom][c]);
                }
                bottom--;
            }

            if (left <= right) {
                for (int r = bottom; r >= top; r--) {
                    result.add(matrix[r][left]);
                }
                left++;
            }
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Parses CSV-formatted matrix rows and computes boundary stats with try-catch-finally resilience.
     */
    public static ParseOutcome safeParseAndAnalyze(String[] csvRows) {
        boolean finalized = false;
        BoundaryStats stats = null;
        String error = null;

        try {
            if (csvRows == null || csvRows.length == 0) {
                throw new MalformedMatrixException("csvRows must not be null or empty");
            }
            int[][] parsed = new int[csvRows.length][];
            for (int r = 0; r < csvRows.length; r++) {
                if (csvRows[r] == null || csvRows[r].trim().isEmpty()) {
                    throw new MalformedMatrixException("Row " + r + " is null or blank");
                }
                String[] tokens = csvRows[r].trim().split(",");
                parsed[r] = new int[tokens.length];
                for (int c = 0; c < tokens.length; c++) {
                    parsed[r][c] = Integer.parseInt(tokens[c].trim());
                }
            }
            stats = analyzeBoundary(parsed);
        } catch (MalformedMatrixException ex) {
            error = ex.getMessage();
        } catch (NumberFormatException ex) {
            error = "Non-integer cell value: " + ex.getMessage();
        } finally {
            finalized = true;
        }

        return new ParseOutcome(stats != null, stats, error, finalized);
    }

    private static void validateRectangular(int[][] matrix) {
        if (matrix == null || matrix.length == 0) {
            throw new MalformedMatrixException("Matrix must not be null or empty");
        }
        if (matrix[0] == null || matrix[0].length == 0) {
            throw new MalformedMatrixException("First row must not be null or empty");
        }
        int expectedCols = matrix[0].length;
        for (int r = 1; r < matrix.length; r++) {
            if (matrix[r] == null || matrix[r].length != expectedCols) {
                throw new MalformedMatrixException(
                        "Jagged or null row at index " + r + " (expected " + expectedCols + " columns)");
            }
        }
    }
}
