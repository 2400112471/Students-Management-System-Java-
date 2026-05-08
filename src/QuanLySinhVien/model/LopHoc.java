package QuanLySinhVien.model;

public class LopHoc {
    private int id;
    private String maLop;
    private String tenLop;
    private int khoaId;
    private String tenKhoa;
    private String namHoc;
    private int siSo;

    public LopHoc() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMaLop() { return maLop; }
    public void setMaLop(String maLop) { this.maLop = maLop; }
    public String getTenLop() { return tenLop; }
    public void setTenLop(String tenLop) { this.tenLop = tenLop; }
    public int getKhoaId() { return khoaId; }
    public void setKhoaId(int khoaId) { this.khoaId = khoaId; }
    public String getTenKhoa() { return tenKhoa; }
    public void setTenKhoa(String tenKhoa) { this.tenKhoa = tenKhoa; }
    public String getNamHoc() { return namHoc; }
    public void setNamHoc(String namHoc) { this.namHoc = namHoc; }
    public int getSiSo() { return siSo; }
    public void setSiSo(int siSo) { this.siSo = siSo; }

    @Override
    public String toString() { return tenLop + " (" + maLop + ")"; }
}
