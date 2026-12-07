# NEXUS — Network Connectivity & Shortest Path Optimization System

**Individual Open Ended Lab Project**  
Student: Saifullah Ashique | Roll No: 25CSE27  
Department: Computer Systems Engineering | Batch: 25CSE  
QUEST, Nawabshah | Instructor: Professor Dr. Irfana Memon

## Requirements
- JDK 17 or later (JDK 21 recommended)
- Windows: double-click `run.bat`, or run the commands below.
- VS Code / IntelliJ IDEA can open the folder directly.

## Run
From this project folder:

```powershell
javac -encoding UTF-8 -d out src/Main.java
java -cp out Main
```

Or double-click `run.bat` on Windows. The first launch compiles the source automatically.

## Included modules
1. Dashboard with node/edge counts, network status and a live topology panel.
2. Graph Manager: add/remove nodes, add/remove weighted undirected connections.
3. Algorithms: BFS, DFS, Dijkstra shortest path and connectivity components.
4. Failure Simulation: disable an edge, check network connectivity, find an alternative path between the failed edge endpoints, and restore the edge.
5. Performance Lab: run actual local measurements for BFS, DFS and Dijkstra using both adjacency-list and adjacency-matrix representations on generated sparse and dense networks.
6. CSV persistence: load `data/network.csv` at startup and save edits using the dashboard Save action.

## DSA implementation notes
- Adjacency list: manually maintained using graph nodes and edge lists.
- Adjacency matrix: separately constructed for the performance comparison.
- BFS: manually implemented with a custom linked FIFO queue (`CustomQueue`).
- DFS: manually implemented with a custom linked LIFO stack (`CustomStack`).
- Dijkstra: manually implemented using a custom binary min-heap (`MinHeap`).
- Connectivity: BFS-based connected-component discovery.
- All edge weights must be non-negative. The graph is undirected.

## Complexity
Let V be the number of vertices and E the number of active edges.

| Operation | Adjacency-list implementation | Adjacency-matrix implementation |
|---|---:|---:|
| Storage | O(V + E) | O(V²) |
| BFS | O(V + E) | O(V²) |
| DFS | O(V + E) | O(V²) |
| Dijkstra | O((V + E) log V), binary min-heap | O(V²), array-based selection |
| Add/remove node | Depends on rebuilding/removing incident edges | O(V²) for a resized matrix (not used for live editing) |

The Performance Lab reports measured times from the current machine and JVM. Measurements are experimental and may vary by device, background load, graph density and JVM warm-up. Use the measured output in the report; do not copy invented timing values.

## Data format
`data/network.csv` stores `NODE` records and `EDGE` records. The application reads the file on startup and writes it when Save Network is selected. Keep a backup before manually editing the CSV.

## Suggested first run
1. Launch `run.bat`.
2. Open Graph Manager and confirm the six sample cities are listed.
3. Run BFS and DFS from Nawabshah.
4. Run Dijkstra from Nawabshah to Karachi.
5. Open Failure Simulation, disable a selected road, and inspect the alternative path report.
6. Restore the road.
7. Open Performance Lab and run the benchmark suite.
8. Add a test node/road, save, close, and reopen to verify CSV persistence.

## UI theme fix and compatibility
- All sidebar and action buttons use an explicit Swing BasicButtonUI with opaque dark/colored backgrounds and explicit foreground colors. This prevents the Windows system Look & Feel from rendering white button surfaces with white text.
- Navigation buttons use a dark navy surface and light text; action buttons use high-contrast accent backgrounds and white text.
- JDK 17+ is required. The Windows launcher compiles the current source before starting the app.

## Notes
- This is an academic graph simulation, not a live navigation service.
- The sample city weights are illustrative distances, not verified road distances.
- No login credentials or private user information are embedded in the project.

## Windows UI patch 1.2
- Combo boxes now use a custom dark Swing UI with light text, a dark dropdown list and a visible arrow button.
- Failure Simulation connection selector is compact and remains at the top of its panel.
- Removed unsupported decorative glyphs that could appear as square boxes on some Windows fonts.
- See `docs/PATCH_NOTES_1.2.md`.

## Windows UI patch 1.3
- ComboBox selected-value area now uses a custom dark editor component with light text; popup entries also use dark styling.
- The Failure Simulation selector is labelled to make clear it can be used to simulate or restore a connection.
- Simulated link failures are temporary and reset when the app restarts; CSV save/load preserves the network topology as active.
- See `docs/PATCH_NOTES_1.3.md`.
