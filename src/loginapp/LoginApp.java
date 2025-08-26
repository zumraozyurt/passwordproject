package loginapp;

import javax.swing.SwingUtilities;

public class LoginApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame(); // This launches our login window
        });
    }
}
