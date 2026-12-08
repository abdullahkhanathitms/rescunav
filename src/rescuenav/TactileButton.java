package rescuenav;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;

/**
 * Custom 3D tactile keycap-style button inspired by the Tender Management
 * dashboard button aesthetic (solid theme fill, rounded corners, extruded
 * bottom border, subtle hover highlight, and push-down active feedback).
 */
public class TactileButton extends JButton {

    public enum Theme {
        BLUE(
            new Color(0x00, 0x56, 0xD2),
            new Color(0x1A, 0x6F, 0xE3),
            new Color(0x07, 0x25, 0x5E),
            new Color(0x00, 0x56, 0xD2),
            Color.WHITE
        ),
        GREEN(
            new Color(0x0D, 0x94, 0x67),
            new Color(0x10, 0xB9, 0x81),
            new Color(0x06, 0x4E, 0x3B),
            new Color(0x0D, 0x94, 0x67),
            Color.WHITE
        ),
        ORANGE(
            new Color(0xCD, 0x38, 0x05),
            new Color(0xE0, 0x3E, 0x06),
            new Color(0x9A, 0x34, 0x12),
            new Color(0xCD, 0x38, 0x05),
            Color.WHITE
        ),
        MAROON(
            new Color(0x88, 0x13, 0x37),
            new Color(0x9F, 0x12, 0x39),
            new Color(0x4C, 0x05, 0x19),
            new Color(0x88, 0x13, 0x37),
            Color.WHITE
        ),
        NEUTRAL(
            Color.WHITE,
            new Color(0xF8, 0xFA, 0xFC),
            new Color(0x94, 0xA3, 0xB8),
            new Color(0xCB, 0xD5, 0xE1),
            new Color(0x1E, 0x29, 0x3B)
        );

        final Color baseColor;
        final Color hoverColor;
        final Color lipColor;
        final Color borderColor;
        final Color textColor;

        Theme(Color baseColor, Color hoverColor, Color lipColor, Color borderColor, Color textColor) {
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            this.lipColor = lipColor;
            this.borderColor = borderColor;
            this.textColor = textColor;
        }
    }

    private Theme theme;
    private Theme activeTheme;
    private boolean activeSelected;
    private boolean hovered;
    private boolean pressed;

    public TactileButton(String text, Theme theme) {
        super(text);
        this.theme = theme;
        this.activeTheme = theme;
        this.activeSelected = false;

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(new Font("Segoe UI", Font.BOLD, 12));
        setMargin(new Insets(8, 14, 11, 14));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    pressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public void setTheme(Theme theme) {
        this.theme = theme;
        repaint();
    }

    public void setActiveTheme(Theme activeTheme) {
        this.activeTheme = activeTheme;
        repaint();
    }

    public void setActiveSelected(boolean activeSelected) {
        this.activeSelected = activeSelected;
        repaint();
    }

    public boolean isActiveSelected() {
        return activeSelected;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width + 4, 78), Math.max(d.height, 36));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Theme currentTheme = activeSelected ? activeTheme : theme;
        int w = getWidth();
        int h = getHeight();
        int arc = 14;
        int lip = pressed ? 2 : 4;
        int yOffset = pressed ? 2 : (hovered && isEnabled() ? 0 : 1);
        int faceHeight = h - 5;

        Color fill;
        Color lipCol;
        Color borderCol;
        Color fgCol;

        if (!isEnabled()) {
            fill = new Color(0xE2, 0xE8, 0xF0);
            lipCol = new Color(0xCB, 0xD5, 0xE1);
            borderCol = new Color(0xCB, 0xD5, 0xE1);
            fgCol = new Color(0x94, 0xA3, 0xB8);
        } else {
            fill = hovered ? currentTheme.hoverColor : currentTheme.baseColor;
            lipCol = currentTheme.lipColor;
            borderCol = currentTheme.borderColor;
            fgCol = currentTheme.textColor;
        }

        // Bottom 3D extruded keycap lip
        g2.setColor(lipCol);
        g2.fill(new RoundRectangle2D.Float(1, yOffset + lip, w - 2, faceHeight, arc, arc));

        // Main button face
        g2.setColor(fill);
        g2.fill(new RoundRectangle2D.Float(1, yOffset, w - 2, faceHeight, arc, arc));

        // Crisp border
        g2.setStroke(new BasicStroke(1.5f));
        g2.setColor(borderCol);
        g2.draw(new RoundRectangle2D.Float(1, yOffset, w - 2, faceHeight, arc, arc));

        // Subtle inner top highlight for solid themed buttons
        if (isEnabled() && currentTheme != Theme.NEUTRAL) {
            g2.setColor(new Color(255, 255, 255, 65));
            g2.drawLine(8, yOffset + 2, w - 9, yOffset + 2);
        }

        // Centered button text
        g2.setFont(getFont());
        g2.setColor(fgCol);
        FontMetrics fm = g2.getFontMetrics();
        String label = getText();
        int textX = (w - fm.stringWidth(label)) / 2;
        int textY = yOffset + (faceHeight - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(label, textX, textY);

        g2.dispose();
    }
}
