package com.stockmaster;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class ManageUsersForm extends JFrame {
    public JTable userTable;

    DefaultTableModel tableModel;

    public ManageUsersForm() {
        setTitle("Manage Users");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Table
        tableModel = new DefaultTableModel(new String[] { "ID", "Username", "Role", "Delete" }, 0);
        userTable = new JTable(tableModel);
        loadUsers();

        // Add Delete button renderer/editor
        userTable.getColumn("Delete").setCellRenderer(new ButtonRenderer());
        userTable.getColumn("Delete").setCellEditor(new ButtonEditor(new JCheckBox(), this));

        JScrollPane scrollPane = new JScrollPane(userTable);
        add(scrollPane, BorderLayout.CENTER);

        // Add User button
        JButton addUserBtn = new JButton("Add User");
        addUserBtn.addActionListener(e -> openAddUserDialog());
        add(addUserBtn, BorderLayout.SOUTH);

        setVisible(true);
    }

    public void loadUsers() {

        tableModel.setRowCount(0);
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + DBHelper.getDatabasePath())) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, username, role FROM users");

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("username"));
                row.add(rs.getString("role"));
                row.add("Delete");
                tableModel.addRow(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading users.");
        }
    }

    private void openAddUserDialog() {
        JTextField usernameField = new JTextField();
        JTextField passwordField = new JTextField();
        String[] roles = { "admin", "cashier" }; // must match DB exactly
        JComboBox<String> roleCombo = new JComboBox<>(roles);

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Role:"));
        panel.add(roleCombo);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New User", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + DBHelper.getDatabasePath())) {
                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO users (username, password, role) VALUES (?, ?, ?)");
                stmt.setString(1, usernameField.getText());
                stmt.setString(2, passwordField.getText());
                stmt.setString(3, roleCombo.getSelectedItem().toString());
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "User added!");
                loadUsers();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Failed to add user.");
            }
        }
    }
}
