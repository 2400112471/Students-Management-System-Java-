package QuanLySinhVien.ui;

import QuanLySinhVien.dao.SinhVienDAO;
import QuanLySinhVien.dao.DiemDAO;
import QuanLySinhVien.dao.LopHocDAO;
import QuanLySinhVien.dao.MonHocDAO;
import QuanLySinhVien.dao.KhoaDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ThongKePanel extends JPanel {

    private SinhVienDAO svDAO   = new SinhVienDAO();
    private DiemDAO diemDAO     = new DiemDAO();
    private LopHocDAO lopDAO    = new LopHocDAO();
    private MonHocDAO monDAO    = new MonHocDAO();
    private KhoaDAO khoaDAO     = new KhoaDAO();

    public ThongKePanel() {
        setLayout(new BorderLayout());
        setBackground(UIHelper.BG_PAGE);
        buildUI();
    }

    private void buildUI() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setBackground(UIHelper.BG_PAGE);
        wrapper.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIHelper.BG_PAGE);
        JLabel title = new JLabel("📊  Thống kê hệ thống");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(15, 23, 42));
        JButton btnRefresh = UIHelper.makeButton("🔄 Làm mới", UIHelper.ACCENT_PRIMARY);
        btnRefresh.addActionListener(e -> { removeAll(); buildUI(); revalidate(); repaint(); });
        header.add(title, BorderLayout.WEST);
        header.add(btnRefresh, BorderLayout.EAST);

        // Collect stats
        int totalSV      = svDAO.countTotal();
        int dangHoc      = svDAO.countByTrangThai("Đang học");
        int totnghiep    = svDAO.countByTrangThai("Tốt nghiệp");
        int baoluu       = svDAO.countByTrangThai("Bảo lưu");
        int totalLop     = lopDAO.getAll().size();
        int totalMon     = monDAO.getAll().size();
        int totalKhoa    = khoaDAO.getAll().size();
        int xuatSac      = diemDAO.countByXepLoai("Xuất sắc");
        int gioi         = diemDAO.countByXepLoai("Giỏi");
        int kha          = diemDAO.countByXepLoai("Khá");
        int trungBinh    = diemDAO.countByXepLoai("Trung bình");
        int yeu          = diemDAO.countByXepLoai("Yếu");

        // Summary cards — row 1: sinh viên
        JPanel cardsRow1 = new JPanel(new GridLayout(1, 4, 14, 0));
        cardsRow1.setBackground(UIHelper.BG_PAGE);
        cardsRow1.add(makeCard("👨‍🎓", "Tổng sinh viên",   totalSV,    new Color(99, 102, 241)));
        cardsRow1.add(makeCard("✅",  "Đang học",          dangHoc,    new Color(16, 185, 129)));
        cardsRow1.add(makeCard("🎓",  "Tốt nghiệp",        totnghiep,  new Color(59, 130, 246)));
        cardsRow1.add(makeCard("⏸️",  "Bảo lưu",           baoluu,     new Color(245, 158, 11)));

        // Summary cards — row 2: khoa, lớp, môn
        JPanel cardsRow2 = new JPanel(new GridLayout(1, 3, 14, 0));
        cardsRow2.setBackground(UIHelper.BG_PAGE);
        cardsRow2.add(makeCard("🏛️",  "Số khoa",           totalKhoa,  new Color(139, 92, 246)));
        cardsRow2.add(makeCard("🏫",  "Số lớp học",         totalLop,   new Color(236, 72, 153)));
        cardsRow2.add(makeCard("📚",  "Số môn học",         totalMon,   new Color(20, 184, 166)));

        JPanel cardsWrap = new JPanel(new GridLayout(2, 1, 0, 14));
        cardsWrap.setBackground(UIHelper.BG_PAGE);
        cardsWrap.add(cardsRow1);
        cardsWrap.add(cardsRow2);

        // Xếp loại breakdown chart (bar-like)
        JPanel xepLoaiCard = buildXepLoaiCard(xuatSac, gioi, kha, trungBinh, yeu);

        JPanel centerBlock = new JPanel(new BorderLayout(0, 16));
        centerBlock.setBackground(UIHelper.BG_PAGE);
        centerBlock.add(cardsWrap, BorderLayout.NORTH);
        centerBlock.add(xepLoaiCard, BorderLayout.CENTER);

        wrapper.add(header, BorderLayout.NORTH);
        wrapper.add(centerBlock, BorderLayout.CENTER);
        add(wrapper);
    }

    private JPanel makeCard(String icon, String label, int value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            new EmptyBorder(18, 18, 18, 18)));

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

    private JPanel buildXepLoaiCard(int xuatSac, int gioi, int kha, int tb, int yeu) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            new EmptyBorder(20, 20, 20, 20)));

        JLabel lbl = new JLabel("📈  Phân bố xếp loại điểm");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(new Color(15, 23, 42));
        lbl.setBorder(new EmptyBorder(0, 0, 14, 0));

        int total = xuatSac + gioi + kha + tb + yeu;

        JPanel bars = new JPanel(new GridLayout(5, 1, 0, 10));
        bars.setBackground(Color.WHITE);

        bars.add(makeBar("🏆 Xuất sắc", xuatSac, total, new Color(16, 185, 129)));
        bars.add(makeBar("⭐ Giỏi",      gioi,    total, new Color(59, 130, 246)));
        bars.add(makeBar("👍 Khá",       kha,     total, new Color(99, 102, 241)));
        bars.add(makeBar("📋 Trung bình", tb,     total, new Color(245, 158, 11)));
        bars.add(makeBar("⚠️ Yếu",       yeu,    total, new Color(239, 68, 68)));

        card.add(lbl, BorderLayout.NORTH);
        card.add(bars, BorderLayout.CENTER);
        return card;
    }

    private JPanel makeBar(String label, int count, int total, Color color) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(Color.WHITE);

        JLabel nameLbl = new JLabel(String.format("%-16s %d", label, count));
        nameLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameLbl.setForeground(new Color(30, 41, 59));
        nameLbl.setPreferredSize(new Dimension(180, 20));

        int pct = total == 0 ? 0 : (int) Math.round((double) count / total * 100);

        // Custom bar component
        JPanel barBg = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(226, 232, 240));
                g.fillRoundRect(0, 4, getWidth(), getHeight() - 8, 6, 6);
                int w = (int) (getWidth() * pct / 100.0);
                g.setColor(color);
                g.fillRoundRect(0, 4, w, getHeight() - 8, 6, 6);
            }
        };
        barBg.setBackground(Color.WHITE);
        barBg.setPreferredSize(new Dimension(0, 28));

        JLabel pctLbl = new JLabel(pct + "%");
        pctLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pctLbl.setForeground(color);
        pctLbl.setPreferredSize(new Dimension(40, 20));
        pctLbl.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(nameLbl, BorderLayout.WEST);
        row.add(barBg,   BorderLayout.CENTER);
        row.add(pctLbl,  BorderLayout.EAST);
        return row;
    }
}
