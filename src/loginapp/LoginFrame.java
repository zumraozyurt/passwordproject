package loginapp;

import javax.swing.*;
import java.awt.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel messageLabel;

    private final UserStorage userStorage;

    public LoginFrame() {
        userStorage = StorageManager.getUserStorage();

        setTitle("Login Page");
        setSize(400, 230);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(5, 2, 10, 10));

        JLabel userLabel = new JLabel("Username:");
        usernameField = new JTextField();

        JLabel passLabel = new JLabel("Password:");
        passwordField = new JPasswordField();

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        messageLabel = new JLabel("");

        loginButton.addActionListener(e -> validateLogin());
        registerButton.addActionListener(e -> openRegisterPage());

        add(userLabel);
        add(usernameField);
        add(passLabel);
        add(passwordField);
        add(new JLabel());
        add(loginButton);
        add(new JLabel());
        add(registerButton);
        add(messageLabel);

        setVisible(true);
    }

    private void validateLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Username and password cannot be empty!");
            return;
        }

        User user = userStorage.getUser(username);

        if (user == null) {
            showError("User not found!");
            return;
        }

        String hashedInputPassword = hashPassword(password);

        if (hashedInputPassword == null) {
            showError("Error hashing password");
            return;
        }

        if (!hashedInputPassword.equals(user.getPasswordHash())) {
            showError("Incorrect password!");
            return;
        }

        if (!isPasswordSecure(password)) {
            showError("<html>Password not secure!<br>Must include A-Z, a-z, 0-9, special char, and 8+ chars.</html>");
            return;
        }

        messageLabel.setText("");
        JOptionPane.showMessageDialog(this, "Login successful! Welcome " + user.getUsername() + ".");

        new DashboardFrame(user).setVisible(true);
        dispose();
    }

    private void showError(String message) {
        messageLabel.setForeground(Color.RED);
        messageLabel.setText(message);
    }

    private boolean isPasswordSecure(String password) {
        if (password.length() < 8) return false;

        return password.matches(".*[A-Z].*") &&
               password.matches(".*[a-z].*") &&
               password.matches(".*[0-9].*") &&
               password.matches(".*[^A-Za-z0-9].*");
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void openRegisterPage() {
        new RegistrationPage(userStorage).setVisible(true);
    }
}
