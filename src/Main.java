/* starting point: sets the theme and opens login window */

import com.formdev.flatlaf.FlatLightLaf;
import ui.LoginFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        try {
            FlatLightLaf.setup();   // modern look
        } catch (Exception e) {
            // if theme fails, app still works with normal look
            System.err.println("FlatLaf theme not loaded: " + e.getMessage());
        }
        // open swing windows on the swing threads
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
