package QuanLySinhVien.ui;

import QuanLySinhVien.dao.MonHocDAO;
import QuanLySinhVien.dao.KhoaDAO;
import QuanLySinhVien.model.MonHoc;
import QuanLySinhVien.model.Khoa;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class MonHocPanel extends JPanel {

    private MonHocDAO monDAO = new MonHocDAO();
    private KhoaDAO khoaDAO  = new KhoaDAO();

    private JTable table;
    private DefaultTableModel model;

    public MonHocPanel() {
        setLayout(new BorderLayout());
        setBackground(UIHelper.BG_PAGE);
        buildUI();
        loadData(monDAO.getAll());
    }

    private void buildUI() {
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("📚  Quản lý Môn học");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(new Color(15, 23, 42));

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightTools.setBackground(Color.WHITE);

        JButton btnAdd     = UIHelper.makeButton("➕ Thêm môn",  UIHelper.ACCENT_SUCCESS);
        JButton btnEdit    = UIHelper.makeButton("✏️ Sửa",        UIHelper.ACCENT_WARNING);
        JButton btnDelete  = UIHelper.makeButton("🗑️ Xóa",        UIHelper.ACCENT_DANGER);
        JButton btnRefresh = UIHelper.makeButton("↩ Làm mới",   UIHelper.ACCENT_NEUTRAL);

        btnAdd.addActionListener(e -> openForm(null));
        btnEdit.addActionListener(e -> openEdit());
        btnDelete.addActionListener(e -> doDelete());
        btnRefresh.addActionListener(e -> loadData(monDAO.getAll()));

        rightTools.add(btnRefresh); rightTools.add(btnAdd); rightTools.add(btnEdit); rightTools.add(btnDelete);
        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);

        String[] cols = {"ID", "Mã môn", "Tên môn học", "Số tín chỉ", "Khoa"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UIHelper.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) openEdit(); }
        });

        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadData(List<MonHoc> list) {
        model.setRowCount(0);
        for (MonHoc m : list)
            model.addRow(new Object[]{ m.getId(), m.getMaMon(), m.getTenMon(), m.getSoTinChi(), m.getTenKhoa() });
    }

    private void openEdit() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một môn học!"); return; }
        int id = (int) model.getValueAt(row, 0);
        monDAO.getAll().stream().filter(m -> m.getId() == id).findFirst().ifPresent(this::openForm);
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một môn học!"); return; }
        int id = (int) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 2);
        int confirm = JOptionPane.showConfirmDialog(this, "Xóa môn học \"" + name + "\"?",
            "Xác nhận", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (monDAO.delete(id)) { JOptionPane.showMessageDialog(this, "Đã xóa!"); loadData(monDAO.getAll()); }
            else JOptionPane.showMessageDialog(this, "Xóa thất bại! Môn này có thể đang có điểm.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openForm(MonHoc mon) {
        List<Khoa> khoas = khoaDAO.getAll();

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            mon == null ? "Thêm môn học mới" : "Sửa môn học", true);
        dialog.setSize(420, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 24, 10, 24));
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JTextField txtMa    = new JTextField(mon != null ? mon.getMaMon() : "");
        JTextField txtTen   = new JTextField(mon != null ? mon.getTenMon() : "");
        JTextField txtTC    = new JTextField(mon != null ? String.valueOf(mon.getSoTinChi()) : "3");
        JTextArea  txtMoTa  = new JTextArea(mon != null ? mon.getMoTa() : "", 2, 20);
        JComboBox<Khoa> cbxKhoa = new JComboBox<>(khoas.toArray(new Khoa[0]));
        if (mon != null) khoas.stream().filter(k -> k.getId() == mon.getKhoaId()).findFirst().ifPresent(cbxKhoa::setSelectedItem);

        int r = 0;
        UIHelper.addFormRow(formPanel, gbc, r++, "Mã môn *",      txtMa);
        UIHelper.addFormRow(formPanel, gbc, r++, "Tên môn *",     txtTen);
        UIHelper.addFormRow(formPanel, gbc, r++, "Số tín chỉ *",  txtTC);
        UIHelper.addFormRow(formPanel, gbc, r++, "Khoa",           cbxKhoa);
        UIHelper.addFormRow(formPanel, gbc, r,   "Mô tả",          new JScrollPane(txtMoTa));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));
        JButton btnSave   = UIHelper.makeButton("💾 Lưu", UIHelper.ACCENT_SUCCESS);
        JButton btnCancel = UIHelper.makeButton("Hủy",    UIHelper.ACCENT_NEUTRAL);
        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            String ma = txtMa.getText().trim(), ten = txtTen.getText().trim();
            if (ma.isEmpty() || ten.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Mã và tên môn là bắt buộc!"); return; }
            MonHoc m = mon != null ? mon : new MonHoc();
            m.setMaMon(ma); m.setTenMon(ten);
            m.setKhoaId(((Khoa) cbxKhoa.getSelectedItem()).getId());
            m.setMoTa(txtMoTa.getText().trim());
            try { m.setSoTinChi(Integer.parseInt(txtTC.getText().trim())); }
            catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Số tín chỉ phải là số!"); return; }
            boolean ok = mon == null ? monDAO.insert(m) : monDAO.update(m);
            if (ok) { JOptionPane.showMessageDialog(dialog, "Lưu thành công!"); dialog.dispose(); loadData(monDAO.getAll()); }
            else JOptionPane.showMessageDialog(dialog, "Lưu thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        });
        btnPanel.add(btnSave); btnPanel.add(btnCancel);
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
