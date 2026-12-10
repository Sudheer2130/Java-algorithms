package q2_top_k_leaderboard;

/**
 * Immutable validated score record for a student.
 */
public record StudentScore(String studentId, double score) {

    public StudentScore {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("studentId must not be null or blank");
        }
        if (Double.isNaN(score) || Double.isInfinite(score) || score < 0.0) {
            throw new IllegalArgumentException("score must be finite and non-negative, got: " + score);
        }
        studentId = studentId.trim();
    }
}
