# Question 5: Resilient Batch Input Parser & Audit Pipeline

## Problem Statement
Design a **Resilient Batch Input Parser** that ingests CSV lines of student fee/grant transactions (`TXN_ID,STUDENT_ID,AMOUNT`), isolates malformed or duplicate rows without crashing the pipeline, preserves the **exact line order** of all rejected rows, and guarantees audit finalization via **`try-catch-finally`**.

Your implementation must:
1. Validate every row strictly with custom exception handling (`InvalidBatchRowException` carrying the 1-based line number and failure reason).
2. Use `HashSet<String>` for $O(1)$ duplicate `transactionId` detection across large batches.
3. Use `LinkedHashMap<Integer, String>` to record rejected `(lineNumber -> errorReason)` pairs in exact input order.
4. Use `ArrayList<ParsedTransaction>` to collect valid parsed records.
5. Guarantee via `try-catch-finally` that `BatchAuditResult.auditFinalized` is always `true` (even when `rawLines` itself is `null` or triggers a fatal top-level validation exception).

## Edge Cases & Constraints
- Null input list (must still finalize audit and record fatal error cleanly, or throw after finalizing — here we return an audit report marked `auditFinalized = true` with line `0` error for clean observability).
- Null/blank rows, wrong column counts, empty IDs, non-numeric / `NaN` / `Infinite` / non-positive amounts, and duplicate transaction IDs.
- Stress-test with **50,000 mixed valid, duplicate, and malformed rows**.
