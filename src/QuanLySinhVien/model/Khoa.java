package QuanLySinhVien.model;

public class Khoa {
    private int id;
    private String maKhoa;
    private String tenKhoa;
    private String moTa;

    public Khoa() {}
    public Khoa(int id, String maKhoa, String tenKhoa, String moTa) {
        this.id = id; this.maKhoa = maKhoa; this.tenKhoa = tenKhoa; this.moTa = moTa;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMaKhoa() { return maKhoa; }
    public void setMaKhoa(String maKhoa) { this.maKhoa = maKhoa; }
    public String getTenKhoa() { return tenKhoa; }
    public void setTenKhoa(String tenKhoa) { this.tenKhoa = tenKhoa; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    @Override
    public String toString() { return tenKhoa + " (" + maKhoa + ")"; }
}
