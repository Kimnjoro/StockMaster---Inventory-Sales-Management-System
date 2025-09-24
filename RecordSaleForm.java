package com.stockmaster;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.PrinterException;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RecordSaleForm extends JFrame {
    private JComboBox<String> productComboBox;
    private JTextField quantityField, totalPriceField;
    private JButton recordButton, cancelButton;
    private DefaultComboBoxModel<String> productModel;
    private Connection conn;
    private String cashierUsername; // NEW: to support cashier info

    // ✅ Constructor with cashierUsername
    public RecordSaleForm(String cashierUsername) {
        this.cashierUsername = cashierUsername;
        initUI();
    }

    // ✅ Default constructor for testing
    public RecordSaleForm() {
        this("Unknown");
    }

    private void initUI() {
        setTitle("Record Sale");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(5, 2, 10, 10));

        productModel = new DefaultComboBoxModel<>();
        productComboBox = new JComboBox<>(productModel);
        quantityField = new JTextField();
        totalPriceField = new JTextField();
        totalPriceField.setEditable(false);

        recordButton = new JButton("Record Sale");
        cancelButton = new JButton("Cancel");

        add(new JLabel("Select Product:"));
        add(productComboBox);
        add(new JLabel("Quantity:"));
        add(quantityField);
        add(new JLabel("Total Price:"));
        add(totalPriceField);
        add(recordButton);
        add(cancelButton);

        loadProducts();

        quantityField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                updateTotal();
            }
        });

        recordButton.addActionListener(e -> recordSale());
        cancelButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void loadProducts() {
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:" + DBHelper.getDatabasePath());
            String query = "SELECT id, name FROM products";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                productModel.addElement(rs.getInt("id") + " - " + rs.getString("name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load products.");
        }
    }

    private void updateTotal() {
        try {
            String selected = (String) productComboBox.getSelectedItem();
            if (selected == null || quantityField.getText().isEmpty())
                return;

            int productId = Integer.parseInt(selected.split(" - ")[0]);
            int quantity = Integer.parseInt(quantityField.getText());

            PreparedStatement stmt = conn.prepareStatement("SELECT selling_price FROM products WHERE id = ?");
            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                double price = rs.getDouble("selling_price");
                totalPriceField.setText(String.format("%.2f", quantity * price));
            }
        } catch (Exception ex) {
            totalPriceField.setText("");
        }
    }

    private void recordSale() {
        try {
            String selected = (String) productComboBox.getSelectedItem();
            int productId = Integer.parseInt(selected.split(" - ")[0]);
            int quantity = Integer.parseInt(quantityField.getText());

            PreparedStatement checkStmt = conn
                    .prepareStatement("SELECT quantity, selling_price FROM products WHERE id = ?");
            checkStmt.setInt(1, productId);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                int stock = rs.getInt("quantity");
                double price = rs.getDouble("selling_price");
                if (quantity > stock) {
                    JOptionPane.showMessageDialog(this, "Insufficient stock.");
                    return;
                }

                conn.setAutoCommit(false);

                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                PreparedStatement saleStmt = conn.prepareStatement(
                        "INSERT INTO sales (date_time, cashier_name) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                saleStmt.setString(1, timestamp);
                saleStmt.setString(2, cashierUsername); // store cashier
                saleStmt.executeUpdate();
                ResultSet saleKeys = saleStmt.getGeneratedKeys();
                int saleId = 0;
                if (saleKeys.next())
                    saleId = saleKeys.getInt(1);

                PreparedStatement detailsStmt = conn.prepareStatement(
                        "INSERT INTO sale_details (sale_id, product_id, quantity, price) VALUES (?, ?, ?, ?)");
                detailsStmt.setInt(1, saleId);
                detailsStmt.setInt(2, productId);
                detailsStmt.setInt(3, quantity);
                detailsStmt.setDouble(4, price);
                detailsStmt.executeUpdate();

                PreparedStatement updateStmt = conn
                        .prepareStatement("UPDATE products SET quantity = quantity - ? WHERE id = ?");
                updateStmt.setInt(1, quantity);
                updateStmt.setInt(2, productId);
                updateStmt.executeUpdate();

                conn.commit();
                JOptionPane.showMessageDialog(this, "Sale recorded successfully!");

                printReceipt(saleId);
                dispose();
            }
        } catch (Exception e) {
            e.printStackTrace();
            try {
                conn.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(this, "Failed to record sale.");
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (Exception e) {
            }
        }
    }

    private void printReceipt(int saleId) {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + DBHelper.getDatabasePath())) {
            String query = """
                        SELECT s.id, s.date_time, s.cashier_name, p.name, sd.quantity, sd.price
                        FROM sales s
                        JOIN sale_details sd ON s.id = sd.sale_id
                        JOIN products p ON sd.product_id = p.id
                        WHERE s.id = ?
                    """;

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, saleId);
            ResultSet rs = stmt.executeQuery();

            StringBuilder receipt = new StringBuilder();
            receipt.append("        STOCKMASTER RECEIPT\n");
            receipt.append("====================================\n");
            double grandTotal = 0;
            String dateTime = "";

            while (rs.next()) {
                if (dateTime.isEmpty()) {
                    dateTime = rs.getString("date_time");
                    receipt.append("Sale ID: ").append(rs.getInt("id")).append("\n");
                    receipt.append("Date/Time: ").append(dateTime).append("\n");
                    receipt.append("Cashier: ").append(rs.getString("cashier_name")).append("\n");
                    receipt.append("------------------------------------\n");
                }

                String name = rs.getString("name");
                int qty = rs.getInt("quantity");
                double price = rs.getDouble("price");
                double total = qty * price;
                grandTotal += total;

                receipt.append(String.format("%s x%d @ %.2f = %.2f\n", name, qty, price, total));
            }

            receipt.append("------------------------------------\n");
            receipt.append(String.format("TOTAL: KES %.2f\n", grandTotal));
            receipt.append("====================================\n");
            receipt.append("      THANK YOU FOR YOUR PURCHASE!\n");

            JTextArea textArea = new JTextArea(receipt.toString());
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            textArea.setEditable(false);

            textArea.print();

        } catch (SQLException | PrinterException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to print receipt.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RecordSaleForm().setVisible(true));
    }
}
