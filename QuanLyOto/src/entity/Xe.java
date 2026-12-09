package entity;

public class Xe {
    private String maXe;
    private String bienSo;
    private String hangXe;
    private String dongXe;
    private String maKH;

    // Constructor mặc định
    public Xe() {
    }

    public Xe(String maXe) {
        this.maXe = maXe;
    }

    public Xe(String maXe, String bienSo, String hangXe, String dongXe, String maKH) {
        this.maXe = maXe;
        this.bienSo = bienSo;
        this.hangXe = hangXe;
        this.dongXe = dongXe;
        this.maKH = maKH;
    }

    // Getter và Setter
    public String getMaXe() {
        return maXe;
    }

    public void setMaXe(String maXe) {
        this.maXe = maXe;
    }

    public String getBienSo() {
        return bienSo;
    }

    public void setBienSo(String bienSo) {
        this.bienSo = bienSo;
    }

    public String getHangXe() {
        return hangXe;
    }

    public void setHangXe(String hangXe) {
        this.hangXe = hangXe;
    }

    public String getDongXe() {
        return dongXe;
    }

    public void setDongXe(String dongXe) {
        this.dongXe = dongXe;
    }

    public String getMaKH() {
        return maKH;
    }

    public void setMaKH(String maKH) {
        this.maKH = maKH;
    }

    public String getMaKhachHang() {
        return maKH;
    }

    public void setMaKhachHang(String maKH) {
        this.maKH = maKH;
    }

    @Override
    public String toString() {
        return "Xe [maXe=" + maXe + ", bienSo=" + bienSo + ", hangXe=" + hangXe
                + ", dongXe=" + dongXe + ", maKH=" + maKH + "]";
    }
}