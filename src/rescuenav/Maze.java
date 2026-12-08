package rescuenav;

import java.util.Random;

/**
 * Manages the 2D disaster-zone maze grid (up to 30 x 30), wall editing,
 * random maze generation, and Start (S) / Survivor Goal (G) placement validation.
 */
public class Maze {
    public static final int MIN_SIZE = 3;
    public static final int MAX_SIZE = 30;
    public static final double DEFAULT_WALL_DENSITY = 0.28;

    private int rows;
    private int cols;
    private Cell[][] grid;
    private Cell startCell;
    private Cell goalCell;
    private final Random random;

    public Maze(int rows, int cols) {
        this.random = new Random();
        configureDimensions(rows, cols);
    }

    /**
     * Configures or resizes grid dimensions within [MIN_SIZE, MAX_SIZE].
     * Places default Start at top-left and Goal at bottom-right on open cells.
     */
    public void configureDimensions(int rows, int cols) {
        if (rows < MIN_SIZE || rows > MAX_SIZE || cols < MIN_SIZE || cols > MAX_SIZE) {
            throw new IllegalArgumentException(
                    "Grid dimensions must be between " + MIN_SIZE + " and " + MAX_SIZE + ".");
        }
        this.rows = rows;
        this.cols = cols;
        this.grid = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = new Cell(r, c);
            }
        }
        this.startCell = grid[0][0];
        this.goalCell = grid[rows - 1][cols - 1];
    }

    /**
     * Generates a random disaster-zone obstacle layout using java.util.Random.
     * Start and Goal cells are guaranteed to remain open and distinct.
     */
    public void generateRandomMaze(double wallProbability) {
        resetSearchState();
        if (startCell == null || !isValidPosition(startCell.getRow(), startCell.getCol())) {
            startCell = grid[0][0];
        }
        if (goalCell == null || !isValidPosition(goalCell.getRow(), goalCell.getCol())
                || goalCell.equals(startCell)) {
            goalCell = grid[rows - 1][cols - 1];
        }

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = grid[r][c];
                if (cell.equals(startCell) || cell.equals(goalCell)) {
                    cell.setWall(false);
                } else {
                    cell.setWall(random.nextDouble() < wallProbability);
                }
            }
        }
    }

    /**
     * Toggles a cell between open and blocked (wall/debris).
     * Returns an error message if the cell is Start or Goal, or null on success.
     */
    public String toggleWall(int row, int col) {
        if (!isValidPosition(row, col)) {
            return "Cell coordinates are outside grid boundaries.";
        }
        Cell cell = grid[row][col];
        if (cell.equals(startCell)) {
            return "Cannot place debris/wall on the Start (S) cell.";
        }
        if (cell.equals(goalCell)) {
            return "Cannot place debris/wall on the Survivor Goal (G) cell.";
        }
        cell.setWall(!cell.isWall());
        return null;
    }

    /**
     * Sets a cell directly as wall or open (used during drag editing).
     */
    public String setWall(int row, int col, boolean wall) {
        if (!isValidPosition(row, col)) {
            return "Cell coordinates are outside grid boundaries.";
        }
        Cell cell = grid[row][col];
        if (wall && (cell.equals(startCell) || cell.equals(goalCell))) {
            return "Cannot place debris/wall on Start (S) or Goal (G).";
        }
        cell.setWall(wall);
        return null;
    }

    /**
     * Places the Start (S) cell with strict proposal validation.
     * Returns an error message if invalid, or null if placed successfully.
     */
    public String setStart(int row, int col) {
        if (!isValidPosition(row, col)) {
            return "Start position is outside grid boundaries.";
        }
        Cell candidate = grid[row][col];
        if (candidate.isWall()) {
            return "Invalid placement: Start (S) cannot be placed on a wall.";
        }
        if (candidate.equals(goalCell)) {
            return "Invalid placement: Start (S) and Goal (G) cannot occupy the same cell.";
        }
        this.startCell = candidate;
        return null;
    }

    /**
     * Places the Survivor Goal (G) cell with strict proposal validation.
     * Returns an error message if invalid, or null if placed successfully.
     */
    public String setGoal(int row, int col) {
        if (!isValidPosition(row, col)) {
            return "Goal position is outside grid boundaries.";
        }
        Cell candidate = grid[row][col];
        if (candidate.isWall()) {
            return "Invalid placement: Goal (G) cannot be placed on a wall.";
        }
        if (candidate.equals(startCell)) {
            return "Invalid placement: Start (S) and Goal (G) cannot occupy the same cell.";
        }
        this.goalCell = candidate;
        return null;
    }

    /**
     * Validates Start (S) and Goal (G) before running the solver,
     * matching the flowchart check on page 5 of the proposal.
     */
    public String validateStartAndGoal() {
        if (startCell == null || goalCell == null) {
            return "Both Start (S) and Goal (G) cells must be placed before solving.";
        }
        if (!isValidPosition(startCell.getRow(), startCell.getCol())
                || !isValidPosition(goalCell.getRow(), goalCell.getCol())) {
            return "Start (S) or Goal (G) is outside grid boundaries.";
        }
        if (startCell.isWall() || goalCell.isWall()) {
            return "Start (S) and Goal (G) must be placed on open cells, not walls.";
        }
        if (startCell.equals(goalCell)) {
            return "Start (S) and Goal (G) must occupy different cells.";
        }
        return null;
    }

    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    public void resetSearchState() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c].resetSearchState();
            }
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Cell getCell(int row, int col) {
        if (!isValidPosition(row, col)) {
            return null;
        }
        return grid[row][col];
    }

    public Cell getStartCell() {
        return startCell;
    }

    public Cell getGoalCell() {
        return goalCell;
    }
}
