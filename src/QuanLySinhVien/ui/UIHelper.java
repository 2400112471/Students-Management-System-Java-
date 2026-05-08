package QuanLySinhVien.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Shared UI utilities — style helpers reused across all panels.
 */
public class UIHelper {

    public static void styleTable(JTable t) {
        t.setRowHeight(30);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(new Color(248, 250, 252));
        t.getTableHeader().setForeground(new Color(30, 41, 59));
        t.setSelectionBackground(new Color(224, 231, 255));
        t.setSelectionForeground(new Color(15, 23, 42));
        t.setGridColor(new Color(226, 232, 240));
        t.setShowGrid(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    }

    public static JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        return btn;
    }

    public static void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(71, 85, 105));
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(field, gbc);
    }

    public static Color ACCENT_PRIMARY   = new Color(99, 102, 241);
    public static Color ACCENT_SUCCESS   = new Color(16, 185, 129);
    public static Color ACCENT_WARNING   = new Color(245, 158, 11);
    public static Color ACCENT_DANGER    = new Color(239, 68, 68);
    public static Color ACCENT_NEUTRAL   = new Color(100, 116, 139);
    public static Color BG_PAGE          = new Color(241, 245, 249);
}
