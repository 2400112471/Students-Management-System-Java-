package QuanLySinhVien.model;

public class Diem {
    private int id;
    private int sinhVienId;
    private String maSv;
    private String hoTen;
    private int monHocId;
    private String tenMon;
    private String maMon;
    private String hocKy;
    private double diemGiuaKy;
    private double diemCuoiKy;
    private double diemTongKet;
    private String xepLoai;

    public Diem() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getSinhVienId() { return sinhVienId; }
    public void setSinhVienId(int sinhVienId) { this.sinhVienId = sinhVienId; }
    public String getMaSv() { return maSv; }
    public void setMaSv(String maSv) { this.maSv = maSv; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public int getMonHocId() { return monHocId; }
    public void setMonHocId(int monHocId) { this.monHocId = monHocId; }
    public String getTenMon() { return tenMon; }
    public void setTenMon(String tenMon) { this.tenMon = tenMon; }
    public String getMaMon() { return maMon; }
    public void setMaMon(String maMon) { this.maMon = maMon; }
    public String getHocKy() { return hocKy; }
    public void setHocKy(String hocKy) { this.hocKy = hocKy; }
    public double getDiemGiuaKy() { return diemGiuaKy; }
    public void setDiemGiuaKy(double diemGiuaKy) { this.diemGiuaKy = diemGiuaKy; }
    public double getDiemCuoiKy() { return diemCuoiKy; }
    public void setDiemCuoiKy(double diemCuoiKy) { this.diemCuoiKy = diemCuoiKy; }
    public double getDiemTongKet() { return diemTongKet; }
    public void setDiemTongKet(double diemTongKet) { this.diemTongKet = diemTongKet; }
    public String getXepLoai() { return xepLoai; }
    public void setXepLoai(String xepLoai) { this.xepLoai = xepLoai; }

    /** Tính điểm tổng kết: 40% giữa kỳ + 60% cuối kỳ */
    public void tinhDiemTongKet() {
        this.diemTongKet = Math.round((diemGiuaKy * 0.4 + diemCuoiKy * 0.6) * 10.0) / 10.0;
        if (diemTongKet >= 9.0)      this.xepLoai = "Xuất sắc";
        else if (diemTongKet >= 8.0) this.xepLoai = "Giỏi";
        else if (diemTongKet >= 6.5) this.xepLoai = "Khá";
        else if (diemTongKet >= 5.0) this.xepLoai = "Trung bình";
        else                          this.xepLoai = "Yếu";
    }
}
