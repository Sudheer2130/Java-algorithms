# Question 2: Top-K Leaderboard & Real-Time Student Ranking Engine

## Problem Statement
Build a **Real-Time Student Leaderboard Engine** that handles frequent score updates for thousands of students, preserves an insertion-ordered audit trail of score changes, and answers **Top-K leaderboard queries** without sorting the entire dataset on every query.

Your implementation must:
1. Use `HashMap<String, StudentScore>` for $O(1)$ dynamic score updates and student lookups.
2. Use `LinkedHashMap<String, Double>` to maintain the most recent score-update history in exact insertion/update order (evicting the oldest entry if a configured audit cap is exceeded).
3. Use `PriorityQueue<StudentScore>` as a **bounded min-heap of size $K$** to extract the Top-$K$ students in $O(N \log K)$ time and $O(K)$ auxiliary space — outperforming $O(N \log N)$ full sorting when $K \ll N$.
4. Break score ties deterministically (e.g., higher score first, then lexicographically smaller `studentId`).

## Edge Cases & Constraints
- Reject `null` or blank `studentId`, `NaN`/`Infinite`/negative scores, and negative `k`.
- Handle `k == 0` (returns empty list) and `k >= totalStudents` (returns all students sorted).
- Verify correctness on a **100,000-student dataset** by cross-checking the min-heap Top-$K$ result against a full sort.
