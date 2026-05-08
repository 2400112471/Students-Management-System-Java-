package ThuVien.ui;

import ThuVien.dao.DocGiaDAO;
import ThuVien.dao.PhieuMuonDAO;
import ThuVien.dao.SachDAO;
import ThuVien.model.ChiTietMuon;
import ThuVien.model.DocGia;
import ThuVien.model.PhieuMuon;
import ThuVien.model.Sach;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MuonTraPanel extends JPanel {

    private PhieuMuonDAO phieuDAO = new PhieuMuonDAO();
    private DocGiaDAO docGiaDAO   = new DocGiaDAO();
    private SachDAO sachDAO        = new SachDAO();

    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> cbxFilter;

    public MuonTraPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(241, 245, 249));
        buildUI();
        loadData("Tất cả");
    }

    private void buildUI() {
        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("🔄  Quản lý Mượn / Trả sách");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(new Color(15, 23, 42));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setBackground(Color.WHITE);

        JLabel lblFilter = new JLabel("Lọc:");
        lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cbxFilter = new JComboBox<>(new String[]{"Tất cả", "Đang mượn", "Đã trả", "Quá hạn"});
        cbxFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbxFilter.addActionListener(e -> loadData((String) cbxFilter.getSelectedItem()));

        JButton btnRefresh = SachPanel.makeButton("↩ Làm mới", new Color(100, 116, 139));
        JButton btnMuon = SachPanel.makeButton("📥 Tạo phiếu mượn",  new Color(59, 130, 246));
        JButton btnTra  = SachPanel.makeButton("📤 Trả sách",         new Color(16, 185, 129));
        JButton btnView = SachPanel.makeButton("👁 Chi tiết",         new Color(100, 116, 139));

        btnRefresh.addActionListener(e -> loadData((String) cbxFilter.getSelectedItem()));
        btnMuon.addActionListener(e -> openMuonDialog());
        btnTra.addActionListener(e -> doTra());
        btnView.addActionListener(e -> viewChiTiet());

        right.add(lblFilter); right.add(cbxFilter);
        right.add(btnRefresh);
        right.add(new JSeparator(SwingConstants.VERTICAL));
        right.add(btnMuon); right.add(btnTra); right.add(btnView);

        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        // Table
        String[] cols = {"ID", "Mã phiếu", "Độc giả", "Ngày mượn", "Hạn trả", "Ngày trả", "Trạng thái", "Ghi chú"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        SachPanel.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);

        // Color rows by status
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) {
                    String status = (String) model.getValueAt(row, 6);
                    if ("Quá hạn".equals(status) || ("Đang mượn".equals(status) &&
                        model.getValueAt(row, 4) != null &&
                        LocalDate.now().isAfter(LocalDate.parse(model.getValueAt(row, 4).toString())))) {
                        c.setBackground(new Color(254, 226, 226));
                    } else if ("Đã trả".equals(status)) {
                        c.setBackground(new Color(220, 252, 231));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        legend.setBackground(new Color(248, 250, 252));
        legend.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));
        legend.add(legendItem(new Color(254, 226, 226), "Quá hạn / sắp hết hạn"));
        legend.add(legendItem(new Color(220, 252, 231), "Đã trả"));
        legend.add(legendItem(Color.WHITE, "Đang mượn (trong hạn)"));

        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(legend, BorderLayout.SOUTH);
    }

    private JPanel legendItem(Color color, String label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setBackground(new Color(248, 250, 252));
        JLabel box = new JLabel("  ");
        box.setOpaque(true); box.setBackground(color);
        box.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(71, 85, 105));
        p.add(box); p.add(lbl);
        return p;
    }

    private void loadData(String filter) {
        model.setRowCount(0);
        List<PhieuMuon> list;
        switch (filter) {
            case "Đang mượn" -> list = phieuDAO.getDangMuon();
            case "Quá hạn"   -> list = phieuDAO.getQuaHan();
            default          -> list = phieuDAO.getAll();
        }
        if ("Đã trả".equals(filter)) {
            list = list.stream().filter(p -> "Đã trả".equals(p.getTrangThai())).toList();
        }
        for (PhieuMuon p : list) {
            model.addRow(new Object[]{
                p.getId(), p.getMaPhieu(), p.getTenDocGia(),
                p.getNgayMuon(), p.getNgayHenTra(), p.getNgayTraThucTe(),
                p.getTrangThai(), p.getGhiChu()
            });
        }
    }

    private void doTra() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn phiếu mượn!"); return; }
        String trangThai = (String) model.getValueAt(row, 6);
        if ("Đã trả".equals(trangThai)) { JOptionPane.showMessageDialog(this, "Phiếu này đã được trả rồi!"); return; }

        int id = (int) model.getValueAt(row, 0);
        String tenDocGia = (String) model.getValueAt(row, 2);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Xác nhận trả sách cho độc giả: " + tenDocGia + "?",
            "Xác nhận trả sách", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (phieuDAO.traSach(id)) {
                JOptionPane.showMessageDialog(this, "✅ Trả sách thành công!");
                loadData((String) cbxFilter.getSelectedItem());
            } else {
                JOptionPane.showMessageDialog(this, "Trả sách thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void viewChiTiet() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn phiếu mượn!"); return; }
        int id = (int) model.getValueAt(row, 0);
        String maPhieu = (String) model.getValueAt(row, 1);

        List<ChiTietMuon> chitiet = phieuDAO.getChiTiet(id);

        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Chi tiết phiếu: " + maPhieu, true);
        d.setSize(500, 300);
        d.setLocationRelativeTo(this);

        String[] cols = {"Mã sách", "Tên sách", "Số lượng"};
        Object[][] data = chitiet.stream().map(ct -> new Object[]{ct.getMaSach(), ct.getTenSach(), ct.getSoLuong()}).toArray(Object[][]::new);
        JTable t = new JTable(data, cols) { public boolean isCellEditable(int r, int c) { return false; } };
        SachPanel.styleTable(t);

        d.add(new JScrollPane(t));
        d.setVisible(true);
    }

    private void openMuonDialog() {
        List<DocGia> docGias = docGiaDAO.getAll();
        List<Sach> sachList  = sachDAO.getAll().stream().filter(s -> s.getSoLuongCon() > 0).toList();

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Tạo phiếu mượn sách", true);
        dialog.setSize(620, 580);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel top = new JPanel(new GridBagLayout());
        top.setBorder(new EmptyBorder(16, 20, 8, 20));
        top.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<DocGia> cbxDocGia = new JComboBox<>(docGias.toArray(new DocGia[0]));
        cbxDocGia.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        JTextField txtNgayMuon = new JTextField(LocalDate.now().format(fmt));
        JTextField txtHenTra   = new JTextField(LocalDate.now().plusDays(14).format(fmt));
        JTextField txtGhiChu   = new JTextField();

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        top.add(boldLabel("Độc giả *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        top.add(cbxDocGia, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        top.add(boldLabel("Ngày mượn"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        txtNgayMuon.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        top.add(txtNgayMuon, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        top.add(boldLabel("Hạn trả *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        txtHenTra.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        top.add(txtHenTra, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        top.add(boldLabel("Ghi chú"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        txtGhiChu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        top.add(txtGhiChu, gbc);

        // Sách chọn
        JLabel lblSach = new JLabel("Chọn sách cần mượn:");
        lblSach.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSach.setBorder(new EmptyBorder(10, 20, 4, 0));
        lblSach.setBackground(Color.WHITE);
        lblSach.setOpaque(true);

        String[] sachCols = {"✓", "Mã sách", "Tên sách", "Còn lại"};
        DefaultTableModel sachModel = new DefaultTableModel(sachCols, 0) {
            public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
            public boolean isCellEditable(int r, int c) { return c == 0; }
        };
        for (Sach s : sachList) {
            sachModel.addRow(new Object[]{false, s.getMaSach(), s.getTieuDe(), s.getSoLuongCon()});
        }
        JTable sachTable = new JTable(sachModel);
        SachPanel.styleTable(sachTable);
        sachTable.getColumnModel().getColumn(0).setMaxWidth(40);

        JScrollPane sachScroll = new JScrollPane(sachTable);
        sachScroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        sachScroll.setPreferredSize(new Dimension(0, 180));

        JPanel sachPanel = new JPanel(new BorderLayout());
        sachPanel.setBackground(Color.WHITE);
        sachPanel.setBorder(new EmptyBorder(0, 20, 10, 20));
        sachPanel.add(lblSach, BorderLayout.NORTH);
        sachPanel.add(sachScroll, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Color.WHITE);
        center.add(top, BorderLayout.NORTH);
        center.add(sachPanel, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));

        JButton btnSave   = SachPanel.makeButton("💾 Tạo phiếu mượn", new Color(59, 130, 246));
        JButton btnCancel = SachPanel.makeButton("Hủy",               new Color(100, 116, 139));
        btnCancel.addActionListener(e -> dialog.dispose());

        btnSave.addActionListener(e -> {
            DocGia dg = (DocGia) cbxDocGia.getSelectedItem();
            if (dg == null) { JOptionPane.showMessageDialog(dialog, "Chọn độc giả!"); return; }

            List<ChiTietMuon> chonSach = new ArrayList<>();
            for (int i = 0; i < sachModel.getRowCount(); i++) {
                if ((Boolean) sachModel.getValueAt(i, 0)) {
                    Sach s = sachList.get(i);
                    chonSach.add(new ChiTietMuon(s.getId(), s.getTieuDe(), s.getMaSach(), 1));
                }
            }
            if (chonSach.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Chọn ít nhất một cuốn sách!"); return; }

            try {
                LocalDate ngayMuon = LocalDate.parse(txtNgayMuon.getText().trim(), fmt);
                LocalDate henTra   = LocalDate.parse(txtHenTra.getText().trim(), fmt);
                if (henTra.isBefore(ngayMuon)) { JOptionPane.showMessageDialog(dialog, "Hạn trả phải sau ngày mượn!"); return; }

                PhieuMuon pm = new PhieuMuon();
                pm.setMaPhieu("PM" + System.currentTimeMillis() % 100000);
                pm.setDocGiaId(dg.getId());
                pm.setNgayMuon(ngayMuon);
                pm.setNgayHenTra(henTra);
                pm.setGhiChu(txtGhiChu.getText().trim());
                pm.setChiTiet(chonSach);

                if (phieuDAO.taoPhieuMuon(pm)) {
                    JOptionPane.showMessageDialog(dialog, "✅ Tạo phiếu mượn thành công!\nMã phiếu: " + pm.getMaPhieu());
                    dialog.dispose();
                    loadData((String) cbxFilter.getSelectedItem());
                } else {
                    JOptionPane.showMessageDialog(dialog, "Tạo phiếu thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Ngày không hợp lệ! Dùng định dạng yyyy-MM-dd", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnSave); btnPanel.add(btnCancel);

        dialog.add(center, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JLabel boldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(71, 85, 105));
        return lbl;
    }
}