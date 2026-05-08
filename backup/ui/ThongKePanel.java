package ThuVien.ui;

import ThuVien.dao.PhieuMuonDAO;
import ThuVien.dao.SachDAO;
import ThuVien.dao.DocGiaDAO;
import ThuVien.model.PhieuMuon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ThongKePanel extends JPanel {

    private PhieuMuonDAO phieuDAO = new PhieuMuonDAO();
    private SachDAO sachDAO        = new SachDAO();
    private DocGiaDAO docGiaDAO    = new DocGiaDAO();

    public ThongKePanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(241, 245, 249));
        buildUI();
    }

    private void buildUI() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setBackground(new Color(241, 245, 249));
        wrapper.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(241, 245, 249));
        JLabel title = new JLabel("📊  Thống kê hệ thống");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(15, 23, 42));
        JButton btnRefresh = SachPanel.makeButton("🔄 Làm mới", new Color(59, 130, 246));
        btnRefresh.addActionListener(e -> { removeAll(); buildUI(); revalidate(); repaint(); });
        header.add(title, BorderLayout.WEST);
        header.add(btnRefresh, BorderLayout.EAST);

        // Summary cards (2 rows x 3 cols)
        JPanel cards = new JPanel(new GridLayout(2, 3, 14, 14));
        cards.setBackground(new Color(241, 245, 249));

        int totalSach   = sachDAO.getAll().size();
        int tongDocGia  = docGiaDAO.getAll().size();
        int dangMuon    = phieuDAO.countDangMuon();
        int quaHan      = phieuDAO.countQuaHan();
        int daTra       = phieuDAO.countDaTra();
        int sachHetHang = (int) sachDAO.getAll().stream().filter(s -> s.getSoLuongCon() == 0).count();

        cards.add(makeCard("📚", "Tổng số đầu sách",   totalSach,   new Color(59, 130, 246)));
        cards.add(makeCard("👥", "Tổng độc giả",        tongDocGia,  new Color(139, 92, 246)));
        cards.add(makeCard("🔄", "Đang mượn",           dangMuon,    new Color(245, 158, 11)));
        cards.add(makeCard("⚠️", "Quá hạn chưa trả",   quaHan,      new Color(239, 68, 68)));
        cards.add(makeCard("✅", "Đã trả",              daTra,       new Color(16, 185, 129)));
        cards.add(makeCard("🚫", "Sách hết (tồn = 0)",  sachHetHang, new Color(156, 163, 175)));

        // Bottom: two tables side by side
        JPanel tables = new JPanel(new GridLayout(1, 2, 16, 0));
        tables.setBackground(new Color(241, 245, 249));

        // Left: sách quá hạn
        tables.add(makeTableCard("⚠️ Phiếu mượn quá hạn",
            new String[]{"Mã phiếu", "Độc giả", "Hạn trả"},
            phieuDAO.getQuaHan(),
            new Color(254, 226, 226)));

        // Right: đang mượn gần hết hạn
        tables.add(makeTableCard("🕐 Đang mượn (gần hết hạn)",
            new String[]{"Mã phiếu", "Độc giả", "Hạn trả"},
            phieuDAO.getDangMuon(),
            new Color(254, 243, 199)));

        wrapper.add(header, BorderLayout.NORTH);

        JPanel centerBlock = new JPanel(new BorderLayout(0, 16));
        centerBlock.setBackground(new Color(241, 245, 249));
        centerBlock.add(cards, BorderLayout.NORTH);
        centerBlock.add(tables, BorderLayout.CENTER);

        wrapper.add(centerBlock, BorderLayout.CENTER);
        add(wrapper);
    }

    private JPanel makeCard(String icon, String label, int value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            new EmptyBorder(18, 18, 18, 18)
        ));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        iconLbl.setVerticalAlignment(SwingConstants.CENTER);

        JPanel textPane = new JPanel(new GridLayout(2, 1));
        textPane.setBackground(Color.WHITE);

        JLabel valLbl = new JLabel(String.valueOf(value));
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valLbl.setForeground(accent);

        JLabel nameLbl = new JLabel(label);
        nameLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        nameLbl.setForeground(new Color(100, 116, 139));

        textPane.add(valLbl);
        textPane.add(nameLbl);

        card.add(iconLbl, BorderLayout.WEST);
        card.add(textPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel makeTableCard(String title, String[] cols, List<PhieuMuon> list, Color headerBg) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        JLabel lbl = new JLabel("  " + title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(15, 23, 42));
        lbl.setBackground(headerBg);
        lbl.setOpaque(true);
        lbl.setBorder(new EmptyBorder(10, 12, 10, 12));

        DefaultTableModel m = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        list.stream().limit(15).forEach(p ->
            m.addRow(new Object[]{p.getMaPhieu(), p.getTenDocGia(), p.getNgayHenTra()}));

        JTable t = new JTable(m);
        SachPanel.styleTable(t);

        card.add(lbl, BorderLayout.NORTH);
        card.add(new JScrollPane(t), BorderLayout.CENTER);
        return card;
    }
}
