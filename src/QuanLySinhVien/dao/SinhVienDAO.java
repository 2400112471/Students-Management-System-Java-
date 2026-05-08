package QuanLySinhVien.dao;

import QuanLySinhVien.model.SinhVien;
import QuanLySinhVien.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SinhVienDAO {

    public List<SinhVien> getAll() {
        List<SinhVien> list = new ArrayList<>();
        String sql = """
            SELECT sv.*, l.ten_lop, k.ten_khoa
            FROM sinh_vien sv
            LEFT JOIN lop_hoc l ON sv.lop_id = l.id
            LEFT JOIN khoa k ON sv.khoa_id = k.id
            ORDER BY sv.id
        """;
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<SinhVien> search(String keyword) {
        List<SinhVien> list = new ArrayList<>();
        String sql = """
            SELECT sv.*, l.ten_lop, k.ten_khoa
            FROM sinh_vien sv
            LEFT JOIN lop_hoc l ON sv.lop_id = l.id
            LEFT JOIN khoa k ON sv.khoa_id = k.id
            WHERE sv.ho_ten LIKE ? OR sv.ma_sv LIKE ? OR sv.so_dien_thoai LIKE ? OR sv.email LIKE ?
            ORDER BY sv.id
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw); ps.setString(2, kw);
            ps.setString(3, kw); ps.setString(4, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<SinhVien> getByLop(int lopId) {
        List<SinhVien> list = new ArrayList<>();
        String sql = """
            SELECT sv.*, l.ten_lop, k.ten_khoa
            FROM sinh_vien sv
            LEFT JOIN lop_hoc l ON sv.lop_id = l.id
            LEFT JOIN khoa k ON sv.khoa_id = k.id
            WHERE sv.lop_id = ? ORDER BY sv.ho_ten
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lopId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public SinhVien getById(int id) {
        String sql = """
            SELECT sv.*, l.ten_lop, k.ten_khoa
            FROM sinh_vien sv
            LEFT JOIN lop_hoc l ON sv.lop_id = l.id
            LEFT JOIN khoa k ON sv.khoa_id = k.id
            WHERE sv.id = ?
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean insert(SinhVien sv) {
        String sql = "INSERT INTO sinh_vien (ma_sv, ho_ten, ngay_sinh, gioi_tinh, dia_chi, email, so_dien_thoai, lop_id, khoa_id, nam_nhap_hoc, trang_thai) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sv.getMaSv());
            ps.setString(2, sv.getHoTen());
            ps.setDate(3, sv.getNgaySinh() != null ? Date.valueOf(sv.getNgaySinh()) : null);
            ps.setString(4, sv.getGioiTinh() == null ? "Nam" : sv.getGioiTinh());
            ps.setString(5, sv.getDiaChi());
            ps.setString(6, sv.getEmail());
            ps.setString(7, sv.getSoDienThoai());
            ps.setInt(8, sv.getLopId());
            ps.setInt(9, sv.getKhoaId());
            ps.setInt(10, sv.getNamNhapHoc());
            ps.setString(11, sv.getTrangThai() == null ? "Đang học" : sv.getTrangThai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(SinhVien sv) {
        String sql = "UPDATE sinh_vien SET ma_sv=?, ho_ten=?, ngay_sinh=?, gioi_tinh=?, dia_chi=?, email=?, so_dien_thoai=?, lop_id=?, khoa_id=?, nam_nhap_hoc=?, trang_thai=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sv.getMaSv());
            ps.setString(2, sv.getHoTen());
            ps.setDate(3, sv.getNgaySinh() != null ? Date.valueOf(sv.getNgaySinh()) : null);
            ps.setString(4, sv.getGioiTinh());
            ps.setString(5, sv.getDiaChi());
            ps.setString(6, sv.getEmail());
            ps.setString(7, sv.getSoDienThoai());
            ps.setInt(8, sv.getLopId());
            ps.setInt(9, sv.getKhoaId());
            ps.setInt(10, sv.getNamNhapHoc());
            ps.setString(11, sv.getTrangThai());
            ps.setInt(12, sv.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM sinh_vien WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public int countTotal() {
        return countByQuery("SELECT COUNT(*) FROM sinh_vien");
    }

    public int countByTrangThai(String trangThai) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM sinh_vien WHERE trang_thai=?")) {
            ps.setString(1, trangThai);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private int countByQuery(String sql) {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private SinhVien mapRow(ResultSet rs) throws SQLException {
        SinhVien sv = new SinhVien();
        sv.setId(rs.getInt("id"));
        sv.setMaSv(rs.getString("ma_sv"));
        sv.setHoTen(rs.getString("ho_ten"));
        Date d = rs.getDate("ngay_sinh");
        if (d != null) sv.setNgaySinh(d.toLocalDate());
        sv.setGioiTinh(rs.getString("gioi_tinh"));
        sv.setDiaChi(rs.getString("dia_chi"));
        sv.setEmail(rs.getString("email"));
        sv.setSoDienThoai(rs.getString("so_dien_thoai"));
        sv.setLopId(rs.getInt("lop_id"));
        sv.setTenLop(rs.getString("ten_lop"));
        sv.setKhoaId(rs.getInt("khoa_id"));
        sv.setTenKhoa(rs.getString("ten_khoa"));
        sv.setNamNhapHoc(rs.getInt("nam_nhap_hoc"));
        sv.setTrangThai(rs.getString("trang_thai"));
        return sv;
    }
}
