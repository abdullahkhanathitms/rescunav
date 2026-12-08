package rescuenav;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the RescueNav application.
 * Launches the Swing GUI safely on the Event Dispatch Thread (EDT).
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look and Feel if system L&F is unavailable
        }

        SwingUtilities.invokeLater(() -> {
            RescueNavGUI gui = new RescueNavGUI();
            gui.setVisible(true);
        });
    }
}
