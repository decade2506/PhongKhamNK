package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.entity.ChiTietHoaDon;
import com.nhom8.nhakhoa.entity.DichVuThucHien;
import com.nhom8.nhakhoa.entity.HoaDon;
import com.nhom8.nhakhoa.entity.ThanhToan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiHoaDon;
import com.nhom8.nhakhoa.service.HoaDonService.TieuChi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Hóa đơn và thanh toán (UC23 - UC28). Dữ liệu mẫu V5: HD0001 (BN0005, 300.000, đã thanh toán), HD0002 (BN0002,
 * 1.600.000, đã trả 1.000.000), HD0003 (BN0002, đã hủy) nên DVTH0003 (bọc sứ 3.000.000) của BN0002 vẫn chờ lập.
 */
@SpringBootTest
@Transactional
class HoaDonServiceTest {

    private static final String NHAN_VIEN = "TK0002";

    @Autowired HoaDonService service;
    @Autowired DichVuService dichVuService;

    private static final PageRequest TRANG = PageRequest.of(0, 20, Sort.by(Sort.Order.desc("ngayLap")));

    private static List<String> ma(List<HoaDon> ds) {
        return ds.stream().map(HoaDon::getMaHoaDon).toList();
    }

    @Test
    void dichVuCuaHoaDonDaHuyDuocLapLai() {
        assertThat(service.dichVuChuaLap("BN0002")).extracting(DichVuThucHien::getMaDichVuThucHien).containsExactly("DVTH0003");
        assertThat(service.dichVuChuaLap("BN0005")).isEmpty();
        assertThat(service.benhNhanChoLap()).singleElement().satisfies(c -> {
            assertThat(c.benhNhan().getMaBenhNhan()).isEqualTo("BN0002");
            assertThat(c.soDichVu()).isEqualTo(1);
            assertThat(c.tamTinh()).isEqualByComparingTo("3000000");
        });
    }

    @Test
    void lapHoaDonLayGiaTaiThoiDiemLap() {
        HoaDon hd = service.lapHoaDon("BN0002", List.of("DVTH0003"), NHAN_VIEN);

        assertThat(hd.getMaHoaDon()).isEqualTo("HD0004");
        assertThat(hd.getTrangThai()).isEqualTo(TrangThaiHoaDon.CHUA_THANH_TOAN);
        assertThat(hd.getTongTien()).isEqualByComparingTo("3000000");
        assertThat(hd.getNgayLap()).isAfter(LocalDateTime.now().minusMinutes(1));
        assertThat(service.dichVuChuaLap("BN0002")).isEmpty();

        // Đổi giá sau khi lập không ảnh hưởng hóa đơn đã lập
        dichVuService.lay("DV0010").setGia(new BigDecimal("3500000"));
        HoaDon sau = service.chiTiet("HD0004");
        assertThat(sau.getChiTiets()).extracting(ChiTietHoaDon::getDonGia).containsExactly(new BigDecimal("3000000.00"));
        assertThat(sau.getTongTien()).isEqualByComparingTo("3000000");
    }

    @Test
    void khongLapKhiKhongChonHoacDichVuDaLapHoacCuaNguoiKhac() {
        assertThatThrownBy(() -> service.lapHoaDon("BN0002", List.of(), NHAN_VIEN))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("ít nhất một dịch vụ");
        assertThatThrownBy(() -> service.lapHoaDon("BN0002", List.of("DVTH0001"), NHAN_VIEN))
                .hasMessageContaining("DVTH0001 đã được lập hóa đơn");
        assertThatThrownBy(() -> service.lapHoaDon("BN0002", List.of("DVTH0003", "DVTH0004"), NHAN_VIEN))
                .hasMessageContaining("DVTH0004");
    }

    @Test
    void thanhToanNhieuDotTuCapNhatTrangThai() {
        ThanhToan dot2 = service.ghiNhanThanhToan("HD0002", new BigDecimal("400000"), NHAN_VIEN);
        assertThat(dot2.getMaThanhToan()).isEqualTo("TT0003");
        assertThat(dot2.getThoiGianThanhToan()).isAfter(LocalDateTime.now().minusMinutes(1));
        assertThat(service.chiTiet("HD0002").getTrangThai()).isEqualTo(TrangThaiHoaDon.THANH_TOAN_MOT_PHAN);

        ThanhToan dot3 = service.ghiNhanThanhToan("HD0002", new BigDecimal("200000"), NHAN_VIEN);
        assertThat(dot3.getMaThanhToan()).isEqualTo("TT0004");
        HoaDon hd = service.chiTiet("HD0002");
        assertThat(hd.getTrangThai()).isEqualTo(TrangThaiHoaDon.DA_THANH_TOAN);
        assertThat(hd.tinhSoTienConLai()).isEqualByComparingTo("0");
        assertThat(hd.getThanhToans()).hasSize(3);
    }

    @Test
    void chanTraVuotDaTraDuVaHoaDonDaHuy() {
        assertThatThrownBy(() -> service.ghiNhanThanhToan("HD0002", new BigDecimal("600001"), NHAN_VIEN))
                .isInstanceOf(NghiepVuException.class)
                .hasMessageContaining("vượt quá").hasMessageContaining("600.000")
                .extracting("truong").isEqualTo("soTien");
        assertThatThrownBy(() -> service.ghiNhanThanhToan("HD0001", new BigDecimal("1000"), NHAN_VIEN))
                .hasMessageContaining("thanh toán đủ");
        assertThatThrownBy(() -> service.ghiNhanThanhToan("HD0003", new BigDecimal("1000"), NHAN_VIEN))
                .hasMessageContaining("đã hủy");
    }

    @Test
    void huyHoaDonChuaThanhToanThiDichVuDuocLapLai() {
        HoaDon hd = service.lapHoaDon("BN0002", List.of("DVTH0003"), NHAN_VIEN);

        assertThatThrownBy(() -> service.huy(hd.getMaHoaDon(), " ")).hasMessageContaining("lý do");
        service.huy(hd.getMaHoaDon(), "Chọn nhầm dịch vụ");

        HoaDon daHuy = service.chiTiet(hd.getMaHoaDon());
        assertThat(daHuy.getTrangThai()).isEqualTo(TrangThaiHoaDon.DA_HUY);
        assertThat(daHuy.getLyDoHuy()).isEqualTo("Chọn nhầm dịch vụ");
        assertThat(service.dichVuChuaLap("BN0002")).extracting(DichVuThucHien::getMaDichVuThucHien).containsExactly("DVTH0003");
    }

    @Test
    void khongHuyHoaDonDaCoThanhToanHoacDaHuy() {
        assertThatThrownBy(() -> service.huy("HD0002", "Lập sai")).hasMessageContaining("không thể hủy");
        assertThatThrownBy(() -> service.huy("HD0003", "Lập sai")).hasMessageContaining("đã bị hủy");
        assertThat(service.chiTiet("HD0002").getTrangThai()).isEqualTo(TrangThaiHoaDon.THANH_TOAN_MOT_PHAN);
    }

    @Test
    void traCuuTheoTuKhoaTrangThaiVaKhoangNgay() {
        assertThat(ma(service.timKiem(new TieuChi("bich", null, null, null), TRANG).getContent()))
                .containsExactly("HD0003", "HD0002");
        assertThat(ma(service.timKiem(new TieuChi(null, TrangThaiHoaDon.DA_HUY, null, null), TRANG).getContent()))
                .containsExactly("HD0003");
        LocalDate bonNgayTruoc = LocalDate.now().minusDays(4);
        assertThat(ma(service.timKiem(new TieuChi(null, null, bonNgayTruoc, LocalDate.now()), TRANG).getContent()))
                .containsExactly("HD0003", "HD0001");
        assertThat(ma(service.timKiem(new TieuChi("HD0001", null, null, LocalDate.now().minusDays(5)), TRANG).getContent()))
                .isEmpty();
    }

    @Test
    void doiChieuTongHoaDonVoiDaThanhToanBoQuaHoaDonHuy() {
        HoaDonService.DoiChieu tatCa = service.doiChieu(new TieuChi(null, null, null, null));
        assertThat(tatCa.tongTien()).isEqualByComparingTo("1900000");
        assertThat(tatCa.daThanhToan()).isEqualByComparingTo("1300000");
        assertThat(tatCa.conPhaiThu()).isEqualByComparingTo("600000");

        HoaDonService.DoiChieu bich = service.doiChieu(new TieuChi("BN0002", null, null, null));
        assertThat(bich.tongTien()).isEqualByComparingTo("1600000");
        assertThat(bich.conPhaiThu()).isEqualByComparingTo("600000");
    }
}
