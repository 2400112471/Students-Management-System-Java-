package ThuVien.ui;

import ThuVien.dao.SachDAO;
import ThuVien.dao.TheLoaiDAO;
import ThuVien.dao.TacGiaDAO;
import ThuVien.model.Sach;
import ThuVien.model.TheLoai;
import ThuVien.model.TacGia;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class SachPanel extends JPanel {

    private SachDAO sachDAO = new SachDAO();
    private TheLoaiDAO theLoaiDAO = new TheLoaiDAO();
    private TacGiaDAO tacGiaDAO = new TacGiaDAO();

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private List<Sach> currentList;

    public SachPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(241, 245, 249));
        buildUI();
        loadData(sachDAO.getAll());
    }

    private void buildUI() {
        // ---- Top toolbar ----
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("📖  Quản lý Sách");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(new Color(15, 23, 42));

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightTools.setBackground(Color.WHITE);

        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.putClientProperty("JTextField.placeholderText", "Tìm theo tên / tác giả / mã sách...");
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        JButton btnSearch = makeButton("🔍 Tìm", new Color(59, 130, 246));
        JButton btnRefresh = makeButton("↩ Làm mới", new Color(100, 116, 139));
        JButton btnAdd    = makeButton("➕ Thêm sách", new Color(16, 185, 129));
        JButton btnEdit   = makeButton("✏️ Sửa", new Color(245, 158, 11));
        JButton btnDelete = makeButton("🗑️ Xóa", new Color(239, 68, 68));

        btnSearch.addActionListener(e -> doSearch());
        txtSearch.addActionListener(e -> doSearch());
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadData(sachDAO.getAll()); });
        btnAdd.addActionListener(e -> openForm(null));
        btnEdit.addActionListener(e -> openEdit());
        btnDelete.addActionListener(e -> doDelete());

        rightTools.add(txtSearch);
        rightTools.add(btnSearch);
        rightTools.add(btnRefresh);
        rightTools.add(new JSeparator(SwingConstants.VERTICAL));
        rightTools.add(btnAdd);
        rightTools.add(btnEdit);
        rightTools.add(btnDelete);

        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);

        // ---- Table ----
        String[] cols = {"ID", "Mã sách", "Tiêu đề", "Tác giả", "Thể loại", "Năm XB", "Tổng", "Còn lại", "Trạng thái"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) openEdit();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        // ---- Status bar ----
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(new Color(248, 250, 252));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));

        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
    }

    private void loadData(List<Sach> list) {
        this.currentList = list;
        model.setRowCount(0);
        for (Sach s : list) {
            model.addRow(new Object[]{
                s.getId(), s.getMaSach(), s.getTieuDe(), s.getTenTacGia(),
                s.getTenTheLoai(), s.getNamXuatBan(),
                s.getSoLuongTong(), s.getSoLuongCon(), s.getTrangThai()
            });
        }
    }

    private void doSearch() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty()) { loadData(sachDAO.getAll()); return; }
        loadData(sachDAO.search(kw));
    }

    private void openEdit() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một sách!"); return; }
        int id = (int) model.getValueAt(row, 0);
        Sach s = sachDAO.getById(id);
        openForm(s);
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một sách!"); return; }
        int id = (int) model.getValueAt(row, 0);
        String title = (String) model.getValueAt(row, 2);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Xóa sách \"" + title + "\"?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (sachDAO.delete(id)) {
                JOptionPane.showMessageDialog(this, "Đã xóa thành công!");
                loadData(sachDAO.getAll());
            } else {
                JOptionPane.showMessageDialog(this, "Xóa thất bại! Sách này có thể đang được mượn.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openForm(Sach sach) {
        List<TheLoai> theLoais = theLoaiDAO.getAll();
        List<TacGia> tacGias   = tacGiaDAO.getAll();

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            sach == null ? "Thêm sách mới" : "Sửa thông tin sách", true);
        dialog.setSize(480, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 24, 10, 24));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JTextField txtMa    = new JTextField(sach != null ? sach.getMaSach() : "");
        JTextField txtTieu  = new JTextField(sach != null ? sach.getTieuDe() : "");
        JTextField txtNam   = new JTextField(sach != null ? String.valueOf(sach.getNamXuatBan()) : "");
        JTextField txtTong  = new JTextField(sach != null ? String.valueOf(sach.getSoLuongTong()) : "1");
        JTextField txtCon   = new JTextField(sach != null ? String.valueOf(sach.getSoLuongCon()) : "1");
        JTextArea  txtMoTa  = new JTextArea(sach != null ? sach.getMoTa() : "", 3, 20);
        txtMoTa.setLineWrap(true); txtMoTa.setWrapStyleWord(true);

        JComboBox<TheLoai> cbxTheLoai = new JComboBox<>(theLoais.toArray(new TheLoai[0]));
        JComboBox<TacGia>  cbxTacGia  = new JComboBox<>(tacGias.toArray(new TacGia[0]));
        String[] statuses = {"Có sẵn", "Không có sẵn", "Ngừng lưu hành"};
        JComboBox<String> cbxStatus = new JComboBox<>(statuses);

        if (sach != null) {
            theLoais.stream().filter(t -> t.getId() == sach.getTheLoaiId()).findFirst().ifPresent(cbxTheLoai::setSelectedItem);
            tacGias.stream().filter(t -> t.getId() == sach.getTacGiaId()).findFirst().ifPresent(cbxTacGia::setSelectedItem);
            cbxStatus.setSelectedItem(sach.getTrangThai());
        }

        int row = 0;
        addFormRow(formPanel, gbc, row++, "Mã sách *",   txtMa);
        addFormRow(formPanel, gbc, row++, "Tiêu đề *",   txtTieu);
        addFormRow(formPanel, gbc, row++, "Tác giả",     cbxTacGia);
        addFormRow(formPanel, gbc, row++, "Thể loại",    cbxTheLoai);
        addFormRow(formPanel, gbc, row++, "Năm xuất bản", txtNam);
        addFormRow(formPanel, gbc, row++, "Số lượng tổng", txtTong);
        addFormRow(formPanel, gbc, row++, "Số lượng còn",  txtCon);
        addFormRow(formPanel, gbc, row++, "Trạng thái",  cbxStatus);
        addFormRow(formPanel, gbc, row,   "Mô tả",       new JScrollPane(txtMoTa));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));

        JButton btnSave   = makeButton("💾 Lưu", new Color(16, 185, 129));
        JButton btnCancel = makeButton("Hủy",    new Color(100, 116, 139));

        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            String ma = txtMa.getText().trim();
            String tieu = txtTieu.getText().trim();
            if (ma.isEmpty() || tieu.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Mã sách và tiêu đề là bắt buộc!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Sach s = sach != null ? sach : new Sach();
            s.setMaSach(ma);
            s.setTieuDe(tieu);
            s.setTacGiaId(((TacGia) cbxTacGia.getSelectedItem()).getId());
            s.setTheLoaiId(((TheLoai) cbxTheLoai.getSelectedItem()).getId());
            s.setTrangThai((String) cbxStatus.getSelectedItem());
            try {
                s.setNamXuatBan(Integer.parseInt(txtNam.getText().trim()));
                s.setSoLuongTong(Integer.parseInt(txtTong.getText().trim()));
                s.setSoLuongCon(Integer.parseInt(txtCon.getText().trim()));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Năm và số lượng phải là số!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            s.setMoTa(txtMoTa.getText().trim());

            boolean ok = sach == null ? sachDAO.insert(s) : sachDAO.update(s);
            if (ok) {
                JOptionPane.showMessageDialog(dialog, "Lưu thành công!");
                dialog.dispose();
                loadData(sachDAO.getAll());
            } else {
                JOptionPane.showMessageDialog(dialog, "Lưu thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);

        dialog.add(new JScrollPane(formPanel), BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(71, 85, 105));
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(field, gbc);
    }

    static void styleTable(JTable t) {
        t.setRowHeight(30);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(new Color(248, 250, 252));
        t.getTableHeader().setForeground(new Color(30, 41, 59));
        t.setSelectionBackground(new Color(219, 234, 254));
        t.setSelectionForeground(new Color(15, 23, 42));
        t.setGridColor(new Color(226, 232, 240));
        t.setShowGrid(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    }

    static JButton makeButton(String text, Color bg) {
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
}
