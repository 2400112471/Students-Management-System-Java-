package ThuVien.ui;

import ThuVien.dao.TacGiaDAO;
import ThuVien.model.TacGia;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TacGiaPanel extends JPanel {

    private TacGiaDAO dao = new TacGiaDAO();
    private JTable table;
    private DefaultTableModel model;

    public TacGiaPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(241, 245, 249));
        buildUI();
        loadData();
    }

    private void buildUI() {
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("✍️  Quản lý Tác giả");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(new Color(15, 23, 42));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setBackground(Color.WHITE);
        JButton btnRefresh = SachPanel.makeButton("↩ Làm mới", new Color(100, 116, 139));
        JButton btnAdd    = SachPanel.makeButton("➕ Thêm", new Color(16, 185, 129));
        JButton btnEdit   = SachPanel.makeButton("✏️ Sửa",  new Color(245, 158, 11));
        JButton btnDelete = SachPanel.makeButton("🗑️ Xóa",  new Color(239, 68, 68));
        
        
        btnRefresh.addActionListener(e -> loadData());
        btnAdd.addActionListener(e    -> openForm(null));
        btnEdit.addActionListener(e   -> openEdit());
        btnDelete.addActionListener(e -> doDelete());

        right.add(btnRefresh); right.add(btnAdd); right.add(btnEdit); right.add(btnDelete);
        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        String[] cols = {"ID", "Tên tác giả", "Quốc tịch", "Mô tả"};
        model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(model);
        SachPanel.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(60);

        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadData() {
        model.setRowCount(0);
        dao.getAll().forEach(t -> model.addRow(new Object[]{t.getId(), t.getTenTacGia(), t.getQuocTich(), t.getMoTa()}));
    }

    private void openEdit() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Chọn tác giả!"); return; }
        int id = (int) model.getValueAt(row, 0);
        dao.getAll().stream().filter(t -> t.getId() == id).findFirst().ifPresent(this::openForm);
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Chọn tác giả!"); return; }
        int id = (int) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Xóa tác giả này?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (dao.delete(id)) loadData();
            else JOptionPane.showMessageDialog(this, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openForm(TacGia tg) {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            tg == null ? "Thêm tác giả" : "Sửa tác giả", true);
        d.setSize(380, 250);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtTen  = new JTextField(tg != null ? tg.getTenTacGia() : "");
        JTextField txtQuoc = new JTextField(tg != null ? tg.getQuocTich() : "");
        JTextField txtMoTa = new JTextField(tg != null ? tg.getMoTa() : "");
        txtTen.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtQuoc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtMoTa.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        String[] labels = {"Tên tác giả *", "Quốc tịch", "Mô tả"};
        JTextField[] fields = {txtTen, txtQuoc, txtMoTa};
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lbl.setForeground(new Color(71, 85, 105));
            form.add(lbl, gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            form.add(fields[i], gbc);
        }

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        btns.setBackground(new Color(248, 250, 252));
        JButton save = SachPanel.makeButton("💾 Lưu", new Color(16, 185, 129));
        JButton cancel = SachPanel.makeButton("Hủy", new Color(100, 116, 139));
        cancel.addActionListener(e -> d.dispose());
        save.addActionListener(e -> {
            String ten = txtTen.getText().trim();
            if (ten.isEmpty()) { JOptionPane.showMessageDialog(d, "Tên tác giả là bắt buộc!"); return; }
            TacGia obj = tg != null ? tg : new TacGia();
            obj.setTenTacGia(ten);
            obj.setQuocTich(txtQuoc.getText().trim());
            obj.setMoTa(txtMoTa.getText().trim());
            boolean ok = tg == null ? dao.insert(obj) : dao.update(obj);
            if (ok) { d.dispose(); loadData(); }
            else JOptionPane.showMessageDialog(d, "Lưu thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        });
        btns.add(save); btns.add(cancel);
        d.add(form, BorderLayout.CENTER);
        d.add(btns, BorderLayout.SOUTH);
        d.setVisible(true);
    }
}