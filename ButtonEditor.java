package com.stockmaster;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.*;
import java.sql.*;

public class ButtonEditor extends DefaultCellEditor {
    private JButton button;
    private boolean clicked;
    private ManageUsersForm parent;

    public ButtonEditor(JCheckBox checkBox, ManageUsersForm parent) {
        super(checkBox);
        this.parent = parent;
        button = new JButton("Delete");
        button.setOpaque(true);

        button.addActionListener(e -> {
            fireEditingStopped();
            int row = parent.userTable.getSelectedRow();
            int userId = (int) parent.userTable.getValueAt(row, 0);

            int confirm = JOptionPane.showConfirmDialog(button, "Delete this user?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + DBHelper.getDatabasePath())) {
                    PreparedStatement stmt = conn.prepareStatement("DELETE FROM users WHERE id = ?");
                    stmt.setInt(1, userId);
                    stmt.executeUpdate();
                    parent.loadUsers();
                    JOptionPane.showMessageDialog(button, "User deleted.");
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(button, "Failed to delete user.");
                }
            }
        });
    }

    public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int col) {
        clicked = true;
        return button;
    }

    public Object getCellEditorValue() {
        return clicked ? "Delete" : "";
    }

    public boolean stopCellEditing() {
        clicked = false;
        return super.stopCellEditing();
    }
}
