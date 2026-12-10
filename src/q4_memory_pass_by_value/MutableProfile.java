package q4_memory_pass_by_value;

import java.util.Objects;

/**
 * Mutable heap object used to contrast reference reassignment vs in-place state mutation,
 * and to support defensive deep copying.
 */
public final class MutableProfile {

    private final String id;
    private int score;

    public MutableProfile(String id, int score) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("id must not be null or blank");
        }
        this.id = id.trim();
        this.score = score;
    }

    public String getId() {
        return id;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    /**
     * Creates an independent heap copy so callers cannot mutate internal snapshot state.
     */
    public MutableProfile copy() {
        return new MutableProfile(this.id, this.score);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MutableProfile other)) {
            return false;
        }
        return score == other.score && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, score);
    }
}
