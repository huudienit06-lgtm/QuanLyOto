package entity;

public class HangXe {
    private String maHangXe;
    private String tenHangXe;

    public HangXe() {
    }

    public HangXe(String tenHangXe) {
        this.tenHangXe = tenHangXe;
    }

    public HangXe(String maHangXe, String tenHangXe) {
        this.maHangXe = maHangXe;
        this.tenHangXe = tenHangXe;
    }

    public String getMaHangXe() {
        return maHangXe;
    }

    public void setMaHangXe(String maHangXe) {
        this.maHangXe = maHangXe;
    }

    public String getTenHangXe() {
        return tenHangXe;
    }

    public void setTenHangXe(String tenHangXe) {
        this.tenHangXe = tenHangXe;
    }

    @Override
    public String toString() {
        return tenHangXe;
    }
}
