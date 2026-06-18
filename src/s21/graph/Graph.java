package s21.graph;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * A graph backed by an adjacency matrix.
 *
 * <p>The matrix is private by design: consumers (including {@code GraphAlgorithms}) interact
 * with the graph only through {@link #getVertexCount()} and {@link #getEdgeWeight(int, int)},
 * so the internal representation can change without breaking callers.
 *
 * <p>All public methods use 1-based vertex numbering (as required by the assignment);
 * 0-based array indices are used internally only.
 */
public class Graph {

  /** Adjacency matrix; {@code null} until a graph is loaded. */
  private int[][] matrix;

  /** Number of vertices. */
  private int vertexCount;

  /** Creates an empty graph; data appears after {@link #loadGraphFromFile(String)}. */
  public Graph() {
    this.matrix = null;
    this.vertexCount = 0;
  }

  /**
   * Loads a graph from an adjacency-matrix file: the first token is the vertex count N,
   * followed by N*N non-negative integers. Token-based parsing makes the loader tolerant
   * to extra whitespace and arbitrary line breaks.
   *
   * <p>The load is atomic: object state is replaced only after full validation, so a failed
   * load never corrupts a previously loaded graph.
   *
   * @param filename path to the adjacency matrix file
   * @throws IOException if the file cannot be read
   * @throws IllegalArgumentException if the file content is not a valid matrix
   */
  public void loadGraphFromFile(String filename) throws IOException {
    List<Long> numbers = new ArrayList<>();

    try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
      String line;
      while ((line = reader.readLine()) != null) {
        line = line.trim();
        if (line.isEmpty()) {
          continue;
        }
        for (String token : line.split("\\s+")) {
          try {
            numbers.add(Long.parseLong(token));
          } catch (NumberFormatException e) {
            // Re-throw with a user-facing message instead of leaking the parser detail.
            throw new IllegalArgumentException(
                "Некорректный формат файла: '" + token + "' не является целым числом");
          }
        }
      }
    }

    if (numbers.isEmpty()) {
      throw new IllegalArgumentException("Файл пуст: ожидалось число вершин и матрица");
    }
    long declaredSize = numbers.get(0);
    if (declaredSize <= 0) {
      throw new IllegalArgumentException(
          "Число вершин должно быть положительным, получено: " + declaredSize);
    }
    // 46340 == floor(sqrt(Integer.MAX_VALUE)): beyond that N*N silently overflows int.
    if (declaredSize > 46340) {
      throw new IllegalArgumentException(
          "Слишком много вершин: " + declaredSize + " (поддерживается не более 46340)");
    }
    long expectedNumbers = declaredSize * declaredSize;
    if (numbers.size() - 1 != expectedNumbers) {
      throw new IllegalArgumentException(
          "Ожидалась матрица " + declaredSize + "x" + declaredSize + " ("
              + expectedNumbers + " чисел), а в файле их " + (numbers.size() - 1));
    }

    int n = (int) declaredSize;
    int[][] newMatrix = new int[n][n];
    int index = 1;
    for (int i = 0; i < n; i++) {
      for (int j = 0; j < n; j++) {
        long value = numbers.get(index++);
        if (value < 0 || value > Integer.MAX_VALUE) {
          throw new IllegalArgumentException(
              "Недопустимый вес ребра: " + value + " (допустимы значения от 0 до "
                  + Integer.MAX_VALUE + ")");
        }
        newMatrix[i][j] = (int) value;
      }
    }

    this.matrix = newMatrix;
    this.vertexCount = n;
  }

  /**
   * Exports the graph in DOT format (renderable by Graphviz). A symmetric matrix is written
   * as an undirected {@code graph} with each edge emitted once; otherwise a {@code digraph}
   * is written. Weighted edges get a {@code label} attribute.
   *
   * @param filename output .dot file path
   * @throws IOException if the file cannot be written
   * @throws IllegalStateException if no graph is loaded
   */
  public void exportGraphToDot(String filename) throws IOException {
    checkLoaded();
    boolean directed = isDirected();
    boolean weighted = isWeighted();

    try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
      writer.println((directed ? "digraph" : "graph") + " graphname {");

      // List every vertex explicitly so isolated vertices survive the export.
      for (int i = 1; i <= vertexCount; i++) {
        writer.println("    v" + i + ";");
      }

      String edgeSymbol = directed ? " -> " : " -- ";
      for (int i = 0; i < vertexCount; i++) {
        // Undirected: upper triangle only, to avoid emitting each edge twice.
        int jStart = directed ? 0 : i;
        for (int j = jStart; j < vertexCount; j++) {
          if (matrix[i][j] != 0) {
            String label = weighted ? " [label=" + matrix[i][j] + "]" : "";
            writer.println("    v" + (i + 1) + edgeSymbol + "v" + (j + 1) + label + ";");
          }
        }
      }
      writer.println("}");
    }
  }

  /**
   * Returns the number of vertices.
   *
   * @return vertex count, or 0 if no graph is loaded
   */
  public int getVertexCount() {
    return vertexCount;
  }

  /**
   * Returns the weight of the edge (arc) from {@code from} to {@code to}; 0 means no edge.
   *
   * @param from source vertex, 1-based
   * @param to target vertex, 1-based
   * @return edge weight, or 0 if there is no edge
   * @throws IllegalStateException if no graph is loaded
   * @throws IllegalArgumentException if a vertex number is outside [1, N]
   */
  public int getEdgeWeight(int from, int to) {
    checkLoaded();
    checkVertex(from);
    checkVertex(to);
    return matrix[from - 1][to - 1];
  }

  /**
   * Returns whether the graph is directed (i.e. the adjacency matrix is asymmetric).
   *
   * @return {@code true} if directed
   * @throws IllegalStateException if no graph is loaded
   */
  public boolean isDirected() {
    checkLoaded();
    for (int i = 0; i < vertexCount; i++) {
      for (int j = i + 1; j < vertexCount; j++) {
        if (matrix[i][j] != matrix[j][i]) {
          return true;
        }
      }
    }
    return false;
  }

  /**
   * Returns whether the graph is weighted (i.e. any edge weight differs from 0 and 1).
   *
   * @return {@code true} if weighted
   * @throws IllegalStateException if no graph is loaded
   */
  public boolean isWeighted() {
    checkLoaded();
    for (int i = 0; i < vertexCount; i++) {
      for (int j = 0; j < vertexCount; j++) {
        if (matrix[i][j] != 0 && matrix[i][j] != 1) {
          return true;
        }
      }
    }
    return false;
  }

  private void checkLoaded() {
    if (matrix == null) {
      throw new IllegalStateException("Граф не загружен: сначала вызовите loadGraphFromFile");
    }
  }

  private void checkVertex(int vertex) {
    if (vertex < 1 || vertex > vertexCount) {
      throw new IllegalArgumentException(
          "Номер вершины должен быть от 1 до " + vertexCount + ", получено: " + vertex);
    }
  }
}
