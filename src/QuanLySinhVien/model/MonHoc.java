package QuanLySinhVien.model;

public class MonHoc {
    private int id;
    private String maMon;
    private String tenMon;
    private int soTinChi;
    private int khoaId;
    private String tenKhoa;
    private String moTa;

    public MonHoc() {}
    public MonHoc(int id, String maMon, String tenMon, int soTinChi, int khoaId, String tenKhoa, String moTa) {
        this.id = id; this.maMon = maMon; this.tenMon = tenMon;
        this.soTinChi = soTinChi; this.khoaId = khoaId; this.tenKhoa = tenKhoa; this.moTa = moTa;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMaMon() { return maMon; }
    public void setMaMon(String maMon) { this.maMon = maMon; }
    public String getTenMon() { return tenMon; }
    public void setTenMon(String tenMon) { this.tenMon = tenMon; }
    public int getSoTinChi() { return soTinChi; }
    public void setSoTinChi(int soTinChi) { this.soTinChi = soTinChi; }
    public int getKhoaId() { return khoaId; }
    public void setKhoaId(int khoaId) { this.khoaId = khoaId; }
    public String getTenKhoa() { return tenKhoa; }
    public void setTenKhoa(String tenKhoa) { this.tenKhoa = tenKhoa; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    @Override
    public String toString() { return tenMon + " (" + maMon + ")"; }
}
