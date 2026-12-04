package controller;

import dao.BaoCaoSuaChuaDAO;
import dao.BaoCaoSuaChuaDAO.ChiTietSuaChuaThongKe;
import dao.BaoCaoSuaChuaDAO.PhieuSuaChuaThongKe;
import dao.BaoCaoSuaChuaDAO.ThongKeSuDung;
import dao.BaoCaoSuaChuaDAO.ThongKeTongQuan;
import gui.FrmThongKeSuaChua;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class ThongKeSuaChuaController {
    private final FrmThongKeSuaChua view;
    private final BaoCaoSuaChuaDAO baoCaoSuaChuaDAO = new BaoCaoSuaChuaDAO();

    public ThongKeSuaChuaController(FrmThongKeSuaChua view) {
        this.view = view;
    }

    public void khoiTao() {
        view.layNutThongKe().addActionListener(event -> thongKe());
        view.layNutLamMoi().addActionListener(event -> {
            view.lamMoiBieuMau();
            thongKe();
        });
        view.layBangPhieuSuaChua().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    xemChiTietPhieuSuaChua();
                }
            }
        });
        try {
            view.napLuaChon(
                    baoCaoSuaChuaDAO.layDanhSachNhanVien(),
                    baoCaoSuaChuaDAO.layDanhSachKhachHang());
        } catch (SQLException exception) {
            view.hienThiLoi("Không thể tải danh sách nhân viên và khách hàng: "
                    + exception.getMessage());
            return;
        }
        view.lamMoiBieuMau();
        thongKe();
    }

    private void thongKe() {
        try {
            LocalDate tuNgay = view.layTuNgay();
            LocalDate denNgay = view.layDenNgay();
            if (denNgay.isBefore(tuNgay)) {
                throw new IllegalArgumentException("Đến ngày phải bằng hoặc sau Từ ngày.");
            }

            String maNV = view.layMaNhanVienDuocChon();
            String maKH = view.layMaKhachHangDuocChon();
            ThongKeTongQuan tongQuan = baoCaoSuaChuaDAO.layTongQuan(
                    tuNgay, denNgay, maNV, maKH);
            List<PhieuSuaChuaThongKe> danhSachPhieu = baoCaoSuaChuaDAO.layDanhSachPhieuSuaChua(
                    tuNgay, denNgay, maNV, maKH);
            List<ThongKeSuDung> dichVuHot = baoCaoSuaChuaDAO.layTopSuDung(
                    tuNgay, denNgay, "Dịch vụ", maNV, maKH);
            List<ThongKeSuDung> phuTungHot = baoCaoSuaChuaDAO.layTopSuDung(
                    tuNgay, denNgay, "Phụ tùng", maNV, maKH);

            view.capNhatTongQuan(tongQuan);
            view.capNhatDanhSachPhieuSuaChua(danhSachPhieu);
            view.capNhatBangHot(dichVuHot, phuTungHot);
            view.thongBao(tongQuan.tongPhieu() == 0
                    ? "Không có phiếu sửa chữa trong khoảng ngày và bộ lọc đã chọn."
                    : "Đã cập nhật thống kê.");
        } catch (IllegalArgumentException exception) {
            view.hienThiLoi(exception.getMessage());
        } catch (SQLException exception) {
            view.hienThiLoi("Không thể tải thống kê sửa chữa: " + exception.getMessage());
        }
    }

    private void xemChiTietPhieuSuaChua() {
        PhieuSuaChuaThongKe phieu = view.layPhieuSuaChuaDangChon();
        if (phieu == null) {
            return;
        }
        try {
            List<ChiTietSuaChuaThongKe> chiTiet =
                    baoCaoSuaChuaDAO.layChiTietPhieuSuaChua(phieu.maPhieu());
            view.hienThiChiTietPhieuSuaChua(phieu, chiTiet);
        } catch (SQLException exception) {
            view.hienThiLoi("Không thể tải chi tiết phiếu sửa chữa "
                    + phieu.maPhieu() + ": " + exception.getMessage());
        }
    }
}