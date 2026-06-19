package s21.algorithms;

/**
 * Result of a traveling salesman computation: the tour and its total length.
 *
 * <p>Plain mutable DTO with public fields — the shape is mandated verbatim by the assignment
 * spec. In a green-field design this would be a {@code record} with a defensive copy of the
 * array.
 */
public class TsmResult {

  /**
   * The tour as 1-based vertex numbers in visiting order; the first and last elements match
   * because the salesman returns to the start. Example: {1, 8, 5, 4, 10, 6, 3, 7, 2, 11, 9, 1}.
   */
  public int[] vertices;

  /** Total tour length (sum of traversed edge weights). */
  public double distance;

  /**
   * Creates a fully initialized result.
   *
   * @param vertices the tour
   * @param distance the tour length
   */
  public TsmResult(int[] vertices, double distance) {
    this.vertices = vertices;
    this.distance = distance;
  }
}
