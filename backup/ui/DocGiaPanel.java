package ThuVien.ui;

import ThuVien.dao.DocGiaDAO;
import ThuVien.model.DocGia;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

public class DocGiaPanel extends JPanel {

    private DocGiaDAO dao = new DocGiaDAO();
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;

    public DocGiaPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(241, 245, 249));
        buildUI();
        loadData(dao.getAll());
    }

    private void buildUI() {
        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("👥  Quản lý Độc giả");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(new Color(15, 23, 42));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setBackground(Color.WHITE);

        txtSearch = new JTextField(18);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        JButton btnSearch  = SachPanel.makeButton("🔍 Tìm",       new Color(59, 130, 246));
        JButton btnRefresh = SachPanel.makeButton("↩ Làm mới",    new Color(100, 116, 139));
        JButton btnAdd     = SachPanel.makeButton("➕ Thêm",       new Color(16, 185, 129));
        JButton btnEdit    = SachPanel.makeButton("✏️ Sửa",        new Color(245, 158, 11));
        JButton btnDelete  = SachPanel.makeButton("🗑️ Xóa",        new Color(239, 68, 68));

        btnSearch.addActionListener(e -> doSearch());
        txtSearch.addActionListener(e -> doSearch());
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadData(dao.getAll()); });
        btnAdd.addActionListener(e -> openForm(null));
        btnEdit.addActionListener(e -> openEdit());
        btnDelete.addActionListener(e -> doDelete());

        right.add(txtSearch); right.add(btnSearch); right.add(btnRefresh);
        right.add(new JSeparator(SwingConstants.VERTICAL));
        right.add(btnAdd); right.add(btnEdit); right.add(btnDelete);

        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        // Table
        String[] cols = {"ID", "Mã độc giả", "Họ tên", "Email", "Điện thoại", "Ngày đăng ký", "Trạng thái"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        SachPanel.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) openEdit(); }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void loadData(List<DocGia> list) {
        model.setRowCount(0);
        for (DocGia dg : list) {
            model.addRow(new Object[]{
                dg.getId(), dg.getMaDocGia(), dg.getHoTen(), dg.getEmail(),
                dg.getSoDienThoai(), dg.getNgayDangKy(), dg.getTrangThai()
            });
        }
    }

    private void doSearch() {
        String kw = txtSearch.getText().trim();
        loadData(kw.isEmpty() ? dao.getAll() : dao.search(kw));
    }

    private void openEdit() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một độc giả!"); return; }
        openForm(dao.getById((int) model.getValueAt(row, 0)));
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một độc giả!"); return; }
        int id = (int) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 2);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Xóa độc giả \"" + name + "\"?\nLưu ý: sẽ xóa tất cả phiếu mượn của độc giả này!", "Xác nhận",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.delete(id)) { JOptionPane.showMessageDialog(this, "Đã xóa!"); loadData(dao.getAll()); }
            else JOptionPane.showMessageDialog(this, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openForm(DocGia dg) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            dg == null ? "Thêm độc giả" : "Sửa thông tin độc giả", true);
        dialog.setSize(430, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 4, 7, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtMa    = new JTextField(dg != null ? dg.getMaDocGia() : autoMa());
        JTextField txtTen   = new JTextField(dg != null ? dg.getHoTen() : "");
        JTextField txtEmail = new JTextField(dg != null ? dg.getEmail() : "");
        JTextField txtPhone = new JTextField(dg != null ? dg.getSoDienThoai() : "");
        JTextField txtDia   = new JTextField(dg != null ? dg.getDiaChi() : "");
        String[] statuses   = {"Hoạt động", "Tạm khóa"};
        JComboBox<String> cbxStatus = new JComboBox<>(statuses);
        if (dg != null) cbxStatus.setSelectedItem(dg.getTrangThai());

        addRow(form, gbc, 0, "Mã độc giả *", txtMa);
        addRow(form, gbc, 1, "Họ tên *",      txtTen);
        addRow(form, gbc, 2, "Email",          txtEmail);
        addRow(form, gbc, 3, "Điện thoại",     txtPhone);
        addRow(form, gbc, 4, "Địa chỉ",        txtDia);
        addRow(form, gbc, 5, "Trạng thái",     cbxStatus);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));

        JButton btnSave   = SachPanel.makeButton("💾 Lưu", new Color(16, 185, 129));
        JButton btnCancel = SachPanel.makeButton("Hủy",    new Color(100, 116, 139));
        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            if (txtMa.getText().trim().isEmpty() || txtTen.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Mã và họ tên là bắt buộc!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            DocGia d = dg != null ? dg : new DocGia();
            d.setMaDocGia(txtMa.getText().trim());
            d.setHoTen(txtTen.getText().trim());
            d.setEmail(txtEmail.getText().trim());
            d.setSoDienThoai(txtPhone.getText().trim());
            d.setDiaChi(txtDia.getText().trim());
            d.setTrangThai((String) cbxStatus.getSelectedItem());
            if (dg == null) d.setNgayDangKy(LocalDate.now());

            boolean ok = dg == null ? dao.insert(d) : dao.update(d);
            if (ok) { JOptionPane.showMessageDialog(dialog, "Lưu thành công!"); dialog.dispose(); loadData(dao.getAll()); }
            else JOptionPane.showMessageDialog(dialog, "Lưu thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        });

        btnPanel.add(btnSave); btnPanel.add(btnCancel);
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addRow(JPanel p, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(71, 85, 105));
        p.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        p.add(field, gbc);
    }

    private String autoMa() {
        List<DocGia> all = dao.getAll();
        return String.format("DG%03d", all.size() + 1);
    }
}
