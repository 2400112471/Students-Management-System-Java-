package QuanLySinhVien.dao;

import QuanLySinhVien.model.MonHoc;
import QuanLySinhVien.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MonHocDAO {

    public List<MonHoc> getAll() {
        List<MonHoc> list = new ArrayList<>();
        String sql = """
            SELECT m.*, k.ten_khoa FROM mon_hoc m
            LEFT JOIN khoa k ON m.khoa_id = k.id
            ORDER BY m.ten_mon
        """;
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new MonHoc(rs.getInt("id"), rs.getString("ma_mon"), rs.getString("ten_mon"),
                        rs.getInt("so_tin_chi"), rs.getInt("khoa_id"), rs.getString("ten_khoa"), rs.getString("mo_ta")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(MonHoc m) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO mon_hoc (ma_mon, ten_mon, so_tin_chi, khoa_id, mo_ta) VALUES (?,?,?,?,?)")) {
            ps.setString(1, m.getMaMon());
            ps.setString(2, m.getTenMon());
            ps.setInt(3, m.getSoTinChi());
            ps.setInt(4, m.getKhoaId());
            ps.setString(5, m.getMoTa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(MonHoc m) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE mon_hoc SET ma_mon=?, ten_mon=?, so_tin_chi=?, khoa_id=?, mo_ta=? WHERE id=?")) {
            ps.setString(1, m.getMaMon());
            ps.setString(2, m.getTenMon());
            ps.setInt(3, m.getSoTinChi());
            ps.setInt(4, m.getKhoaId());
            ps.setString(5, m.getMoTa());
            ps.setInt(6, m.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM mon_hoc WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
