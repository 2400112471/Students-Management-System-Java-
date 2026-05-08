package QuanLySinhVien.ui;

import QuanLySinhVien.dao.LopHocDAO;
import QuanLySinhVien.dao.KhoaDAO;
import QuanLySinhVien.model.LopHoc;
import QuanLySinhVien.model.Khoa;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class LopHocPanel extends JPanel {

    private LopHocDAO lopDAO = new LopHocDAO();
    private KhoaDAO khoaDAO  = new KhoaDAO();

    private JTable table;
    private DefaultTableModel model;

    public LopHocPanel() {
        setLayout(new BorderLayout());
        setBackground(UIHelper.BG_PAGE);
        buildUI();
        loadData(lopDAO.getAll());
    }

    private void buildUI() {
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("🏫  Quản lý Lớp học");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(new Color(15, 23, 42));

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightTools.setBackground(Color.WHITE);

        JButton btnAdd    = UIHelper.makeButton("➕ Thêm lớp", UIHelper.ACCENT_SUCCESS);
        JButton btnEdit   = UIHelper.makeButton("✏️ Sửa",       UIHelper.ACCENT_WARNING);
        JButton btnDelete = UIHelper.makeButton("🗑️ Xóa",       UIHelper.ACCENT_DANGER);
        JButton btnRefresh = UIHelper.makeButton("↩ Làm mới",  UIHelper.ACCENT_NEUTRAL);

        btnAdd.addActionListener(e -> openForm(null));
        btnEdit.addActionListener(e -> openEdit());
        btnDelete.addActionListener(e -> doDelete());
        btnRefresh.addActionListener(e -> loadData(lopDAO.getAll()));

        rightTools.add(btnRefresh); rightTools.add(btnAdd); rightTools.add(btnEdit); rightTools.add(btnDelete);
        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);

        String[] cols = {"ID", "Mã lớp", "Tên lớp", "Khoa", "Năm học", "Sĩ số"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UIHelper.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) openEdit(); }
        });

        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadData(List<LopHoc> list) {
        model.setRowCount(0);
        for (LopHoc l : list)
            model.addRow(new Object[]{ l.getId(), l.getMaLop(), l.getTenLop(), l.getTenKhoa(), l.getNamHoc(), l.getSiSo() });
    }

    private void openEdit() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một lớp!"); return; }
        int id = (int) model.getValueAt(row, 0);
        lopDAO.getAll().stream().filter(l -> l.getId() == id).findFirst().ifPresent(this::openForm);
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một lớp!"); return; }
        int id = (int) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 2);
        int confirm = JOptionPane.showConfirmDialog(this, "Xóa lớp \"" + name + "\"?",
            "Xác nhận", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (lopDAO.delete(id)) { JOptionPane.showMessageDialog(this, "Đã xóa!"); loadData(lopDAO.getAll()); }
            else JOptionPane.showMessageDialog(this, "Xóa thất bại! Lớp này còn sinh viên.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openForm(LopHoc lop) {
        List<Khoa> khoas = khoaDAO.getAll();

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            lop == null ? "Thêm lớp mới" : "Sửa lớp học", true);
        dialog.setSize(420, 340);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 24, 10, 24));
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JTextField txtMa    = new JTextField(lop != null ? lop.getMaLop() : "");
        JTextField txtTen   = new JTextField(lop != null ? lop.getTenLop() : "");
        JTextField txtNam   = new JTextField(lop != null ? lop.getNamHoc() : "");
        JTextField txtSiSo  = new JTextField(lop != null ? String.valueOf(lop.getSiSo()) : "0");
        JComboBox<Khoa> cbxKhoa = new JComboBox<>(khoas.toArray(new Khoa[0]));
        if (lop != null) khoas.stream().filter(k -> k.getId() == lop.getKhoaId()).findFirst().ifPresent(cbxKhoa::setSelectedItem);

        int r = 0;
        UIHelper.addFormRow(formPanel, gbc, r++, "Mã lớp *",   txtMa);
        UIHelper.addFormRow(formPanel, gbc, r++, "Tên lớp *",  txtTen);
        UIHelper.addFormRow(formPanel, gbc, r++, "Khoa",        cbxKhoa);
        UIHelper.addFormRow(formPanel, gbc, r++, "Năm học",     txtNam);
        UIHelper.addFormRow(formPanel, gbc, r,   "Sĩ số",       txtSiSo);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));
        JButton btnSave   = UIHelper.makeButton("💾 Lưu", UIHelper.ACCENT_SUCCESS);
        JButton btnCancel = UIHelper.makeButton("Hủy",    UIHelper.ACCENT_NEUTRAL);
        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            String ma = txtMa.getText().trim(), ten = txtTen.getText().trim();
            if (ma.isEmpty() || ten.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Mã và tên lớp là bắt buộc!"); return; }
            LopHoc l = lop != null ? lop : new LopHoc();
            l.setMaLop(ma); l.setTenLop(ten);
            l.setKhoaId(((Khoa) cbxKhoa.getSelectedItem()).getId());
            l.setNamHoc(txtNam.getText().trim());
            try { l.setSiSo(Integer.parseInt(txtSiSo.getText().trim())); } catch (Exception ex) { l.setSiSo(0); }
            boolean ok = lop == null ? lopDAO.insert(l) : lopDAO.update(l);
            if (ok) { JOptionPane.showMessageDialog(dialog, "Lưu thành công!"); dialog.dispose(); loadData(lopDAO.getAll()); }
            else JOptionPane.showMessageDialog(dialog, "Lưu thất bại! Mã lớp có thể đã tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        });
        btnPanel.add(btnSave); btnPanel.add(btnCancel);
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
