package rescuenav;

/**
 * Represents a single cell in the 2D disaster-zone grid.
 * Stores grid coordinates, obstacle state (open or debris/wall),
 * and search visualization flags used during DFS exploration.
 */
public class Cell {
    private final int row;
    private final int col;
    private boolean wall;

    // Visualization and search state flags
    private boolean visited;
    private boolean onCurrentPath;
    private boolean backtracked;
    private boolean onFinalPath;

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
        this.wall = false;
        resetSearchState();
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public boolean isWall() {
        return wall;
    }

    public void setWall(boolean wall) {
        this.wall = wall;
    }

    public boolean isVisited() {
        return visited;
    }

    public void setVisited(boolean visited) {
        this.visited = visited;
    }

    public boolean isOnCurrentPath() {
        return onCurrentPath;
    }

    public void setOnCurrentPath(boolean onCurrentPath) {
        this.onCurrentPath = onCurrentPath;
    }

    public boolean isBacktracked() {
        return backtracked;
    }

    public void setBacktracked(boolean backtracked) {
        this.backtracked = backtracked;
    }

    public boolean isOnFinalPath() {
        return onFinalPath;
    }

    public void setOnFinalPath(boolean onFinalPath) {
        this.onFinalPath = onFinalPath;
    }

    /**
     * Clears previous search markers while preserving whether the cell is a wall.
     */
    public void resetSearchState() {
        this.visited = false;
        this.onCurrentPath = false;
        this.backtracked = false;
        this.onFinalPath = false;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Cell)) {
            return false;
        }
        Cell other = (Cell) obj;
        return this.row == other.row && this.col == other.col;
    }

    @Override
    public int hashCode() {
        return 31 * row + col;
    }

    @Override
    public String toString() {
        return "(" + row + ", " + col + ")";
    }
}
