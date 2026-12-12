package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.DichVuForm;
import com.nhom8.nhakhoa.entity.DichVu;
import com.nhom8.nhakhoa.entity.enums.TrangThaiDichVu;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class DichVuServiceTest {

    @Autowired DichVuService service;

    private static DichVuForm form(String ten, long gia) {
        DichVuForm f = new DichVuForm();
        f.setTenDichVu(ten);
        f.setGia(BigDecimal.valueOf(gia));
        return f;
    }

    @Test
    void themDichVuDangHoatDong() {
        DichVuForm f = form("  Máng chống nghiến  ", 1_200_000);
        f.setMoTa(" ");
        DichVu dv = service.them(f);

        assertThat(dv.getMaDichVu()).isEqualTo("DV0014");
        assertThat(dv.getTenDichVu()).isEqualTo("Máng chống nghiến");
        assertThat(dv.getMoTa()).isNull();
        assertThat(dv.getTrangThai()).isEqualTo(TrangThaiDichVu.DANG_HOAT_DONG);
    }

    @Test
    void trungTenKhongPhanBietHoaThuongVaDau() {
        assertThatThrownBy(() -> service.them(form("cạo vôi răng", 1)))
                .isInstanceOfSatisfying(NghiepVuException.class, ex -> {
                    assertThat(ex.getTruong()).isEqualTo("tenDichVu");
                    assertThat(ex).hasMessageContaining("DV0004");
                });
        assertThatThrownBy(() -> service.them(form("Cao voi rang", 1))).isInstanceOf(NghiepVuException.class);
    }

    @Test
    void capNhatGiaVaTenNhungKhongTrungDichVuKhac() {
        DichVuForm f = DichVuForm.tu(service.lay("DV0004"));
        assertThat(f.getGia()).isEqualByComparingTo("300000");
        f.setGia(BigDecimal.valueOf(350_000));
        DichVu dv = service.capNhat("DV0004", f);
        assertThat(dv.getGia()).isEqualByComparingTo("350000");

        f.setTenDichVu("Nhổ răng khôn");
        assertThatThrownBy(() -> service.capNhat("DV0004", f))
                .isInstanceOfSatisfying(NghiepVuException.class, ex -> assertThat(ex.getTruong()).isEqualTo("tenDichVu"));
    }

    @Test
    void ngungVaKichHoat() {
        service.ngung("DV0009");
        assertThat(service.dangHoatDong()).extracting(DichVu::getMaDichVu).doesNotContain("DV0009", "DV0013");
        assertThatThrownBy(() -> service.ngung("DV0009")).isInstanceOf(NghiepVuException.class);

        service.kichHoat("DV0013");
        assertThat(service.dangHoatDong()).extracting(DichVu::getMaDichVu).contains("DV0013");
        assertThatThrownBy(() -> service.kichHoat("DV0013")).isInstanceOf(NghiepVuException.class);
    }

    @Test
    void timKiemTheoTuKhoaVaTrangThai() {
        PageRequest p = PageRequest.of(0, 50);
        assertThat(service.timKiem("rang su", null, p).getContent())
                .extracting(DichVu::getMaDichVu).containsExactly("DV0010");
        assertThat(service.timKiem(null, TrangThaiDichVu.NGUNG, p).getContent())
                .extracting(DichVu::getMaDichVu).containsExactly("DV0013");
        assertThat(service.dem(TrangThaiDichVu.DANG_HOAT_DONG)).isEqualTo(12);
        assertThatThrownBy(() -> service.lay("DV9999")).isInstanceOf(KhongTimThayException.class);
    }
}
