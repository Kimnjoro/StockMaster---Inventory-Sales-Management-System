package com.stockmaster;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {
    private String adminUsername;

    public AdminDashboard(String username) {
        this.adminUsername = username;

        setTitle("StockMaster - Admin Dashboard (Logged in as: " + username + ")");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create buttons
        JButton addProductBtn = new JButton("Add Product");
        JButton viewProductBtn = new JButton("View Products");
        JButton salesReportBtn = new JButton("Sales Report");
        JButton manageUsersBtn = new JButton("Manage Users");
        JButton logoutBtn = new JButton("Logout");

        // Add button actions
        addProductBtn.addActionListener(e -> {
            new AddProductForm().setVisible(true);
        });

        viewProductBtn.addActionListener(e -> {
            new ViewProductsForm().setVisible(true); // View products
        });

        salesReportBtn.addActionListener(e -> {
            new ViewSalesForm(adminUsername).setVisible(true); // ✅ Pass username
        });

        manageUsersBtn.addActionListener(e -> {
            new ManageUsersForm().setVisible(true);
        });

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginForm().setVisible(true);
        });

        // Layout
        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.add(addProductBtn);
        panel.add(viewProductBtn);
        panel.add(salesReportBtn);
        panel.add(manageUsersBtn);
        panel.add(logoutBtn);

        add(panel, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboard("admin").setVisible(true));
    }
}
