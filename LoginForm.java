package com.stockmaster;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginForm extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginForm() {
        setTitle("StockMaster - Login");
        setSize(350, 200);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center window

        // UI layout
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        JButton loginButton = new JButton("Login");
        JButton exitButton = new JButton("Exit");
        panel.add(loginButton);
        panel.add(exitButton);

        add(panel);

        // Actions
        loginButton.addActionListener(e -> authenticate());
        exitButton.addActionListener(e -> System.exit(0));
    }

    private void authenticate() {
        String username = usernameField.getText().trim();
        String password = String.valueOf(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }

        try (Connection conn = DBHelper.getConnection()) {
            String sql = "SELECT username, role FROM users WHERE username = ? AND password = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role").toLowerCase();

                JOptionPane.showMessageDialog(this, "Login successful! Welcome, " + username + ".");

                if (role.equals("admin")) {
                    new AdminDashboard(username).setVisible(true);
                } else if (role.equals("cashier")) {
                    // JOptionPane.showMessageDialog(this, "Cashier dashboard not implemented
                    // yet.");
                    new CashierDashboard(username).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Unknown role: " + role);
                }

                dispose(); // Close login form
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
