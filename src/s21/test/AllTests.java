package s21.test;

/**
 * Entry point for the whole test suite ({@code make test}).
 */
public final class AllTests {

  private AllTests() {}

  /**
   * Runs all test suites and exits with code 1 on any failure, so {@code make} and CI
   * report the build as broken.
   *
   * @param args unused
   */
  public static void main(String[] args) {
    StructuresTest.run();
    GraphTest.run();
    GraphAlgorithmsTest.run();

    int failed = TestUtils.summary();
    if (failed > 0) {
      System.exit(1);
    }
  }
}
