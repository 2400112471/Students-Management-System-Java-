package QuanLySinhVien.dao;

import QuanLySinhVien.model.LopHoc;
import QuanLySinhVien.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LopHocDAO {

    public List<LopHoc> getAll() {
        List<LopHoc> list = new ArrayList<>();
        String sql = """
            SELECT l.*, k.ten_khoa
            FROM lop_hoc l
            LEFT JOIN khoa k ON l.khoa_id = k.id
            ORDER BY l.ten_lop
        """;
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<LopHoc> getByKhoa(int khoaId) {
        List<LopHoc> list = new ArrayList<>();
        String sql = """
            SELECT l.*, k.ten_khoa FROM lop_hoc l
            LEFT JOIN khoa k ON l.khoa_id = k.id
            WHERE l.khoa_id = ? ORDER BY l.ten_lop
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, khoaId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(LopHoc l) {
        String sql = "INSERT INTO lop_hoc (ma_lop, ten_lop, khoa_id, nam_hoc, si_so) VALUES (?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, l.getMaLop());
            ps.setString(2, l.getTenLop());
            ps.setInt(3, l.getKhoaId());
            ps.setString(4, l.getNamHoc());
            ps.setInt(5, l.getSiSo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(LopHoc l) {
        String sql = "UPDATE lop_hoc SET ma_lop=?, ten_lop=?, khoa_id=?, nam_hoc=?, si_so=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, l.getMaLop());
            ps.setString(2, l.getTenLop());
            ps.setInt(3, l.getKhoaId());
            ps.setString(4, l.getNamHoc());
            ps.setInt(5, l.getSiSo());
            ps.setInt(6, l.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM lop_hoc WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private LopHoc mapRow(ResultSet rs) throws SQLException {
        LopHoc l = new LopHoc();
        l.setId(rs.getInt("id"));
        l.setMaLop(rs.getString("ma_lop"));
        l.setTenLop(rs.getString("ten_lop"));
        l.setKhoaId(rs.getInt("khoa_id"));
        l.setTenKhoa(rs.getString("ten_khoa"));
        l.setNamHoc(rs.getString("nam_hoc"));
        l.setSiSo(rs.getInt("si_so"));
        return l;
    }
}
