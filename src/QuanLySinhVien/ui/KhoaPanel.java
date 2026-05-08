package QuanLySinhVien.ui;

import QuanLySinhVien.dao.KhoaDAO;
import QuanLySinhVien.model.Khoa;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class KhoaPanel extends JPanel {

    private KhoaDAO khoaDAO = new KhoaDAO();
    private JTable table;
    private DefaultTableModel model;

    public KhoaPanel() {
        setLayout(new BorderLayout());
        setBackground(UIHelper.BG_PAGE);
        buildUI();
        loadData(khoaDAO.getAll());
    }

    private void buildUI() {
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("🏛️  Quản lý Khoa");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(new Color(15, 23, 42));

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightTools.setBackground(Color.WHITE);

        JButton btnAdd     = UIHelper.makeButton("➕ Thêm khoa", UIHelper.ACCENT_SUCCESS);
        JButton btnEdit    = UIHelper.makeButton("✏️ Sửa",        UIHelper.ACCENT_WARNING);
        JButton btnDelete  = UIHelper.makeButton("🗑️ Xóa",        UIHelper.ACCENT_DANGER);
        JButton btnRefresh = UIHelper.makeButton("↩ Làm mới",   UIHelper.ACCENT_NEUTRAL);

        btnAdd.addActionListener(e -> openForm(null));
        btnEdit.addActionListener(e -> openEdit());
        btnDelete.addActionListener(e -> doDelete());
        btnRefresh.addActionListener(e -> loadData(khoaDAO.getAll()));

        rightTools.add(btnRefresh); rightTools.add(btnAdd); rightTools.add(btnEdit); rightTools.add(btnDelete);
        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);

        String[] cols = {"ID", "Mã khoa", "Tên khoa", "Mô tả"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UIHelper.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) openEdit(); }
        });

        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadData(List<Khoa> list) {
        model.setRowCount(0);
        for (Khoa k : list)
            model.addRow(new Object[]{ k.getId(), k.getMaKhoa(), k.getTenKhoa(), k.getMoTa() });
    }

    private void openEdit() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một khoa!"); return; }
        int id = (int) model.getValueAt(row, 0);
        khoaDAO.getAll().stream().filter(k -> k.getId() == id).findFirst().ifPresent(this::openForm);
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một khoa!"); return; }
        int id = (int) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 2);
        int confirm = JOptionPane.showConfirmDialog(this, "Xóa khoa \"" + name + "\"?",
            "Xác nhận", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (khoaDAO.delete(id)) { JOptionPane.showMessageDialog(this, "Đã xóa!"); loadData(khoaDAO.getAll()); }
            else JOptionPane.showMessageDialog(this, "Xóa thất bại! Khoa này còn sinh viên hoặc môn học.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openForm(Khoa khoa) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            khoa == null ? "Thêm khoa mới" : "Sửa thông tin khoa", true);
        dialog.setSize(420, 280);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 24, 10, 24));
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JTextField txtMa  = new JTextField(khoa != null ? khoa.getMaKhoa() : "");
        JTextField txtTen = new JTextField(khoa != null ? khoa.getTenKhoa() : "");
        JTextArea txtMoTa = new JTextArea(khoa != null ? khoa.getMoTa() : "", 3, 20);
        txtMoTa.setLineWrap(true);

        int r = 0;
        UIHelper.addFormRow(formPanel, gbc, r++, "Mã khoa *", txtMa);
        UIHelper.addFormRow(formPanel, gbc, r++, "Tên khoa *", txtTen);
        UIHelper.addFormRow(formPanel, gbc, r,   "Mô tả",      new JScrollPane(txtMoTa));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));
        JButton btnSave   = UIHelper.makeButton("💾 Lưu", UIHelper.ACCENT_SUCCESS);
        JButton btnCancel = UIHelper.makeButton("Hủy",    UIHelper.ACCENT_NEUTRAL);
        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            String ma = txtMa.getText().trim(), ten = txtTen.getText().trim();
            if (ma.isEmpty() || ten.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Mã và tên khoa là bắt buộc!"); return; }
            Khoa k = khoa != null ? khoa : new Khoa();
            k.setMaKhoa(ma); k.setTenKhoa(ten); k.setMoTa(txtMoTa.getText().trim());
            boolean ok = khoa == null ? khoaDAO.insert(k) : khoaDAO.update(k);
            if (ok) { JOptionPane.showMessageDialog(dialog, "Lưu thành công!"); dialog.dispose(); loadData(khoaDAO.getAll()); }
            else JOptionPane.showMessageDialog(dialog, "Lưu thất bại! Mã khoa đã tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        });
        btnPanel.add(btnSave); btnPanel.add(btnCancel);
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
