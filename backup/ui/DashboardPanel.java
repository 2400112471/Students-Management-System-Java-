package ThuVien.ui;

import ThuVien.dao.PhieuMuonDAO;
import ThuVien.dao.SachDAO;
import ThuVien.dao.DocGiaDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private PhieuMuonDAO phieuDAO = new PhieuMuonDAO();
    private SachDAO sachDAO = new SachDAO();
    private DocGiaDAO docGiaDAO = new DocGiaDAO();

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(241, 245, 249));
        buildUI();
    }

    private void buildUI() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(241, 245, 249));
        wrapper.setBorder(new EmptyBorder(28, 28, 28, 28));

        // Title
        JLabel title = new JLabel("Tổng quan hệ thống");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(15, 23, 42));
        title.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Stats cards
        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 0));
        cards.setBackground(new Color(241, 245, 249));

        int totalSach  = sachDAO.getAll().size();
        int totalDocGia = docGiaDAO.getAll().size();
        int dangMuon   = phieuDAO.countDangMuon();
        int quaHan     = phieuDAO.countQuaHan();

        cards.add(makeCard("📚", "Tổng số sách",   String.valueOf(totalSach),  new Color(59, 130, 246)));
        cards.add(makeCard("👥", "Độc giả",         String.valueOf(totalDocGia), new Color(16, 185, 129)));
        cards.add(makeCard("🔄", "Đang mượn",       String.valueOf(dangMuon),   new Color(245, 158, 11)));
        cards.add(makeCard("⚠️", "Quá hạn",         String.valueOf(quaHan),    new Color(239, 68, 68)));

        // Recent borrows table
        JLabel recent = new JLabel("Phiếu mượn gần đây");
        recent.setFont(new Font("Segoe UI", Font.BOLD, 16));
        recent.setForeground(new Color(15, 23, 42));
        recent.setBorder(new EmptyBorder(24, 0, 10, 0));

        String[] cols = {"Mã phiếu", "Độc giả", "Ngày mượn", "Hạn trả", "Trạng thái"};
        var phieuList = phieuDAO.getAll();
        Object[][] data = phieuList.stream().limit(10).map(p -> new Object[]{
            p.getMaPhieu(), p.getTenDocGia(), p.getNgayMuon(), p.getNgayHenTra(), p.getTrangThai()
        }).toArray(Object[][]::new);

        JTable table = new JTable(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(new Color(241, 245, 249));
        bottom.add(recent, BorderLayout.NORTH);
        bottom.add(scroll, BorderLayout.CENTER);

        wrapper.add(title, BorderLayout.NORTH);
        wrapper.add(cards, BorderLayout.CENTER);
        wrapper.add(bottom, BorderLayout.SOUTH);

        add(wrapper);
    }

    private JPanel makeCard(String icon, String label, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLbl.setForeground(accent);

        JLabel nameLbl = new JLabel(label);
        nameLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameLbl.setForeground(new Color(100, 116, 139));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        textPanel.setBackground(Color.WHITE);
        textPanel.add(valueLbl);
        textPanel.add(nameLbl);

        card.add(iconLbl, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private void styleTable(JTable t) {
        t.setRowHeight(30);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(new Color(248, 250, 252));
        t.setSelectionBackground(new Color(219, 234, 254));
        t.setGridColor(new Color(226, 232, 240));
        t.setShowGrid(true);
    }
}
