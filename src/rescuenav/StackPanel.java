package rescuenav;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

/**
 * Live visual representation of the custom Dynamic Array Stack (LIFO).
 * Displays elements from TOP (peek) down to BOTTOM (Start), along with
 * current size, backing array capacity, resize count, and last operation.
 */
public class StackPanel extends JPanel {
    private Pathfinding pathfinding;
    private final JLabel metaLabel;
    private final JLabel operationLabel;
    private final StackCanvas canvas;

    public StackPanel(Pathfinding pathfinding) {
        this.pathfinding = pathfinding;
        setLayout(new BorderLayout(0, 8));
        setBackground(Color.WHITE);

        JPanel topInfo = new JPanel(new BorderLayout(0, 5));
        topInfo.setBackground(Color.WHITE);

        metaLabel = new JLabel("Size: 0  |  Capacity: 10  |  Resizes: 0");
        metaLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        metaLabel.setForeground(new Color(0x47, 0x55, 0x69));

        operationLabel = new JLabel("Op: Stack empty", SwingConstants.LEFT);
        operationLabel.setFont(new Font("Consolas", Font.BOLD, 11));
        operationLabel.setForeground(new Color(0x00, 0x56, 0xD2));
        operationLabel.setOpaque(true);
        operationLabel.setBackground(new Color(0xEF, 0xF6, 0xFF));
        operationLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xBF, 0xDB, 0xFE), 1, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        topInfo.add(metaLabel, BorderLayout.NORTH);
        topInfo.add(operationLabel, BorderLayout.SOUTH);

        canvas = new StackCanvas();
        JScrollPane scrollPane = new JScrollPane(canvas);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0xE2, 0xE8, 0xF0), 1, true));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(new Color(0xF8, 0xFA, 0xFC));

        add(topInfo, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        ArrayStack stack = pathfinding.getStack();
        metaLabel.setText("Size: " + stack.size()
                + "  |  Capacity: " + stack.getCapacity()
                + "  |  Resizes: " + stack.getResizeCount());
        operationLabel.setText("Op: " + pathfinding.getLastOperation());
        canvas.revalidate();
        canvas.repaint();
    }

    private class StackCanvas extends JPanel {
        private static final int ITEM_HEIGHT = 30;
        private static final int ITEM_GAP = 6;

        StackCanvas() {
            setBackground(new Color(0xF8, 0xFA, 0xFC));
        }

        @Override
        public Dimension getPreferredSize() {
            int count = pathfinding.getStack().size();
            int height = Math.max(180, count * (ITEM_HEIGHT + ITEM_GAP) + 24);
            return new Dimension(250, height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            ArrayStack stack = pathfinding.getStack();
            int count = stack.size();
            int w = getWidth();

            if (count == 0) {
                g2.setColor(new Color(0x94, 0xA3, 0xB8));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                String emptyMsg = "Stack is empty (press Solve)";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(emptyMsg, (w - fm.stringWidth(emptyMsg)) / 2, getHeight() / 2);
                g2.dispose();
                return;
            }

            int padX = 10;
            int boxW = Math.max(120, w - padX * 2);
            int y = 10;

            // Render from TOP (size - 1) down to BOTTOM (0)
            for (int i = count - 1; i >= 0; i--) {
                Cell cell = stack.getElementAt(i);
                boolean isTop = (i == count - 1);
                boolean isBottom = (i == 0);

                Color fill = isTop ? new Color(0x00, 0x56, 0xD2) : Color.WHITE;
                Color border = isTop ? new Color(0x07, 0x25, 0x5E) : new Color(0xCB, 0xD5, 0xE1);
                Color textCol = isTop ? Color.WHITE : new Color(0x1E, 0x29, 0x3B);

                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Float(padX, y, boxW, ITEM_HEIGHT, 10, 10));
                g2.setColor(border);
                g2.setStroke(new BasicStroke(isTop ? 1.8f : 1.2f));
                g2.draw(new RoundRectangle2D.Float(padX, y, boxW, ITEM_HEIGHT, 10, 10));

                g2.setFont(new Font("Consolas", Font.BOLD, 12));
                g2.setColor(textCol);
                String leftText = "[" + i + "]  " + cell.toString();
                g2.drawString(leftText, padX + 10, y + 19);

                String tag = isTop ? "TOP (peek)" : (isBottom ? "BOTTOM (S)" : "");
                if (!tag.isEmpty()) {
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    FontMetrics tfm = g2.getFontMetrics();
                    Color tagColor = isTop ? new Color(0xBF, 0xDB, 0xFE) : new Color(0x64, 0x74, 0x8B);
                    g2.setColor(tagColor);
                    g2.drawString(tag, padX + boxW - tfm.stringWidth(tag) - 10, y + 19);
                }

                y += ITEM_HEIGHT + ITEM_GAP;
            }

            g2.dispose();
        }
    }
}
