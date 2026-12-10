package q4_memory_pass_by_value;

import common.TestRunner;
import java.util.ArrayList;
import java.util.List;

/**
 * Verifies pass-by-value invariants, reference vs mutation semantics, and deep-copy encapsulation.
 */
public class PassByValueLabTest {

    public static void runAll() {
        TestRunner runner = new TestRunner("Q4: MemoryModel & PassByValueLab");

        runner.check("Primitives are passed by value (caller locals remain unchanged)", () -> {
            int x = 10;
            int y = 20;
            PassByValueLab.attemptPrimitiveSwap(x, y);
            TestRunner.assertEquals(10, x, "x must remain 10");
            TestRunner.assertEquals(20, y, "y must remain 20");
        });

        runner.check("Reference parameter reassignment does not rebind caller reference", () -> {
            MutableProfile p = new MutableProfile("S1", 75);
            PassByValueLab.attemptReferenceReassignment(p, 100);
            TestRunner.assertEquals(75, p.getScore(), "Caller's object still has score 75");

            PassByValueLab.mutateObjectViaCopiedReference(p, 95);
            TestRunner.assertEquals(95, p.getScore(), "In-place mutation through reference copy affects heap object");
        });

        runner.check("SafeRosterSnapshot prevents both input and output reference leaks", () -> {
            MutableProfile p1 = new MutableProfile("S1", 80);
            MutableProfile p2 = new MutableProfile("S2", 90);
            List<MutableProfile> callerList = new ArrayList<>();
            callerList.add(p1);
            callerList.add(p2);

            PassByValueLab.SafeRosterSnapshot snapshot = new PassByValueLab.SafeRosterSnapshot(callerList);

            // Mutate caller's object AND caller's list after snapshot creation
            p1.setScore(0);
            callerList.add(new MutableProfile("S3", 50));

            TestRunner.assertEquals(2, snapshot.getOrderedProfiles().size(), "Snapshot size unaffected by callerList add");
            TestRunner.assertEquals(80, snapshot.findCopyById("S1").getScore(),
                    "Snapshot score unaffected by external mutation");

            // Mutating an object returned from snapshot must not mutate snapshot either
            MutableProfile leakedOut = snapshot.findCopyById("S2");
            leakedOut.setScore(1);
            TestRunner.assertEquals(90, snapshot.findCopyById("S2").getScore(),
                    "Returned copy cannot mutate internal state");
        });

        runner.check("Null inputs, null elements, and duplicate IDs are rejected", () -> {
            TestRunner.assertThrows(IllegalArgumentException.class,
                    () -> new PassByValueLab.SafeRosterSnapshot(null),
                    "Null source list rejected");

            List<MutableProfile> withNull = new ArrayList<>();
            withNull.add(null);
            TestRunner.assertThrows(IllegalArgumentException.class,
                    () -> new PassByValueLab.SafeRosterSnapshot(withNull),
                    "Null element rejected");

            TestRunner.assertThrows(IllegalArgumentException.class,
                    () -> new PassByValueLab.SafeRosterSnapshot(
                            List.of(new MutableProfile("S1", 10), new MutableProfile("S1", 20))),
                    "Duplicate IDs rejected");
        });

        runner.finish();
    }

    public static void main(String[] args) {
        runAll();
    }
}
