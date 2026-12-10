# Java OOP, Collections & Algorithmic Problem Solving

This repository contains **5 structured Java coding questions** with clean, modular implementations and self-contained test suites covering:

- **Object-Oriented Programming (OOP)**: Encapsulation, Inheritance, and Runtime Polymorphism
- **Java Collections Framework**: `ArrayList`, `HashMap`, `LinkedHashMap`, `HashSet`, and `PriorityQueue`
- **Algorithmic Efficiency**: $O(1)$ record updates, $O(N \log K)$ Top-$K$ min-heap extraction, and $O(R + C)$ matrix boundary traversal
- **Structured Exception Handling**: Custom domain exceptions, input validation, and `try-catch-finally` guarantees
- **Java Memory Model & Reliability**: Strict pass-by-value semantics, defensive deep copying, null/boundary guards, and large-dataset stress tests

---

## The 5 Questions

### 1. [Modular Student Record & Course Enrollment Manager](src/q1_student_records/QUESTION.md)
- **Concepts**: Encapsulation, Inheritance (`Person` -> `Student` -> `HonorStudent`), Runtime Polymorphism, `HashMap` ($O(1)$ lookup), `LinkedHashMap` (insertion-order transcript preservation), `HashSet` (tag deduplication), `ArrayList` (ordered roster), custom exceptions, and `try-catch-finally` batch grade updates.
- **Scale & Edge Cases**: Blank/null IDs, duplicate course enrollments, out-of-range grades, and 10,000-student roster lookup.

### 2. [Top-K Leaderboard & Real-Time Student Ranking Engine](src/q2_top_k_leaderboard/QUESTION.md)
- **Concepts**: `PriorityQueue` (min-heap of size $K$ for $O(N \log K)$ Top-$K$ ranking), `HashMap` ($O(1)$ score updates), `LinkedHashMap` (bounded insertion-order update audit log), and deterministic `Comparator` tie-breaking.
- **Scale & Edge Cases**: `k = 0`, `k > N`, negative/NaN scores, and a **100,000-record** cross-check against full sorting.

### 3. [Matrix Boundary & Spiral Traversal Analyzer](src/q3_matrix_boundary/QUESTION.md)
- **Concepts**: $O(R + C)$ outer-perimeter traversal without scanning interior cells, $O(R \cdot C)$ spiral traversal, `long` accumulation to prevent 32-bit integer overflow, and `try-catch-finally` CSV matrix parsing with `MalformedMatrixException`.
- **Scale & Edge Cases**: `1 x 1`, `1 x N`, `M x 1`, jagged rows, null/empty matrices, `Integer.MAX_VALUE` overflow, and a `1000 x 1000` grid.

### 4. [Java Memory Model, Pass-by-Value Semantics & Defensive Copying](src/q4_memory_pass_by_value/QUESTION.md)
- **Concepts**: Stack vs. Heap memory model, proof that Java passes primitives and object references **strictly by value** (mutation via copied reference vs. parameter reassignment), and eliminating shallow-copy reference leaks with `SafeRosterSnapshot` (`LinkedHashMap` + deep copy + unmodifiable views).
- **Scale & Edge Cases**: External list/object mutation after snapshot creation, returned-copy mutation resistance, null elements, and duplicate IDs.

### 5. [Resilient Batch Input Parser & Audit Pipeline](src/q5_resilient_batch_parser/QUESTION.md)
- **Concepts**: `try-catch-finally` resilience, custom checked `InvalidBatchRowException` with line context, `HashSet` ($O(1)$ duplicate transaction ID check), `LinkedHashMap` (line-order error reporting), and `ArrayList` (valid transaction aggregation).
- **Scale & Edge Cases**: `null` batch input, blank rows, malformed numbers, `NaN`/negative amounts, duplicate IDs, and a **50,000-row** mixed batch stress test.

---

## Project Structure

```text
src/
├── common/TestRunner.java
├── q1_student_records/
├── q2_top_k_leaderboard/
├── q3_matrix_boundary/
├── q4_memory_pass_by_value/
├── q5_resilient_batch_parser/
└── RunAllTests.java
```

## Compile & Run (JDK 17+)

```powershell
mkdir out -Force
javac -d out (Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName })
java -cp out RunAllTests
```

Or on Linux/macOS:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out RunAllTests
```
