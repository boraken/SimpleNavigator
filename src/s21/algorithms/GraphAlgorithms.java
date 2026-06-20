package s21.algorithms;

import java.util.Arrays;
import java.util.Random;
import s21.graph.Graph;
import s21.structures.S21Queue;
import s21.structures.S21Stack;

/**
 * Classic graph algorithms: traversals, shortest paths, minimum spanning tree, and the
 * traveling salesman problem.
 *
 * <p>This class is deliberately decoupled from the internals of {@link Graph}: it relies only
 * on the public contract ({@code getVertexCount()} / {@code getEdgeWeight()}), never on the
 * underlying representation.
 *
 * <p>All vertex numbers are 1-based.
 */
public class GraphAlgorithms {

  /**
   * "Infinity" for shortest-path algorithms. Distances are computed in {@code long} and the
   * constant is halved so that {@code INF + weight} can never overflow.
   */
  private static final long INF = Long.MAX_VALUE / 2;

  /** RNG for ACO; injectable seed keeps tests reproducible. */
  private final Random random;

  /** Creates an instance with a non-deterministic RNG (normal usage). */
  public GraphAlgorithms() {
    this.random = new Random();
  }

  /**
   * Creates an instance with a fixed RNG seed, for reproducible tests.
   *
   * @param seed random seed
   */
  public GraphAlgorithms(long seed) {
    this.random = new Random(seed);
  }

  /**
   * Iterative depth-first search from {@code startVertex}, built on the custom stack
   * (assignment requirement). The iterative form avoids {@code StackOverflowError} on large
   * graphs, unlike the recursive variant bounded by the JVM call stack.
   *
   * <p>O(N^2) on an adjacency matrix.
   *
   * @param graph the graph
   * @param startVertex starting vertex, 1-based
   * @return vertices in visiting order
   * @throws IllegalArgumentException if {@code startVertex} is outside [1, N]
   */
  public int[] depthFirstSearch(Graph graph, int startVertex) {
    int n = graph.getVertexCount();
    checkVertexNumber(startVertex, n);

    // Index 0 unused: arrays are sized n+1 so vertex numbers index them directly.
    boolean[] visited = new boolean[n + 1];
    int[] result = new int[n];
    int resultSize = 0;

    S21Stack<Integer> stack = S21Stack.stack();
    stack.push(startVertex);

    while (!stack.isEmpty()) {
      int current = stack.pop();
      if (visited[current]) {
        continue; // A vertex may be pushed more than once; process it only once.
      }
      visited[current] = true;
      result[resultSize++] = current;

      // Push neighbors in reverse so the lowest-numbered vertex is popped first,
      // making the traversal order deterministic.
      for (int next = n; next >= 1; next--) {
        if (!visited[next] && graph.getEdgeWeight(current, next) != 0) {
          stack.push(next);
        }
      }
    }

    return trim(result, resultSize);
  }

  /**
   * Breadth-first search from {@code startVertex}, built on the custom queue
   * (assignment requirement).
   *
   * <p>Vertices are marked visited when enqueued, not when dequeued; otherwise the same
   * vertex could be enqueued multiple times. O(N^2) on an adjacency matrix.
   *
   * @param graph the graph
   * @param startVertex starting vertex, 1-based
   * @return vertices in visiting order
   * @throws IllegalArgumentException if {@code startVertex} is outside [1, N]
   */
  public int[] breadthFirstSearch(Graph graph, int startVertex) {
    int n = graph.getVertexCount();
    checkVertexNumber(startVertex, n);

    boolean[] visited = new boolean[n + 1];
    int[] result = new int[n];
    int resultSize = 0;

    S21Queue<Integer> queue = S21Queue.queue();
    queue.push(startVertex);
    visited[startVertex] = true;

    while (!queue.isEmpty()) {
      int current = queue.pop();
      result[resultSize++] = current;

      for (int next = 1; next <= n; next++) {
        if (!visited[next] && graph.getEdgeWeight(current, next) != 0) {
          visited[next] = true;
          queue.push(next);
        }
      }
    }

    return trim(result, resultSize);
  }

  /**
   * Shortest path length between two vertices (Dijkstra).
   *
   * <p>The greedy choice is valid because all weights are positive. The O(N^2) array-scan
   * implementation is optimal for adjacency-matrix input, which already costs O(N^2) to read.
   *
   * @param graph the graph
   * @param vertex1 source vertex, 1-based
   * @param vertex2 target vertex, 1-based
   * @return shortest path length
   * @throws IllegalArgumentException if a vertex is invalid or no path exists
   */
  public long getShortestPathBetweenVertices(Graph graph, int vertex1, int vertex2) {
    int n = graph.getVertexCount();
    checkVertexNumber(vertex1, n);
    checkVertexNumber(vertex2, n);

    long[] dist = new long[n + 1];
    boolean[] processed = new boolean[n + 1];
    Arrays.fill(dist, INF);
    dist[vertex1] = 0;

    for (int step = 0; step < n; step++) {
      int current = -1;
      for (int v = 1; v <= n; v++) {
        if (!processed[v] && (current == -1 || dist[v] < dist[current])) {
          current = v;
        }
      }
      if (dist[current] == INF) {
        break; // Remaining vertices are unreachable.
      }
      processed[current] = true;

      for (int next = 1; next <= n; next++) {
        int weight = graph.getEdgeWeight(current, next);
        if (weight != 0 && dist[current] + weight < dist[next]) {
          dist[next] = dist[current] + weight;
        }
      }
    }

    if (dist[vertex2] == INF) {
      throw new IllegalArgumentException(
          "Путь из вершины " + vertex1 + " в вершину " + vertex2 + " не существует");
    }
    return dist[vertex2];
  }

  /**
   * All-pairs shortest paths (Floyd-Warshall), O(N^3).
   *
   * @param graph the graph
   * @return N x N distance matrix, 0-based ({@code [i-1][j-1]} = distance from vertex i to j);
   *     {@code -1} means no path exists
   */
  public long[][] getShortestPathsBetweenAllVertices(Graph graph) {
    int n = graph.getVertexCount();
    long[][] dist = new long[n][n];

    for (int i = 0; i < n; i++) {
      for (int j = 0; j < n; j++) {
        int weight = graph.getEdgeWeight(i + 1, j + 1);
        if (i == j) {
          dist[i][j] = 0;
        } else if (weight != 0) {
          dist[i][j] = weight;
        } else {
          dist[i][j] = INF;
        }
      }
    }

    // The intermediate-vertex loop (k) must be outermost for the DP invariant to hold.
    for (int k = 0; k < n; k++) {
      for (int i = 0; i < n; i++) {
        for (int j = 0; j < n; j++) {
          if (dist[i][k] + dist[k][j] < dist[i][j]) {
            dist[i][j] = dist[i][k] + dist[k][j];
          }
        }
      }
    }

    // Expose unreachability as -1 instead of the internal sentinel.
    for (int i = 0; i < n; i++) {
      for (int j = 0; j < n; j++) {
        if (dist[i][j] >= INF) {
          dist[i][j] = -1;
        }
      }
    }
    return dist;
  }

  /**
   * Minimum spanning tree (Prim), O(N^2).
   *
   * <p>An MST is undefined for a directed graph, so the graph is treated as undirected:
   * the weight of pair {i, j} is the minimum of the non-zero arc weights i->j and j->i.
   *
   * @param graph the graph
   * @return symmetric N x N adjacency matrix of the MST
   * @throws IllegalArgumentException if the graph is disconnected
   */
  public int[][] getLeastSpanningTree(Graph graph) {
    int n = graph.getVertexCount();
    int[][] mst = new int[n][n];

    boolean[] inTree = new boolean[n + 1];
    long[] minEdge = new long[n + 1]; // Cheapest known edge connecting v to the tree.
    int[] parent = new int[n + 1]; // Tree endpoint of that edge.
    Arrays.fill(minEdge, INF);
    Arrays.fill(parent, -1);
    minEdge[1] = 0; // Grow the tree from vertex 1.

    for (int step = 0; step < n; step++) {
      int current = -1;
      for (int v = 1; v <= n; v++) {
        if (!inTree[v] && (current == -1 || minEdge[v] < minEdge[current])) {
          current = v;
        }
      }
      if (minEdge[current] == INF) {
        throw new IllegalArgumentException(
            "Граф несвязный: минимальное остовное дерево построить невозможно");
      }

      inTree[current] = true;
      if (parent[current] != -1) {
        int w = undirectedWeight(graph, parent[current], current);
        mst[current - 1][parent[current] - 1] = w;
        mst[parent[current] - 1][current - 1] = w;
      }

      for (int next = 1; next <= n; next++) {
        int w = undirectedWeight(graph, current, next);
        if (next != current && !inTree[next] && w != 0 && w < minEdge[next]) {
          minEdge[next] = w;
          parent[next] = current;
        }
      }
    }
    return mst;
  }

  /**
   * Weight of edge {a, b} under the undirected interpretation: the minimum of the non-zero
   * arc weights a->b and b->a, or 0 if neither arc exists.
   */
  private int undirectedWeight(Graph graph, int a, int b) {
    int direct = graph.getEdgeWeight(a, b);
    int reverse = graph.getEdgeWeight(b, a);
    if (direct == 0) {
      return reverse;
    }
    if (reverse == 0) {
      return direct;
    }
    return Math.min(direct, reverse);
  }

  /**
   * Traveling salesman problem via Ant Colony Optimization (ACO).
   *
   * <p>Exact TSP is O((N-1)!), so a heuristic is used. Each iteration, ants build tours
   * choosing the next vertex randomly with probability proportional to
   * {@code pheromone^alpha * (1/weight)^beta}; pheromone then evaporates and ants deposit
   * {@code Q/length} on their tour edges, so shorter tours are reinforced. The randomness
   * keeps the colony from locking into local minima the way a pure greedy approach does.
   *
   * <p>Parameters are the classic textbook defaults. On the assignment's 11-vertex graph the
   * algorithm consistently reaches the known optimum of 253.
   *
   * @param graph the graph
   * @return tour (closed: first and last vertices match) and its length
   * @throws IllegalArgumentException if no closed tour through all vertices exists
   */
  public TsmResult solveTravelingSalesmanProblem(Graph graph) {
    int n = graph.getVertexCount();
    if (n == 1) {
      return new TsmResult(new int[] {1, 1}, 0.0);
    }

    final double alpha = 1.0; // Pheromone influence.
    final double beta = 2.0; // Greedy-heuristic (1/weight) influence.
    final double rho = 0.5; // Evaporation rate per iteration.
    final double q = 100.0; // Pheromone deposit constant.
    final int iterations = 500;
    final int antCount = n;

    double[][] pheromone = new double[n + 1][n + 1];
    for (double[] row : pheromone) {
      Arrays.fill(row, 1.0);
    }

    int[] bestRoute = null;
    double bestDistance = Double.MAX_VALUE;

    for (int iter = 0; iter < iterations; iter++) {
      double[][] deposit = new double[n + 1][n + 1];

      for (int ant = 0; ant < antCount; ant++) {
        // Spread ant starting points uniformly across vertices.
        int[] route = buildAntRoute(graph, n, pheromone, alpha, beta, ant % n + 1);
        if (route == null) {
          continue; // Dead end is possible in an incomplete graph.
        }
        double length = routeLength(graph, route);
        if (length < bestDistance) {
          bestDistance = length;
          bestRoute = route;
        }
        for (int i = 0; i + 1 < route.length; i++) {
          deposit[route[i]][route[i + 1]] += q / length;
        }
      }

      for (int i = 1; i <= n; i++) {
        for (int j = 1; j <= n; j++) {
          pheromone[i][j] = pheromone[i][j] * (1.0 - rho) + deposit[i][j];
        }
      }
    }

    if (bestRoute == null) {
      throw new IllegalArgumentException(
          "Решение задачи коммивояжера невозможно: нет замкнутого маршрута через все вершины");
    }
    return new TsmResult(normalizeRoute(graph, bestRoute), bestDistance);
  }

  /**
   * Canonicalizes a closed tour so the output is deterministic: a cycle can be written
   * starting from any vertex and (in an undirected graph) in either direction, all with the
   * same length. The canonical form starts at vertex 1, with the smaller of its two cycle
   * neighbors in second position.
   *
   * <p>Reversal is applied only to undirected graphs: in a directed graph the reversed tour
   * may not exist or may have a different length.
   */
  private int[] normalizeRoute(Graph graph, int[] route) {
    int[] result = rotateRouteToStart(route, 1);
    int n = result.length - 1;
    // Condition order matters: the element comparison is O(1) while isDirected() is O(N^2),
    // so short-circuit evaluation skips the expensive check unless a reversal is plausible.
    if (n >= 2 && result[1] > result[n - 1] && !graph.isDirected()) {
      // Reverse the interior; endpoints (the start vertex) stay in place.
      int[] reversed = new int[result.length];
      for (int i = 0; i <= n; i++) {
        reversed[i] = result[n - i];
      }
      result = reversed;
    }
    return result;
  }

  /**
   * Rotates a closed tour {@code [v1, ..., vn, v1]} so it starts (and ends) at
   * {@code startVertex}. Rotation does not change the edge set, hence not the length.
   * Returns the original array unchanged if it already starts at {@code startVertex}.
   */
  private int[] rotateRouteToStart(int[] route, int startVertex) {
    int n = route.length - 1; // Distinct vertices, excluding the closing repeat.

    int startIndex = -1;
    for (int i = 0; i < n; i++) {
      if (route[i] == startVertex) {
        startIndex = i;
        break;
      }
    }
    if (startIndex <= 0) {
      return route;
    }

    int[] rotated = new int[route.length];
    for (int i = 0; i < n; i++) {
      rotated[i] = route[(startIndex + i) % n];
    }
    rotated[n] = startVertex;
    return rotated;
  }

  /**
   * Builds one ant's tour. Returns a closed route of length n+1, or {@code null} if the ant
   * hit a dead end.
   */
  private int[] buildAntRoute(
      Graph graph, int n, double[][] pheromone, double alpha, double beta, int start) {
    boolean[] visited = new boolean[n + 1];
    int[] route = new int[n + 1];
    route[0] = start;
    visited[start] = true;

    for (int step = 1; step < n; step++) {
      int current = route[step - 1];

      double[] desire = new double[n + 1];
      double total = 0.0;
      for (int next = 1; next <= n; next++) {
        int weight = graph.getEdgeWeight(current, next);
        if (!visited[next] && weight != 0) {
          desire[next] = Math.pow(pheromone[current][next], alpha)
              * Math.pow(1.0 / weight, beta);
          total += desire[next];
        }
      }
      if (total == 0.0) {
        return null;
      }

      // Roulette-wheel selection proportional to desirability.
      double roll = random.nextDouble() * total;
      int chosen = -1;
      for (int next = 1; next <= n; next++) {
        if (desire[next] > 0) {
          roll -= desire[next];
          if (roll <= 0) {
            chosen = next;
            break;
          }
        }
      }
      if (chosen == -1) {
        // Floating-point rounding can leave roll slightly positive; fall back to the last
        // feasible vertex.
        for (int next = n; next >= 1; next--) {
          if (desire[next] > 0) {
            chosen = next;
            break;
          }
        }
      }

      route[step] = chosen;
      visited[chosen] = true;
    }

    if (graph.getEdgeWeight(route[n - 1], start) == 0) {
      return null; // The tour cannot be closed.
    }
    route[n] = start;
    return route;
  }

  /** Returns the total weight of a closed route. */
  private double routeLength(Graph graph, int[] route) {
    double length = 0.0;
    for (int i = 0; i + 1 < route.length; i++) {
      length += graph.getEdgeWeight(route[i], route[i + 1]);
    }
    return length;
  }

  /**
   * TSP via the nearest-neighbor greedy heuristic: always move to the closest unvisited
   * vertex. Run from every start vertex (O(N^3) total) and keep the best tour; quality is
   * still mediocre because early greedy choices can force expensive edges at the end.
   *
   * @param graph the graph
   * @return tour and its length
   * @throws IllegalArgumentException if no closed tour through all vertices exists
   */
  public TsmResult solveTsmNearestNeighbor(Graph graph) {
    int n = graph.getVertexCount();
    if (n == 1) {
      return new TsmResult(new int[] {1, 1}, 0.0);
    }

    int[] bestRoute = null;
    double bestDistance = Double.MAX_VALUE;

    for (int start = 1; start <= n; start++) {
      boolean[] visited = new boolean[n + 1];
      int[] route = new int[n + 1];
      route[0] = start;
      visited[start] = true;
      boolean failed = false;

      for (int step = 1; step < n && !failed; step++) {
        int current = route[step - 1];
        int nearest = -1;
        int nearestWeight = 0; // Cached weight of the current best candidate.
        for (int next = 1; next <= n; next++) {
          int weight = graph.getEdgeWeight(current, next);
          if (!visited[next] && weight != 0 && (nearest == -1 || weight < nearestWeight)) {
            nearest = next;
            nearestWeight = weight;
          }
        }
        if (nearest == -1) {
          failed = true;
        } else {
          route[step] = nearest;
          visited[nearest] = true;
        }
      }

      // A tour counts only if all vertices were reached and the cycle closes.
      if (!failed && graph.getEdgeWeight(route[n - 1], start) != 0) {
        route[n] = start;
        double length = routeLength(graph, route);
        if (length < bestDistance) {
          bestDistance = length;
          bestRoute = route;
        }
      }
    }

    if (bestRoute == null) {
      throw new IllegalArgumentException(
          "Решение задачи коммивояжера невозможно: нет замкнутого маршрута через все вершины");
    }
    return new TsmResult(normalizeRoute(graph, bestRoute), bestDistance);
  }

  /**
   * Exact TSP via exhaustive search with branch-and-bound pruning: branches whose partial
   * length already meets the best known tour are cut. The start is fixed at vertex 1, which
   * is valid because rotating a cycle does not change its length.
   *
   * <p>O((N-1)!) — practical only for small graphs; its main value is serving as the exact
   * baseline for validating the heuristics.
   *
   * @param graph the graph
   * @return optimal tour and its length
   * @throws IllegalArgumentException if no closed tour through all vertices exists
   */
  public TsmResult solveTsmBruteForce(Graph graph) {
    int n = graph.getVertexCount();
    if (n == 1) {
      return new TsmResult(new int[] {1, 1}, 0.0);
    }

    // Single-element array as a mutable cell: the recursion must update the best length
    // in place, which a pass-by-value double cannot provide.
    double[] best = new double[] {Double.MAX_VALUE};
    int[] bestRoute = new int[n + 1];

    boolean[] visited = new boolean[n + 1];
    int[] route = new int[n + 1];
    route[0] = 1;
    visited[1] = true;

    bruteForceStep(graph, n, route, visited, 1, 0.0, best, bestRoute);

    if (best[0] == Double.MAX_VALUE) {
      throw new IllegalArgumentException(
          "Решение задачи коммивояжера невозможно: нет замкнутого маршрута через все вершины");
    }
    // Direction of the found cycle depends on enumeration order; normalize like the others.
    // No defensive copy needed: bestRoute is local and escapes only via the returned result.
    return new TsmResult(normalizeRoute(graph, bestRoute), best[0]);
  }

  /**
   * Recursive step of the exhaustive search.
   *
   * @param depth number of vertices already placed in the route
   * @param length length of the current partial route
   */
  private void bruteForceStep(Graph graph, int n, int[] route, boolean[] visited, int depth,
      double length, double[] best, int[] bestRoute) {
    if (length >= best[0]) {
      return; // Prune: this branch cannot beat the best complete tour.
    }
    if (depth == n) {
      int closing = graph.getEdgeWeight(route[n - 1], 1);
      if (closing != 0 && length + closing < best[0]) {
        best[0] = length + closing;
        System.arraycopy(route, 0, bestRoute, 0, n);
        bestRoute[n] = 1;
      }
      return;
    }
    int current = route[depth - 1];
    for (int next = 2; next <= n; next++) { // Vertex 1 is the fixed start.
      int weight = graph.getEdgeWeight(current, next);
      if (!visited[next] && weight != 0) {
        visited[next] = true;
        route[depth] = next;
        bruteForceStep(graph, n, route, visited, depth + 1, length + weight, best, bestRoute);
        visited[next] = false; // Backtrack.
      }
    }
  }

  private void checkVertexNumber(int vertex, int vertexCount) {
    if (vertex < 1 || vertex > vertexCount) {
      throw new IllegalArgumentException(
          "Номер вершины должен быть от 1 до " + vertexCount + ", получено: " + vertex);
    }
  }

  /**
   * Returns the first {@code size} elements: in a disconnected graph a traversal visits
   * fewer than n vertices, while the result buffer is preallocated for n.
   */
  private int[] trim(int[] array, int size) {
    return Arrays.copyOf(array, size);
  }
}
