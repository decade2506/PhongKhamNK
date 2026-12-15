package com.nhom8.nhakhoa.entity;

import com.nhom8.nhakhoa.entity.enums.TrangThaiGiaiDoan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiKeHoach;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DieuTriTest {

    private final TaiKhoan bacSi = new TaiKhoan("TK0004", "bs", "x", "Bác sĩ", VaiTro.BAC_SI);
    private final BenhNhan benhNhan = new BenhNhan("BN0001", "Nguyễn Văn An", "0912000001");
    private final LocalDate homNay = LocalDate.of(2026, 12, 12);

    @Test
    void chiPhiDuKienVaTienDoKeHoach() {
        KeHoachDieuTri kh = new KeHoachDieuTri("KH0001", benhNhan, bacSi, homNay.atTime(9, 30));
        GiaiDoanDieuTri gd1 = kh.themGiaiDoan("GD0001", "Điều trị tủy", homNay);
        GiaiDoanDieuTri gd2 = kh.themGiaiDoan("GD0002", "Bọc sứ", homNay.plusWeeks(2));
        gd1.themDichVu(new DichVu("DV0008", "Điều trị tủy", new BigDecimal("1500000")));
        gd2.themDichVu(new DichVu("DV0010", "Bọc răng sứ", new BigDecimal("3000000")));

        assertThat(gd2.getThuTu()).isEqualTo(2);
        assertThat(kh.tinhChiPhiDuKien()).isEqualByComparingTo("4500000");
        assertThat(kh.layTienDo()).isZero();

        gd1.capNhatTrangThai(TrangThaiGiaiDoan.HOAN_THANH);
        assertThat(kh.layTienDo()).isEqualTo(50);
        assertThat(kh.getTrangThai()).isEqualTo(TrangThaiKeHoach.DANG_DIEU_TRI);

        gd2.capNhatTrangThai(TrangThaiGiaiDoan.HOAN_THANH);
        assertThat(kh.layTienDo()).isEqualTo(100);
        assertThat(kh.getTrangThai()).isEqualTo(TrangThaiKeHoach.HOAN_THANH);
    }

    @Test
    void khongDuaDichVuDaNgungVaoKeHoach() {
        KeHoachDieuTri kh = new KeHoachDieuTri("KH0001", benhNhan, bacSi, homNay.atTime(9, 30));
        GiaiDoanDieuTri gd = kh.themGiaiDoan("GD0001", "Trám", homNay);
        DichVu amalgam = new DichVu("DV0013", "Trám Amalgam", new BigDecimal("200000"));
        amalgam.ngung();
        assertThatThrownBy(() -> gd.themDichVu(amalgam)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void ghiNhanTinhTrangRangCapNhatNeuDaCo() {
        LanKham lk = new LanKham("LK0001", benhNhan, bacSi, homNay.atTime(9, 0));
        lk.ghiNhanTinhTrangRang(36, "Sâu", null);
        lk.ghiNhanTinhTrangRang(36, "Đã trám", "Trám Composite");
        lk.ghiNhanTinhTrangRang(11, "Bình thường", null);
        assertThat(lk.getTinhTrangRangs()).hasSize(2);
        assertThat(lk.getTinhTrangRangs().getFirst().getTinhTrang()).isEqualTo("Đã trám");
    }

    @Test
    void soRangPhaiHopLeTheoFdi() {
        LanKham lk = new LanKham("LK0001", benhNhan, bacSi, homNay.atTime(9, 0));
        assertThatThrownBy(() -> lk.ghiNhanTinhTrangRang(19, "Sâu", null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> lk.ghiNhanTinhTrangRang(50, "Sâu", null)).isInstanceOf(IllegalArgumentException.class);
        assertThat(TinhTrangRang.laSoRangHopLe(48)).isTrue();
    }

    @Test
    void kiemTraTrongCaLamViec() {
        LichLamViec ca = new LichLamViec("LLV0001", bacSi, homNay, LocalTime.of(8, 0), LocalTime.of(12, 0));
        assertThat(ca.kiemTraTrongCa(homNay.atTime(8, 0), 30)).isTrue();
        assertThat(ca.kiemTraTrongCa(homNay.atTime(11, 30), 30)).isTrue();
        assertThat(ca.kiemTraTrongCa(homNay.atTime(11, 45), 30)).isFalse();
        assertThat(ca.kiemTraTrongCa(homNay.atTime(7, 30), 30)).isFalse();
        assertThat(ca.kiemTraTrongCa(LocalDateTime.of(homNay.plusDays(1), LocalTime.of(9, 0)), 30)).isFalse();
    }
}
