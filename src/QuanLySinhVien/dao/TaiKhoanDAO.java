package QuanLySinhVien.dao;

import QuanLySinhVien.model.TaiKhoan;
import QuanLySinhVien.utils.DBConnection;

import java.sql.*;

public class TaiKhoanDAO {

    public TaiKhoan login(String tenDangNhap, String matKhau) {
        String sql = "SELECT * FROM tai_khoan WHERE ten_dang_nhap = ? AND mat_khau = ? AND trang_thai = 'Hoạt động'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            ps.setString(2, matKhau);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                TaiKhoan tk = new TaiKhoan();
                tk.setId(rs.getInt("id"));
                tk.setTenDangNhap(rs.getString("ten_dang_nhap"));
                tk.setHoTen(rs.getString("ho_ten"));
                tk.setVaiTro(rs.getString("vai_tro"));
                tk.setTrangThai(rs.getString("trang_thai"));
                return tk;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
