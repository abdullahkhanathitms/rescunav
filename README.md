# RescueNav

A Stack-Based Pathfinding and Backtracking System for Disaster-Zone Rescue Robots (Java Swing + Custom Dynamic Array Stack).

## Project Structure

- `src/rescuenav/Main.java` — Launches the Swing application on the Event Dispatch Thread.
- `src/rescuenav/Cell.java` — Represents a single cell in the 2D grid (coordinates, wall state, and search visualization flags).
- `src/rescuenav/ArrayStack.java` — Custom Dynamic Array Stack (`push`, `pop`, `peek`, `isEmpty`, `size`, `resize`, `display`).
- `src/rescuenav/Maze.java` — Manages the 2D grid (up to 30 x 30), random maze generation (`java.util.Random`), wall editing, and Start/Goal validation.
- `src/rescuenav/Pathfinding.java` — Stack-based Depth-First Search (DFS) checking neighbors in order: Up, Right, Down, Left.
- `src/rescuenav/TactileButton.java` — Custom 3D keycap-styled Swing button.
- `src/rescuenav/MazePanel.java` — Interactive 2D maze grid canvas with click/drag editing and step-by-step visualization.
- `src/rescuenav/StackPanel.java` — Live LIFO stack visualization showing `TOP`, array capacity, resizes, and operations.
- `src/rescuenav/RescueNavGUI.java` — Main Swing dashboard window, controls, telemetry panel, and animation timer.
- `test/RescueNavTest.java` — Unit and integration verification suite.
- `screenshots/` — Captured application screenshots for the report Appendix.

## How to Compile and Run

From the `RescueNav` folder:

```bat
compile.bat
run.bat
```

Or manually using `javac` and `java`:

```bat
mkdir bin
javac -d bin src\rescuenav\*.java
java -cp bin rescuenav.Main
```

To run the verification tests:

```bat
javac -cp bin -d bin test\RescueNavTest.java
java -cp bin RescueNavTest
```
