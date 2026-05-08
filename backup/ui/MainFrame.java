package ThuVien.ui;

import ThuVien.model.TaiKhoan;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame {

    private TaiKhoan currentUser;

    public MainFrame(TaiKhoan user) {
        this.currentUser = user;
        setTitle("Quản Lý Thư Viện — " + user.getHoTen() + " [" + user.getVaiTro() + "]");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        buildUI();

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                int choice = JOptionPane.showConfirmDialog(MainFrame.this,
                    "Bạn có muốn thoát khỏi hệ thống không?",
                    "Xác nhận thoát", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) System.exit(0);
            }
        });
    }

    private void buildUI() {
        // --- Top bar ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(15, 23, 42));
        topBar.setBorder(new EmptyBorder(10, 18, 10, 18));

        JLabel logoLabel = new JLabel("📚  HỆ THỐNG QUẢN LÝ THƯ VIỆN");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        logoLabel.setForeground(new Color(248, 250, 252));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setBackground(new Color(15, 23, 42));

        JLabel userLabel = new JLabel("👤 " + currentUser.getHoTen());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLabel.setForeground(new Color(148, 163, 184));

        JButton btnLogout = new JButton("Đăng xuất");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setBackground(new Color(239, 68, 68));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        rightPanel.add(userLabel);
        rightPanel.add(btnLogout);

        topBar.add(logoLabel, BorderLayout.WEST);
        topBar.add(rightPanel, BorderLayout.EAST);

        // --- Tabs ---
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(new Color(241, 245, 249));
        tabs.setForeground(new Color(30, 41, 59));

        tabs.addTab("🏠  Tổng quan",     new DashboardPanel());
        tabs.addTab("📖  Sách",           new SachPanel());
        tabs.addTab("👥  Độc giả",        new DocGiaPanel());
        tabs.addTab("🔄  Mượn / Trả",     new MuonTraPanel());
        tabs.addTab("📋  Thể loại",       new TheLoaiPanel());
        tabs.addTab("✍️  Tác giả",        new TacGiaPanel());
        tabs.addTab("📊  Thống kê",       new ThongKePanel());

        // --- Layout ---
        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }
}
