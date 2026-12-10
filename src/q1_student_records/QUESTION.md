# Question 1: Modular Student Record & Course Enrollment Manager

## Problem Statement
Design and implement a modular **Student Record Management System** in Java that manages regular and honor students, tracks their course enrollments and grades in **exact enrollment order**, prevents duplicate course registrations, and generates academic standing summaries.

Your implementation must:
1. Enforce strict **OOP principles**:
   - **Encapsulation**: Validate inputs in constructors/methods, keep fields `private`, and never expose mutable internal collections directly.
   - **Inheritance**: Model a `Person` base class extended by `Student` and `HonorStudent`.
   - **Polymorphism**: Override GPA weighting and academic standing rules in `HonorStudent` so a `List<Student>` evaluates each student accurately at runtime.
2. Choose optimal **Java Collections Framework** types:
   - `HashMap<String, Student>` for $O(1)$ average-time student lookup and dynamic record updates by ID.
   - `LinkedHashMap<String, Double>` inside each `Student` to preserve course enrollment / grade insertion order.
   - `HashSet<String>` for $O(1)$ duplicate-course and honors-tag membership checks.
   - `ArrayList<Student>` for ordered batch traversal and reporting.
3. Incorporate **structured exception handling**:
   - Throw custom exceptions (`InvalidStudentRecordException`, `DuplicateEnrollmentException`) on invalid grades, null/blank IDs, or duplicate enrollments.
   - Use `try-catch-finally` during batch grade updates so malformed entries are logged and skipped without crashing the batch, while the audit summary is always finalized in `finally`.

## Edge Cases & Constraints
- `studentId` and `name` must be non-null and non-blank.
- Grades must be finite values in `[0.0, 4.0]`.
- Updating an existing course grade updates it in-place without breaking `LinkedHashMap` insertion order; adding a duplicate course via `enrollCourse` fails fast with `DuplicateEnrollmentException`.
- Must handle `null` inputs, empty rosters, and large rosters (10,000+ students) efficiently.
