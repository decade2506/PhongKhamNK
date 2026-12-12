package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.entity.PhieuKho;
import com.nhom8.nhakhoa.entity.PhieuNhapKho;
import com.nhom8.nhakhoa.entity.PhieuNhapKho.TinhTrangHan;
import com.nhom8.nhakhoa.entity.PhieuXuatKho;
import com.nhom8.nhakhoa.entity.VatTuYTe;
import com.nhom8.nhakhoa.service.KhoService.Lo;
import com.nhom8.nhakhoa.service.KhoService.TonKho;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Phân bổ phiếu xuất vào các lô để biết số lượng còn lại của từng lô (UC34) và tồn khả dụng (UC32). */
class KhoPhanBoLoTest {

    private static final LocalDate HOM_NAY = LocalDate.of(2026, 12, 12);

    private final VatTuYTe vt = new VatTuYTe("VT0001", "Thuốc tê", "Thuốc", "Ống", 10);

    private PhieuNhapKho nhap(String ma, int ngayTruoc, int soLuong, LocalDate han) {
        return new PhieuNhapKho(ma, vt, null, HOM_NAY.minusDays(ngayTruoc), soLuong, han);
    }

    private PhieuXuatKho xuat(String ma, int ngayTruoc, int soLuong, String lyDo) {
        return new PhieuXuatKho(ma, vt, null, HOM_NAY.minusDays(ngayTruoc), soLuong, lyDo);
    }

    private static int conLai(List<Lo> cacLo, String ma) {
        return cacLo.stream().filter(l -> l.phieu().getMaPhieu().equals(ma)).findFirst().orElseThrow().conLai();
    }

    @Test
    void xuatDieuTriLayLoGanHetHanTruoc() {
        List<PhieuKho> phieus = List.of(
                nhap("PN0001", 30, 10, HOM_NAY.plusDays(300)),
                nhap("PN0002", 20, 10, HOM_NAY.plusDays(10)),
                nhap("PN0003", 20, 5, null),
                xuat("PX0001", 5, 12, KhoService.LY_DO_DIEU_TRI));

        List<Lo> cacLo = KhoService.phanBoLo(phieus, HOM_NAY);

        assertThat(conLai(cacLo, "PN0002")).isZero();
        assertThat(conLai(cacLo, "PN0001")).isEqualTo(8);
        assertThat(conLai(cacLo, "PN0003")).isEqualTo(5);   // lô không có hạn dùng sau cùng
        assertThat(cacLo).filteredOn(l -> l.phieu().getMaPhieu().equals("PN0002"))
                .extracting(Lo::tinhTrang).containsExactly(TinhTrangHan.SAP_HET_HAN);
    }

    @Test
    void xuatDieuTriKhongLayLoDaHetHanConThanhLyThiLayLoHetHanTruoc() {
        List<PhieuKho> phieus = List.of(
                nhap("PN0001", 100, 6, HOM_NAY.minusDays(10)),          // hết hạn từ 10 ngày trước
                nhap("PN0002", 50, 10, HOM_NAY.plusDays(200)),
                xuat("PX0001", 3, 4, KhoService.LY_DO_DIEU_TRI),        // sau khi PN0001 hết hạn
                xuat("PX0002", 1, 2, KhoService.LY_DO_THANH_LY + ": hết hạn"));

        List<Lo> cacLo = KhoService.phanBoLo(phieus, HOM_NAY);

        assertThat(conLai(cacLo, "PN0001")).isEqualTo(4);
        assertThat(conLai(cacLo, "PN0002")).isEqualTo(6);
        TonKho ton = new TonKho(vt, cacLo);
        assertThat(vt.getSoLuongTon()).isEqualTo(10);
        assertThat(ton.hetHan()).isEqualTo(4);
        assertThat(ton.khaDung()).isEqualTo(6);
        assertThat(cacLo).filteredOn(Lo::canThanhLy).extracting(l -> l.phieu().getMaPhieu()).containsExactly("PN0001");
    }

    @Test
    void phieuXuatTruocKhiLoVeKhongLayLoDo() {
        List<PhieuKho> phieus = List.of(
                nhap("PN0001", 30, 5, HOM_NAY.plusDays(400)),
                xuat("PX0001", 20, 3, KhoService.LY_DO_DIEU_TRI),
                nhap("PN0002", 10, 5, HOM_NAY.plusDays(100)));

        List<Lo> cacLo = KhoService.phanBoLo(phieus, HOM_NAY);

        assertThat(conLai(cacLo, "PN0001")).isEqualTo(2);
        assertThat(conLai(cacLo, "PN0002")).isEqualTo(5);
    }
}
