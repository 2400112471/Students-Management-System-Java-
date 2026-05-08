package ThuVien.ui;

import ThuVien.dao.TaiKhoanDAO;
import ThuVien.model.TaiKhoan;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin;
    private TaiKhoanDAO dao = new TaiKhoanDAO();

    public LoginFrame() {
        setTitle("Hệ Thống Quản Lý Thư Viện");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(15, 23, 42));

        // ---- Header ----
        JPanel header = new JPanel();
        header.setBackground(new Color(15, 23, 42));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(40, 30, 20, 30));

        JLabel iconLabel = new JLabel("📚", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("THƯ VIỆN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(248, 250, 252));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("Hệ thống quản lý thư viện", SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLabel.setForeground(new Color(100, 116, 139));
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(iconLabel);
        header.add(Box.createVerticalStrut(10));
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(4));
        header.add(subLabel);

        // ---- Form ----
        JPanel form = new JPanel();
        form.setBackground(new Color(30, 41, 59));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(30, 35, 35, 35));

        JLabel lblUser = makeLabel("Tên đăng nhập");
        txtUser = makeTextField();
        txtUser.setText("admin");

        JLabel lblPass = makeLabel("Mật khẩu");
        txtPass = new JPasswordField();
        styleField(txtPass);
        txtPass.setText("admin123");

        btnLogin = new JButton("ĐĂNG NHẬP");
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(new Color(59, 130, 246));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Hover effect
        btnLogin.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnLogin.setBackground(new Color(37, 99, 235)); }
            public void mouseExited(MouseEvent e) { btnLogin.setBackground(new Color(59, 130, 246)); }
        });

        btnLogin.addActionListener(e -> doLogin());
        txtPass.addActionListener(e -> doLogin());

        form.add(lblUser);
        form.add(Box.createVerticalStrut(6));
        form.add(txtUser);
        form.add(Box.createVerticalStrut(18));
        form.add(lblPass);
        form.add(Box.createVerticalStrut(6));
        form.add(txtPass);
        form.add(Box.createVerticalStrut(26));
        form.add(btnLogin);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("© 2025 Library Management System", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(new Color(71, 85, 105));
        footer.setBackground(new Color(15, 23, 42));
        footer.setOpaque(true);
        footer.setBorder(new EmptyBorder(10, 0, 14, 0));

        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void doLogin() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đủ thông tin!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        TaiKhoan tk = dao.login(user, pass);
        if (tk != null) {
            dispose();
            new MainFrame(tk).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập hoặc mật khẩu không đúng!", "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
            txtPass.setText("");
        }
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(148, 163, 184));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField makeTextField() {
        JTextField tf = new JTextField();
        styleField(tf);
        return tf;
    }

    private void styleField(JTextField tf) {
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBackground(new Color(15, 23, 42));
        tf.setForeground(new Color(248, 250, 252));
        tf.setCaretColor(new Color(248, 250, 252));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }
}
