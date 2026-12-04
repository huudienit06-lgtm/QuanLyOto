package dao;

import connectDB.ConnectDB;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BaoCaoSuaChuaDAO {
    private static final String TAT_CA = "Tất cả";

    private static final String SQL_TONG_QUAN = "SELECT COUNT(*) AS tongPhieu, "
            + "COUNT(DISTINCT ps.maXe) AS tongXe, "
            + "COALESCE(SUM(CASE WHEN ps.trangThai = N'Đã sửa chữa' THEN 1 ELSE 0 END), 0) AS daHoanThanh, "
            + "COALESCE(SUM(CASE WHEN ps.trangThai <> N'Đã sửa chữa' THEN 1 ELSE 0 END), 0) AS dangXuLy, "
            + "COALESCE(SUM(COALESCE(ct.tongDichVu, 0)), 0) AS tongDichVu, "
            + "COALESCE(SUM(COALESCE(ct.tongPhuTung, 0)), 0) AS tongPhuTung "
            + "FROM PhieuSuaChua ps "
            + "LEFT JOIN (SELECT maPhieuSuaChua, "
            + "SUM(CASE WHEN maDV IS NOT NULL THEN soLuong ELSE 0 END) AS tongDichVu, "
            + "SUM(CASE WHEN maPhuTung IS NOT NULL THEN soLuong ELSE 0 END) AS tongPhuTung "
            + "FROM ChiTietPhieuSuaChua GROUP BY maPhieuSuaChua) ct "
            + "ON ct.maPhieuSuaChua = ps.maPhieuSuaChua "
            + "WHERE ps.ngayBatDau >= ? AND ps.ngayBatDau < ? "
            + "AND (? IS NULL OR ps.maNV = ?) "
            + "AND (? IS NULL OR ps.maKH = ?)";

    public ThongKeTongQuan layTongQuan(LocalDate tuNgay, LocalDate denNgay,
            String maNV, String maKH) throws SQLException {
        try (PreparedStatement statement = moStatement(SQL_TONG_QUAN)) {
            datKhoangThoiGian(statement, tuNgay, denNgay);
            datBoLoc(statement, 3, maNV);
            datBoLoc(statement, 5, maKH);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Không nhận được dữ liệu tổng quan sửa chữa.");
                }
                return new ThongKeTongQuan(
                        resultSet.getInt("tongPhieu"),
                        resultSet.getInt("tongXe"),
                        resultSet.getInt("daHoanThanh"),
                        resultSet.getInt("dangXuLy"),
                        resultSet.getInt("tongDichVu"),
                        resultSet.getInt("tongPhuTung"));
            }
        }
    }

    public List<PhieuSuaChuaThongKe> layDanhSachPhieuSuaChua(
            LocalDate tuNgay, LocalDate denNgay, String maNV, String maKH) throws SQLException {
        String sql = "SELECT ps.maPhieuSuaChua, ps.ngayBatDau, ps.maXe, xe.bienSo, "
                + "ps.maKH, kh.hoTen AS tenKhachHang, ps.maNV, nv.hoTen AS tenNhanVien, ps.trangThai "
                + "FROM PhieuSuaChua ps "
                + "LEFT JOIN Xe xe ON xe.maXe = ps.maXe "
                + "LEFT JOIN KhachHang kh ON kh.maKH = ps.maKH "
                + "LEFT JOIN NhanVien nv ON nv.maNV = ps.maNV "
                + "WHERE ps.ngayBatDau >= ? AND ps.ngayBatDau < ? "
                + "AND (? IS NULL OR ps.maNV = ?) AND (? IS NULL OR ps.maKH = ?) "
                + "ORDER BY ps.ngayBatDau DESC, ps.maPhieuSuaChua";
        List<PhieuSuaChuaThongKe> danhSach = new ArrayList<>();
        try (PreparedStatement statement = moStatement(sql)) {
            datKhoangThoiGian(statement, tuNgay, denNgay);
            datBoLoc(statement, 3, maNV);
            datBoLoc(statement, 5, maKH);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Timestamp ngayBatDau = resultSet.getTimestamp("ngayBatDau");
                    danhSach.add(new PhieuSuaChuaThongKe(
                            resultSet.getString("maPhieuSuaChua"),
                            ngayBatDau,
                            resultSet.getString("maXe"),
                            resultSet.getString("bienSo"),
                            resultSet.getString("maKH"),
                            resultSet.getString("tenKhachHang"),
                            resultSet.getString("maNV"),
                            resultSet.getString("tenNhanVien"),
                            resultSet.getString("trangThai")));
                }
            }
        }
        return danhSach;
    }

    public List<ChiTietSuaChuaThongKe> layChiTietPhieuSuaChua(String maPhieu)
            throws SQLException {
        String sql = "SELECT CASE WHEN ct.maDV IS NOT NULL THEN N'Dịch vụ' ELSE N'Phụ tùng' END AS loai, "
                + "COALESCE(ct.maDV, ct.maPhuTung) AS ma, "
                + "COALESCE(dv.tenDV, pt.tenPhuTung) AS ten, ct.soLuong, ct.donGia "
                + "FROM ChiTietPhieuSuaChua ct "
                + "LEFT JOIN DichVu dv ON dv.maDV = ct.maDV "
                + "LEFT JOIN PhuTung pt ON pt.maPhuTung = ct.maPhuTung "
                + "WHERE ct.maPhieuSuaChua = ? "
                + "ORDER BY loai, ten";
        List<ChiTietSuaChuaThongKe> danhSach = new ArrayList<>();
        try (PreparedStatement statement = moStatement(sql)) {
            statement.setString(1, maPhieu);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    danhSach.add(new ChiTietSuaChuaThongKe(
                            resultSet.getString("loai"),
                            resultSet.getString("ma"),
                            resultSet.getString("ten"),
                            resultSet.getInt("soLuong"),
                            resultSet.getBigDecimal("donGia")));
                }
            }
        }
        return danhSach;
    }

    public List<ThongKeSuDung> layTopSuDung(LocalDate tuNgay, LocalDate denNgay,
            String loai, String maNV, String maKH) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT TOP 3 "
                + "CASE WHEN ct.maPhuTung IS NULL THEN N'Dịch vụ' ELSE N'Phụ tùng' END AS loai, "
                + "COALESCE(pt.maPhuTung, dv.maDV) AS ma, "
                + "COALESCE(pt.tenPhuTung, dv.tenDV) AS ten, "
                + "SUM(ct.soLuong) AS soLuong "
                + "FROM PhieuSuaChua ps "
                + "JOIN ChiTietPhieuSuaChua ct ON ct.maPhieuSuaChua = ps.maPhieuSuaChua "
                + "LEFT JOIN PhuTung pt ON pt.maPhuTung = ct.maPhuTung "
                + "LEFT JOIN DichVu dv ON dv.maDV = ct.maDV "
                + "WHERE ps.ngayBatDau >= ? AND ps.ngayBatDau < ? "
                + "AND (? IS NULL OR ps.maNV = ?) "
                + "AND (? IS NULL OR ps.maKH = ?) ");
        if ("Dịch vụ".equals(loai)) {
            sql.append("AND ct.maDV IS NOT NULL ");
        } else if ("Phụ tùng".equals(loai)) {
            sql.append("AND ct.maPhuTung IS NOT NULL ");
        }
        sql.append("GROUP BY CASE WHEN ct.maPhuTung IS NULL THEN N'Dịch vụ' ELSE N'Phụ tùng' END, "
                + "COALESCE(pt.maPhuTung, dv.maDV), COALESCE(pt.tenPhuTung, dv.tenDV) "
                + "ORDER BY SUM(ct.soLuong) DESC, ten");

        List<ThongKeSuDung> danhSach = new ArrayList<>();
        try (PreparedStatement statement = moStatement(sql.toString())) {
            datKhoangThoiGian(statement, tuNgay, denNgay);
            datBoLoc(statement, 3, maNV);
            datBoLoc(statement, 5, maKH);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    danhSach.add(new ThongKeSuDung(
                            resultSet.getString("loai"),
                            resultSet.getString("ma"),
                            resultSet.getString("ten"),
                            resultSet.getInt("soLuong")));
                }
            }
        }
        return danhSach;
    }

    public List<LuaChon> layDanhSachNhanVien() throws SQLException {
        return layDanhSachLuaChon(
                "SELECT DISTINCT nv.maNV, nv.hoTen FROM PhieuSuaChua ps "
                        + "JOIN NhanVien nv ON nv.maNV = ps.maNV ORDER BY nv.hoTen, nv.maNV");
    }

    public List<LuaChon> layDanhSachKhachHang() throws SQLException {
        return layDanhSachLuaChon(
                "SELECT DISTINCT kh.maKH, kh.hoTen FROM PhieuSuaChua ps "
                        + "JOIN KhachHang kh ON kh.maKH = ps.maKH ORDER BY kh.hoTen, kh.maKH");
    }

    private List<LuaChon> layDanhSachLuaChon(String sql) throws SQLException {
        List<LuaChon> danhSach = new ArrayList<>();
        try (PreparedStatement statement = moStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                danhSach.add(new LuaChon(
                        resultSet.getString(1), resultSet.getString(2)));
            }
        }
        return danhSach;
    }

    private PreparedStatement moStatement(String sql) throws SQLException {
        ConnectDB.getInstance().connect();
        Connection connection = ConnectDB.getConnection();
        if (connection == null) {
            throw new SQLException("Không thể kết nối cơ sở dữ liệu để thống kê sửa chữa.");
        }
        return connection.prepareStatement(sql);
    }

    private void datKhoangThoiGian(PreparedStatement statement, LocalDate tuNgay,
            LocalDate denNgay) throws SQLException {
        if (tuNgay == null || denNgay == null || denNgay.isBefore(tuNgay)) {
            throw new IllegalArgumentException("Khoảng thời gian thống kê không hợp lệ.");
        }
        statement.setDate(1, Date.valueOf(tuNgay));
        statement.setDate(2, Date.valueOf(denNgay.plusDays(1)));
    }

    private void datBoLoc(PreparedStatement statement, int viTri, String giaTri)
            throws SQLException {
        String boLoc = giaTri == null || giaTri.isBlank()
                || TAT_CA.equals(giaTri)
                || giaTri.startsWith(TAT_CA + " ")
                ? null
                : giaTri.trim();
        statement.setString(viTri, boLoc);
        statement.setString(viTri + 1, boLoc);
    }

    public record ThongKeTongQuan(int tongPhieu, int tongXe, int daHoanThanh,
            int dangXuLy, int tongDichVu, int tongPhuTung) {
    }

    public record PhieuSuaChuaThongKe(String maPhieu, Timestamp ngayBatDau,
            String maXe, String bienSo, String maKH, String tenKhachHang,
            String maNV, String tenNhanVien, String trangThai) {
    }

    public record ThongKeSuDung(String loai, String ma, String ten, int soLuong) {
    }

    public record ChiTietSuaChuaThongKe(String loai, String ma, String ten,
            int soLuong, BigDecimal donGia) {
    }

    public record LuaChon(String ma, String ten) {
        @Override
        public String toString() {
            return ma == null ? ten : ma + " - " + ten;
        }
    }

}
