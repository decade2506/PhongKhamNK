package com.nhom8.nhakhoa.entity;

import com.nhom8.nhakhoa.entity.PhieuNhapKho.TinhTrangHan;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KhoVatTuTest {

    private final TaiKhoan nhanVien = new TaiKhoan("TK0002", "nv", "x", "Nhân viên", VaiTro.NHAN_VIEN);
    private final LocalDate homNay = LocalDate.of(2026, 12, 12);

    private VatTuYTe vatTu() {
        return new VatTuYTe("VT0001", "Găng tay", "Vật tư tiêu hao", "Hộp", 10);
    }

    @Test
    void nhapKhoTangTonVaXuatKhoGiamTon() {
        VatTuYTe vt = vatTu();
        new PhieuNhapKho("PN0001", vt, nhanVien, homNay, 30, homNay.plusYears(1));
        new PhieuXuatKho("PX0001", vt, nhanVien, homNay, 12, "Dùng cho điều trị");
        assertThat(vt.getSoLuongTon()).isEqualTo(18);
        assertThat(vt.kiemTraDuoiMucToiThieu()).isFalse();
    }

    @Test
    void khongChoXuatVuotTonKho() {
        VatTuYTe vt = vatTu();
        new PhieuNhapKho("PN0001", vt, nhanVien, homNay, 5, null);
        assertThatThrownBy(() -> new PhieuXuatKho("PX0001", vt, nhanVien, homNay, 6, "Dùng cho điều trị"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(vt.getSoLuongTon()).isEqualTo(5);
    }

    @Test
    void phieuXuatBatBuocCoLyDo() {
        VatTuYTe vt = vatTu();
        new PhieuNhapKho("PN0001", vt, nhanVien, homNay, 5, null);
        assertThatThrownBy(() -> new PhieuXuatKho("PX0001", vt, nhanVien, homNay, 1, " "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void canhBaoKhiDuoiMucToiThieu() {
        VatTuYTe vt = vatTu();
        new PhieuNhapKho("PN0001", vt, nhanVien, homNay, 9, null);
        assertThat(vt.kiemTraDuoiMucToiThieu()).isTrue();
    }

    @Test
    void tinhTrangHanSuDungCuaLo() {
        VatTuYTe vt = vatTu();
        assertThat(new PhieuNhapKho("PN1", vt, nhanVien, homNay, 1, homNay.minusDays(1)).kiemTraHanSuDung(homNay))
                .isEqualTo(TinhTrangHan.DA_HET_HAN);
        assertThat(new PhieuNhapKho("PN2", vt, nhanVien, homNay, 1, homNay.plusDays(30)).kiemTraHanSuDung(homNay))
                .isEqualTo(TinhTrangHan.SAP_HET_HAN);
        assertThat(new PhieuNhapKho("PN3", vt, nhanVien, homNay, 1, homNay.plusDays(31)).kiemTraHanSuDung(homNay))
                .isEqualTo(TinhTrangHan.CON_HAN);
        assertThat(new PhieuNhapKho("PN4", vt, nhanVien, homNay, 1, null).kiemTraHanSuDung(homNay))
                .isEqualTo(TinhTrangHan.KHONG_CO_HAN);
    }
}
