package QuanLySinhVien.dao;

import QuanLySinhVien.model.Khoa;
import QuanLySinhVien.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhoaDAO {

    public List<Khoa> getAll() {
        List<Khoa> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM khoa ORDER BY ten_khoa")) {
            while (rs.next()) {
                list.add(new Khoa(rs.getInt("id"), rs.getString("ma_khoa"),
                        rs.getString("ten_khoa"), rs.getString("mo_ta")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Khoa k) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO khoa (ma_khoa, ten_khoa, mo_ta) VALUES (?,?,?)")) {
            ps.setString(1, k.getMaKhoa());
            ps.setString(2, k.getTenKhoa());
            ps.setString(3, k.getMoTa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Khoa k) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE khoa SET ma_khoa=?, ten_khoa=?, mo_ta=? WHERE id=?")) {
            ps.setString(1, k.getMaKhoa());
            ps.setString(2, k.getTenKhoa());
            ps.setString(3, k.getMoTa());
            ps.setInt(4, k.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM khoa WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
