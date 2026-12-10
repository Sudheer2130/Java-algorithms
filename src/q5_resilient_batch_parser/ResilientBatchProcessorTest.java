package q5_resilient_batch_parser;

import common.TestRunner;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Verifies structured try-catch-finally resilience, line-order error reporting, and 50k batch scale.
 */
public class ResilientBatchProcessorTest {

    public static void runAll() {
        TestRunner runner = new TestRunner("Q5: ResilientBatchProcessor");

        runner.check("Mixed valid, duplicate, and malformed rows preserve error line order", () -> {
            List<String> lines = Arrays.asList(
                    "TXN-1,S100,250.50",
                    null,
                    "TXN-2,S101,-10.0",
                    "TXN-1,S102,100.0",
                    "BAD_FORMAT_LINE",
                    "TXN-3,S103,NaN",
                    "TXN-4,S104,499.99");

            BatchAuditResult result = ResilientBatchProcessor.process(lines);
            TestRunner.assertTrue(result.auditFinalized(), "Audit must be finalized");
            TestRunner.assertEquals(7, result.totalRowsSeen(), "Total rows count");
            TestRunner.assertEquals(2, result.validTransactions().size(), "Only TXN-1 and TXN-4 are valid");
            TestRunner.assertEquals(List.of(2, 3, 4, 5, 6),
                    new ArrayList<>(result.errorsByLineOrder().keySet()),
                    "Errors preserved in exact line order");
        });

        runner.check("Null batch input and empty batch still execute finally block", () -> {
            BatchAuditResult nullResult = ResilientBatchProcessor.process(null);
            TestRunner.assertTrue(nullResult.auditFinalized(), "Finally block runs on null batch");
            TestRunner.assertTrue(nullResult.errorsByLineOrder().containsKey(0), "Fatal line-0 error logged");

            BatchAuditResult emptyResult = ResilientBatchProcessor.process(List.of());
            TestRunner.assertTrue(emptyResult.auditFinalized(), "Finally block runs on empty batch");
            TestRunner.assertEquals(0, emptyResult.validTransactions().size(), "No transactions in empty batch");
        });

        runner.check("Large batch stress test (50,000 rows)", () -> {
            int count = 50_000;
            List<String> lines = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                if (i % 10 == 0) {
                    lines.add("TXN-" + i + ",STU-" + i + ",bad"); // 5,000 malformed rows
                } else {
                    lines.add("TXN-" + i + ",STU-" + i + ",125.0"); // 45,000 valid rows
                }
            }

            BatchAuditResult result = ResilientBatchProcessor.process(lines);
            TestRunner.assertTrue(result.auditFinalized(), "Audit finalized on large batch");
            TestRunner.assertEquals(45_000, result.validTransactions().size(), "45,000 valid transactions parsed");
            TestRunner.assertEquals(5_000, result.errorsByLineOrder().size(), "5,000 malformed lines captured");
        });

        runner.finish();
    }

    public static void main(String[] args) {
        runAll();
    }
}
