package QuanLySinhVien.model;

import java.time.LocalDate;

public class SinhVien {
    private int id;
    private String maSv;
    private String hoTen;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private String diaChi;
    private String email;
    private String soDienThoai;
    private int lopId;
    private String tenLop;
    private int khoaId;
    private String tenKhoa;
    private int namNhapHoc;
    private String trangThai;

    public SinhVien() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMaSv() { return maSv; }
    public void setMaSv(String maSv) { this.maSv = maSv; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }
    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public int getLopId() { return lopId; }
    public void setLopId(int lopId) { this.lopId = lopId; }
    public String getTenLop() { return tenLop; }
    public void setTenLop(String tenLop) { this.tenLop = tenLop; }
    public int getKhoaId() { return khoaId; }
    public void setKhoaId(int khoaId) { this.khoaId = khoaId; }
    public String getTenKhoa() { return tenKhoa; }
    public void setTenKhoa(String tenKhoa) { this.tenKhoa = tenKhoa; }
    public int getNamNhapHoc() { return namNhapHoc; }
    public void setNamNhapHoc(int namNhapHoc) { this.namNhapHoc = namNhapHoc; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() { return hoTen + " (" + maSv + ")"; }
}
