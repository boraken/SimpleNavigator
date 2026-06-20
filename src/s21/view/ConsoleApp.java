package s21.view;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;
import s21.algorithms.GraphAlgorithms;
import s21.algorithms.TsmResult;
import s21.graph.Graph;

/**
 * Console application (assignment Parts 5 and 6).
 *
 * <p>Pure presentation layer: this class only reads input and formats output; all graph
 * logic lives in {@link Graph} and {@link GraphAlgorithms} and is reusable without the
 * console.
 */
public final class ConsoleApp {

  private final Scanner scanner = new Scanner(System.in);

  /** Currently loaded graph; {@code null} until menu item 1 succeeds. */
  private Graph graph = null;

  private final GraphAlgorithms algorithms = new GraphAlgorithms();

  /**
   * Application entry point.
   *
   * @param args unused
   */
  public static void main(String[] args) {
    new ConsoleApp().run();
  }

  /**
   * Main loop: menu, selection, action. Each iteration is wrapped in try/catch so a bad
   * file, a missing path, or an unloaded graph is reported as a message instead of
   * crashing the application.
   */
  private void run() {
    System.out.println("=== SimpleNavigator ===");
    boolean running = true;
    while (running) {
      printMenu();
      try {
        int choice = readInt("Ваш выбор: ");
        System.out.println();
        switch (choice) {
          case 1 -> loadGraph();
          case 2 -> runBfs();
          case 3 -> runDfs();
          case 4 -> runDijkstra();
          case 5 -> runFloydWarshall();
          case 6 -> runSpanningTree();
          case 7 -> runTsm();
          case 8 -> runTsmResearch();
          case 9 -> exportDot();
          case 0 -> running = false;
          default -> System.out.println("Нет такого пункта меню.");
        }
      } catch (NoSuchElementException e) {
        // Input stream closed (Ctrl+D / piped input exhausted): exit cleanly, not an error.
        System.out.println();
        System.out.println("Ввод завершён.");
        running = false;
      } catch (IOException e) {
        System.out.println("Ошибка работы с файлом: " + e.getMessage());
      } catch (IllegalArgumentException | IllegalStateException e) {
        System.out.println("Ошибка: " + e.getMessage());
      }
      System.out.println();
    }
    System.out.println("До свидания!");
  }

  private void printMenu() {
    System.out.println("--------------------------------------------------");
    System.out.println("1 - Загрузить граф из файла (матрица смежности)");
    System.out.println("2 - Обход графа в ширину (BFS)");
    System.out.println("3 - Обход графа в глубину (DFS)");
    System.out.println("4 - Кратчайший путь между двумя вершинами (Дейкстра)");
    System.out.println("5 - Кратчайшие пути между всеми парами вершин (Флойд-Уоршелл)");
    System.out.println("6 - Минимальное остовное дерево (Прим)");
    System.out.println("7 - Задача коммивояжера (муравьиный алгоритм)");
    System.out.println("8 - Сравнение алгоритмов решения задачи коммивояжера");
    System.out.println("9 - Экспортировать граф в файл .dot");
    System.out.println("0 - Выход");
  }

  private void loadGraph() throws IOException {
    System.out.print("Введите путь к файлу: ");
    String filename = scanner.nextLine().trim();
    Graph newGraph = new Graph();
    newGraph.loadGraphFromFile(filename);
    graph = newGraph; // Replace the current graph only after a successful load.
    System.out.println("Граф загружен: " + graph.getVertexCount() + " вершин, "
        + (graph.isDirected() ? "ориентированный" : "неориентированный") + ", "
        + (graph.isWeighted() ? "взвешенный" : "невзвешенный") + ".");
  }

  private void runBfs() {
    requireGraph();
    int start = readInt("Стартовая вершина: ");
    int[] order = algorithms.breadthFirstSearch(graph, start);
    System.out.println("Порядок обхода (BFS): " + joinPath(order));
  }

  private void runDfs() {
    requireGraph();
    int start = readInt("Стартовая вершина: ");
    int[] order = algorithms.depthFirstSearch(graph, start);
    System.out.println("Порядок обхода (DFS): " + joinPath(order));
  }

  private void runDijkstra() {
    requireGraph();
    int v1 = readInt("Первая вершина: ");
    int v2 = readInt("Вторая вершина: ");
    long distance = algorithms.getShortestPathBetweenVertices(graph, v1, v2);
    System.out.println(
        "Кратчайшее расстояние между " + v1 + " и " + v2 + ": " + distance);
  }

  private void runFloydWarshall() {
    requireGraph();
    long[][] matrix = algorithms.getShortestPathsBetweenAllVertices(graph);
    System.out.println("Матрица кратчайших расстояний (-1 = пути нет):");
    printMatrix(matrix);
  }

  private void runSpanningTree() {
    requireGraph();
    int[][] mst = algorithms.getLeastSpanningTree(graph);
    long total = 0;
    // Sum the strict upper triangle: the matrix is symmetric, so each edge is stored twice.
    for (int i = 0; i < mst.length; i++) {
      for (int j = i + 1; j < mst.length; j++) {
        total += mst[i][j];
      }
    }
    System.out.println("Матрица смежности минимального остовного дерева:");
    printMatrix(toLongMatrix(mst));
    System.out.println("Суммарный вес дерева: " + total);
  }

  private void runTsm() {
    requireGraph();
    TsmResult result = algorithms.solveTravelingSalesmanProblem(graph);
    System.out.println("Маршрут: " + joinPath(result.vertices));
    System.out.println("Длина маршрута: " + result.distance);
  }

  /** Menu item 8 (Part 6): timing comparison of the three TSP algorithms. */
  private void runTsmResearch() {
    requireGraph();
    int repeats = readInt("Сколько раз решить задачу каждым алгоритмом (N): ");
    if (repeats <= 0) {
      System.out.println("N должно быть положительным.");
      return;
    }

    System.out.println("Запускаю исследование, подождите...");
    long antTime = measure(repeats, () -> algorithms.solveTravelingSalesmanProblem(graph));
    long nnTime = measure(repeats, () -> algorithms.solveTsmNearestNeighbor(graph));
    long bruteTime = measure(repeats, () -> algorithms.solveTsmBruteForce(graph));

    System.out.println("Результаты для N = " + repeats + ":");
    System.out.printf("  Муравьиный алгоритм:  %d мс%n", antTime);
    System.out.printf("  Ближайший сосед:      %d мс%n", nnTime);
    System.out.printf("  Полный перебор:       %d мс%n", bruteTime);
  }

  private void exportDot() throws IOException {
    requireGraph();
    System.out.print("Введите имя файла для экспорта (например, graph.dot): ");
    String filename = scanner.nextLine().trim();
    graph.exportGraphToDot(filename);
    System.out.println("Граф сохранён в " + filename);
  }

  /**
   * Returns the total wall-clock time of {@code repeats} runs, in milliseconds.
   * Uses {@code System.nanoTime()} — the monotonic clock appropriate for measuring
   * durations, unlike {@code currentTimeMillis()} which can jump on clock sync.
   */
  private long measure(int repeats, Runnable task) {
    long start = System.nanoTime();
    for (int i = 0; i < repeats; i++) {
      task.run();
    }
    return (System.nanoTime() - start) / 1_000_000;
  }

  private void requireGraph() {
    if (graph == null) {
      throw new IllegalStateException("Сначала загрузите граф (пункт меню 1)");
    }
  }

  /**
   * Reads an integer from the console, re-prompting on invalid input.
   * Uses {@code nextLine()} + {@code parseInt} instead of {@code nextInt()} to avoid
   * leaving a trailing newline in the scanner buffer.
   */
  private int readInt(String prompt) {
    while (true) {
      System.out.print(prompt);
      String line = scanner.nextLine().trim();
      try {
        return Integer.parseInt(line);
      } catch (NumberFormatException e) {
        System.out.println("Введите целое число.");
      }
    }
  }

  /** Formats a vertex path as {@code "1 -> 8 -> 5"}. */
  private String joinPath(int[] vertices) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < vertices.length; i++) {
      if (i > 0) {
        sb.append(" -> ");
      }
      sb.append(vertices[i]);
    }
    return sb.toString();
  }

  /** Prints a matrix with right-aligned, equal-width columns. */
  private void printMatrix(long[][] matrix) {
    int width = 1;
    for (long[] row : matrix) {
      for (long value : row) {
        width = Math.max(width, String.valueOf(value).length());
      }
    }
    for (long[] row : matrix) {
      StringBuilder sb = new StringBuilder();
      for (long value : row) {
        sb.append(String.format("%" + (width + 1) + "d", value));
      }
      System.out.println(sb);
    }
  }

  /** Widens an {@code int} matrix to {@code long} so both matrices share one printer. */
  private long[][] toLongMatrix(int[][] matrix) {
    long[][] result = new long[matrix.length][matrix.length];
    for (int i = 0; i < matrix.length; i++) {
      for (int j = 0; j < matrix.length; j++) {
        result[i][j] = matrix[i][j];
      }
    }
    return result;
  }
}
