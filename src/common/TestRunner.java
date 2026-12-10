package common;

import java.util.Objects;

/**
 * Lightweight assertion and suite-runner utility so all modules can be verified
 * using only the standard JDK without external test-runner dependencies.
 */
public final class TestRunner {

    private int passed = 0;
    private int failed = 0;
    private final String suiteName;

    public TestRunner(String suiteName) {
        this.suiteName = Objects.requireNonNull(suiteName, "suiteName must not be null");
    }

    public void check(String testName, Runnable assertionBlock) {
        try {
            assertionBlock.run();
            passed++;
            System.out.println("  [PASS] " + testName);
        } catch (Throwable t) {
            failed++;
            System.err.println("  [FAIL] " + testName + " -> " + t.getClass().getSimpleName() + ": " + t.getMessage());
            t.printStackTrace(System.err);
        }
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " | expected=" + expected + ", actual=" + actual);
        }
    }

    public static void assertDoubleEquals(double expected, double actual, double epsilon, String message) {
        if (Math.abs(expected - actual) > epsilon) {
            throw new AssertionError(message + " | expected=" + expected + ", actual=" + actual);
        }
    }

    public static <T extends Throwable> T assertThrows(Class<T> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return expectedType.cast(t);
            }
            throw new AssertionError(
                    message + " | expected " + expectedType.getSimpleName() + " but got " + t.getClass().getSimpleName(),
                    t);
        }
        throw new AssertionError(message + " | expected " + expectedType.getSimpleName() + " but nothing was thrown");
    }

    public void finish() {
        System.out.println(String.format("[%s] Passed: %d, Failed: %d", suiteName, passed, failed));
        if (failed > 0) {
            throw new IllegalStateException("Test suite failed: " + suiteName + " (" + failed + " failures)");
        }
    }
}
