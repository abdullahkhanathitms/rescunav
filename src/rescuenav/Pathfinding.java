package rescuenav;

/**
 * Implements Stack-Based Depth-First Search (DFS) following the exact
 * RescueNav proposal algorithm and flowchart (Figure 1, page 5).
 *
 * Neighbor check order: Up, Right, Down, Left (no diagonal movement).
 * Worst-case time complexity: O(R x C).
 * Total space complexity: O(R x C).
 */
public class Pathfinding {
    // Exact neighbor traversal order from proposal: Up, Right, Down, Left
    private static final int[][] DIRECTIONS = {
        {-1, 0}, // Up
        {0, 1},  // Right
        {1, 0},  // Down
        {0, -1}  // Left
    };
    private static final String[] DIRECTION_NAMES = {
        "Up", "Right", "Down", "Left"
    };

    private final Maze maze;
    private ArrayStack stack;
    private boolean[][] visited;
    private Cell currentCell;

    private int steps;
    private int backtracks;
    private boolean running;
    private boolean finished;
    private boolean pathFound;
    private String statusMessage;
    private String lastOperation;

    public Pathfinding(Maze maze) {
        this.maze = maze;
        this.stack = new ArrayStack();
        reset();
    }

    /**
     * Validates Start/Goal and initializes the stack and visited array for a new search.
     * Marks Start (S) visited and pushes it onto the stack.
     *
     * @return true if initialization succeeded, false if validation failed.
     */
    public boolean startSearch() {
        String validationError = maze.validateStartAndGoal();
        if (validationError != null) {
            this.running = false;
            this.finished = true;
            this.pathFound = false;
            this.statusMessage = validationError;
            this.lastOperation = "Validation Error";
            return false;
        }

        maze.resetSearchState();
        this.stack = new ArrayStack();
        this.visited = new boolean[maze.getRows()][maze.getCols()];
        this.steps = 0;
        this.backtracks = 0;
        this.running = true;
        this.finished = false;
        this.pathFound = false;

        Cell start = maze.getStartCell();
        visited[start.getRow()][start.getCol()] = true;
        start.setVisited(true);
        start.setOnCurrentPath(true);
        stack.push(start);

        this.currentCell = start;
        this.statusMessage = "Searching...";
        this.lastOperation = "PUSH " + start + " (Start)";
        return true;
    }

    /**
     * Executes a single iteration of the DFS flowchart loop for step-by-step animation.
     *
     * @return true if the search should continue, false if it has finished.
     */
    public boolean step() {
        if (!running || finished) {
            return false;
        }

        // 1. Check if stack is empty -> every reachable route tried, no path exists
        if (stack.isEmpty()) {
            running = false;
            finished = true;
            pathFound = false;
            currentCell = null;
            statusMessage = "No path exists";
            lastOperation = "STACK EMPTY -> No path exists";
            return false;
        }

        // 2. Peek at the current cell on top of the stack
        Cell cur = stack.peek();
        currentCell = cur;

        // 3. Check if current cell is the Survivor Goal (G)
        if (cur.equals(maze.getGoalCell())) {
            running = false;
            finished = true;
            pathFound = true;
            highlightFinalRoute();
            statusMessage = "Path Found";
            lastOperation = "PEEK " + cur + " -> Goal Reached!";
            return false;
        }

        // 4. Inspect neighbors in exact order: Up, Right, Down, Left
        for (int i = 0; i < DIRECTIONS.length; i++) {
            int nextRow = cur.getRow() + DIRECTIONS[i][0];
            int nextCol = cur.getCol() + DIRECTIONS[i][1];

            // Test grid boundaries first so we never read outside the grid
            if (maze.isValidPosition(nextRow, nextCol)) {
                Cell neighbor = maze.getCell(nextRow, nextCol);
                if (!neighbor.isWall() && !visited[nextRow][nextCol]) {
                    visited[nextRow][nextCol] = true;
                    neighbor.setVisited(true);
                    neighbor.setOnCurrentPath(true);

                    int prevCapacity = stack.getCapacity();
                    stack.push(neighbor);
                    steps++;
                    currentCell = neighbor;

                    if (stack.getCapacity() > prevCapacity) {
                        lastOperation = "RESIZE(" + prevCapacity + "->" + stack.getCapacity()
                                + ") & PUSH " + neighbor + " [" + DIRECTION_NAMES[i] + "]";
                    } else {
                        lastOperation = "PUSH " + neighbor + " [" + DIRECTION_NAMES[i] + "]";
                    }
                    return true;
                }
            }
        }

        // 5. No unvisited open neighbor exists -> dead end, pop stack to backtrack
        Cell popped = stack.pop();
        if (popped != null) {
            popped.setOnCurrentPath(false);
            popped.setBacktracked(true);
            backtracks++;
            currentCell = stack.peek();
            lastOperation = "POP " + popped + " (Backtrack)";
        }
        return true;
    }

    /**
     * Runs the complete DFS search synchronously without animation (useful for testing).
     */
    public boolean solveAll() {
        if (!startSearch()) {
            return false;
        }
        while (step()) {
            // Continue until Goal is found or stack becomes empty
        }
        return pathFound;
    }

    /**
     * Uses display() and getRouteCells() to extract and highlight the final route S -> G.
     */
    private void highlightFinalRoute() {
        // Invoke display() per proposal operation table (O(n) traversal)
        stack.display();
        Cell[] route = stack.getRouteCells();
        for (Cell cell : route) {
            cell.setOnFinalPath(true);
        }
    }

    /**
     * Clears the stack, visited flags, and search counters for a fresh run.
     */
    public void reset() {
        maze.resetSearchState();
        if (stack != null) {
            stack.clear();
        } else {
            stack = new ArrayStack();
        }
        visited = new boolean[maze.getRows()][maze.getCols()];
        currentCell = null;
        steps = 0;
        backtracks = 0;
        running = false;
        finished = false;
        pathFound = false;
        statusMessage = "Ready";
        lastOperation = "Stack empty";
    }

    public ArrayStack getStack() {
        return stack;
    }

    public Cell getCurrentCell() {
        return currentCell;
    }

    public int getSteps() {
        return steps;
    }

    public int getBacktracks() {
        return backtracks;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isPathFound() {
        return pathFound;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public String getLastOperation() {
        return lastOperation;
    }
}
