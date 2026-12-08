package rescuenav;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Main Swing dashboard for RescueNav.
 * Connects the interactive 2D maze grid, custom ArrayStack visualization,
 * DFS animation timer, and tactile controls inspired by Tender Management's
 * button styling.
 */
public class RescueNavGUI extends JFrame {

    // Palette inspired by Tender Management's clean warm dashboard & crisp accents
    private static final Color CANVAS_BG = new Color(0xE6, 0xE0, 0xD4);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color PRIMARY_BLUE = new Color(0x00, 0x56, 0xD2);
    private static final Color PRIMARY_GREEN = new Color(0x0D, 0x94, 0x67);
    private static final Color PRIMARY_ORANGE = new Color(0xCD, 0x38, 0x05);
    private static final Color PRIMARY_MAROON = new Color(0x88, 0x13, 0x37);
    private static final Color TEXT_DARK = new Color(0x0F, 0x17, 0x2A);
    private static final Color TEXT_MUTED = new Color(0x47, 0x55, 0x69);

    private final Maze maze;
    private final Pathfinding pathfinding;
    private final Timer animationTimer;

    private MazePanel mazePanel;
    private StackPanel stackPanel;

    // Controls
    private JSpinner rowsSpinner;
    private JSpinner colsSpinner;
    private TactileButton applySizeBtn;
    private TactileButton generateMazeBtn;
    private TactileButton editMazeBtn;
    private TactileButton placeStartBtn;
    private TactileButton placeGoalBtn;
    private TactileButton solveBtn;
    private TactileButton resetBtn;
    private JSlider speedSlider;
    private JLabel speedValueLabel;

    // Info Panel Labels
    private JLabel gridOutcomeLabel;
    private JLabel headerStatusPill;
    private JLabel searchStatusValue;
    private JLabel robotPosValue;
    private JLabel stackSizeValue;
    private JLabel totalStepsValue;
    private JLabel totalBacktracksValue;

    public RescueNavGUI() {
        super("RescueNav — Stack-Based Pathfinding & Backtracking System");
        this.maze = new Maze(15, 15);
        this.maze.generateRandomMaze(0.26);
        this.pathfinding = new Pathfinding(maze);
        this.animationTimer = new Timer(75, e -> onAnimationTick());

        initFrame();
        initComponents();
        updateInfoAndStack();
        updateModeButtons(MazePanel.InteractionMode.EDIT_MAZE);
    }

    private void initFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1140, 740));
        setSize(1280, 840);
        setLocationRelativeTo(null);
        getContentPane().setBackground(CANVAS_BG);
        setLayout(new BorderLayout(14, 14));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
    }

    private void initComponents() {
        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.add(createHeaderCard());
        topSection.add(Box.createVerticalStrut(12));
        topSection.add(createControlBarCard());
        add(topSection, BorderLayout.NORTH);

        // Center: Maze Workspace Card
        RoundedCard mazeCard = new RoundedCard(PRIMARY_BLUE, new Color(0x07, 0x25, 0x5E));
        mazeCard.setLayout(new BorderLayout(0, 10));
        mazeCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel mazeTitleRow = new JPanel(new BorderLayout());
        mazeTitleRow.setOpaque(false);
        JLabel gridTitle = new JLabel("Disaster-Zone Grid Workspace (DFS: Up -> Right -> Down -> Left)");
        gridTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gridTitle.setForeground(TEXT_DARK);
        gridOutcomeLabel = new JLabel("Click/drag to edit walls or place S / G");
        gridOutcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gridOutcomeLabel.setForeground(TEXT_MUTED);
        gridOutcomeLabel.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        mazeTitleRow.add(gridTitle, BorderLayout.WEST);
        mazeTitleRow.add(gridOutcomeLabel, BorderLayout.EAST);

        mazePanel = new MazePanel(maze, pathfinding, new MazePanel.GridListener() {
            @Override
            public void onValidationError(String message) {
                showErrorDialog(message);
            }

            @Override
            public void onGridModified() {
                updateInfoAndStack();
            }
        });

        mazeCard.add(mazeTitleRow, BorderLayout.NORTH);
        mazeCard.add(mazePanel, BorderLayout.CENTER);
        mazeCard.add(createLegendBar(), BorderLayout.SOUTH);
        add(mazeCard, BorderLayout.CENTER);

        // Right Column: Information Panel + Stack Visualization
        JPanel rightColumn = new JPanel(new BorderLayout(0, 12));
        rightColumn.setOpaque(false);
        rightColumn.setPreferredSize(new Dimension(340, 0));
        rightColumn.add(createInfoCard(), BorderLayout.NORTH);
        rightColumn.add(createStackCard(), BorderLayout.CENTER);
        add(rightColumn, BorderLayout.EAST);
    }

    private JPanel createHeaderCard() {
        RoundedCard header = new RoundedCard(PRIMARY_BLUE, new Color(0x07, 0x25, 0x5E));
        header.setLayout(new BorderLayout(16, 0));
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 14, 18));

        // Left: Brand Icon + Title + Subtitle
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JPanel badge = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(46, 46);
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x07, 0x25, 0x5E));
                g2.fill(new RoundRectangle2D.Float(0, 4, 46, 42, 14, 14));
                g2.setColor(PRIMARY_BLUE);
                g2.fill(new RoundRectangle2D.Float(0, 0, 46, 42, 14, 14));
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                g2.drawString("RN", 11, 27);
                g2.dispose();
            }
        };
        badge.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel appTitle = new JLabel("RescueNav");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        appTitle.setForeground(TEXT_DARK);
        JLabel appSub = new JLabel("A Stack-Based Pathfinding & Backtracking System for Disaster-Zone Rescue Robots");
        appSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        appSub.setForeground(TEXT_MUTED);
        titles.add(appTitle);
        titles.add(appSub);

        left.add(badge);
        left.add(titles);

        // Right: Live status pill
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        right.setOpaque(false);
        headerStatusPill = new JLabel("Ready");
        headerStatusPill.setFont(new Font("Segoe UI", Font.BOLD, 12));
        headerStatusPill.setForeground(Color.WHITE);
        headerStatusPill.setOpaque(true);
        headerStatusPill.setBackground(PRIMARY_BLUE);
        headerStatusPill.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        right.add(headerStatusPill);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel createControlBarCard() {
        RoundedCard bar = new RoundedCard(new Color(0xCB, 0xD5, 0xE1), new Color(0x94, 0xA3, 0xB8));
        bar.setLayout(new GridBagLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(10, 14, 12, 14));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 3, 2, 3);
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        // Grid dimensions (max 30 x 30)
        JLabel rowsLbl = new JLabel("Rows:");
        rowsLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        rowsLbl.setForeground(TEXT_DARK);
        rowsSpinner = new JSpinner(new SpinnerNumberModel(maze.getRows(), Maze.MIN_SIZE, Maze.MAX_SIZE, 1));
        rowsSpinner.setPreferredSize(new Dimension(50, 32));

        JLabel colsLbl = new JLabel("Cols:");
        colsLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        colsLbl.setForeground(TEXT_DARK);
        colsSpinner = new JSpinner(new SpinnerNumberModel(maze.getCols(), Maze.MIN_SIZE, Maze.MAX_SIZE, 1));
        colsSpinner.setPreferredSize(new Dimension(50, 32));

        applySizeBtn = new TactileButton("Apply Size", TactileButton.Theme.NEUTRAL);
        applySizeBtn.addActionListener(e -> onApplyGridSize());

        generateMazeBtn = new TactileButton("Generate Maze", TactileButton.Theme.BLUE);
        generateMazeBtn.addActionListener(e -> onGenerateMaze());

        editMazeBtn = new TactileButton("Edit Maze", TactileButton.Theme.NEUTRAL);
        editMazeBtn.setActiveTheme(TactileButton.Theme.BLUE);
        editMazeBtn.addActionListener(e -> updateModeButtons(MazePanel.InteractionMode.EDIT_MAZE));

        placeStartBtn = new TactileButton("Place Start", TactileButton.Theme.NEUTRAL);
        placeStartBtn.setActiveTheme(TactileButton.Theme.BLUE);
        placeStartBtn.addActionListener(e -> updateModeButtons(MazePanel.InteractionMode.PLACE_START));

        placeGoalBtn = new TactileButton("Place Goal", TactileButton.Theme.NEUTRAL);
        placeGoalBtn.setActiveTheme(TactileButton.Theme.GREEN);
        placeGoalBtn.addActionListener(e -> updateModeButtons(MazePanel.InteractionMode.PLACE_GOAL));

        solveBtn = new TactileButton("Solve", TactileButton.Theme.GREEN);
        solveBtn.addActionListener(e -> onSolve());

        resetBtn = new TactileButton("Reset", TactileButton.Theme.ORANGE);
        resetBtn.addActionListener(e -> onReset());

        // Speed slider (optional animation speed setting from proposal)
        JLabel speedLbl = new JLabel("Speed:");
        speedLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        speedLbl.setForeground(TEXT_DARK);
        speedSlider = new JSlider(15, 250, 75);
        speedSlider.setInverted(true); // Right = faster (smaller delay)
        speedSlider.setOpaque(false);
        speedSlider.setPreferredSize(new Dimension(92, 28));
        speedValueLabel = new JLabel("75 ms");
        speedValueLabel.setFont(new Font("Consolas", Font.BOLD, 11));
        speedValueLabel.setForeground(TEXT_MUTED);
        speedSlider.addChangeListener(e -> {
            int delay = speedSlider.getValue();
            animationTimer.setDelay(delay);
            speedValueLabel.setText(delay + " ms");
        });

        JComponent[] items = {
            rowsLbl, rowsSpinner, colsLbl, colsSpinner, applySizeBtn,
            generateMazeBtn, editMazeBtn, placeStartBtn, placeGoalBtn,
            solveBtn, resetBtn, speedLbl, speedSlider, speedValueLabel
        };
        for (int i = 0; i < items.length; i++) {
            gbc.gridx = i;
            bar.add(items[i], gbc);
        }
        return bar;
    }

    private JPanel createLegendBar() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 2));
        legend.setOpaque(false);
        legend.add(createLegendItem(new Color(0xF8, 0xFA, 0xFC), "Open"));
        legend.add(createLegendItem(new Color(0x1E, 0x29, 0x3B), "Wall / Debris"));
        legend.add(createLegendItem(PRIMARY_BLUE, "Start (S)"));
        legend.add(createLegendItem(PRIMARY_GREEN, "Goal (G)"));
        legend.add(createLegendItem(new Color(0xBA, 0xE6, 0xFD), "Current Path"));
        legend.add(createLegendItem(new Color(0xFD, 0xE6, 0x8A), "Backtracked"));
        legend.add(createLegendItem(new Color(0xA7, 0xF3, 0xD0), "Final Route"));
        legend.add(createLegendItem(PRIMARY_ORANGE, "Robot"));
        return legend;
    }

    private JPanel createLegendItem(Color swatchColor, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setOpaque(false);
        JPanel swatch = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(14, 14);
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(swatchColor);
                g2.fillRoundRect(0, 0, 13, 13, 4, 4);
                g2.setColor(new Color(0x94, 0xA3, 0xB8));
                g2.drawRoundRect(0, 0, 13, 13, 4, 4);
                g2.dispose();
            }
        };
        swatch.setOpaque(false);
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(TEXT_MUTED);
        item.add(swatch);
        item.add(label);
        return item;
    }

    private JPanel createInfoCard() {
        RoundedCard card = new RoundedCard(PRIMARY_GREEN, new Color(0x06, 0x4E, 0x3B));
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 14, 16));

        JLabel title = new JLabel("Search Telemetry");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(TEXT_DARK);

        JPanel grid = new JPanel(new GridLayout(5, 2, 8, 8));
        grid.setOpaque(false);

        searchStatusValue = createMetricValueLabel("Ready", PRIMARY_BLUE);
        robotPosValue = createMetricValueLabel("--", TEXT_DARK);
        stackSizeValue = createMetricValueLabel("0", TEXT_DARK);
        totalStepsValue = createMetricValueLabel("0", TEXT_DARK);
        totalBacktracksValue = createMetricValueLabel("0", PRIMARY_ORANGE);

        grid.add(createMetricKeyLabel("Search Status:"));
        grid.add(searchStatusValue);
        grid.add(createMetricKeyLabel("Robot Position:"));
        grid.add(robotPosValue);
        grid.add(createMetricKeyLabel("Stack Size:"));
        grid.add(stackSizeValue);
        grid.add(createMetricKeyLabel("Total Steps:"));
        grid.add(totalStepsValue);
        grid.add(createMetricKeyLabel("Total Backtracks:"));
        grid.add(totalBacktracksValue);

        card.add(title, BorderLayout.NORTH);
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JPanel createStackCard() {
        RoundedCard card = new RoundedCard(PRIMARY_MAROON, new Color(0x4C, 0x05, 0x19));
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 14, 16));

        JLabel title = new JLabel("Custom Dynamic Array Stack");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(TEXT_DARK);

        stackPanel = new StackPanel(pathfinding);
        card.add(title, BorderLayout.NORTH);
        card.add(stackPanel, BorderLayout.CENTER);
        return card;
    }

    private JLabel createMetricKeyLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_MUTED);
        return label;
    }

    private JLabel createMetricValueLabel(String text, Color color) {
        JLabel label = new JLabel(text, SwingConstants.RIGHT);
        label.setFont(new Font("Consolas", Font.BOLD, 13));
        label.setForeground(color);
        return label;
    }

    private void updateModeButtons(MazePanel.InteractionMode mode) {
        mazePanel.setMode(mode);
        editMazeBtn.setActiveSelected(mode == MazePanel.InteractionMode.EDIT_MAZE);
        placeStartBtn.setActiveSelected(mode == MazePanel.InteractionMode.PLACE_START);
        placeGoalBtn.setActiveSelected(mode == MazePanel.InteractionMode.PLACE_GOAL);
    }

    public void onApplyGridSize() {
        if (pathfinding.isRunning()) {
            return;
        }
        try {
            int r = (Integer) rowsSpinner.getValue();
            int c = (Integer) colsSpinner.getValue();
            maze.configureDimensions(r, c);
            maze.generateRandomMaze(Maze.DEFAULT_WALL_DENSITY);
            pathfinding.reset();
            updateInfoAndStack();
            mazePanel.repaint();
        } catch (IllegalArgumentException ex) {
            showErrorDialog(ex.getMessage());
        }
    }

    public void onGenerateMaze() {
        if (pathfinding.isRunning()) {
            return;
        }
        pathfinding.reset();
        maze.generateRandomMaze(Maze.DEFAULT_WALL_DENSITY);
        updateInfoAndStack();
        mazePanel.repaint();
    }

    public void onSolve() {
        if (pathfinding.isRunning()) {
            return;
        }
        if (!pathfinding.startSearch()) {
            showErrorDialog(pathfinding.getStatusMessage());
            updateInfoAndStack();
            mazePanel.repaint();
            return;
        }
        setEditingControlsEnabled(false);
        updateInfoAndStack();
        mazePanel.repaint();
        animationTimer.start();
    }

    public void onReset() {
        animationTimer.stop();
        pathfinding.reset();
        setEditingControlsEnabled(true);
        updateInfoAndStack();
        mazePanel.repaint();
    }

    private void onAnimationTick() {
        boolean shouldContinue = pathfinding.step();
        updateInfoAndStack();
        mazePanel.repaint();

        if (!shouldContinue) {
            animationTimer.stop();
            setEditingControlsEnabled(true);
        }
    }

    private void setEditingControlsEnabled(boolean enabled) {
        rowsSpinner.setEnabled(enabled);
        colsSpinner.setEnabled(enabled);
        applySizeBtn.setEnabled(enabled);
        generateMazeBtn.setEnabled(enabled);
        editMazeBtn.setEnabled(enabled);
        placeStartBtn.setEnabled(enabled);
        placeGoalBtn.setEnabled(enabled);
        solveBtn.setEnabled(enabled);
    }

    public void updateInfoAndStack() {
        String status = pathfinding.getStatusMessage();
        searchStatusValue.setText(status);

        Color statusColor = PRIMARY_BLUE;
        if (pathfinding.isPathFound()) {
            statusColor = PRIMARY_GREEN;
        } else if (pathfinding.isFinished() && !pathfinding.isPathFound()) {
            statusColor = PRIMARY_MAROON;
        } else if (pathfinding.isRunning()) {
            statusColor = PRIMARY_ORANGE;
        }
        searchStatusValue.setForeground(statusColor);
        headerStatusPill.setText(status);
        headerStatusPill.setBackground(statusColor);

        if (pathfinding.isPathFound()) {
            gridOutcomeLabel.setText("Path Found  |  Steps: " + pathfinding.getSteps()
                    + "  |  Backtracks: " + pathfinding.getBacktracks());
            gridOutcomeLabel.setOpaque(true);
            gridOutcomeLabel.setBackground(new Color(0xD1, 0xFA, 0xE5));
            gridOutcomeLabel.setForeground(new Color(0x06, 0x4E, 0x3B));
        } else if (pathfinding.isFinished() && !pathfinding.isPathFound()) {
            gridOutcomeLabel.setText(status);
            gridOutcomeLabel.setOpaque(true);
            gridOutcomeLabel.setBackground(new Color(0xFF, 0xE4, 0xE6));
            gridOutcomeLabel.setForeground(new Color(0x88, 0x13, 0x37));
        } else if (pathfinding.isRunning()) {
            gridOutcomeLabel.setText("Robot exploring maze...");
            gridOutcomeLabel.setOpaque(true);
            gridOutcomeLabel.setBackground(new Color(0xFF, 0xED, 0xD5));
            gridOutcomeLabel.setForeground(new Color(0x9A, 0x34, 0x12));
        } else {
            gridOutcomeLabel.setText("Click/drag to edit walls or place S / G");
            gridOutcomeLabel.setOpaque(false);
            gridOutcomeLabel.setForeground(TEXT_MUTED);
        }

        Cell robot = pathfinding.getCurrentCell();
        robotPosValue.setText(robot != null ? robot.toString() : "--");
        stackSizeValue.setText(String.valueOf(pathfinding.getStack().size()));
        totalStepsValue.setText(String.valueOf(pathfinding.getSteps()));
        totalBacktracksValue.setText(String.valueOf(pathfinding.getBacktracks()));

        stackPanel.refresh();
    }

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "RescueNav Validation", JOptionPane.WARNING_MESSAGE);
    }

    // Expose core objects cleanly for verification/testing and screenshot capture
    public Maze getMaze() {
        return maze;
    }

    public Pathfinding getPathfinding() {
        return pathfinding;
    }

    public MazePanel getMazePanel() {
        return mazePanel;
    }

    public void stopAnimationTimer() {
        animationTimer.stop();
        setEditingControlsEnabled(true);
    }

    /**
     * Rounded white dashboard card with solid border and 3D bottom extrusion
     * matching Tender Management's clean card aesthetic.
     */
    private static class RoundedCard extends JPanel {
        private final Color borderColor;
        private final Color lipColor;

        RoundedCard(Color borderColor, Color lipColor) {
            this.borderColor = borderColor;
            this.lipColor = lipColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int arc = 20;

            // Bottom extrusion lip
            g2.setColor(lipColor);
            g2.fill(new RoundRectangle2D.Float(1, 4, w - 2, h - 5, arc, arc));

            // Card face
            g2.setColor(CARD_BG);
            g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 6, arc, arc));

            // Card outline
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 6, arc, arc));

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
