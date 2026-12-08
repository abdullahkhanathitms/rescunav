import rescuenav.ArrayStack;
import rescuenav.Cell;
import rescuenav.Maze;
import rescuenav.Pathfinding;

/**
 * Comprehensive verification suite for RescueNav core data structures,
 * validation rules, stack-based DFS algorithm, backtracking, and reset logic.
 */
public class RescueNavTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void assertTrue(boolean condition, String name) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.err.println("[FAIL] " + name);
        }
    }

    private static void assertEquals(Object expected, Object actual, String name) {
        boolean eq = (expected == null && actual == null) || (expected != null && expected.equals(actual));
        if (eq) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.err.println("[FAIL] " + name + " | expected=" + expected + " actual=" + actual);
        }
    }

    public static void main(String[] args) {
        testStackOperationsAndResize();
        testMazeValidationAndEditing();
        testNeighborPriorityOrder();
        testSolvableMazeWithBacktracking();
        testUnsolvableMaze();
        testResetFunctionality();
        testMaxGridSize30x30();

        System.out.println("\nSummary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testStackOperationsAndResize() {
        ArrayStack stack = new ArrayStack();
        assertTrue(stack.isEmpty(), "New stack is empty");
        assertEquals(0, stack.size(), "New stack size is 0");
        assertEquals(10, stack.getCapacity(), "Initial capacity is 10");
        assertEquals(null, stack.peek(), "Peek on empty stack returns null safely");
        assertEquals(null, stack.pop(), "Pop on empty stack returns null safely");

        for (int i = 0; i < 25; i++) {
            stack.push(new Cell(i, i));
        }
        assertEquals(25, stack.size(), "Size is 25 after 25 pushes");
        assertEquals(40, stack.getCapacity(), "Capacity doubled 10 -> 20 -> 40");
        assertEquals(2, stack.getResizeCount(), "Resize occurred twice");
        assertEquals(new Cell(24, 24), stack.peek(), "Peek returns last pushed cell");
        assertTrue(stack.display().startsWith("TOP -> (24, 24)"), "display() traverses from top to bottom");

        Cell popped = stack.pop();
        assertEquals(new Cell(24, 24), popped, "Pop returns top element (LIFO)");
        assertEquals(24, stack.size(), "Size decremented after pop");
    }

    private static void testMazeValidationAndEditing() {
        Maze maze = new Maze(6, 6);

        boolean threwLow = false;
        try {
            maze.configureDimensions(2, 6);
        } catch (IllegalArgumentException e) {
            threwLow = true;
        }
        assertTrue(threwLow, "Rejects dimensions smaller than 3");

        boolean threwHigh = false;
        try {
            maze.configureDimensions(31, 10);
        } catch (IllegalArgumentException e) {
            threwHigh = true;
        }
        assertTrue(threwHigh, "Rejects dimensions larger than 30");

        maze.generateRandomMaze(0.35);
        assertTrue(!maze.getStartCell().isWall(), "Random maze keeps Start open");
        assertTrue(!maze.getGoalCell().isWall(), "Random maze keeps Goal open");

        // Reset walls for deterministic editing checks
        maze.configureDimensions(6, 6);
        assertTrue(maze.toggleWall(0, 0) != null, "Prevents turning Start into a wall");
        assertTrue(maze.toggleWall(5, 5) != null, "Prevents turning Goal into a wall");
        assertEquals(null, maze.toggleWall(2, 2), "Allows toggling open cell to wall");
        assertTrue(maze.getCell(2, 2).isWall(), "Cell (2,2) is now a wall");

        assertTrue(maze.setStart(2, 2) != null, "Prevents placing Start on a wall");
        assertTrue(maze.setGoal(2, 2) != null, "Prevents placing Goal on a wall");
        assertTrue(maze.setStart(5, 5) != null, "Prevents Start and Goal occupying same cell");
        assertTrue(maze.setGoal(0, 0) != null, "Prevents Goal and Start occupying same cell");
        assertEquals(null, maze.setStart(1, 0), "Allows valid Start placement");
        assertEquals(null, maze.setGoal(4, 5), "Allows valid Goal placement");
    }

    private static void testNeighborPriorityOrder() {
        Maze maze = new Maze(3, 3);
        maze.setStart(1, 1);
        maze.setGoal(0, 1); // Directly Up from Start
        Pathfinding pf = new Pathfinding(maze);
        assertTrue(pf.solveAll(), "Finds Goal immediately when Up neighbor is Goal");
        assertEquals(1, pf.getSteps(), "Checks Up neighbor first (1 step)");
        assertEquals(0, pf.getBacktracks(), "Zero backtracks needed");
    }

    private static void testSolvableMazeWithBacktracking() {
        Maze maze = new Maze(5, 5);
        maze.setStart(2, 0);
        maze.setGoal(4, 4);
        // Force an initial dead-end branch going Up -> Right before backtracking Down
        maze.setWall(0, 1, true);
        maze.setWall(1, 1, true);
        maze.setWall(2, 1, true);
        maze.setWall(3, 1, true);

        Pathfinding pf = new Pathfinding(maze);
        boolean found = pf.solveAll();
        assertTrue(found, "Finds path around barrier after exploring dead-end");
        assertEquals("Path Found", pf.getStatusMessage(), "Reports Path Found");
        assertTrue(pf.getBacktracks() > 0, "Backtracked from dead ends (backtracks=" + pf.getBacktracks() + ")");

        Cell[] route = pf.getStack().getRouteCells();
        assertEquals(maze.getStartCell(), route[0], "Final route starts at Start (S)");
        assertEquals(maze.getGoalCell(), route[route.length - 1], "Final route ends at Goal (G)");
        for (int i = 0; i < route.length; i++) {
            assertTrue(!route[i].isWall(), "Route never enters a wall at step " + i);
            assertTrue(route[i].isOnFinalPath(), "Route cell marked onFinalPath at step " + i);
            if (i > 0) {
                int dr = Math.abs(route[i].getRow() - route[i - 1].getRow());
                int dc = Math.abs(route[i].getCol() - route[i - 1].getCol());
                assertEquals(1, dr + dc, "Only orthogonal moves (no diagonals) at step " + i);
            }
        }
    }

    private static void testUnsolvableMaze() {
        Maze maze = new Maze(5, 5);
        maze.setStart(0, 0);
        maze.setGoal(4, 4);
        // Complete horizontal wall barrier separating Start and Goal
        for (int c = 0; c < 5; c++) {
            maze.setWall(2, c, true);
        }

        Pathfinding pf = new Pathfinding(maze);
        boolean found = pf.solveAll();
        assertTrue(!found, "Unsolvable maze returns false");
        assertEquals("No path exists", pf.getStatusMessage(), "Displays 'No path exists'");
        assertTrue(pf.getStack().isEmpty(), "Stack is empty when no path exists");
        assertTrue(pf.getBacktracks() > 0, "Explored reachable region and backtracked");
    }

    private static void testResetFunctionality() {
        Maze maze = new Maze(5, 5);
        maze.setWall(1, 1, true);
        Pathfinding pf = new Pathfinding(maze);
        pf.solveAll();
        assertTrue(pf.getSteps() > 0, "Steps > 0 after solve");

        pf.reset();
        assertEquals(0, pf.getSteps(), "Steps reset to 0");
        assertEquals(0, pf.getBacktracks(), "Backtracks reset to 0");
        assertEquals(0, pf.getStack().size(), "Stack size reset to 0");
        assertEquals("Ready", pf.getStatusMessage(), "Status reset to Ready");
        assertTrue(maze.getCell(1, 1).isWall(), "Reset preserves maze walls");
        assertTrue(!maze.getStartCell().isVisited(), "Reset clears visited flags");
    }

    private static void testMaxGridSize30x30() {
        Maze maze = new Maze(30, 30);
        Pathfinding pf = new Pathfinding(maze);
        boolean found = pf.solveAll();
        assertTrue(found, "30x30 maze solves cleanly without overflow");
        assertTrue(pf.getStack().getCapacity() >= pf.getStack().size(), "Dynamic array resized cleanly for 30x30");
    }
}
