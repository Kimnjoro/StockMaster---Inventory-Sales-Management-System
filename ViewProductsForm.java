package com.stockmaster;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ViewProductsForm extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;

    public ViewProductsForm() {
        setTitle("View Products");
        setSize(900, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        tableModel = new DefaultTableModel(new String[] {
                "ID", "Name", "Category", "Description", "Quantity", "Buying Price", "Selling Price", "Edit", "Delete"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Only Edit/Delete columns are clickable
                return column == 7 || column == 8;
            }
        };

        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane);

        loadProducts();

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int column = table.getSelectedColumn();
                int row = table.getSelectedRow();
                if (row >= 0 && column >= 0) {
                    int id = (int) tableModel.getValueAt(row, 0);

                    if (column == 7) { // Edit
                        new EditProductForm(id);
                    } else if (column == 8) { // Delete
                        int confirm = JOptionPane.showConfirmDialog(null,
                                "Are you sure you want to delete this product?",
                                "Confirm Delete", JOptionPane.YES_NO_OPTION);
                        if (confirm == JOptionPane.YES_OPTION) {
                            deleteProduct(id);
                            tableModel.removeRow(row);
                        }
                    }
                }
            }
        });

        setVisible(true);
    }

    private void loadProducts() {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + DBHelper.getDatabasePath())) {
            String query = "SELECT * FROM products";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getInt("quantity"),
                        rs.getDouble("buying_price"),
                        rs.getDouble("selling_price"),
                        "Edit", "Delete"
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading products.");
        }
    }

    private void deleteProduct(int id) {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + DBHelper.getDatabasePath())) {
            String query = "DELETE FROM products WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting product.");
        }
    }

    // ✅ Main method to run this form directly
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ViewProductsForm());
    }
}
