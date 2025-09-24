package com.stockmaster;

import javax.swing.*;
import java.awt.*;

public class CashierDashboard extends JFrame {
    private String cashierUsername;

    public CashierDashboard(String username) {
        this.cashierUsername = username;

        setTitle("StockMaster - Cashier Dashboard");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel welcomeLabel = new JLabel("Welcome, " + cashierUsername + "!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JButton recordSaleButton = new JButton("Record Sale");
        JButton viewSalesButton = new JButton("View My Sales");
        JButton logoutButton = new JButton("Logout");

        recordSaleButton.addActionListener(e -> new RecordSaleForm(cashierUsername).setVisible(true));

        viewSalesButton.addActionListener(e -> new ViewSalesForm(cashierUsername).setVisible(true));

        logoutButton.addActionListener(e -> {
            dispose(); // Close dashboard
            new LoginForm().setVisible(true);
        });

        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.add(welcomeLabel);
        panel.add(recordSaleButton);
        panel.add(viewSalesButton);
        panel.add(logoutButton);

        add(panel);
    }
}
