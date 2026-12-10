# Question 3: Matrix Boundary & Spiral Traversal Analyzer

## Problem Statement
Implement a defensive **Matrix Manipulation & Traversal Utility** that computes boundary metrics in **$O(R + C)$ time** (without visiting interior elements) and extracts full spiral traversals in **$O(R \cdot C)$ time**.

Your implementation must:
1. Validate rectangularity strictly, throwing a custom `MalformedMatrixException` on `null` matrices, empty matrices (`0 x 0` or `R x 0`), `null` rows, or jagged rows.
2. Implement `analyzeBoundary(int[][] matrix)` in **$O(R + C)$ time**:
   - Traverse only the outer perimeter (top row, right column, bottom row, left column) without double-counting corners on `1 x 1`, `1 x N`, or `M x 1` matrices.
   - Compute `boundarySum` (as `long` to prevent 32-bit `int` overflow), `minBoundary`, `maxBoundary`, and clockwise `boundaryElements`.
3. Implement `spiralOrder(int[][] matrix)` in **$O(R \cdot C)$ time** using shrinking four-pointer boundaries (`top`, `bottom`, `left`, `right`).
4. Implement `safeParseAndAnalyze(String[] csvRows)` using **`try-catch-finally`** to parse raw text matrices, catch `MalformedMatrixException` / `NumberFormatException`, and guarantee execution telemetry is finalized in `finally`.

## Edge Cases & Constraints
- Single-cell (`1 x 1`), single-row (`1 x N`), single-column (`M x 1`), and rectangular (`3 x 5`) matrices.
- Extreme values (`Integer.MAX_VALUE`, `Integer.MIN_VALUE`) verifying `long` accumulation prevents overflow.
- Null, empty, jagged, and non-numeric string inputs.
- Large `1000 x 1000` matrix boundary extraction verifying $O(R + C)$ behavior.
