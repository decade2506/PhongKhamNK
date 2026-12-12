package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.BenhNhanForm;
import com.nhom8.nhakhoa.dto.HoSoBenhNhan;
import com.nhom8.nhakhoa.entity.BenhNhan;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class BenhNhanServiceTest {

    @Autowired BenhNhanService service;

    private static BenhNhanForm form(String hoTen, String sdt) {
        BenhNhanForm f = new BenhNhanForm();
        f.setHoTen(hoTen);
        f.setSoDienThoai(sdt);
        return f;
    }

    @Test
    void themBenhNhanSinhMaVaChuanHoaTruongRong() {
        BenhNhanForm f = form("  Ngô Thị Hà ", "0987654321");
        f.setGioiTinh("Nữ");
        f.setNgaySinh(LocalDate.of(2000, 1, 1));
        f.setEmail("  ");
        f.setCccd("");

        BenhNhan bn = service.them(f);

        assertThat(bn.getMaBenhNhan()).isEqualTo("BN0009");
        assertThat(bn.getHoTen()).isEqualTo("Ngô Thị Hà");
        assertThat(bn.getEmail()).isNull();
        assertThat(bn.getCccd()).isNull();
        assertThat(bn.getNgayTaoHoSo()).isNotNull();
    }

    @Test
    void trungSoDienThoaiBaoKemBenhNhanDaCo() {
        assertThatThrownBy(() -> service.them(form("Người khác", "0912000001")))
                .isInstanceOfSatisfying(BenhNhanDaTonTaiException.class, ex -> {
                    assertThat(ex.getMaBenhNhan()).isEqualTo("BN0001");
                    assertThat(ex.getHoTen()).isEqualTo("Nguyễn Văn An");
                    assertThat(ex.getTruong()).isEqualTo("soDienThoai");
                });
    }

    @Test
    void trungCccdBiTuChoi() {
        BenhNhanForm f = form("Người khác", "0987000111");
        f.setCccd("046090000001");
        assertThatThrownBy(() -> service.them(f))
                .isInstanceOfSatisfying(NghiepVuException.class, ex -> assertThat(ex.getTruong()).isEqualTo("cccd"));
    }

    @Test
    void capNhatGiuNguyenSoCuaChinhMinhNhungKhongLayCuaNguoiKhac() {
        BenhNhanForm f = BenhNhanForm.tu(service.lay("BN0002"));
        f.setDiaChi("100 Lý Thường Kiệt, TP. Huế");
        assertThat(service.capNhat("BN0002", f).getDiaChi()).isEqualTo("100 Lý Thường Kiệt, TP. Huế");

        f.setSoDienThoai("0912000003");
        assertThatThrownBy(() -> service.capNhat("BN0002", f))
                .isInstanceOfSatisfying(NghiepVuException.class, ex -> {
                    assertThat(ex.getTruong()).isEqualTo("soDienThoai");
                    assertThat(ex).hasMessageContaining("BN0003");
                });
    }

    @Test
    void timKiemKhongPhanBietDauVaTheoNhieuTruong() {
        PageRequest p = PageRequest.of(0, 20);
        Page<BenhNhan> theoTen = service.timKiem("nguyen van", p);
        assertThat(theoTen.getContent()).extracting(BenhNhan::getMaBenhNhan).contains("BN0001");

        assertThat(service.timKiem("0912000005", p).getContent())
                .extracting(BenhNhan::getMaBenhNhan).containsExactly("BN0005");
        assertThat(service.timKiem("046185", p).getContent())
                .extracting(BenhNhan::getMaBenhNhan).containsExactly("BN0002");
        assertThat(service.timKiem("  ", p).getTotalElements()).isEqualTo(8);
    }

    @Test
    void hoSoVaKhongTimThay() {
        HoSoBenhNhan hs = service.hoSo("BN0004");
        assertThat(hs.benhNhan().getNguoiGiamHo()).isEqualTo("Phạm Văn Đức");
        assertThat(hs.lanKhams()).isEmpty();
        assertThat(hs.hoaDons()).isEmpty();

        assertThatThrownBy(() -> service.hoSo("BN9999")).isInstanceOf(KhongTimThayException.class);
    }
}
