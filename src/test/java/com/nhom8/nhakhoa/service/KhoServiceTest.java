package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.PhieuNhapForm;
import com.nhom8.nhakhoa.dto.PhieuXuatForm;
import com.nhom8.nhakhoa.dto.VatTuForm;
import com.nhom8.nhakhoa.entity.PhieuNhapKho;
import com.nhom8.nhakhoa.entity.PhieuXuatKho;
import com.nhom8.nhakhoa.entity.VatTuYTe;
import com.nhom8.nhakhoa.service.KhoService.LocHan;
import com.nhom8.nhakhoa.service.KhoService.Lo;
import com.nhom8.nhakhoa.service.KhoService.MucTon;
import com.nhom8.nhakhoa.service.KhoService.TonKho;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Kho vật tư (UC29 - UC34) trên dữ liệu mẫu V2: VT0002 (6/10) và VT0005 (15/20) dưới mức tối thiểu;
 * lô PN0003 của VT0003 còn 80 ống, hết hạn sau 20 ngày; lô PN0010 của VT0009 (4 bộ) đã hết hạn.
 */
@SpringBootTest
@Transactional
class KhoServiceTest {

    private static final String NHAN_VIEN = "TK0002";

    @Autowired KhoService service;

    private static VatTuForm vatTu(String ten) {
        VatTuForm f = new VatTuForm();
        f.setTenVatTu(ten);
        f.setLoaiVatTu("Vật tư tiêu hao");
        f.setDonViTinh("Hộp");
        f.setMucTonToiThieu(5);
        return f;
    }

    private static PhieuNhapForm nhap(String ma, int soLuong, LocalDate ngay, LocalDate han) {
        PhieuNhapForm f = new PhieuNhapForm();
        f.setMaVatTu(ma);
        f.setSoLuong(soLuong);
        f.setNgayNhap(ngay);
        f.setHanSuDung(han);
        return f;
    }

    private static PhieuXuatForm xuat(String ma, int soLuong, String lyDo, String ghiChu) {
        PhieuXuatForm f = new PhieuXuatForm();
        f.setMaVatTu(ma);
        f.setSoLuong(soLuong);
        f.setLyDo(lyDo);
        f.setGhiChu(ghiChu);
        return f;
    }

    @Test
    void tonKhoVaCanhBaoTuDuLieuMau() {
        TonKho tayTrang = service.chiTiet("VT0009");
        assertThat(tayTrang.vatTu().getSoLuongTon()).isEqualTo(4);
        assertThat(tayTrang.hetHan()).isEqualTo(4);
        assertThat(tayTrang.khaDung()).isZero();

        TonKho thuocTe = service.chiTiet("VT0003");
        assertThat(thuocTe.sapHetHan()).isEqualTo(80);
        assertThat(thuocTe.loConHang()).extracting(l -> l.phieu().getMaPhieu()).containsExactly("PN0003", "PN0004");

        assertThat(service.canhBao()).isEqualTo(new KhoService.CanhBaoKho(0, 2, 1, 1));
        assertThat(service.tonKho(null, null, MucTon.DUOI_MUC)).extracting(t -> t.vatTu().getMaVatTu())
                .containsExactly("VT0005", "VT0002");
        assertThat(service.tonKho("thuoc", "Thuốc", null)).extracting(t -> t.vatTu().getMaVatTu())
                .containsExactlyInAnyOrder("VT0003", "VT0009");
    }

    @Test
    void themVatTuTonBanDauBangKhongVaChanTrungTen() {
        VatTuYTe vt = service.them(vatTu("Ống hút nước bọt"));
        assertThat(vt.getMaVatTu()).isEqualTo("VT0011");
        assertThat(vt.getSoLuongTon()).isZero();

        assertThatThrownBy(() -> service.them(vatTu("găng tay y te")))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("đã tồn tại (VT0001)")
                .extracting("truong").isEqualTo("tenVatTu");
    }

    @Test
    void capNhatVatTuGiuTenCuDuocNhungKhongTrungVatTuKhac() {
        VatTuForm f = vatTu("Găng tay y tế");
        f.setMucTonToiThieu(30);
        VatTuYTe vt = service.capNhat("VT0001", f);
        assertThat(vt.getMucTonToiThieu()).isEqualTo(30);
        assertThat(vt.kiemTraDuoiMucToiThieu()).isTrue();

        assertThatThrownBy(() -> service.capNhat("VT0001", vatTu("Khẩu trang y tế"))).hasMessageContaining("VT0002");
    }

    @Test
    void nhapKhoCongTonVaKiemTraNgay() {
        LocalDate homNay = LocalDate.now();
        PhieuNhapKho pn = service.nhapKho(nhap("VT0002", 20, homNay, homNay.plusDays(365)), NHAN_VIEN);
        assertThat(pn.getMaPhieu()).isEqualTo("PN0012");
        assertThat(service.lay("VT0002").getSoLuongTon()).isEqualTo(26);
        assertThat(service.chiTiet("VT0002").mucTon()).isEqualTo(MucTon.DU);

        assertThatThrownBy(() -> service.nhapKho(nhap("VT0002", 1, homNay.plusDays(1), null), NHAN_VIEN))
                .hasMessageContaining("sau hôm nay");
        assertThatThrownBy(() -> service.nhapKho(nhap("VT0002", 1, homNay.minusDays(5), homNay.minusDays(6)), NHAN_VIEN))
                .hasMessageContaining("phải sau ngày nhập");
        assertThatThrownBy(() -> service.nhapKho(nhap("VT0002", 1, homNay.minusDays(5), homNay.minusDays(1)), NHAN_VIEN))
                .hasMessageContaining("đã hết hạn");
    }

    @Test
    void xuatKhoTruTonVaGhiLyDo() {
        PhieuXuatKho px = service.xuatKho(xuat("VT0001", 5, KhoService.LY_DO_DIEU_TRI, "ca nhổ răng"), NHAN_VIEN);
        assertThat(px.getMaPhieu()).isEqualTo("PX0005");
        assertThat(px.getLyDoXuat()).isEqualTo("Dùng cho điều trị: ca nhổ răng");
        assertThat(px.getNgayLap()).isEqualTo(LocalDate.now());
        assertThat(service.lay("VT0001").getSoLuongTon()).isEqualTo(20);
    }

    @Test
    void chanXuatVuotTonKhaDung() {
        assertThatThrownBy(() -> service.xuatKho(xuat("VT0001", 26, KhoService.LY_DO_DIEU_TRI, null), NHAN_VIEN))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("chỉ còn 25")
                .extracting("truong").isEqualTo("soLuong");
        // Lô đã hết hạn không được xuất cho điều trị
        assertThatThrownBy(() -> service.xuatKho(xuat("VT0009", 1, KhoService.LY_DO_DIEU_TRI, null), NHAN_VIEN))
                .hasMessageContaining("chỉ còn 0").hasMessageContaining("thanh lý");
        assertThatThrownBy(() -> service.xuatKho(xuat("VT0009", 5, KhoService.LY_DO_THANH_LY, null), NHAN_VIEN))
                .hasMessageContaining("chỉ còn 4");
        assertThat(service.lay("VT0009").getSoLuongTon()).isEqualTo(4);
    }

    @Test
    void thanhLyLoHetHanThiHetCanhBaoThanhLy() {
        service.xuatKho(xuat("VT0009", 4, KhoService.LY_DO_THANH_LY, "lô PN0010 hết hạn"), NHAN_VIEN);

        assertThat(service.hanSuDung(LocHan.CAN_THANH_LY)).isEmpty();
        assertThat(service.hanSuDung(LocHan.DA_HET_HAN)).extracting(Lo::conLai).containsExactly(0);
        assertThat(service.canhBao()).isEqualTo(new KhoService.CanhBaoKho(1, 2, 1, 0));
    }

    @Test
    void lyDoXuatBatBuoc() {
        assertThatThrownBy(() -> service.xuatKho(xuat("VT0001", 1, "Bán", null), NHAN_VIEN)).hasMessageContaining("lý do");
        assertThatThrownBy(() -> service.xuatKho(xuat("VT0001", 1, KhoService.LY_DO_KHAC, " "), NHAN_VIEN))
                .hasMessageContaining("ghi rõ");
    }

    @Test
    void locHanSuDung() {
        assertThat(service.hanSuDung(LocHan.CAN_THANH_LY)).extracting(l -> l.phieu().getMaPhieu()).containsExactly("PN0010");
        assertThat(service.hanSuDung(LocHan.SAP_HET_HAN)).extracting(l -> l.phieu().getMaPhieu()).containsExactly("PN0003");
        assertThat(service.hanSuDung(null)).extracting(l -> l.phieu().getMaPhieu())
                .startsWith("PN0010", "PN0003")
                .doesNotContain("PN0006", "PN0009");   // lô không có hạn sử dụng
    }
}
