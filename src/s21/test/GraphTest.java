package s21.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import s21.graph.Graph;

/**
 * Tests for {@link Graph}: loading (including malformed input), data access, property
 * detection, and DOT export.
 *
 * <p>Test files are created in the OS temp directory and removed on JVM exit, so test runs
 * leave no artifacts in the project tree.
 */
public final class GraphTest {

  private GraphTest() {}

  /** Runs all tests in this suite. */
  public static void run() {
    System.out.println("[GraphTest]");
    try {
      testLoadValid();
      testLoadErrors();
      testNotLoadedState();
      testExportUndirected();
      testExportDirected();
    } catch (IOException e) {
      TestUtils.check("GraphTest: ошибка ввода-вывода: " + e.getMessage(), false);
    }
  }

  private static String tempFile(String content) throws IOException {
    Path path = Files.createTempFile("s21_graph_test", ".txt");
    Files.writeString(path, content);
    path.toFile().deleteOnExit();
    return path.toString();
  }

  private static void testLoadValid() throws IOException {
    // Weighted undirected graph, 4 vertices.
    String file = tempFile("4\n0 5 0 9\n5 0 2 0\n0 2 0 7\n9 0 7 0\n");
    Graph graph = new Graph();
    graph.loadGraphFromFile(file);

    TestUtils.checkEquals("graph: число вершин", 4, graph.getVertexCount());
    TestUtils.checkEquals("graph: вес ребра 1-2", 5, graph.getEdgeWeight(1, 2));
    TestUtils.checkEquals("graph: вес ребра 4-1", 9, graph.getEdgeWeight(4, 1));
    TestUtils.checkEquals("graph: отсутствующее ребро 1-3", 0, graph.getEdgeWeight(1, 3));
    TestUtils.check("graph: симметричная матрица => неориентированный", !graph.isDirected());
    TestUtils.check("graph: веса != 1 => взвешенный", graph.isWeighted());

    TestUtils.checkThrows("graph: вершина 0 недопустима", IllegalArgumentException.class,
        () -> graph.getEdgeWeight(0, 1));
    TestUtils.checkThrows("graph: вершина 5 недопустима", IllegalArgumentException.class,
        () -> graph.getEdgeWeight(1, 5));

    // Unweighted directed graph (asymmetric 0/1 matrix).
    String file2 = tempFile("3\n0 1 0\n0 0 1\n0 0 0\n");
    Graph directed = new Graph();
    directed.loadGraphFromFile(file2);
    TestUtils.check("graph: несимметричная матрица => ориентированный", directed.isDirected());
    TestUtils.check("graph: только 0 и 1 => невзвешенный", !directed.isWeighted());

    // Reloading into the same object replaces the graph.
    directed.loadGraphFromFile(file);
    TestUtils.checkEquals("graph: повторная загрузка", 4, directed.getVertexCount());
  }

  private static void testLoadErrors() throws IOException {
    Graph graph = new Graph();

    TestUtils.checkThrows("graph: нет такого файла", IOException.class, () -> {
      try {
        graph.loadGraphFromFile("/nonexistent/path/file.txt");
      } catch (IOException e) {
        // Runnable cannot throw checked exceptions; checkThrows unwraps this wrapper.
        throw new RuntimeException(e);
      }
    });

    // Each malformed file must produce IllegalArgumentException.
    String[] badContents = {
      "", // empty file
      "0\n", // zero vertices
      "-2\n", // negative vertex count
      "2\n0 1\n1 0\n9\n", // extra numbers
      "3\n0 1\n1 0\n", // fewer numbers than 3x3
      "2\n0 abc\n1 0\n", // not a number
      "2\n0 -5\n-5 0\n", // negative weight
      "9999999999\n0\n", // absurdly large vertex count
    };
    for (String content : badContents) {
      String file = tempFile(content);
      TestUtils.checkThrows("graph: битый файл '" + content.replace("\n", "\\n") + "'",
          IllegalArgumentException.class, () -> {
            try {
              graph.loadGraphFromFile(file);
            } catch (IOException e) {
              throw new RuntimeException(e);
            }
          });
    }
  }

  private static void testNotLoadedState() {
    // Every accessor must throw IllegalStateException before a graph is loaded.
    Graph empty = new Graph();
    TestUtils.checkEquals("graph: вершин до загрузки 0", 0, empty.getVertexCount());
    TestUtils.checkThrows("graph: getEdgeWeight до загрузки", IllegalStateException.class,
        () -> empty.getEdgeWeight(1, 1));
    TestUtils.checkThrows("graph: isDirected до загрузки", IllegalStateException.class,
        empty::isDirected);
    TestUtils.checkThrows("graph: export до загрузки", IllegalStateException.class, () -> {
      try {
        empty.exportGraphToDot("never.dot");
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    });
  }

  private static void testExportUndirected() throws IOException {
    String file = tempFile("3\n0 2 0\n2 0 3\n0 3 0\n");
    Graph graph = new Graph();
    graph.loadGraphFromFile(file);

    Path out = Files.createTempFile("s21_graph_export", ".dot");
    out.toFile().deleteOnExit();
    graph.exportGraphToDot(out.toString());
    String dot = Files.readString(out);

    TestUtils.check("dot: неориентированный начинается с 'graph'", dot.startsWith("graph"));
    TestUtils.check("dot: перечислены вершины", dot.contains("v1;") && dot.contains("v3;"));
    TestUtils.check("dot: ребро через --", dot.contains("v1 -- v2"));
    TestUtils.check("dot: вес ребра в label",
        dot.contains("[label=2]") && dot.contains("[label=3]"));
    TestUtils.check("dot: ребро не дублируется", !dot.contains("v2 -- v1"));
    TestUtils.check("dot: есть закрывающая скобка", dot.trim().endsWith("}"));
  }

  private static void testExportDirected() throws IOException {
    String file = tempFile("2\n0 1\n0 0\n");
    Graph graph = new Graph();
    graph.loadGraphFromFile(file);

    Path out = Files.createTempFile("s21_graph_export_dir", ".dot");
    out.toFile().deleteOnExit();
    graph.exportGraphToDot(out.toString());
    String dot = Files.readString(out);

    TestUtils.check("dot: ориентированный начинается с 'digraph'", dot.startsWith("digraph"));
    TestUtils.check("dot: дуга через ->", dot.contains("v1 -> v2"));
    TestUtils.check("dot: невзвешенный без label", !dot.contains("label"));
  }
}
