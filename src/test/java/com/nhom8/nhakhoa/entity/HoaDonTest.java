package com.nhom8.nhakhoa.entity;

import com.nhom8.nhakhoa.entity.enums.TrangThaiHoaDon;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HoaDonTest {

    private final TaiKhoan nhanVien = new TaiKhoan("TK0002", "nv", "x", "Nhân viên", VaiTro.NHAN_VIEN);
    private final TaiKhoan bacSi = new TaiKhoan("TK0004", "bs", "x", "Bác sĩ", VaiTro.BAC_SI);
    private final BenhNhan benhNhan = new BenhNhan("BN0001", "Nguyễn Văn An", "0912000001");
    private final LocalDateTime bayGio = LocalDateTime.of(2026, 12, 12, 9, 0);
    private HoaDon hoaDon;

    @BeforeEach
    void setUp() {
        LanKham lanKham = new LanKham("LK0001", benhNhan, bacSi, bayGio);
        DichVu khamDv = new DichVu("DV0001", "Khám", new BigDecimal("100000"));
        DichVu tramDv = new DichVu("DV0005", "Trám", new BigDecimal("400000"));

        hoaDon = new HoaDon("HD0001", benhNhan, nhanVien, bayGio);
        hoaDon.themChiTiet(DichVuThucHien.trongLanKham("DVTH0001", khamDv, bacSi, lanKham, null, bayGio));
        hoaDon.themChiTiet(DichVuThucHien.trongLanKham("DVTH0002", tramDv, bacSi, lanKham, 36, bayGio));
    }

    @Test
    void tongTienLaTongCacDong() {
        assertThat(hoaDon.getTongTien()).isEqualByComparingTo("500000");
        assertThat(hoaDon.getTrangThai()).isEqualTo(TrangThaiHoaDon.CHUA_THANH_TOAN);
    }

    @Test
    void donGiaGiuNguyenKhiGiaDichVuThayDoiSauKhiLap() {
        hoaDon.getChiTiets().getFirst().getDichVuThucHien().getDichVu().setGia(new BigDecimal("999000"));
        assertThat(hoaDon.getChiTiets().getFirst().getDonGia()).isEqualByComparingTo("100000");
    }

    @Test
    void thanhToanNhieuDotCapNhatTrangThaiVaSoTienConLai() {
        hoaDon.ghiNhanThanhToan("TT0001", nhanVien, new BigDecimal("200000"), bayGio);
        assertThat(hoaDon.getTrangThai()).isEqualTo(TrangThaiHoaDon.THANH_TOAN_MOT_PHAN);
        assertThat(hoaDon.tinhSoTienDaThanhToan()).isEqualByComparingTo("200000");
        assertThat(hoaDon.tinhSoTienConLai()).isEqualByComparingTo("300000");

        hoaDon.ghiNhanThanhToan("TT0002", nhanVien, new BigDecimal("300000"), bayGio.plusDays(7));
        assertThat(hoaDon.getTrangThai()).isEqualTo(TrangThaiHoaDon.DA_THANH_TOAN);
        assertThat(hoaDon.tinhSoTienConLai()).isEqualByComparingTo("0");
    }

    @Test
    void khongChoThanhToanVuotSoTienConLai() {
        hoaDon.ghiNhanThanhToan("TT0001", nhanVien, new BigDecimal("400000"), bayGio);
        assertThatThrownBy(() -> hoaDon.ghiNhanThanhToan("TT0002", nhanVien, new BigDecimal("100001"), bayGio))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void khongChoThanhToanSoTienKhongDuong() {
        assertThatThrownBy(() -> hoaDon.ghiNhanThanhToan("TT0001", nhanVien, BigDecimal.ZERO, bayGio))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void huyDuocKhiChuaThanhToan() {
        hoaDon.huy("Lập sai dịch vụ");
        assertThat(hoaDon.getTrangThai()).isEqualTo(TrangThaiHoaDon.DA_HUY);
        assertThat(hoaDon.getLyDoHuy()).isEqualTo("Lập sai dịch vụ");
    }

    @Test
    void khongHuyDuocKhiDaCoThanhToan() {
        hoaDon.ghiNhanThanhToan("TT0001", nhanVien, new BigDecimal("100000"), bayGio);
        assertThatThrownBy(() -> hoaDon.huy("Lý do"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void khongThanhToanDuocHoaDonDaHuy() {
        hoaDon.huy("Lập sai");
        assertThatThrownBy(() -> hoaDon.ghiNhanThanhToan("TT0001", nhanVien, new BigDecimal("100000"), bayGio))
                .isInstanceOf(IllegalStateException.class);
    }
}
