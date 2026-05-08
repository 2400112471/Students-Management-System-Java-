package QuanLySinhVien.ui;

import QuanLySinhVien.dao.DiemDAO;
import QuanLySinhVien.dao.SinhVienDAO;
import QuanLySinhVien.dao.MonHocDAO;
import QuanLySinhVien.model.Diem;
import QuanLySinhVien.model.SinhVien;
import QuanLySinhVien.model.MonHoc;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class DiemPanel extends JPanel {

    private DiemDAO diemDAO     = new DiemDAO();
    private SinhVienDAO svDAO   = new SinhVienDAO();
    private MonHocDAO monDAO    = new MonHocDAO();

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;

    public DiemPanel() {
        setLayout(new BorderLayout());
        setBackground(UIHelper.BG_PAGE);
        buildUI();
        loadData(diemDAO.getAll());
    }

    private void buildUI() {
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("📝  Quản lý Điểm số");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(new Color(15, 23, 42));

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightTools.setBackground(Color.WHITE);

        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        JButton btnSearch  = UIHelper.makeButton("🔍 Tìm", UIHelper.ACCENT_PRIMARY);
        JButton btnRefresh = UIHelper.makeButton("↩ Làm mới", UIHelper.ACCENT_NEUTRAL);
        JButton btnAdd     = UIHelper.makeButton("➕ Nhập điểm", UIHelper.ACCENT_SUCCESS);
        JButton btnEdit    = UIHelper.makeButton("✏️ Sửa", UIHelper.ACCENT_WARNING);
        JButton btnDelete  = UIHelper.makeButton("🗑️ Xóa", UIHelper.ACCENT_DANGER);

        btnSearch.addActionListener(e -> doSearch());
        txtSearch.addActionListener(e -> doSearch());
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadData(diemDAO.getAll()); });
        btnAdd.addActionListener(e -> openForm(null));
        btnEdit.addActionListener(e -> openEdit());
        btnDelete.addActionListener(e -> doDelete());

        rightTools.add(txtSearch); rightTools.add(btnSearch); rightTools.add(btnRefresh);
        rightTools.add(new JSeparator(SwingConstants.VERTICAL));
        rightTools.add(btnAdd); rightTools.add(btnEdit); rightTools.add(btnDelete);

        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);

        String[] cols = {"ID", "Mã SV", "Họ tên", "Môn học", "Học kỳ", "Giữa kỳ", "Cuối kỳ", "Tổng kết", "Xếp loại"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UIHelper.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);

        // Color rows by xếp loại
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) {
                    String xepLoai = (String) model.getValueAt(row, 8);
                    if ("Xuất sắc".equals(xepLoai) || "Giỏi".equals(xepLoai))
                        c.setBackground(new Color(209, 250, 229));
                    else if ("Yếu".equals(xepLoai))
                        c.setBackground(new Color(254, 226, 226));
                    else
                        c.setBackground(Color.WHITE);
                }
                return c;
            }
        });

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) openEdit(); }
        });

        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadData(List<Diem> list) {
        model.setRowCount(0);
        for (Diem d : list) {
            model.addRow(new Object[]{
                d.getId(), d.getMaSv(), d.getHoTen(), d.getTenMon(),
                d.getHocKy(), d.getDiemGiuaKy(), d.getDiemCuoiKy(),
                d.getDiemTongKet(), d.getXepLoai()
            });
        }
    }

    private void doSearch() {
        String kw = txtSearch.getText().trim();
        loadData(kw.isEmpty() ? diemDAO.getAll() : diemDAO.search(kw));
    }

    private void openEdit() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng điểm!"); return; }
        int id = (int) model.getValueAt(row, 0);
        // Find diem object
        List<Diem> all = diemDAO.getAll();
        Diem found = all.stream().filter(d -> d.getId() == id).findFirst().orElse(null);
        openForm(found);
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng điểm!"); return; }
        int id = (int) model.getValueAt(row, 0);
        String name = model.getValueAt(row, 2) + " - " + model.getValueAt(row, 3);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Xóa điểm của \"" + name + "\"?",
            "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (diemDAO.delete(id)) { JOptionPane.showMessageDialog(this, "Đã xóa thành công!"); loadData(diemDAO.getAll()); }
            else JOptionPane.showMessageDialog(this, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openForm(Diem diem) {
        List<SinhVien> svList  = svDAO.getAll();
        List<MonHoc>   monList = monDAO.getAll();

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            diem == null ? "Nhập điểm mới" : "Sửa điểm", true);
        dialog.setSize(460, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 24, 10, 24));
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JComboBox<SinhVien> cbxSV  = new JComboBox<>(svList.toArray(new SinhVien[0]));
        JComboBox<MonHoc>   cbxMon = new JComboBox<>(monList.toArray(new MonHoc[0]));
        JTextField txtHocKy  = new JTextField(diem != null ? diem.getHocKy() : "HK1-2024");
        JTextField txtGiuaKy = new JTextField(diem != null ? String.valueOf(diem.getDiemGiuaKy()) : "0");
        JTextField txtCuoiKy = new JTextField(diem != null ? String.valueOf(diem.getDiemCuoiKy()) : "0");

        if (diem != null) {
            svList.stream().filter(s -> s.getId() == diem.getSinhVienId()).findFirst().ifPresent(cbxSV::setSelectedItem);
            monList.stream().filter(m -> m.getId() == diem.getMonHocId()).findFirst().ifPresent(cbxMon::setSelectedItem);
        }

        int row = 0;
        UIHelper.addFormRow(formPanel, gbc, row++, "Sinh viên *",  cbxSV);
        UIHelper.addFormRow(formPanel, gbc, row++, "Môn học *",    cbxMon);
        UIHelper.addFormRow(formPanel, gbc, row++, "Học kỳ *",     txtHocKy);
        UIHelper.addFormRow(formPanel, gbc, row++, "Điểm giữa kỳ (40%)", txtGiuaKy);
        UIHelper.addFormRow(formPanel, gbc, row,   "Điểm cuối kỳ (60%)", txtCuoiKy);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));

        JButton btnSave   = UIHelper.makeButton("💾 Lưu", UIHelper.ACCENT_SUCCESS);
        JButton btnCancel = UIHelper.makeButton("Hủy",    UIHelper.ACCENT_NEUTRAL);
        btnCancel.addActionListener(e -> dialog.dispose());

        btnSave.addActionListener(e -> {
            try {
                Diem d = diem != null ? diem : new Diem();
                d.setSinhVienId(((SinhVien) cbxSV.getSelectedItem()).getId());
                d.setMonHocId(((MonHoc) cbxMon.getSelectedItem()).getId());
                d.setHocKy(txtHocKy.getText().trim());
                double gk = Double.parseDouble(txtGiuaKy.getText().trim());
                double ck = Double.parseDouble(txtCuoiKy.getText().trim());
                if (gk < 0 || gk > 10 || ck < 0 || ck > 10)
                    throw new NumberFormatException("Điểm phải từ 0 đến 10");
                d.setDiemGiuaKy(gk);
                d.setDiemCuoiKy(ck);
                d.tinhDiemTongKet();

                boolean ok = diem == null ? diemDAO.insert(d) : diemDAO.update(d);
                if (ok) {
                    JOptionPane.showMessageDialog(dialog,
                        "Lưu thành công!\nĐiểm tổng kết: " + d.getDiemTongKet() + " — " + d.getXepLoai());
                    dialog.dispose();
                    loadData(diemDAO.getAll());
                } else {
                    JOptionPane.showMessageDialog(dialog,
                        "Lưu thất bại! Sinh viên này có thể đã có điểm môn này trong học kỳ đó.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Điểm không hợp lệ: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnSave); btnPanel.add(btnCancel);
        dialog.add(new JScrollPane(formPanel), BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
