package rescuenav;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/**
 * Interactive 2D grid canvas rendering the disaster zone, walls/debris,
 * Start (S), Goal (G), explored/current path, backtracked cells, final route,
 * and the moving rescue robot.
 */
public class MazePanel extends JPanel {

    public enum InteractionMode {
        NONE,
        EDIT_MAZE,
        PLACE_START,
        PLACE_GOAL
    }

    public interface GridListener {
        void onValidationError(String message);
        void onGridModified();
    }

    // Color palette matching RescueNav + Tender Management visual harmony
    private static final Color OPEN_COLOR = new Color(0xF8, 0xFA, 0xFC);
    private static final Color WALL_COLOR = new Color(0x1E, 0x29, 0x3B);
    private static final Color WALL_HATCH = new Color(0x33, 0x41, 0x55);
    private static final Color GRID_LINE = new Color(0xDC, 0xE3, 0xEC);
    private static final Color CURRENT_PATH_COLOR = new Color(0xBA, 0xE6, 0xFD);
    private static final Color CURRENT_PATH_BORDER = new Color(0x38, 0xBD, 0xF8);
    private static final Color BACKTRACK_COLOR = new Color(0xFD, 0xE6, 0x8A);
    private static final Color BACKTRACK_MARK = new Color(0xB4, 0x53, 0x09);
    private static final Color FINAL_PATH_COLOR = new Color(0xA7, 0xF3, 0xD0);
    private static final Color FINAL_PATH_LINE = new Color(0x05, 0x96, 0x69);
    private static final Color START_COLOR = new Color(0x00, 0x56, 0xD2);
    private static final Color GOAL_COLOR = new Color(0x0D, 0x94, 0x67);
    private static final Color ROBOT_BODY = new Color(0xCD, 0x38, 0x05);
    private static final Color ROBOT_VISOR = new Color(0xFE, 0xF0, 0x8A);

    private Maze maze;
    private Pathfinding pathfinding;
    private InteractionMode mode = InteractionMode.EDIT_MAZE;
    private GridListener listener;

    private boolean dragWallState = true;
    private int lastDragRow = -1;
    private int lastDragCol = -1;

    public MazePanel(Maze maze, Pathfinding pathfinding, GridListener listener) {
        this.maze = maze;
        this.pathfinding = pathfinding;
        this.listener = listener;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(620, 560));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMousePress(e.getX(), e.getY());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                handleMouseDrag(e.getX(), e.getY());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                lastDragRow = -1;
                lastDragCol = -1;
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    public void setMode(InteractionMode mode) {
        this.mode = mode;
        setCursor(mode == InteractionMode.NONE
                ? Cursor.getDefaultCursor()
                : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public InteractionMode getMode() {
        return mode;
    }

    private int[] pixelToCell(int x, int y) {
        int rows = maze.getRows();
        int cols = maze.getCols();
        int pad = 14;
        int availW = Math.max(1, getWidth() - pad * 2);
        int availH = Math.max(1, getHeight() - pad * 2);
        int cellSize = Math.max(8, Math.min(availW / cols, availH / rows));
        int gridW = cellSize * cols;
        int gridH = cellSize * rows;
        int startX = (getWidth() - gridW) / 2;
        int startY = (getHeight() - gridH) / 2;

        int col = (x - startX) / cellSize;
        int row = (y - startY) / cellSize;
        if (x < startX || y < startY || !maze.isValidPosition(row, col)) {
            return null;
        }
        return new int[]{row, col};
    }

    private void handleMousePress(int x, int y) {
        if (pathfinding.isRunning()) {
            return;
        }
        int[] rc = pixelToCell(x, y);
        if (rc == null) {
            return;
        }
        int row = rc[0];
        int col = rc[1];
        lastDragRow = row;
        lastDragCol = col;

        // Editing the maze resets prior completed search visualization
        if (pathfinding.isFinished() || pathfinding.getSteps() > 0 || pathfinding.getBacktracks() > 0) {
            pathfinding.reset();
        }

        String error = null;
        if (mode == InteractionMode.EDIT_MAZE) {
            Cell clicked = maze.getCell(row, col);
            dragWallState = !clicked.isWall();
            error = maze.toggleWall(row, col);
        } else if (mode == InteractionMode.PLACE_START) {
            error = maze.setStart(row, col);
        } else if (mode == InteractionMode.PLACE_GOAL) {
            error = maze.setGoal(row, col);
        }

        if (error != null) {
            if (listener != null) {
                listener.onValidationError(error);
            }
        } else if (listener != null) {
            listener.onGridModified();
        }
        repaint();
    }

    private void handleMouseDrag(int x, int y) {
        if (pathfinding.isRunning() || mode != InteractionMode.EDIT_MAZE) {
            return;
        }
        int[] rc = pixelToCell(x, y);
        if (rc == null) {
            return;
        }
        int row = rc[0];
        int col = rc[1];
        if (row == lastDragRow && col == lastDragCol) {
            return;
        }
        lastDragRow = row;
        lastDragCol = col;

        String error = maze.setWall(row, col, dragWallState);
        if (error == null && listener != null) {
            listener.onGridModified();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int rows = maze.getRows();
        int cols = maze.getCols();
        int pad = 14;
        int availW = Math.max(1, getWidth() - pad * 2);
        int availH = Math.max(1, getHeight() - pad * 2);
        int cellSize = Math.max(8, Math.min(availW / cols, availH / rows));
        int gridW = cellSize * cols;
        int gridH = cellSize * rows;
        int startX = (getWidth() - gridW) / 2;
        int startY = (getHeight() - gridH) / 2;

        // Subtle outer grid frame
        g2.setColor(new Color(0xCB, 0xD5, 0xE1));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Float(startX - 3, startY - 3, gridW + 6, gridH + 6, 10, 10));

        Cell startCell = maze.getStartCell();
        Cell goalCell = maze.getGoalCell();
        Cell currentRobot = pathfinding.getCurrentCell();

        // 1. Draw all cells
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = maze.getCell(r, c);
                int cx = startX + c * cellSize;
                int cy = startY + r * cellSize;

                // Base background color by cell state
                if (cell.isWall()) {
                    g2.setColor(WALL_COLOR);
                    g2.fillRect(cx, cy, cellSize, cellSize);

                    // Subtle diagonal debris lines for wall clarity
                    g2.setColor(WALL_HATCH);
                    g2.setStroke(new BasicStroke(1.2f));
                    int step = Math.max(6, cellSize / 3);
                    for (int k = -cellSize; k < cellSize; k += step) {
                        int x1 = Math.max(cx + 2, cx + k);
                        int y1 = Math.max(cy + 2, cy - k);
                        int x2 = Math.min(cx + cellSize - 2, cx + k + cellSize);
                        int y2 = Math.min(cy + cellSize - 2, cy + cellSize - k);
                        if (x1 < x2 && y1 < y2) {
                            g2.drawLine(cx + 3, cy + cellSize - 3, cx + cellSize - 3, cy + 3);
                            break;
                        }
                    }
                } else {
                    Color bg = OPEN_COLOR;
                    if (cell.isOnFinalPath()) {
                        bg = FINAL_PATH_COLOR;
                    } else if (cell.isOnCurrentPath()) {
                        bg = CURRENT_PATH_COLOR;
                    } else if (cell.isBacktracked()) {
                        bg = BACKTRACK_COLOR;
                    }
                    g2.setColor(bg);
                    g2.fillRect(cx, cy, cellSize, cellSize);

                    // Highlight border on active path or backtrack dot
                    if (cell.isOnCurrentPath() && !cell.isOnFinalPath()) {
                        g2.setColor(CURRENT_PATH_BORDER);
                        g2.setStroke(new BasicStroke(1.5f));
                        g2.drawRect(cx + 1, cy + 1, cellSize - 3, cellSize - 3);
                    } else if (cell.isBacktracked()) {
                        g2.setColor(BACKTRACK_MARK);
                        int m = Math.max(4, cellSize / 4);
                        g2.setStroke(new BasicStroke(Math.max(1.4f, cellSize / 16f)));
                        g2.drawLine(cx + m, cy + m, cx + cellSize - m, cy + cellSize - m);
                        g2.drawLine(cx + cellSize - m, cy + m, cx + m, cy + cellSize - m);
                    }
                }

                // Grid border
                g2.setColor(GRID_LINE);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRect(cx, cy, cellSize, cellSize);

                // Start (S) and Goal (G) markers
                if (cell.equals(startCell)) {
                    drawMarkerBadge(g2, cx, cy, cellSize, START_COLOR, "S");
                } else if (cell.equals(goalCell)) {
                    drawMarkerBadge(g2, cx, cy, cellSize, GOAL_COLOR, "G");
                }
            }
        }

        // 2. Draw connected final route line when Goal is reached
        if (pathfinding.isPathFound()) {
            Cell[] route = pathfinding.getStack().getRouteCells();
            if (route.length > 1) {
                g2.setColor(FINAL_PATH_LINE);
                g2.setStroke(new BasicStroke(Math.max(2.5f, cellSize / 6f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < route.length - 1; i++) {
                    int x1 = startX + route[i].getCol() * cellSize + cellSize / 2;
                    int y1 = startY + route[i].getRow() * cellSize + cellSize / 2;
                    int x2 = startX + route[i + 1].getCol() * cellSize + cellSize / 2;
                    int y2 = startY + route[i + 1].getRow() * cellSize + cellSize / 2;
                    g2.draw(new Line2D.Float(x1, y1, x2, y2));
                }
                // Re-draw S and G badges cleanly on top of the route line
                if (startCell != null) {
                    drawMarkerBadge(g2, startX + startCell.getCol() * cellSize,
                            startY + startCell.getRow() * cellSize, cellSize, START_COLOR, "S");
                }
                if (goalCell != null) {
                    drawMarkerBadge(g2, startX + goalCell.getCol() * cellSize,
                            startY + goalCell.getRow() * cellSize, cellSize, GOAL_COLOR, "G");
                }
            }
        }

        // 3. Draw rescue robot at current top-of-stack cell during active exploration,
        //    or highlight arrival ring around Goal (G) once Path Found without hiding "G"
        if (currentRobot != null && pathfinding.isRunning()) {
            int rx = startX + currentRobot.getCol() * cellSize;
            int ry = startY + currentRobot.getRow() * cellSize;
            drawRobot(g2, rx, ry, cellSize);
        } else if (pathfinding.isPathFound() && goalCell != null) {
            int gx = startX + goalCell.getCol() * cellSize;
            int gy = startY + goalCell.getRow() * cellSize;
            g2.setColor(ROBOT_BODY);
            g2.setStroke(new BasicStroke(Math.max(2.5f, cellSize / 10f)));
            g2.draw(new RoundRectangle2D.Float(gx + 1, gy + 1, cellSize - 2, cellSize - 2,
                    Math.max(6, cellSize / 4), Math.max(6, cellSize / 4)));
        }

        g2.dispose();
    }

    private void drawMarkerBadge(Graphics2D g2, int cx, int cy, int cellSize, Color color, String text) {
        int pad = Math.max(2, cellSize / 10);
        int size = cellSize - pad * 2;
        int arc = Math.max(4, cellSize / 4);

        g2.setColor(color);
        g2.fill(new RoundRectangle2D.Float(cx + pad, cy + pad, size, size, arc, arc));
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(10, (int) (cellSize * 0.48))));
        FontMetrics fm = g2.getFontMetrics();
        int tx = cx + (cellSize - fm.stringWidth(text)) / 2;
        int ty = cy + (cellSize - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, tx, ty);
    }

    private void drawRobot(Graphics2D g2, int cx, int cy, int cellSize) {
        int pad = Math.max(3, cellSize / 6);
        int size = cellSize - pad * 2;
        if (size < 6) {
            return;
        }
        int rx = cx + pad;
        int ry = cy + pad;

        // Robot chassis
        g2.setColor(ROBOT_BODY);
        g2.fillOval(rx, ry, size, size);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(Math.max(1.5f, cellSize / 14f)));
        g2.drawOval(rx, ry, size, size);

        // Glowing visor bar
        int visorW = Math.max(4, size / 2);
        int visorH = Math.max(2, size / 5);
        int vx = rx + (size - visorW) / 2;
        int vy = ry + (size - visorH) / 2;
        g2.setColor(ROBOT_VISOR);
        g2.fill(new RoundRectangle2D.Float(vx, vy, visorW, visorH, visorH, visorH));
    }
}
