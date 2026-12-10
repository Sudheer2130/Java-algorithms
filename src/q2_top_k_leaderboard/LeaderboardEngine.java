package q2_top_k_leaderboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Maintains student scores in O(1) via HashMap, tracks bounded update order via LinkedHashMap,
 * and computes Top-K rankings in O(N log K) using a min-heap PriorityQueue.
 */
public class LeaderboardEngine {

    /**
     * Rank order: higher score first; on tie, lexicographically smaller studentId first.
     */
    public static final Comparator<StudentScore> RANK_COMPARATOR = Comparator
            .comparingDouble(StudentScore::score).reversed()
            .thenComparing(StudentScore::studentId);

    private final HashMap<String, StudentScore> scoresByStudent = new HashMap<>();
    private final LinkedHashMap<String, Double> recentUpdateLog;

    public LeaderboardEngine(int maxAuditEntries) {
        if (maxAuditEntries <= 0) {
            throw new IllegalArgumentException("maxAuditEntries must be positive");
        }
        // LinkedHashMap in insertion order with bounded eviction via removeEldestEntry.
        this.recentUpdateLog = new LinkedHashMap<>() {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Double> eldest) {
                return size() > maxAuditEntries;
            }
        };
    }

    public void upsertScore(String studentId, double score) {
        StudentScore record = new StudentScore(studentId, score);
        scoresByStudent.put(record.studentId(), record);
        // Re-inserting refreshes the position so the log reflects the latest update sequence.
        recentUpdateLog.remove(record.studentId());
        recentUpdateLog.put(record.studentId(), record.score());
    }

    public int size() {
        return scoresByStudent.size();
    }

    public Map<String, Double> getRecentUpdateLog() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(recentUpdateLog));
    }

    /**
     * Extracts Top-K students in O(N log K) time and O(K) heap space.
     */
    public List<StudentScore> getTopK(int k) {
        if (k < 0) {
            throw new IllegalArgumentException("k must not be negative, got: " + k);
        }
        if (k == 0 || scoresByStudent.isEmpty()) {
            return List.of();
        }

        int effectiveK = Math.min(k, scoresByStudent.size());
        // Min-heap puts the worst of the top-K candidates at the root for O(log K) eviction.
        PriorityQueue<StudentScore> minHeap = new PriorityQueue<>(effectiveK, RANK_COMPARATOR.reversed());

        for (StudentScore candidate : scoresByStudent.values()) {
            if (minHeap.size() < effectiveK) {
                minHeap.offer(candidate);
            } else if (RANK_COMPARATOR.compare(candidate, minHeap.peek()) < 0) {
                minHeap.poll();
                minHeap.offer(candidate);
            }
        }

        List<StudentScore> topK = new ArrayList<>(minHeap.size());
        while (!minHeap.isEmpty()) {
            topK.add(minHeap.poll());
        }
        Collections.reverse(topK);
        return Collections.unmodifiableList(topK);
    }
}
