package s21.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import s21.algorithms.GraphAlgorithms;
import s21.algorithms.TsmResult;
import s21.graph.Graph;

/**
 * Tests for {@link GraphAlgorithms}: traversals, shortest paths, MST, and the three TSP
 * solvers.
 *
 * <p>Expected values are either hand-computed on small graphs or taken from the assignment
 * (the 11-vertex graph with known TSP optimum 253).
 */
public final class GraphAlgorithmsTest {

  /** The 11-vertex graph from SPEC.md; known TSP optimum: 253. */
  private static final String GRAPH_11 = """
      11
      0   29  20  21  16  31  100 12  4   31  18
      29  0   15  29  28  40  72  21  29  41  12
      20  15  0   15  14  25  81  9   23  27  13
      21  29  15  0   4   12  92  12  25  13  25
      16  28  14  4   0   16  94  9   20  16  22
      31  40  25  12  16  0   95  24  36  3   37
      100 72  81  92  94  95  0   90  101 99  84
      12  21  9   12  9   24  90  0   15  25  13
      4   29  23  25  20  36  101 15  0   35  18
      31  41  27  13  16  3   99  25  35  0   38
      18  12  13  25  22  37  84  13  18  38  0
      """;

  private GraphAlgorithmsTest() {}

  /** Runs all tests in this suite. */
  public static void run() {
    System.out.println("[GraphAlgorithmsTest]");
    try {
      testTraversals();
      testDijkstra();
      testFloydWarshall();
      testSpanningTree();
      testTsm();
    } catch (IOException e) {
      TestUtils.check("GraphAlgorithmsTest: ошибка ввода-вывода: " + e.getMessage(), false);
    }
  }

  /** Loads a graph from a string via a temp file. */
  private static Graph load(String content) throws IOException {
    Path path = Files.createTempFile("s21_alg_test", ".txt");
    Files.writeString(path, content);
    path.toFile().deleteOnExit();
    Graph graph = new Graph();
    graph.loadGraphFromFile(path.toString());
    return graph;
  }

  private static void testTraversals() throws IOException {
    // Unweighted undirected graph: 1--2, 1--3, 2--4, 3--4, 4--5.
    Graph graph = load("""
        5
        0 1 1 0 0
        1 0 0 1 0
        1 0 0 1 0
        0 1 1 0 1
        0 0 0 1 0
        """);
    GraphAlgorithms alg = new GraphAlgorithms();

    // Ties are broken toward the lower-numbered vertex (deterministic traversal order).
    TestUtils.checkArrayEquals("dfs: порядок из вершины 1",
        new int[] {1, 2, 4, 3, 5}, alg.depthFirstSearch(graph, 1));
    TestUtils.checkArrayEquals("dfs: порядок из вершины 5",
        new int[] {5, 4, 2, 1, 3}, alg.depthFirstSearch(graph, 5));

    // BFS layers from 1: {1}, {2, 3}, {4}, {5}.
    TestUtils.checkArrayEquals("bfs: порядок из вершины 1",
        new int[] {1, 2, 3, 4, 5}, alg.breadthFirstSearch(graph, 1));
    TestUtils.checkArrayEquals("bfs: порядок из вершины 4",
        new int[] {4, 2, 3, 5, 1}, alg.breadthFirstSearch(graph, 4));

    // Directed chain 1 -> 2 -> 3: vertex 3 has no outgoing arcs.
    Graph directed = load("3\n0 1 0\n0 0 1\n0 0 0\n");
    TestUtils.checkArrayEquals("dfs: ориентированный граф из 1",
        new int[] {1, 2, 3}, alg.depthFirstSearch(directed, 1));
    TestUtils.checkArrayEquals("bfs: из вершины без исходящих дуг",
        new int[] {3}, alg.breadthFirstSearch(directed, 3));

    TestUtils.checkThrows("dfs: некорректный старт", IllegalArgumentException.class,
        () -> alg.depthFirstSearch(graph, 0));
    TestUtils.checkThrows("bfs: некорректный старт", IllegalArgumentException.class,
        () -> alg.breadthFirstSearch(graph, 6));
  }

  private static void testDijkstra() throws IOException {
    // The direct edge 1-3 (weight 10) is longer than the detour 1-2-3 (2+3=5).
    Graph graph = load("""
        4
        0 2 10 0
        2 0 3  0
        10 3 0 4
        0 0 4  0
        """);
    GraphAlgorithms alg = new GraphAlgorithms();

    TestUtils.checkEquals("dijkstra: путь короче прямого ребра", 5,
        alg.getShortestPathBetweenVertices(graph, 1, 3));
    TestUtils.checkEquals("dijkstra: путь 1->4", 9,
        alg.getShortestPathBetweenVertices(graph, 1, 4));
    TestUtils.checkEquals("dijkstra: путь до самой себя", 0,
        alg.getShortestPathBetweenVertices(graph, 2, 2));
    TestUtils.checkEquals("dijkstra: симметрия в неориентированном графе", 9,
        alg.getShortestPathBetweenVertices(graph, 4, 1));

    // Directed 1 -> 2: no way back from 2 to 1.
    Graph directed = load("2\n0 1\n0 0\n");
    TestUtils.checkEquals("dijkstra: ориентированный путь 1->2", 1,
        alg.getShortestPathBetweenVertices(directed, 1, 2));
    TestUtils.checkThrows("dijkstra: недостижимая вершина", IllegalArgumentException.class,
        () -> alg.getShortestPathBetweenVertices(directed, 2, 1));
  }

  private static void testFloydWarshall() throws IOException {
    Graph graph = load("""
        4
        0 2 10 0
        2 0 3  0
        10 3 0 4
        0 0 4  0
        """);
    GraphAlgorithms alg = new GraphAlgorithms();
    long[][] dist = alg.getShortestPathsBetweenAllVertices(graph);

    // Hand-computed reference matrix.
    long[][] expected = {
      {0, 2, 5, 9},
      {2, 0, 3, 7},
      {5, 3, 0, 4},
      {9, 7, 4, 0},
    };
    boolean equal = java.util.Arrays.deepEquals(expected, dist);
    TestUtils.check("floyd: матрица всех кратчайших путей", equal);

    // Cross-validation: Floyd-Warshall must agree with Dijkstra for every pair.
    Graph big = load(GRAPH_11);
    long[][] bigDist = alg.getShortestPathsBetweenAllVertices(big);
    boolean consistent = true;
    for (int i = 1; i <= 11 && consistent; i++) {
      for (int j = 1; j <= 11 && consistent; j++) {
        if (bigDist[i - 1][j - 1] != alg.getShortestPathBetweenVertices(big, i, j)) {
          consistent = false;
        }
      }
    }
    TestUtils.check("floyd: совпадает с Дейкстрой на графе 11x11", consistent);

    // Unreachable pair is reported as -1.
    Graph directed = load("2\n0 1\n0 0\n");
    long[][] d = alg.getShortestPathsBetweenAllVertices(directed);
    TestUtils.checkEquals("floyd: недостижимость помечается -1", -1, d[1][0]);
  }

  private static void testSpanningTree() throws IOException {
    // Expected MST edges: 1-2 (1), 2-3 (2), 1-4 (3); total weight 6.
    Graph graph = load("""
        4
        0 1 4 3
        1 0 2 0
        4 2 0 5
        3 0 5 0
        """);
    GraphAlgorithms alg = new GraphAlgorithms();
    int[][] mst = alg.getLeastSpanningTree(graph);

    long total = 0;
    int edges = 0;
    boolean symmetric = true;
    for (int i = 0; i < 4; i++) {
      for (int j = i + 1; j < 4; j++) {
        if (mst[i][j] != mst[j][i]) {
          symmetric = false;
        }
        if (mst[i][j] != 0) {
          total += mst[i][j];
          edges++;
        }
      }
    }
    TestUtils.check("prim: матрица остова симметрична", symmetric);
    TestUtils.checkEquals("prim: в дереве N-1 рёбер", 3, edges);
    TestUtils.checkEquals("prim: суммарный вес MST", 6, total);
    TestUtils.checkEquals("prim: выбрано ребро 1-2", 1, mst[0][1]);
    TestUtils.checkEquals("prim: выбрано ребро 2-3", 2, mst[1][2]);
    TestUtils.checkEquals("prim: выбрано ребро 1-4", 3, mst[0][3]);
    TestUtils.checkEquals("prim: ребро 1-3 не вошло в остов", 0, mst[0][2]);

    // Directed graph is treated as undirected: pair weight = min of the opposing arcs.
    // Here {1,2} = min(9, 2) = 2 and {2,3} = min(4, 7) = 4; total 6.
    Graph directed = load("3\n0 9 0\n2 0 4\n0 7 0\n");
    int[][] dirMst = alg.getLeastSpanningTree(directed);
    long dirTotal = 0;
    for (int i = 0; i < 3; i++) {
      for (int j = i + 1; j < 3; j++) {
        dirTotal += dirMst[i][j];
      }
    }
    TestUtils.checkEquals("prim: MST ориентированного графа (min встречных дуг)", 6, dirTotal);

    Graph disconnected = load("3\n0 1 0\n1 0 0\n0 0 0\n");
    TestUtils.checkThrows("prim: несвязный граф => ошибка", IllegalArgumentException.class,
        () -> alg.getLeastSpanningTree(disconnected));
  }

  private static void testTsm() throws IOException {
    Graph graph = load(GRAPH_11);
    // Fixed RNG seed makes the ACO result reproducible across runs.
    GraphAlgorithms alg = new GraphAlgorithms(42L);

    // Brute force must find the exact optimum from the assignment; after normalization
    // the tour matches the reference verbatim.
    TsmResult brute = alg.solveTsmBruteForce(graph);
    TestUtils.checkEquals("tsm/brute: оптимум равен 253", 253, (long) brute.distance);
    TestUtils.check("tsm/brute: маршрут корректен", isValidTour(graph, brute, 11));
    TestUtils.checkArrayEquals("tsm/brute: маршрут совпадает с эталоном из задания",
        new int[] {1, 8, 5, 4, 10, 6, 3, 7, 2, 11, 9, 1}, brute.vertices);

    // ACO is a heuristic: the tour must be valid, no shorter than the optimum, and within
    // 15% of it.
    TsmResult ant = alg.solveTravelingSalesmanProblem(graph);
    TestUtils.check("tsm/ant: маршрут корректен", isValidTour(graph, ant, 11));
    TestUtils.check("tsm/ant: не короче оптимума", ant.distance >= 253.0);
    TestUtils.check("tsm/ant: близко к оптимуму (<= 291)", ant.distance <= 253.0 * 1.15);
    TestUtils.check("tsm/ant: маршрут начинается с вершины 1", ant.vertices[0] == 1);
    TestUtils.check("tsm/ant: каноничное направление обхода",
        ant.vertices[1] < ant.vertices[ant.vertices.length - 2]);

    TsmResult nn = alg.solveTsmNearestNeighbor(graph);
    TestUtils.check("tsm/nn: маршрут корректен", isValidTour(graph, nn, 11));
    TestUtils.check("tsm/nn: не короче оптимума", nn.distance >= 253.0);
    TestUtils.check("tsm/nn: маршрут начинается с вершины 1", nn.vertices[0] == 1);
    TestUtils.check("tsm/nn: каноничное направление обхода",
        nn.vertices[1] < nn.vertices[nn.vertices.length - 2]);

    // Open chain 1 -> 2 -> 3: no closed tour exists, all three solvers must fail.
    Graph chain = load("3\n0 1 0\n0 0 1\n0 0 0\n");
    TestUtils.checkThrows("tsm/ant: нет решения => ошибка", IllegalArgumentException.class,
        () -> alg.solveTravelingSalesmanProblem(chain));
    TestUtils.checkThrows("tsm/nn: нет решения => ошибка", IllegalArgumentException.class,
        () -> alg.solveTsmNearestNeighbor(chain));
    TestUtils.checkThrows("tsm/brute: нет решения => ошибка", IllegalArgumentException.class,
        () -> alg.solveTsmBruteForce(chain));

    // Directed cycle 1 -> 2 -> 3 -> 1 is the only possible tour. Normalization must NOT
    // reverse it: the reversed order [1, 3, 2, 1] would traverse non-existent arcs.
    Graph dirCycle = load("3\n0 5 0\n0 0 5\n5 0 0\n");
    TsmResult dirTsm = alg.solveTravelingSalesmanProblem(dirCycle);
    TestUtils.checkArrayEquals("tsm/ant: ориентированный маршрут не разворачивается",
        new int[] {1, 2, 3, 1}, dirTsm.vertices);
    TestUtils.checkEquals("tsm/ant: длина ориентированного цикла", 15, (long) dirTsm.distance);

    // Degenerate case: a single vertex.
    Graph single = load("1\n0\n");
    TsmResult one = alg.solveTravelingSalesmanProblem(single);
    TestUtils.checkEquals("tsm: одна вершина — длина 0", 0, (long) one.distance);
  }

  /**
   * Validates a TSP tour: length n+1, starts and ends at the same vertex, visits every
   * vertex exactly once, uses only existing edges, and the declared distance matches the
   * actual sum of weights.
   */
  private static boolean isValidTour(Graph graph, TsmResult result, int n) {
    int[] route = result.vertices;
    if (route.length != n + 1 || route[0] != route[n]) {
      return false;
    }
    boolean[] seen = new boolean[n + 1];
    double length = 0;
    for (int i = 0; i < n; i++) {
      if (route[i] < 1 || route[i] > n || seen[route[i]]) {
        return false;
      }
      seen[route[i]] = true;
      int weight = graph.getEdgeWeight(route[i], route[i + 1]);
      if (weight == 0) {
        return false;
      }
      length += weight;
    }
    return Math.abs(length - result.distance) < 1e-9;
  }
}
