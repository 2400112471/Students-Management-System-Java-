package QuanLySinhVien.ui;

import QuanLySinhVien.dao.SinhVienDAO;
import QuanLySinhVien.dao.DiemDAO;
import QuanLySinhVien.dao.LopHocDAO;
import QuanLySinhVien.dao.MonHocDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private SinhVienDAO svDAO   = new SinhVienDAO();
    private DiemDAO diemDAO     = new DiemDAO();
    private LopHocDAO lopDAO    = new LopHocDAO();
    private MonHocDAO monDAO    = new MonHocDAO();

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(241, 245, 249));
        buildUI();
    }

    private void buildUI() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(241, 245, 249));
        wrapper.setBorder(new EmptyBorder(28, 28, 28, 28));

        JLabel title = new JLabel("Tổng quan hệ thống");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(15, 23, 42));
        title.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 0));
        cards.setBackground(new Color(241, 245, 249));

        int totalSV     = svDAO.countTotal();
        int dangHoc     = svDAO.countByTrangThai("Đang học");
        int totalLop    = lopDAO.getAll().size();
        int totalMon    = monDAO.getAll().size();

        cards.add(makeCard("👨‍🎓", "Tổng sinh viên",   String.valueOf(totalSV),  new Color(99, 102, 241)));
        cards.add(makeCard("✅", "Đang học",           String.valueOf(dangHoc),  new Color(16, 185, 129)));
        cards.add(makeCard("🏫", "Số lớp học",         String.valueOf(totalLop), new Color(245, 158, 11)));
        cards.add(makeCard("📚", "Số môn học",         String.valueOf(totalMon), new Color(239, 68, 68)));

        // Recent students table
        JLabel recent = new JLabel("Danh sách sinh viên gần đây");
        recent.setFont(new Font("Segoe UI", Font.BOLD, 16));
        recent.setForeground(new Color(15, 23, 42));
        recent.setBorder(new EmptyBorder(24, 0, 10, 0));

        String[] cols = {"Mã SV", "Họ tên", "Lớp", "Khoa", "Năm nhập học", "Trạng thái"};
        var svList = svDAO.getAll();
        Object[][] data = svList.stream().limit(10).map(sv -> new Object[]{
            sv.getMaSv(), sv.getHoTen(), sv.getTenLop(), sv.getTenKhoa(),
            sv.getNamNhapHoc(), sv.getTrangThai()
        }).toArray(Object[][]::new);

        JTable table = new JTable(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        UIHelper.styleTable(table);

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
            new EmptyBorder(20, 20, 20, 20)));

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
}
