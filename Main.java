import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main - entry point of the program.
 */
public class Main {
    public static void main(String[] args) {
        // Use the cross-platform look so button colours show on every OS
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Could not set look and feel: " + e.getMessage());
        }

        // Swing components must be created on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            ParkingManager manager = new ParkingManager(10);   // 10 parking slots
            new ParkingManagementGUI(manager).setVisible(true);
        });
    }
}