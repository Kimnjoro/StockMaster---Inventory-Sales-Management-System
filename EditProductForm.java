package com.stockmaster;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class EditProductForm extends JFrame {
    private JTextField nameField, categoryField, descriptionField, quantityField, buyingPriceField, sellingPriceField;
    private int productId;

    public EditProductForm(int productId) {
        this.productId = productId;
        setTitle("Edit Product");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(7, 2));

        nameField = new JTextField();
        categoryField = new JTextField();
        descriptionField = new JTextField();
        quantityField = new JTextField();
        buyingPriceField = new JTextField();
        sellingPriceField = new JTextField();

        add(new JLabel("Name:"));
        add(nameField);
        add(new JLabel("Category:"));
        add(categoryField);
        add(new JLabel("Description:"));
        add(descriptionField);
        add(new JLabel("Quantity:"));
        add(quantityField);
        add(new JLabel("Buying Price:"));
        add(buyingPriceField);
        add(new JLabel("Selling Price:"));
        add(sellingPriceField);

        JButton updateBtn = new JButton("Update");
        updateBtn.addActionListener(e -> updateProduct());
        add(updateBtn);

        loadProductData();
        setVisible(true);
    }

    private void loadProductData() {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + DBHelper.getDatabasePath())) {
            String query = "SELECT * FROM products WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                nameField.setText(rs.getString("name"));
                categoryField.setText(rs.getString("category"));
                descriptionField.setText(rs.getString("description"));
                quantityField.setText(String.valueOf(rs.getInt("quantity")));
                buyingPriceField.setText(String.valueOf(rs.getDouble("buying_price")));
                sellingPriceField.setText(String.valueOf(rs.getDouble("selling_price")));
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading product.");
        }
    }

    private void updateProduct() {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + DBHelper.getDatabasePath())) {
            String query = "UPDATE products SET name=?, category=?, description=?, quantity=?, buying_price=?, selling_price=? WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, nameField.getText());
            stmt.setString(2, categoryField.getText());
            stmt.setString(3, descriptionField.getText());
            stmt.setInt(4, Integer.parseInt(quantityField.getText()));
            stmt.setDouble(5, Double.parseDouble(buyingPriceField.getText()));
            stmt.setDouble(6, Double.parseDouble(sellingPriceField.getText()));
            stmt.setInt(7, productId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product updated successfully.");
            dispose();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating product.");
        }
    }
}
