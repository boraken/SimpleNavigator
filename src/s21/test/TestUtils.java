package s21.test;

import java.util.Arrays;

/**
 * Minimal assertion framework with pass/fail counters.
 *
 * <p>A hand-rolled substitute for JUnit, kept so the project builds with a bare JDK and no
 * external dependencies (a hard constraint of the assignment environment).
 */
public final class TestUtils {

  private static int passed = 0;

  private static int failed = 0;

  private TestUtils() {}

  /**
   * Asserts that a condition is true.
   *
   * @param name check name, printed on failure
   * @param condition the condition
   */
  public static void check(String name, boolean condition) {
    if (condition) {
      passed++;
    } else {
      failed++;
      System.out.println("  [FAIL] " + name);
    }
  }

  /** Asserts equality of two integers, printing expected vs actual on failure. */
  public static void checkEquals(String name, long expected, long actual) {
    if (expected == actual) {
      passed++;
    } else {
      failed++;
      System.out.println("  [FAIL] " + name + ": ожидалось " + expected + ", получено " + actual);
    }
  }

  /** Asserts element-wise equality of two int arrays. */
  public static void checkArrayEquals(String name, int[] expected, int[] actual) {
    if (Arrays.equals(expected, actual)) {
      passed++;
    } else {
      failed++;
      System.out.println("  [FAIL] " + name + ": ожидалось " + Arrays.toString(expected)
          + ", получено " + Arrays.toString(actual));
    }
  }

  /**
   * Asserts that {@code code} throws an exception of {@code expectedType}.
   *
   * @param name check name
   * @param expectedType expected exception class
   * @param code code under test
   */
  public static void checkThrows(String name, Class<? extends Exception> expectedType,
      Runnable code) {
    try {
      code.run();
      failed++;
      System.out.println("  [FAIL] " + name + ": исключение не было брошено");
    } catch (Exception e) {
      // Checked exceptions cannot escape a Runnable, so tests wrap them in a bare
      // RuntimeException; unwrap it here to assert on the original cause.
      if (e.getClass() == RuntimeException.class && e.getCause() instanceof Exception cause) {
        e = cause;
      }
      if (expectedType.isInstance(e)) {
        passed++;
      } else {
        failed++;
        System.out.println("  [FAIL] " + name + ": ожидалось " + expectedType.getSimpleName()
            + ", брошено " + e.getClass().getSimpleName() + " (" + e.getMessage() + ")");
      }
    }
  }

  /**
   * Prints the final report.
   *
   * @return number of failed checks
   */
  public static int summary() {
    System.out.println("--------------------------------------------------");
    System.out.println("Итого: пройдено " + passed + ", провалено " + failed);
    return failed;
  }
}
