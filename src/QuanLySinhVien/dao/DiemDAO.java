package QuanLySinhVien.dao;

import QuanLySinhVien.model.Diem;
import QuanLySinhVien.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DiemDAO {

    public List<Diem> getAll() {
        List<Diem> list = new ArrayList<>();
        String sql = """
            SELECT d.*, sv.ma_sv, sv.ho_ten, m.ten_mon, m.ma_mon
            FROM diem d
            JOIN sinh_vien sv ON d.sinh_vien_id = sv.id
            JOIN mon_hoc m ON d.mon_hoc_id = m.id
            ORDER BY sv.ho_ten, m.ten_mon
        """;
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Diem> getBySinhVien(int svId) {
        List<Diem> list = new ArrayList<>();
        String sql = """
            SELECT d.*, sv.ma_sv, sv.ho_ten, m.ten_mon, m.ma_mon
            FROM diem d
            JOIN sinh_vien sv ON d.sinh_vien_id = sv.id
            JOIN mon_hoc m ON d.mon_hoc_id = m.id
            WHERE d.sinh_vien_id = ? ORDER BY m.ten_mon
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, svId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Diem> search(String keyword) {
        List<Diem> list = new ArrayList<>();
        String sql = """
            SELECT d.*, sv.ma_sv, sv.ho_ten, m.ten_mon, m.ma_mon
            FROM diem d
            JOIN sinh_vien sv ON d.sinh_vien_id = sv.id
            JOIN mon_hoc m ON d.mon_hoc_id = m.id
            WHERE sv.ho_ten LIKE ? OR sv.ma_sv LIKE ? OR m.ten_mon LIKE ?
            ORDER BY sv.ho_ten
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Diem d) {
        String sql = "INSERT INTO diem (sinh_vien_id, mon_hoc_id, hoc_ky, diem_giua_ky, diem_cuoi_ky, diem_tong_ket, xep_loai) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.getSinhVienId());
            ps.setInt(2, d.getMonHocId());
            ps.setString(3, d.getHocKy());
            ps.setDouble(4, d.getDiemGiuaKy());
            ps.setDouble(5, d.getDiemCuoiKy());
            ps.setDouble(6, d.getDiemTongKet());
            ps.setString(7, d.getXepLoai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Diem d) {
        String sql = "UPDATE diem SET hoc_ky=?, diem_giua_ky=?, diem_cuoi_ky=?, diem_tong_ket=?, xep_loai=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getHocKy());
            ps.setDouble(2, d.getDiemGiuaKy());
            ps.setDouble(3, d.getDiemCuoiKy());
            ps.setDouble(4, d.getDiemTongKet());
            ps.setString(5, d.getXepLoai());
            ps.setInt(6, d.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM diem WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // Thống kê số lượng theo xếp loại
    public int countByXepLoai(String xepLoai) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM diem WHERE xep_loai=?")) {
            ps.setString(1, xepLoai);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Diem mapRow(ResultSet rs) throws SQLException {
        Diem d = new Diem();
        d.setId(rs.getInt("id"));
        d.setSinhVienId(rs.getInt("sinh_vien_id"));
        d.setMaSv(rs.getString("ma_sv"));
        d.setHoTen(rs.getString("ho_ten"));
        d.setMonHocId(rs.getInt("mon_hoc_id"));
        d.setTenMon(rs.getString("ten_mon"));
        d.setMaMon(rs.getString("ma_mon"));
        d.setHocKy(rs.getString("hoc_ky"));
        d.setDiemGiuaKy(rs.getDouble("diem_giua_ky"));
        d.setDiemCuoiKy(rs.getDouble("diem_cuoi_ky"));
        d.setDiemTongKet(rs.getDouble("diem_tong_ket"));
        d.setXepLoai(rs.getString("xep_loai"));
        return d;
    }
}
