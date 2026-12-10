# Question 4: Java Memory Model, Pass-by-Value Semantics & Defensive Copying

## Problem Statement
Explain and prove through executable Java code how **Java's Memory Model** and **strict pass-by-value semantics** behave, and build a `SafeRosterSnapshot` module that eliminates **shallow-copy reference leaks**.

Your implementation must demonstrate:
1. **Primitives are passed by value**: A `swapInts(int a, int b)` helper cannot swap local variables in the caller's stack frame.
2. **Object references are ALSO passed by value**:
   - Reassigning a parameter reference (`profile = new MutableProfile(...)`) only overwrites the local stack copy inside the method — the caller's reference still points to the original heap object.
   - Mutating state through the copied reference (`profile.setScore(...)`) DOES modify the shared heap object visible to the caller.
3. **Encapsulation & Defensive Deep Copying**:
   - Wrapping a `List<MutableProfile>` with `Collections.unmodifiableList(new ArrayList<>(input))` is only a **shallow copy**: mutating a `MutableProfile` element outside still corrupts the snapshot!
   - Implement `SafeRosterSnapshot` using **deep copying** (`MutableProfile::copy`) into an unmodifiable `List` and `LinkedHashMap` (preserving insertion order) so external mutations or `null` elements cannot corrupt internal state.

## Edge Cases & Constraints
- Reject `null` input collections and `null` profile elements inside collections.
- Prove via assertions that modifying the caller's list or mutating caller's `MutableProfile` objects after snapshot creation leaves `SafeRosterSnapshot` completely unchanged.
