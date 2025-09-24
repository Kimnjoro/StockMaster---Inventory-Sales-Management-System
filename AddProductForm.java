package com.stockmaster;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.io.File;
import java.io.IOException;

public class AddProductForm extends JFrame {
    private JTextField nameField, descriptionField, quantityField, buyingPriceField, sellingPriceField;

    public AddProductForm() {
        setTitle("Add New Product");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Product Name:"));
        nameField = new JTextField();
        panel.add(nameField);

        panel.add(new JLabel("Description:"));
        descriptionField = new JTextField();
        panel.add(descriptionField);

        panel.add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        panel.add(quantityField);

        panel.add(new JLabel("Buying Price:"));
        buyingPriceField = new JTextField();
        panel.add(buyingPriceField);

        panel.add(new JLabel("Selling Price:"));
        sellingPriceField = new JTextField();
        panel.add(sellingPriceField);

        JButton addButton = new JButton("Add Product");
        panel.add(addButton);

        JButton cancelButton = new JButton("Cancel");
        panel.add(cancelButton);

        add(panel);

        addButton.addActionListener(e -> addProduct());
        cancelButton.addActionListener(e -> dispose());
    }

    private void addProduct() {
        String name = nameField.getText().trim();
        String desc = descriptionField.getText().trim();
        String qtyStr = quantityField.getText().trim();
        String buyStr = buyingPriceField.getText().trim();
        String sellStr = sellingPriceField.getText().trim();

        if (name.isEmpty() || desc.isEmpty() || qtyStr.isEmpty() || buyStr.isEmpty() || sellStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        try {
            int qty = Integer.parseInt(qtyStr);
            double buying = Double.parseDouble(buyStr);
            double selling = Double.parseDouble(sellStr);

            File dbFile = new File("database/stockmaster.db");
            String dbPath = dbFile.getCanonicalPath();

            System.out.println("DEBUG: Using DB path = " + dbPath);
            System.out.println("DEBUG: DB file exists = " + dbFile.exists());

            if (!dbFile.getParentFile().exists()) {
                JOptionPane.showMessageDialog(this, "The 'database' folder does not exist.");
                return;
            }

            if (!dbFile.exists()) {
                JOptionPane.showMessageDialog(this,
                        "The 'stockmaster.db' file does not exist in the 'database' folder.");
                return;
            }

            // ✅ Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");

            Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            String sql = "INSERT INTO products (name, description, quantity, buying_price, selling_price) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, desc);
            pstmt.setInt(3, qty);
            pstmt.setDouble(4, buying);
            pstmt.setDouble(5, selling);
            pstmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Product added successfully!");
            conn.close();
            dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for quantity and prices.");
            ex.printStackTrace();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            ex.printStackTrace();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "File path error: " + ex.getMessage());
            ex.printStackTrace();
        } catch (ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "SQLite JDBC driver not found.");
            ex.printStackTrace();
        }
    }
}
