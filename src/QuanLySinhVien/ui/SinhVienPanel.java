package QuanLySinhVien.ui;

import QuanLySinhVien.dao.SinhVienDAO;
import QuanLySinhVien.dao.KhoaDAO;
import QuanLySinhVien.dao.LopHocDAO;
import QuanLySinhVien.model.SinhVien;
import QuanLySinhVien.model.Khoa;
import QuanLySinhVien.model.LopHoc;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

public class SinhVienPanel extends JPanel {

    private SinhVienDAO svDAO   = new SinhVienDAO();
    private KhoaDAO khoaDAO     = new KhoaDAO();
    private LopHocDAO lopDAO    = new LopHocDAO();

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;

    public SinhVienPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UIHelper.BG_PAGE);
        buildUI();
        loadData(svDAO.getAll());
    }

    private void buildUI() {
        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("👨‍🎓  Quản lý Sinh viên");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(new Color(15, 23, 42));

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightTools.setBackground(Color.WHITE);

        txtSearch = new JTextField(22);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        JButton btnSearch  = UIHelper.makeButton("🔍 Tìm",         UIHelper.ACCENT_PRIMARY);
        JButton btnRefresh = UIHelper.makeButton("↩ Làm mới",       UIHelper.ACCENT_NEUTRAL);
        JButton btnAdd     = UIHelper.makeButton("➕ Thêm SV",       UIHelper.ACCENT_SUCCESS);
        JButton btnEdit    = UIHelper.makeButton("✏️ Sửa",           UIHelper.ACCENT_WARNING);
        JButton btnDelete  = UIHelper.makeButton("🗑️ Xóa",           UIHelper.ACCENT_DANGER);

        btnSearch.addActionListener(e  -> doSearch());
        txtSearch.addActionListener(e  -> doSearch());
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadData(svDAO.getAll()); });
        btnAdd.addActionListener(e     -> openForm(null));
        btnEdit.addActionListener(e    -> openEdit());
        btnDelete.addActionListener(e  -> doDelete());

        rightTools.add(txtSearch);
        rightTools.add(btnSearch);
        rightTools.add(btnRefresh);
        rightTools.add(new JSeparator(SwingConstants.VERTICAL));
        rightTools.add(btnAdd);
        rightTools.add(btnEdit);
        rightTools.add(btnDelete);

        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);

        // Table
        String[] cols = {"ID", "Mã SV", "Họ tên", "Giới tính", "Lớp", "Khoa", "Năm nhập học", "SĐT", "Trạng thái"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UIHelper.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) openEdit();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        add(toolbar, BorderLayout.NORTH);
        add(scroll,  BorderLayout.CENTER);
    }

    private void loadData(List<SinhVien> list) {
        model.setRowCount(0);
        for (SinhVien sv : list) {
            model.addRow(new Object[]{
                sv.getId(), sv.getMaSv(), sv.getHoTen(), sv.getGioiTinh(),
                sv.getTenLop(), sv.getTenKhoa(), sv.getNamNhapHoc(),
                sv.getSoDienThoai(), sv.getTrangThai()
            });
        }
    }

    private void doSearch() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty()) { loadData(svDAO.getAll()); return; }
        loadData(svDAO.search(kw));
    }

    private void openEdit() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một sinh viên!"); return; }
        int id = (int) model.getValueAt(row, 0);
        openForm(svDAO.getById(id));
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một sinh viên!"); return; }
        int id     = (int) model.getValueAt(row, 0);
        String ten = (String) model.getValueAt(row, 2);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Xóa sinh viên \"" + ten + "\"?\nTất cả điểm của sinh viên này cũng sẽ bị xóa.",
            "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (svDAO.delete(id)) {
                JOptionPane.showMessageDialog(this, "Đã xóa thành công!");
                loadData(svDAO.getAll());
            } else {
                JOptionPane.showMessageDialog(this, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openForm(SinhVien sv) {
        List<Khoa>   khoaList = khoaDAO.getAll();
        List<LopHoc> lopList  = lopDAO.getAll();

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            sv == null ? "Thêm sinh viên mới" : "Sửa thông tin sinh viên", true);
        dialog.setSize(500, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 24, 10, 24));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(6, 4, 6, 4);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JTextField txtMa    = new JTextField(sv != null ? sv.getMaSv() : "");
        JTextField txtTen   = new JTextField(sv != null ? sv.getHoTen() : "");
        JTextField txtNgay  = new JTextField(sv != null && sv.getNgaySinh() != null ? sv.getNgaySinh().toString() : "");
        txtNgay.setToolTipText("Định dạng: YYYY-MM-DD (vd: 2003-05-12)");
        JTextField txtSDT   = new JTextField(sv != null ? sv.getSoDienThoai() : "");
        JTextField txtEmail = new JTextField(sv != null ? sv.getEmail() : "");
        JTextField txtDiaChi= new JTextField(sv != null ? sv.getDiaChi() : "");
        JTextField txtNam   = new JTextField(sv != null ? String.valueOf(sv.getNamNhapHoc()) : String.valueOf(LocalDate.now().getYear()));

        String[] gioiTinhOpts = {"Nam", "Nữ"};
        JComboBox<String>  cbxGioiTinh = new JComboBox<>(gioiTinhOpts);
        JComboBox<Khoa>    cbxKhoa     = new JComboBox<>(khoaList.toArray(new Khoa[0]));
        JComboBox<LopHoc>  cbxLop      = new JComboBox<>(lopList.toArray(new LopHoc[0]));

        String[] statuses = {"Đang học", "Bảo lưu", "Tốt nghiệp", "Thôi học"};
        JComboBox<String> cbxStatus = new JComboBox<>(statuses);

        if (sv != null) {
            cbxGioiTinh.setSelectedItem(sv.getGioiTinh());
            khoaList.stream().filter(k -> k.getId() == sv.getKhoaId()).findFirst().ifPresent(cbxKhoa::setSelectedItem);
            lopList.stream().filter(l -> l.getId() == sv.getLopId()).findFirst().ifPresent(cbxLop::setSelectedItem);
            cbxStatus.setSelectedItem(sv.getTrangThai());
        }

        // Filter lop by khoa
        cbxKhoa.addActionListener(e -> {
            Khoa selected = (Khoa) cbxKhoa.getSelectedItem();
            if (selected == null) return;
            cbxLop.removeAllItems();
            lopDAO.getByKhoa(selected.getId()).forEach(cbxLop::addItem);
        });

        int row = 0;
        UIHelper.addFormRow(formPanel, gbc, row++, "Mã sinh viên *", txtMa);
        UIHelper.addFormRow(formPanel, gbc, row++, "Họ tên *",        txtTen);
        UIHelper.addFormRow(formPanel, gbc, row++, "Ngày sinh",       txtNgay);
        UIHelper.addFormRow(formPanel, gbc, row++, "Giới tính",       cbxGioiTinh);
        UIHelper.addFormRow(formPanel, gbc, row++, "Khoa",            cbxKhoa);
        UIHelper.addFormRow(formPanel, gbc, row++, "Lớp",             cbxLop);
        UIHelper.addFormRow(formPanel, gbc, row++, "Năm nhập học",    txtNam);
        UIHelper.addFormRow(formPanel, gbc, row++, "Số điện thoại",   txtSDT);
        UIHelper.addFormRow(formPanel, gbc, row++, "Email",           txtEmail);
        UIHelper.addFormRow(formPanel, gbc, row++, "Địa chỉ",        txtDiaChi);
        UIHelper.addFormRow(formPanel, gbc, row,   "Trạng thái",      cbxStatus);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));

        JButton btnSave   = UIHelper.makeButton("💾 Lưu", UIHelper.ACCENT_SUCCESS);
        JButton btnCancel = UIHelper.makeButton("Hủy",    UIHelper.ACCENT_NEUTRAL);

        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            String ma  = txtMa.getText().trim();
            String ten = txtTen.getText().trim();
            if (ma.isEmpty() || ten.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Mã SV và họ tên là bắt buộc!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            SinhVien s = sv != null ? sv : new SinhVien();
            s.setMaSv(ma);
            s.setHoTen(ten);
            try {
                if (!txtNgay.getText().trim().isEmpty())
                    s.setNgaySinh(LocalDate.parse(txtNgay.getText().trim()));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Ngày sinh không hợp lệ! Định dạng: YYYY-MM-DD", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            s.setGioiTinh((String) cbxGioiTinh.getSelectedItem());
            Khoa selKhoa = (Khoa) cbxKhoa.getSelectedItem();
            LopHoc selLop = (LopHoc) cbxLop.getSelectedItem();
            if (selKhoa != null) s.setKhoaId(selKhoa.getId());
            if (selLop  != null) s.setLopId(selLop.getId());
            s.setSoDienThoai(txtSDT.getText().trim());
            s.setEmail(txtEmail.getText().trim());
            s.setDiaChi(txtDiaChi.getText().trim());
            s.setTrangThai((String) cbxStatus.getSelectedItem());
            try {
                s.setNamNhapHoc(Integer.parseInt(txtNam.getText().trim()));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Năm nhập học phải là số!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean ok = sv == null ? svDAO.insert(s) : svDAO.update(s);
            if (ok) {
                JOptionPane.showMessageDialog(dialog, "Lưu thành công!");
                dialog.dispose();
                loadData(svDAO.getAll());
            } else {
                JOptionPane.showMessageDialog(dialog, "Lưu thất bại! Mã SV có thể đã tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);

        dialog.add(new JScrollPane(formPanel), BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
