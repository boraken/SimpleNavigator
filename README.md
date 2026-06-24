# SimpleNavigator

Java library for graph algorithms with a console front end: BFS/DFS traversals,
shortest paths (Dijkstra, Floyd-Warshall), minimum spanning tree (Prim), and the
traveling salesman problem (Ant Colony Optimization, plus nearest-neighbor and
branch-and-bound brute force for comparison).

## Contents

- [Requirements](#requirements)
- [Build & Run](#build--run)
- [Input Format](#input-format)
- [Project Layout](#project-layout)
- [Algorithms](#algorithms)
- [Testing](#testing)
- [License](#license)

## Requirements

- JDK 17+ (verified on JDK 21)
- GNU Make

No external dependencies: the project builds with a bare JDK, including tests.

## Build & Run

```bash
make all                    # build all libraries and the application
make test                   # build and run the unit test suite
make run                    # launch the console application
make clean                  # remove build/
make s21_graph              # build only s21_graph.jar
make s21_graph_algorithms   # build only s21_graph_algorithms.jar
```

Artifacts land in `build/`: `s21_structures.jar`, `s21_graph.jar`,
`s21_graph_algorithms.jar`, and the executable `SimpleNavigator.jar`
(`java -jar build/SimpleNavigator.jar`).

Non-standard toolchain paths can be passed as variables:
`make all JAVAC=/path/to/javac JAR=/path/to/jar`.

> **Note:** the interactive console menu and its messages are in Russian
> (a curriculum requirement); the public Java API, identifiers, and this README
> are in English.

## Input Format

A graph is a text file with an adjacency matrix: the first token is the vertex
count `N`, followed by `N×N` non-negative integers (`0` = no edge, `W` = edge of
weight `W`). Sample graphs live in `materials/`; `materials/graph_11.txt` is the
assignment's 11-vertex graph with a known TSP optimum of 253.

```
4
0 2 10 0
2 0 3  0
10 3 0 4
0 0 4  0
```

Graph properties are inferred from the matrix: symmetric → undirected, values
beyond `{0, 1}` → weighted. Vertices are 1-based throughout the public API.
`exportGraphToDot` writes the graph in Graphviz DOT format
(`dot -Tpng graph.dot -o graph.png` to render).

## Project Layout

```
src/s21/
├── structures/   # s21_structures: hand-rolled Stack and Queue (assignment requirement)
├── graph/        # s21_graph: Graph — storage, file I/O, DOT export
├── algorithms/   # s21_graph_algorithms: GraphAlgorithms, TsmResult
├── view/         # ConsoleApp — menu-driven CLI
└── test/         # test suite + minimal assertion framework (TestUtils)
```

Layering is strict: `GraphAlgorithms` depends only on the public contract of
`Graph` (`getVertexCount` / `getEdgeWeight`), never on its internals; `ConsoleApp`
contains no graph logic. The custom `Stack`/`Queue` are mandated by the
assignment, as is the `TsmResult` shape (public mutable fields).

## Algorithms

| Method | Algorithm | Complexity | Notes |
|---|---|---|---|
| `depthFirstSearch` | iterative DFS on custom stack | O(N²) | deterministic order: ties go to the lower vertex |
| `breadthFirstSearch` | BFS on custom queue | O(N²) | |
| `getShortestPathBetweenVertices` | Dijkstra | O(N²) | optimal for adjacency-matrix input |
| `getShortestPathsBetweenAllVertices` | Floyd-Warshall | O(N³) | `-1` marks unreachable pairs |
| `getLeastSpanningTree` | Prim | O(N²) | directed graphs treated as undirected (min of opposing arcs) |
| `solveTravelingSalesmanProblem` | Ant Colony Optimization | heuristic | α=1, β=2, ρ=0.5, Q=100, 500 iterations |
| `solveTsmNearestNeighbor` | greedy, best of N starts | O(N³) | fast, mediocre quality |
| `solveTsmBruteForce` | exhaustive + pruning | O((N−1)!) | exact; baseline for the heuristics |

TSP tours are normalized to a canonical form (start at vertex 1, direction via
the smaller neighbor; no reversal for directed graphs), so all three solvers
emit the assignment's reference tour `1-8-5-4-10-6-3-7-2-11-9-1` on the
11-vertex graph. Errors (no path, disconnected graph, no closed tour) are
reported via `IllegalArgumentException`; file problems via `IOException`.

Menu item 8 benchmarks the three TSP solvers over a user-chosen number of runs
(`System.nanoTime`-based timing).

## Testing

`make test` runs the suite; the process exits non-zero on any failure, so the
target is CI-friendly. Tests cover the data structures (LIFO/FIFO contracts,
empty-structure exceptions, post-drain reuse), `Graph` (loading, eight classes
of malformed input, property detection, DOT export), and every algorithm against
hand-computed references, cross-validation (Floyd-Warshall vs Dijkstra), and the
known optimum of the 11-vertex graph. ACO is seeded (`new GraphAlgorithms(42L)`)
for reproducibility. JUnit is intentionally not used to keep the build
dependency-free; `TestUtils` provides the minimal assertion set.

## License

Educational project (School 21 curriculum). No license granted for external
use — see [LICENSE](LICENSE) for the full terms.
