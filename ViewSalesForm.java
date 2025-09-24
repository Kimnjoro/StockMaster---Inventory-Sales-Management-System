package com.stockmaster;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.print.*;
import java.io.FileWriter;
import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ViewSalesForm extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField dateField; // Format: YYYY-MM-DD

    public ViewSalesForm(String username) {
        setTitle("Sales History - Logged in as: " + username);
        setSize(950, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top panel for filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Filter by Date (YYYY-MM-DD):"));
        dateField = new JTextField(10);
        filterPanel.add(dateField);

        JButton filterBtn = new JButton("Apply Filter");
        JButton exportBtn = new JButton("Export to CSV");
        JButton printBtn = new JButton("Print as PDF");

        filterBtn.addActionListener(e -> loadSales());
        exportBtn.addActionListener(e -> exportToCSV());
        printBtn.addActionListener(this::printTable);

        filterPanel.add(filterBtn);
        filterPanel.add(exportBtn);
        filterPanel.add(printBtn);

        add(filterPanel, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[] {
                "Sale ID", "Date/Time", "Product(s)", "Quantity", "Unit Price", "Total"
        }, 0);

        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Load initial sales
        loadSales();

        setVisible(true);
    }

    private void loadSales() {
        tableModel.setRowCount(0); // Clear table

        String filterDate = dateField.getText().trim();

        String query = """
                SELECT s.id AS sale_id, s.date_time,
                       p.name AS product_name, sd.quantity, sd.price
                FROM sales s
                JOIN sale_details sd ON s.id = sd.sale_id
                JOIN products p ON sd.product_id = p.id
                """ + (filterDate.isEmpty() ? "" : "WHERE DATE(s.date_time) = ?") + """
                ORDER BY s.id DESC
                """;

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + DBHelper.getDatabasePath())) {
            PreparedStatement stmt = conn.prepareStatement(query);

            if (!filterDate.isEmpty()) {
                stmt.setString(1, filterDate);
            }

            ResultSet rs = stmt.executeQuery();
            Map<Integer, Object[]> saleMap = new HashMap<>();

            while (rs.next()) {
                int saleId = rs.getInt("sale_id");
                String dateTime = rs.getString("date_time");
                String product = rs.getString("product_name");
                int qty = rs.getInt("quantity");
                double price = rs.getDouble("price");
                double total = qty * price;

                if (saleMap.containsKey(saleId)) {
                    Object[] row = saleMap.get(saleId);
                    row[2] = row[2] + ", " + product;
                    row[3] = (int) row[3] + qty;
                    row[5] = (double) row[5] + total;
                } else {
                    saleMap.put(saleId, new Object[] {
                            saleId, dateTime, product, qty, price, total
                    });
                }
            }

            for (Object[] row : saleMap.values()) {
                tableModel.addRow(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading sales.");
        }
    }

    // 🖨️ Print as PDF
    private void printTable(ActionEvent e) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("StockMaster Sales Report");

        job.setPrintable(new Printable() {
            public int print(Graphics g, PageFormat pf, int pageIndex) {
                if (pageIndex > 0)
                    return Printable.NO_SUCH_PAGE;

                Graphics2D g2d = (Graphics2D) g;
                g2d.translate(pf.getImageableX(), pf.getImageableY());
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int y = 20;

                g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
                g2d.drawString("StockMaster Sales Report", 180, y);
                y += 20;

                g2d.setFont(new Font("SansSerif", Font.PLAIN, 10));
                g2d.drawString("Printed on: " + java.time.LocalDateTime.now(), 10, y);
                y += 10;

                g2d.drawLine(0, y, (int) pf.getImageableWidth(), y);
                y += 10;

                g2d.translate(0, y);

                double scaleX = pf.getImageableWidth() / table.getWidth();
                g2d.scale(scaleX, scaleX);

                table.print(g2d);

                return Printable.PAGE_EXISTS;
            }
        });

        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Print failed.");
            }
        }
    }

    // 📤 Export to CSV
    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save CSV File");
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            try (FileWriter csvWriter = new FileWriter(fileChooser.getSelectedFile() + ".csv")) {
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    csvWriter.append(tableModel.getColumnName(i));
                    if (i < tableModel.getColumnCount() - 1)
                        csvWriter.append(",");
                }
                csvWriter.append("\n");

                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        csvWriter.append(tableModel.getValueAt(i, j).toString());
                        if (j < tableModel.getColumnCount() - 1)
                            csvWriter.append(",");
                    }
                    csvWriter.append("\n");
                }

                csvWriter.flush();
                JOptionPane.showMessageDialog(this, "CSV Exported Successfully!");

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Failed to export CSV.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ViewSalesForm("admin"));
    }
}
