package loginapp;

import javax.swing.*;
import java.awt.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.regex.*;

public class RegistrationPage extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JLabel messageLabel;

    private final UserStorage userStorage;  // Store the passed userStorage reference

    public RegistrationPage(UserStorage userStorage) {
        this.userStorage = userStorage;

        setTitle("User Registration");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(6, 2, 10, 10));

        JLabel userLabel = new JLabel("Username:");
        usernameField = new JTextField();

        JLabel passLabel = new JLabel("Password:");
        passwordField = new JPasswordField();

        JLabel confirmPassLabel = new JLabel("Confirm Password:");
        confirmPasswordField = new JPasswordField();

        JButton registerButton = new JButton("Register");
        messageLabel = new JLabel("");
        messageLabel.setForeground(Color.RED);

        registerButton.addActionListener(e -> registerUser());

        passwordField.getDocument().addDocumentListener((SimpleDocumentListener) () -> checkPasswordStrength());

        add(userLabel);
        add(usernameField);
        add(passLabel);
        add(passwordField);
        add(confirmPassLabel);
        add(confirmPasswordField);
        add(new JLabel());
        add(registerButton);
        add(messageLabel);
        add(new JLabel());

        setVisible(true);
    }

    private void registerUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (username.isEmpty()) {
            showMessage("Username cannot be empty!");
            return;
        }

        //check existence, then question existence
        if (userStorage.usernameExists(username)) {
            showMessage("Username already taken!");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showMessage("Passwords do not match!");
            return;
        }

        if (!isPasswordSecure(password)) {
            showMessage("<html>Password must be at least 8 chars,<br>with uppercase, lowercase, digit & special char.</html>");
            return;
        }

        //Hash the password
        String hashedPassword = hashPassword(password);

        //Create User object and save it via userStorage
        User newUser = new User(username, hashedPassword);
        userStorage.addUser(newUser);

        JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.");
        dispose();
    }

    private void showMessage(String msg) {
        messageLabel.setText(msg);
    }

    private boolean isPasswordSecure(String password) {
        if (password.length() < 8) return false;

        Pattern upper = Pattern.compile("[A-Z]");
        Pattern lower = Pattern.compile("[a-z]");
        Pattern digit = Pattern.compile("[0-9]");
        Pattern special = Pattern.compile("[^A-Za-z0-9]");

        return upper.matcher(password).find() &&
               lower.matcher(password).find() &&
               digit.matcher(password).find() &&
               special.matcher(password).find();
    }

    private void checkPasswordStrength() {
        String password = new String(passwordField.getPassword());
        if (isPasswordSecure(password)) {
            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("Strong password");
        } else {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Weak password");
        }
    }

    // Simple password hash with SHA-256
	    private String hashPassword(String password) {
	        try {
	            MessageDigest md = MessageDigest.getInstance("SHA-256");
	            byte[] hashed = md.digest(password.getBytes());
	            StringBuilder sb = new StringBuilder();
	            for (byte b : hashed) {
	                sb.append(String.format("%02x", b));
	            }
	            return sb.toString();
	        } catch (NoSuchAlgorithmException e) {
	            e.printStackTrace();
	            return null; // fallback, shouldn't happen
	        }
	    }

    interface SimpleDocumentListener extends javax.swing.event.DocumentListener {
        void update();
        @Override default void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
        @Override default void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
        @Override default void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
    }
}
