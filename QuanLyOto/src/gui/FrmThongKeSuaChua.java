package gui;

import controller.ThongKeSuaChuaController;
import dao.BaoCaoSuaChuaDAO.ChiTietSuaChuaThongKe;
import dao.BaoCaoSuaChuaDAO.LuaChon;
import dao.BaoCaoSuaChuaDAO.PhieuSuaChuaThongKe;
import dao.BaoCaoSuaChuaDAO.ThongKeSuDung;
import dao.BaoCaoSuaChuaDAO.ThongKeTongQuan;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Arrays;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class FrmThongKeSuaChua extends JPanel {
    private static final int CHE_DO_NGAY = 0;
    private static final int CHE_DO_THANG = 1;
    private static final int CHE_DO_NAM = 2;
    private static final DateTimeFormatter DINH_DANG_NGAY_GIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final NumberFormat DINH_DANG_TIEN =
            NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));

    private final JComboBox<Integer> cboNgay = new JComboBox<>();
    private final JComboBox<Integer> cboThang = new JComboBox<>();
    private final JComboBox<Integer> cboNam = new JComboBox<>();
    private final JComboBox<String> cboPhamVi = new JComboBox<>(
            new String[] { "Tất cả", "Nhân viên", "Khách hàng" });
    private final JComboBox<LuaChon> cboDoiTuong = new JComboBox<>();
    private final JButton btnThongKe = new JButton("Thống kê");
    private final JButton btnLamMoi = new JButton("Làm mới");

    private final JLabel lblTongPhieu = new JLabel("—");
    private final JLabel lblTongXe = new JLabel("—");
    private final JLabel lblDaHoanThanh = new JLabel("—");
    private final JLabel lblDangXuLy = new JLabel("—");
    private final JLabel lblTongDichVu = new JLabel("—");
    private final JLabel lblTongPhuTung = new JLabel("—");
    private final BangHot pnlDichVuHot = new BangHot("TOP 3 DỊCH VỤ", UIConfig.COLOR_PRIMARY);
    private final BangHot pnlPhuTungHot = new BangHot("TOP 3 PHỤ TÙNG", UIConfig.COLOR_SUCCESS);
    private final DefaultTableModel modelPhieuSuaChua = new DefaultTableModel(
            new Object[] { "Ngày bắt đầu", "Mã phiếu", "Mã xe", "Biển số",
                    "Khách hàng", "Nhân viên", "Trạng thái" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblPhieuSuaChua = new JTable(modelPhieuSuaChua);
    private final JToggleButton[] tglTabThoiGian = {
            new JToggleButton("Theo ngày"),
            new JToggleButton("Theo tháng"),
            new JToggleButton("Theo năm")
    };
    private List<LuaChon> danhSachNhanVien = List.of();
    private List<LuaChon> danhSachKhachHang = List.of();
    private List<PhieuSuaChuaThongKe> danhSachPhieuSuaChua = List.of();
    private final JLabel lblTrangThai = new JLabel("Chọn điều kiện rồi nhấn Thống kê");
    private JPanel pnlThoiGian;
    private int cheDo = CHE_DO_NAM;
    private boolean dangDieuChinh;

    private final ThongKeSuaChuaController controller = new ThongKeSuaChuaController(this);

    public FrmThongKeSuaChua() {
        setOpaque(false);
        setLayout(new BorderLayout());
        cboNgay.setFont(UIConfig.FONT_REGULAR);
        cboThang.setFont(UIConfig.FONT_REGULAR);
        cboNam.setFont(UIConfig.FONT_REGULAR);
        for (int ngay = 1; ngay <= 31; ngay++) {
            cboNgay.addItem(ngay);
        }
        for (int thang = 1; thang <= 12; thang++) {
            cboThang.addItem(thang);
        }
        int namHienTai = LocalDate.now().getYear();
        for (int nam = 2022; nam <= Math.max(2035, namHienTai + 5); nam++) {
            cboNam.addItem(nam);
        }
        LocalDate homNay = LocalDate.now();
        cboNgay.setSelectedItem(homNay.getDayOfMonth());
        cboThang.setSelectedItem(homNay.getMonthValue());
        cboNam.setSelectedItem(homNay.getYear());
        cboPhamVi.setFont(UIConfig.FONT_REGULAR);
        cboDoiTuong.setFont(UIConfig.FONT_REGULAR);
        cboPhamVi.addActionListener(event -> {
            capNhatDoiTuong();
            if (!dangDieuChinh) {
                thongKeTheoThoiGian();
            }
        });
        cboDoiTuong.addActionListener(event -> {
            if (!dangDieuChinh) {
                thongKeTheoThoiGian();
            }
        });
        btnThongKe.setFont(UIConfig.FONT_BOLD);
        btnThongKe.setBackground(UIConfig.COLOR_PRIMARY);
        btnThongKe.setForeground(Color.WHITE);
        btnThongKe.setOpaque(true);
        btnThongKe.setBorderPainted(false);
        btnThongKe.setFocusPainted(false);
        btnLamMoi.setFont(UIConfig.FONT_BOLD);
        btnLamMoi.setBackground(UIConfig.COLOR_SECONDARY);
        btnLamMoi.setForeground(UIConfig.COLOR_TEXT);
        btnLamMoi.setOpaque(true);
        btnLamMoi.setBorderPainted(false);
        btnLamMoi.setFocusPainted(false);
        JLabel[] metricLabels = {
                lblTongPhieu, lblTongXe, lblDaHoanThanh, lblDangXuLy, lblTongDichVu, lblTongPhuTung
        };
        for (JLabel metricLabel : metricLabels) {
            metricLabel.setFont(UIConfig.FONT_TITLE);
            metricLabel.setForeground(UIConfig.COLOR_TITLE);
        }
        cauHinhBangPhieuSuaChua();
        lblTrangThai.setFont(UIConfig.FONT_REGULAR);
        lblTrangThai.setForeground(UIConfig.COLOR_MUTED);

        JPanel pnlContent = new JPanel(new BorderLayout(0, 14));
        pnlContent.setOpaque(false);
        pnlContent.add(createFilterCard(), BorderLayout.NORTH);

        JPanel pnlReportContent = new JPanel(new BorderLayout(0, 14));
        pnlReportContent.setOpaque(false);
        pnlReportContent.add(createSummaryCards(), BorderLayout.NORTH);

        JPanel pnlDetails = new JPanel(new BorderLayout(0, 14));
        pnlDetails.setOpaque(false);
        pnlDetails.add(createBangPhieuSuaChua(), BorderLayout.NORTH);
        JPanel pnlHot = new JPanel(new GridLayout(1, 2, 12, 0));
        pnlHot.setOpaque(false);
        pnlHot.add(pnlDichVuHot);
        pnlHot.add(pnlPhuTungHot);
        pnlDetails.add(pnlHot, BorderLayout.CENTER);
        pnlReportContent.add(pnlDetails, BorderLayout.CENTER);
        pnlContent.add(pnlReportContent, BorderLayout.CENTER);

        JScrollPane scrNoiDung = new JScrollPane(pnlContent);
        scrNoiDung.setBorder(null);
        scrNoiDung.setOpaque(false);
        scrNoiDung.getViewport().setOpaque(false);
        scrNoiDung.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrNoiDung.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrNoiDung.getVerticalScrollBar().setUnitIncrement(16);
        JPanel pnlPage = new JPanel(new BorderLayout(0, 16));
        pnlPage.setBackground(UIConfig.COLOR_BACKGROUND);
        pnlPage.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));
        JPanel pnlHeader = new JPanel(new BorderLayout(0, 5));
        pnlHeader.setOpaque(false);
        JLabel lblTitle = new JLabel("THỐNG KÊ SỬA CHỮA");
        lblTitle.setFont(UIConfig.FONT_TITLE);
        lblTitle.setForeground(UIConfig.COLOR_TITLE);
        JLabel lblSubtitle = new JLabel(
            "Theo dõi số xe sửa chữa, dịch vụ và phụ tùng được sử dụng");
        lblSubtitle.setFont(UIConfig.FONT_REGULAR);
        lblSubtitle.setForeground(UIConfig.COLOR_MUTED);
        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSubtitle, BorderLayout.CENTER);
        pnlPage.add(pnlHeader, BorderLayout.NORTH);
        pnlPage.add(scrNoiDung, BorderLayout.CENTER);
        add(pnlPage, BorderLayout.CENTER);
        add(lblTrangThai, BorderLayout.SOUTH);
        ganSuKienThoiGian();
        controller.khoiTao();
    }

    public void capNhatTongQuan(ThongKeTongQuan tongQuan) {
        lblTongPhieu.setText(String.valueOf(tongQuan.tongPhieu()));
        lblTongXe.setText(String.valueOf(tongQuan.tongXe()));
        lblDaHoanThanh.setText(String.valueOf(tongQuan.daHoanThanh()));
        lblDangXuLy.setText(String.valueOf(tongQuan.dangXuLy()));
        lblTongDichVu.setText(String.valueOf(tongQuan.tongDichVu()));
        lblTongPhuTung.setText(String.valueOf(tongQuan.tongPhuTung()));
    }

    public void capNhatBangHot(List<ThongKeSuDung> dichVuHot, List<ThongKeSuDung> phuTungHot) {
        pnlDichVuHot.setData(dichVuHot);
        pnlPhuTungHot.setData(phuTungHot);
    }

    public void capNhatDanhSachPhieuSuaChua(List<PhieuSuaChuaThongKe> danhSach) {
        danhSachPhieuSuaChua = List.copyOf(danhSach);
        modelPhieuSuaChua.setRowCount(0);
        for (PhieuSuaChuaThongKe phieu : danhSachPhieuSuaChua) {
            String ngayBatDau = phieu.ngayBatDau() == null
                    ? "" : phieu.ngayBatDau().toLocalDateTime().format(DINH_DANG_NGAY_GIO);
            modelPhieuSuaChua.addRow(new Object[] {
                    ngayBatDau,
                    phieu.maPhieu(),
                    phieu.maXe(),
                    phieu.bienSo(),
                    phieu.tenKhachHang(),
                    phieu.tenNhanVien(),
                    phieu.trangThai()
            });
        }
    }

    public void lamMoiBieuMau() {
        LocalDate homNay = LocalDate.now();
        dangDieuChinh = true;
        cboNam.setSelectedItem(homNay.getYear());
        cboThang.setSelectedItem(homNay.getMonthValue());
        dongBoSoNgay();
        cboNgay.setSelectedItem(homNay.getDayOfMonth());
        dangDieuChinh = false;
        cheDo = CHE_DO_NAM;
        tglTabThoiGian[CHE_DO_NAM].setSelected(true);
        capNhatMauTabThoiGian();
        capNhatOThoiGian();
        dangDieuChinh = true;
        cboPhamVi.setSelectedItem("Tất cả");
        dangDieuChinh = false;
        lblTongXe.setText("—");
        lblTongDichVu.setText("—");
        lblTongPhuTung.setText("—");
        lblDaHoanThanh.setText("—");
        lblDangXuLy.setText("—");
        lblTongPhieu.setText("—");
        pnlDichVuHot.setData(List.of());
        pnlPhuTungHot.setData(List.of());
        danhSachPhieuSuaChua = List.of();
        modelPhieuSuaChua.setRowCount(0);
        lblTrangThai.setText("Đã làm mới điều kiện thống kê.");
    }

    public void hienThiLoi(String thongBao) {
        JOptionPane.showMessageDialog(this, thongBao, "Lỗi", JOptionPane.ERROR_MESSAGE);
        lblTrangThai.setText("Có lỗi khi xử lý thống kê.");
    }

    public JButton layNutThongKe() {
        return btnThongKe;
    }

    public JButton layNutLamMoi() {
        return btnLamMoi;
    }

    public JTable layBangPhieuSuaChua() {
        return tblPhieuSuaChua;
    }

    public PhieuSuaChuaThongKe layPhieuSuaChuaDangChon() {
        int dong = tblPhieuSuaChua.getSelectedRow();
        if (dong < 0) {
            return null;
        }
        int dongModel = tblPhieuSuaChua.convertRowIndexToModel(dong);
        String maPhieu = (String) modelPhieuSuaChua.getValueAt(dongModel, 1);
        return danhSachPhieuSuaChua.stream()
                .filter(phieu -> phieu.maPhieu().equals(maPhieu))
                .findFirst()
                .orElse(null);
    }

    public LocalDate layTuNgay() {
        int nam = giaTri(cboNam, LocalDate.now().getYear());
        int thang = giaTri(cboThang, 1);
        int ngay = Math.min(giaTri(cboNgay, 1), YearMonth.of(nam, thang).lengthOfMonth());
        return switch (cheDo) {
            case CHE_DO_NGAY -> LocalDate.of(nam, thang, ngay);
            case CHE_DO_THANG -> LocalDate.of(nam, thang, 1);
            default -> LocalDate.of(nam, 1, 1);
        };
    }

    public LocalDate layDenNgay() {
        int nam = giaTri(cboNam, LocalDate.now().getYear());
        int thang = giaTri(cboThang, 1);
        return switch (cheDo) {
            case CHE_DO_NGAY -> layTuNgay();
            case CHE_DO_THANG -> YearMonth.of(nam, thang).atEndOfMonth();
            default -> LocalDate.of(nam, 12, 31);
        };
    }

    public String layMaNhanVienDuocChon() {
        LuaChon doiTuong = (LuaChon) cboDoiTuong.getSelectedItem();
        return "Nhân viên".equals(cboPhamVi.getSelectedItem()) && doiTuong != null
                ? doiTuong.ma() : null;
    }

    public String layMaKhachHangDuocChon() {
        LuaChon doiTuong = (LuaChon) cboDoiTuong.getSelectedItem();
        return "Khách hàng".equals(cboPhamVi.getSelectedItem()) && doiTuong != null
                ? doiTuong.ma() : null;
    }

    public void napLuaChon(List<LuaChon> nhanVien, List<LuaChon> khachHang) {
        danhSachNhanVien = List.copyOf(nhanVien);
        danhSachKhachHang = List.copyOf(khachHang);
        capNhatDoiTuong();
    }

    private void capNhatDoiTuong() {
        boolean dangDieuChinhTruocDo = dangDieuChinh;
        dangDieuChinh = true;
        cboDoiTuong.removeAllItems();
        cboDoiTuong.addItem(new LuaChon(null, "Tất cả"));
        String phamVi = (String) cboPhamVi.getSelectedItem();
        List<LuaChon> danhSach = "Nhân viên".equals(phamVi)
                ? danhSachNhanVien
                : "Khách hàng".equals(phamVi) ? danhSachKhachHang : List.of();
        danhSach.forEach(cboDoiTuong::addItem);
        cboDoiTuong.setEnabled(!"Tất cả".equals(phamVi));
        dangDieuChinh = dangDieuChinhTruocDo;
    }

    public void thongBao(String message) {
        lblTrangThai.setText(message);
    }

    private JPanel createFilterCard() {
        JPanel pnlCard = createCardPanel();
        JPanel pnlNoiDung = new JPanel(new BorderLayout(0, 12));
        pnlNoiDung.setOpaque(false);
        pnlNoiDung.add(createThoiGianPanel(), BorderLayout.NORTH);

        JPanel pnlFields = new JPanel(new GridBagLayout());
        pnlFields.setOpaque(false);
        addField(pnlFields, "Thống kê theo", cboPhamVi, 0, 0);
        addField(pnlFields, "Đối tượng", cboDoiTuong, 2, 0);
        pnlNoiDung.add(pnlFields, BorderLayout.CENTER);

        JPanel pnlButtons = new JPanel(new GridBagLayout());
        pnlButtons.setOpaque(false);
        JButton[] buttons = { btnThongKe, btnLamMoi };
        for (int index = 0; index < buttons.length; index++) {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = index;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.insets = new Insets(0, 0, 0, 8);
            pnlButtons.add(buttons[index], gbc);
        }
        JLabel lblSection = new JLabel("Điều kiện thống kê");
        lblSection.setFont(UIConfig.FONT_SECTION);
        lblSection.setForeground(UIConfig.COLOR_TITLE);
        pnlCard.add(lblSection, BorderLayout.NORTH);
        pnlCard.add(pnlNoiDung, BorderLayout.CENTER);
        pnlCard.add(pnlButtons, BorderLayout.SOUTH);
        return pnlCard;
    }

    private JPanel createThoiGianPanel() {
        JPanel pnlThoiGianCard = new JPanel(new BorderLayout(0, 10));
        pnlThoiGianCard.setOpaque(true);
        pnlThoiGianCard.setBackground(UIConfig.COLOR_SURFACE);
        pnlThoiGianCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConfig.COLOR_BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JPanel pnlTab = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        pnlTab.setOpaque(false);
        ButtonGroup nhomTab = new ButtonGroup();
        for (int index = 0; index < tglTabThoiGian.length; index++) {
            final int chiSo = index;
            JToggleButton tab = tglTabThoiGian[index];
            tab.setFont(UIConfig.FONT_BOLD);
            tab.setFocusPainted(false);
            tab.setOpaque(true);
            tab.setBorderPainted(false);
            tab.setMargin(new Insets(8, 18, 8, 18));
            tab.addActionListener(event -> chonTabThoiGian(chiSo));
            nhomTab.add(tab);
            pnlTab.add(tab);
        }
        tglTabThoiGian[cheDo].setSelected(true);
        capNhatMauTabThoiGian();
        pnlThoiGianCard.add(pnlTab, BorderLayout.NORTH);

        JPanel pnlHangThoiGian = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlHangThoiGian.setOpaque(false);
        JLabel lblTieuMucThoiGian = new JLabel("Thời gian thống kê:");
        lblTieuMucThoiGian.setFont(UIConfig.FONT_BOLD);
        lblTieuMucThoiGian.setForeground(UIConfig.COLOR_TITLE);
        pnlHangThoiGian.add(lblTieuMucThoiGian);
        pnlThoiGian = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnlThoiGian.setOpaque(false);
        pnlHangThoiGian.add(pnlThoiGian);
        pnlThoiGianCard.add(pnlHangThoiGian, BorderLayout.CENTER);
        capNhatOThoiGian();
        return pnlThoiGianCard;
    }

    private void chonTabThoiGian(int cheDoMoi) {
        cheDo = cheDoMoi;
        capNhatMauTabThoiGian();
        capNhatOThoiGian();
        btnThongKe.doClick();
    }

    private void capNhatMauTabThoiGian() {
        for (int index = 0; index < tglTabThoiGian.length; index++) {
            boolean dangChon = index == cheDo;
            tglTabThoiGian[index].setBackground(
                    dangChon ? UIConfig.COLOR_PRIMARY : UIConfig.COLOR_SECONDARY);
            tglTabThoiGian[index].setForeground(
                    dangChon ? Color.WHITE : UIConfig.COLOR_TITLE);
        }
    }

    private void capNhatOThoiGian() {
        if (pnlThoiGian == null) {
            return;
        }
        pnlThoiGian.removeAll();
        if (cheDo == CHE_DO_NGAY) {
            pnlThoiGian.add(taoNhanThoiGian("Ngày:"));
            pnlThoiGian.add(cboNgay);
        }
        if (cheDo <= CHE_DO_THANG) {
            pnlThoiGian.add(taoNhanThoiGian("Tháng:"));
            pnlThoiGian.add(cboThang);
        }
        pnlThoiGian.add(taoNhanThoiGian("Năm:"));
        pnlThoiGian.add(cboNam);
        pnlThoiGian.revalidate();
        pnlThoiGian.repaint();
    }

    private JLabel taoNhanThoiGian(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIConfig.FONT_REGULAR);
        lbl.setForeground(UIConfig.COLOR_TEXT);
        return lbl;
    }

    private void ganSuKienThoiGian() {
        cboNgay.addActionListener(event -> {
            if (!dangDieuChinh) {
                thongKeTheoThoiGian();
            }
        });
        cboThang.addActionListener(event -> {
            if (!dangDieuChinh) {
                dongBoSoNgay();
                thongKeTheoThoiGian();
            }
        });
        cboNam.addActionListener(event -> {
            if (!dangDieuChinh) {
                dongBoSoNgay();
                thongKeTheoThoiGian();
            }
        });
    }

    private void thongKeTheoThoiGian() {
        btnThongKe.doClick();
    }

    private void dongBoSoNgay() {
        int nam = giaTri(cboNam, LocalDate.now().getYear());
        int thang = giaTri(cboThang, 1);
        int toiDa = YearMonth.of(nam, thang).lengthOfMonth();
        if (cboNgay.getItemCount() == toiDa) {
            return;
        }
        int ngayDangChon = Math.min(giaTri(cboNgay, 1), toiDa);
        boolean dangDieuChinhTruocDo = dangDieuChinh;
        dangDieuChinh = true;
        cboNgay.removeAllItems();
        for (int ngay = 1; ngay <= toiDa; ngay++) {
            cboNgay.addItem(ngay);
        }
        cboNgay.setSelectedItem(ngayDangChon);
        dangDieuChinh = dangDieuChinhTruocDo;
    }

    private int giaTri(JComboBox<Integer> comboBox, int macDinh) {
        Integer giaTri = (Integer) comboBox.getSelectedItem();
        return giaTri == null ? macDinh : giaTri;
    }

    private JPanel createSummaryCards() {
        JPanel pnlSummary = new JPanel(new GridLayout(1, 1));
        pnlSummary.setOpaque(false);

        JPanel pnlTongQuan = new JPanel(new GridLayout(1, 6, 12, 0));
        pnlTongQuan.setOpaque(false);
        pnlTongQuan.add(createMetricCard("Tổng phiếu sửa chữa", lblTongPhieu));
        pnlTongQuan.add(createMetricCard("Số xe sửa chữa", lblTongXe));
        pnlTongQuan.add(createMetricCard("Đã hoàn thành", lblDaHoanThanh));
        pnlTongQuan.add(createMetricCard("Đang xử lý", lblDangXuLy));
        pnlTongQuan.add(createMetricCard("Dịch vụ đã dùng", lblTongDichVu));
        pnlTongQuan.add(createMetricCard("Phụ tùng đã dùng", lblTongPhuTung));

        pnlSummary.add(pnlTongQuan);
        return pnlSummary;
    }

    private JPanel createMetricCard(String title, JLabel lblValue) {
        JPanel pnlCard = createCardPanel();
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UIConfig.FONT_REGULAR);
        lblTitle.setForeground(UIConfig.COLOR_MUTED);
        pnlCard.add(lblTitle, BorderLayout.NORTH);
        pnlCard.add(lblValue, BorderLayout.CENTER);
        return pnlCard;
    }

    private void cauHinhBangPhieuSuaChua() {
        tblPhieuSuaChua.setFont(UIConfig.FONT_REGULAR);
        tblPhieuSuaChua.setRowHeight(28);
        tblPhieuSuaChua.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPhieuSuaChua.setAutoCreateRowSorter(true);
        tblPhieuSuaChua.getTableHeader().setFont(UIConfig.FONT_BOLD);
        tblPhieuSuaChua.getTableHeader().setReorderingAllowed(false);
    }

    private JPanel createBangPhieuSuaChua() {
        JPanel pnlCard = createCardPanel();
        pnlCard.setPreferredSize(new Dimension(0, 370));
        JLabel lblTitle = new JLabel("DANH SÁCH PHIẾU SỬA CHỮA");
        lblTitle.setFont(UIConfig.FONT_SECTION);
        lblTitle.setForeground(UIConfig.COLOR_TITLE);
        JPanel pnlHeading = new JPanel(new BorderLayout());
        pnlHeading.setOpaque(false);
        pnlHeading.add(lblTitle, BorderLayout.WEST);
        JLabel lblHuongDan = new JLabel("Nhấp đúp vào phiếu để xem chi tiết");
        lblHuongDan.setFont(UIConfig.FONT_REGULAR);
        lblHuongDan.setForeground(UIConfig.COLOR_MUTED);
        pnlHeading.add(lblHuongDan, BorderLayout.EAST);
        JScrollPane scrPhieu = new JScrollPane(tblPhieuSuaChua);
        scrPhieu.setBorder(BorderFactory.createLineBorder(UIConfig.COLOR_BORDER));
        pnlCard.add(pnlHeading, BorderLayout.NORTH);
        pnlCard.add(scrPhieu, BorderLayout.CENTER);
        return pnlCard;
    }

    public void hienThiChiTietPhieuSuaChua(PhieuSuaChuaThongKe phieu,
            List<ChiTietSuaChuaThongKe> chiTiet) {
        JDialog dlgChiTiet = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Chi tiết phiếu sửa chữa " + phieu.maPhieu(),
                Dialog.ModalityType.APPLICATION_MODAL);
        dlgChiTiet.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel pnlNoiDung = new JPanel(new BorderLayout(0, 12));
        pnlNoiDung.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JPanel pnlThongTin = new JPanel(new GridLayout(0, 2, 10, 8));
        pnlThongTin.add(taoNhanChiTiet("Mã phiếu", phieu.maPhieu()));
        pnlThongTin.add(taoNhanChiTiet("Ngày bắt đầu", phieu.ngayBatDau() == null
                ? "" : phieu.ngayBatDau().toLocalDateTime().format(DINH_DANG_NGAY_GIO)));
        pnlThongTin.add(taoNhanChiTiet("Biển số", phieu.bienSo()));
        pnlThongTin.add(taoNhanChiTiet("Khách hàng", phieu.tenKhachHang()));
        pnlThongTin.add(taoNhanChiTiet("Nhân viên", phieu.tenNhanVien()));
        pnlThongTin.add(taoNhanChiTiet("Trạng thái", phieu.trangThai()));
        pnlNoiDung.add(pnlThongTin, BorderLayout.NORTH);

        DefaultTableModel modelChiTiet = new DefaultTableModel(
                new Object[] { "Loại", "Mã", "Tên dịch vụ / phụ tùng", "Số lượng", "Đơn giá (VNĐ)" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (ChiTietSuaChuaThongKe dong : chiTiet) {
            BigDecimal donGia = dong.donGia() == null ? BigDecimal.ZERO : dong.donGia();
            modelChiTiet.addRow(new Object[] {
                    dong.loai(), dong.ma(), dong.ten(), dong.soLuong(),
                    DINH_DANG_TIEN.format(donGia)
            });
        }
        JTable tblChiTiet = new JTable(modelChiTiet);
        tblChiTiet.setFont(UIConfig.FONT_REGULAR);
        tblChiTiet.setRowHeight(26);
        tblChiTiet.getTableHeader().setFont(UIConfig.FONT_BOLD);
        tblChiTiet.getTableHeader().setReorderingAllowed(false);
        pnlNoiDung.add(new JScrollPane(tblChiTiet), BorderLayout.CENTER);

        if (chiTiet.isEmpty()) {
            JLabel lblRong = new JLabel("Phiếu sửa chữa chưa có dịch vụ hoặc phụ tùng.");
            lblRong.setFont(UIConfig.FONT_REGULAR);
            lblRong.setForeground(UIConfig.COLOR_MUTED);
            pnlNoiDung.add(lblRong, BorderLayout.SOUTH);
        }

        dlgChiTiet.setContentPane(pnlNoiDung);
        dlgChiTiet.setSize(760, 420);
        dlgChiTiet.setLocationRelativeTo(this);
        dlgChiTiet.setVisible(true);
    }

    private JLabel taoNhanChiTiet(String tieuDe, String giaTri) {
        JLabel lbl = new JLabel(tieuDe + ": " + (giaTri == null ? "" : giaTri));
        lbl.setFont(UIConfig.FONT_REGULAR);
        return lbl;
    }

    private JPanel createCardPanel() {
        JPanel pnlCard = new JPanel(new BorderLayout(0, 12));
        pnlCard.setBackground(UIConfig.COLOR_SURFACE);
        pnlCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConfig.COLOR_BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        return pnlCard;
    }

    private void addField(JPanel pnlFields, String text, java.awt.Component component, int column, int row) {
        GridBagConstraints gbcLabel = new GridBagConstraints();
        gbcLabel.gridx = column;
        gbcLabel.gridy = row;
        gbcLabel.anchor = GridBagConstraints.WEST;
        gbcLabel.insets = new Insets(5, 0, 5, 8);
        JLabel lblField = new JLabel(text);
        lblField.setFont(UIConfig.FONT_REGULAR);
        lblField.setForeground(UIConfig.COLOR_MUTED);
        pnlFields.add(lblField, gbcLabel);

        GridBagConstraints gbcInput = new GridBagConstraints();
        gbcInput.gridx = column + 1;
        gbcInput.gridy = row;
        gbcInput.weightx = 1;
        gbcInput.fill = GridBagConstraints.HORIZONTAL;
        gbcInput.insets = new Insets(5, 0, 5, 18);
        pnlFields.add(component, gbcInput);
    }

    private static final class BangHot extends JPanel {
        private final Color mauChu;
        private final JPanel pnlNoiDung = new JPanel();

        private BangHot(String tieuDe, Color mauChu) {
            super(new BorderLayout());
            this.mauChu = mauChu;
            setLayout(new BorderLayout(0, 8));
            setOpaque(true);
                setBackground(UIConfig.COLOR_SURFACE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UIConfig.COLOR_BORDER),
                    BorderFactory.createEmptyBorder(14, 16, 14, 16)));
                JLabel lblTitle = new JLabel(tieuDe);
                lblTitle.setFont(UIConfig.FONT_SECTION);
                lblTitle.setForeground(UIConfig.COLOR_TITLE);
                add(lblTitle, BorderLayout.NORTH);
            pnlNoiDung.setOpaque(false);
            pnlNoiDung.setLayout(new BoxLayout(pnlNoiDung, BoxLayout.Y_AXIS));
            add(pnlNoiDung, BorderLayout.CENTER);
            setPreferredSize(new Dimension(0, 190));
            setData(List.of());
        }

        private void setData(List<ThongKeSuDung> danhSach) {
            pnlNoiDung.removeAll();
            if (danhSach.isEmpty()) {
                JLabel lblRong = new JLabel("Chưa có dữ liệu");
                lblRong.setForeground(UIConfig.COLOR_MUTED);
                pnlNoiDung.add(lblRong);
            } else {
                int[] coChu = { 22, 18, 15 };
                for (int i = 0; i < Math.min(3, danhSach.size()); i++) {
                    ThongKeSuDung item = danhSach.get(i);
                    JLabel lblItem = new JLabel(
                            (i + 1) + ". " + item.ten() + "  (" + item.soLuong() + ")",
                            SwingConstants.LEFT);
                    lblItem.setToolTipText(item.ma() + " - " + item.ten());
                    lblItem.setAlignmentX(Component.LEFT_ALIGNMENT);
                    lblItem.setFont(lblItem.getFont().deriveFont(Font.BOLD, (float) coChu[i]));
                    lblItem.setForeground(i == 0 ? mauChu : UIConfig.COLOR_TEXT);
                    lblItem.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
                    pnlNoiDung.add(lblItem);
                    if (i < Math.min(3, danhSach.size()) - 1) {
                        pnlNoiDung.add(Box.createVerticalStrut(3));
                    }
                }
            }
            pnlNoiDung.revalidate();
            pnlNoiDung.repaint();
        }
    }

    private static final class BieuDoDuong extends JComponent {
        private static final DateTimeFormatter DINH_DANG_NGAY_THANG =
                DateTimeFormatter.ofPattern("dd/MM");
        private String[] nhan = new String[0];
        private double[] giaTri = new double[0];

        private BieuDoDuong() {
            setOpaque(true);
            setBackground(UIConfig.COLOR_SURFACE);
            setPreferredSize(new Dimension(500, 190));
        }

        private void setData(String[] nhan, double[] giaTri) {
            this.nhan = Arrays.copyOf(nhan, nhan.length);
            this.giaTri = Arrays.copyOf(giaTri, giaTri.length);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                if (giaTri.length == 0 || Arrays.stream(giaTri).sum() <= 0) {
                    veThongBaoRong(g2);
                    return;
                }

                int paddingLeft = 78;
                int paddingRight = 64;
                int paddingTop = 24;
                int paddingBottom = 70;

                int chartWidth = getWidth() - paddingLeft - paddingRight;
                int chartHeight = getHeight() - paddingTop - paddingBottom;
                double giaTriLonNhat = Arrays.stream(giaTri).max().orElse(0);
                double mocLonNhat = giaTriLonNhat <= 0 ? 1 : giaTriLonNhat;

                veDuongLuoi(g2, paddingLeft, paddingTop, chartWidth, chartHeight, mocLonNhat);

                int[] toaDoX = new int[giaTri.length];
                int[] toaDoY = new int[giaTri.length];

                for (int i = 0; i < giaTri.length; i++) {
                    if (giaTri.length == 1) {
                        toaDoX[i] = paddingLeft + chartWidth / 2;
                    } else {
                        toaDoX[i] = paddingLeft + i * chartWidth / (giaTri.length - 1);
                    }
                    toaDoY[i] = paddingTop + chartHeight
                            - (int) Math.round(giaTri[i] / mocLonNhat * chartHeight);
                }

                g2.setColor(UIConfig.COLOR_PRIMARY);
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 1; i < giaTri.length; i++) {
                    g2.drawLine(toaDoX[i - 1], toaDoY[i - 1], toaDoX[i], toaDoY[i]);
                }

                g2.setStroke(new BasicStroke(1.6f));
                for (int i = 0; i < giaTri.length; i++) {
                    g2.setColor(UIConfig.COLOR_PRIMARY);
                    g2.fillOval(toaDoX[i] - 5, toaDoY[i] - 5, 10, 10);

                    String giaTriHienTai = String.valueOf((int) giaTri[i]);
                    int chieuRongGiaTri = g2.getFontMetrics().stringWidth(giaTriHienTai);
                    g2.setColor(UIConfig.COLOR_TEXT);
                    g2.drawString(giaTriHienTai, toaDoX[i] - chieuRongGiaTri / 2, toaDoY[i] - 12);

                    int buocNhan = Math.max(1, (int) Math.ceil((double) nhan.length / 8));
                    if (i % buocNhan == 0 || i == nhan.length - 1) {
                        String nhanHienTai = rutGonNhan(nhan[i]);
                        int chieuRongNhan = g2.getFontMetrics().stringWidth(nhanHienTai);
                        g2.drawString(nhanHienTai, toaDoX[i] - chieuRongNhan / 2, getHeight() - 22);
                    }
                }

                g2.setColor(UIConfig.COLOR_TEXT);
                String nhanTrucX = "Mốc thời gian";
                int chieuRongTrucX = g2.getFontMetrics().stringWidth(nhanTrucX);
                g2.drawString(nhanTrucX,
                        paddingLeft + (chartWidth - chieuRongTrucX) / 2,
                        getHeight() - 2);

                String nhanTrucY = "Số xe sửa chữa";
                int chieuRongTrucY = g2.getFontMetrics().stringWidth(nhanTrucY);
                g2.translate(19, paddingTop + chartHeight / 2.0);
                g2.rotate(-Math.PI / 2);
                g2.drawString(nhanTrucY, -chieuRongTrucY / 2, 0);
            } finally {
                g2.dispose();
            }
        }

        private String rutGonNhan(String nhan) {
            if (nhan != null && nhan.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return LocalDate.parse(nhan).format(DINH_DANG_NGAY_THANG);
            }
            return nhan;
        }

        private void veDuongLuoi(Graphics2D g2, int paddingLeft, int paddingTop, int chartWidth, int chartHeight,
                double mocLonNhat) {
            int soDuongLuoi = 4;
            for (int i = 0; i <= soDuongLuoi; i++) {
                int y = paddingTop + chartHeight - i * chartHeight / soDuongLuoi;
                double giaTriThuc = mocLonNhat * i / soDuongLuoi;
                g2.setColor(UIConfig.COLOR_TABLE_GRID);
                g2.drawLine(paddingLeft, y, paddingLeft + chartWidth, y);
                g2.setColor(UIConfig.COLOR_MUTED);
                String nhanTruc = String.valueOf((int) giaTriThuc);
                int doRong = g2.getFontMetrics().stringWidth(nhanTruc);
                g2.drawString(nhanTruc, paddingLeft - doRong - 10, y + 4);
            }
            g2.setColor(UIConfig.COLOR_BORDER);
            g2.drawLine(paddingLeft, paddingTop, paddingLeft, paddingTop + chartHeight);
            g2.drawLine(paddingLeft, paddingTop + chartHeight, paddingLeft + chartWidth, paddingTop + chartHeight);
        }

        private void veThongBaoRong(Graphics2D g2) {
            String thongBao = "Chưa có dữ liệu";
            FontMetrics metrics = g2.getFontMetrics();
            g2.setColor(UIConfig.COLOR_MUTED);
            g2.drawString(thongBao, (getWidth() - metrics.stringWidth(thongBao)) / 2, getHeight() / 2);
        }
    }
}
