package q4_memory_pass_by_value;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Demonstrates Java's pass-by-value semantics and provides a leak-proof SafeRosterSnapshot.
 */
public final class PassByValueLab {

    private PassByValueLab() {
    }

    /**
     * Swapping parameters only swaps copies in this method's stack frame; caller variables stay unchanged.
     */
    public static void attemptPrimitiveSwap(int a, int b) {
        int temp = a;
        a = b;
        b = temp;
    }

    /**
     * Reassigning the parameter changes only the local reference copy; caller's reference is untouched.
     */
    public static void attemptReferenceReassignment(MutableProfile profile, int newScore) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        profile = new MutableProfile(profile.getId(), newScore);
    }

    /**
     * Mutating through the copied reference affects the shared heap object seen by the caller.
     */
    public static void mutateObjectViaCopiedReference(MutableProfile profile, int newScore) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        profile.setScore(newScore);
    }

    /**
     * Deep-copy snapshot protecting both collection structure and mutable elements.
     */
    public static final class SafeRosterSnapshot {

        private final List<MutableProfile> orderedProfiles;
        private final LinkedHashMap<String, MutableProfile> profilesById;

        public SafeRosterSnapshot(List<MutableProfile> sourceProfiles) {
            if (sourceProfiles == null) {
                throw new IllegalArgumentException("sourceProfiles must not be null");
            }
            List<MutableProfile> listCopy = new ArrayList<>(sourceProfiles.size());
            LinkedHashMap<String, MutableProfile> mapCopy = new LinkedHashMap<>();

            for (MutableProfile profile : sourceProfiles) {
                if (profile == null) {
                    throw new IllegalArgumentException("sourceProfiles must not contain null elements");
                }
                MutableProfile deepCopy = profile.copy();
                if (mapCopy.containsKey(deepCopy.getId())) {
                    throw new IllegalArgumentException("Duplicate profile ID in snapshot: " + deepCopy.getId());
                }
                listCopy.add(deepCopy);
                mapCopy.put(deepCopy.getId(), deepCopy);
            }

            this.orderedProfiles = Collections.unmodifiableList(listCopy);
            this.profilesById = mapCopy;
        }

        public List<MutableProfile> getOrderedProfiles() {
            List<MutableProfile> defensiveOut = new ArrayList<>(orderedProfiles.size());
            for (MutableProfile profile : orderedProfiles) {
                defensiveOut.add(profile.copy());
            }
            return Collections.unmodifiableList(defensiveOut);
        }

        public MutableProfile findCopyById(String id) {
            if (id == null) {
                return null;
            }
            MutableProfile stored = profilesById.get(id.trim());
            return stored == null ? null : stored.copy();
        }

        public Map<String, Integer> getScoreSummaryInOrder() {
            LinkedHashMap<String, Integer> summary = new LinkedHashMap<>();
            for (MutableProfile profile : orderedProfiles) {
                summary.put(profile.getId(), profile.getScore());
            }
            return Collections.unmodifiableMap(summary);
        }
    }
}
