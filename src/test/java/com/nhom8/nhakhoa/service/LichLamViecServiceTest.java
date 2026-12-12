package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.LichLamViecForm;
import com.nhom8.nhakhoa.entity.LichLamViec;
import com.nhom8.nhakhoa.service.LichLamViecService.KetQuaTaoCa;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Dùng các ngày sau 60 ngày tới để không đụng lịch mẫu 30 ngày trong V2__seed.sql. */
@SpringBootTest
@Transactional
class LichLamViecServiceTest {

    private static final String BAC_SI = "TK0004";

    @Autowired LichLamViecService service;
    @Autowired JdbcTemplate jdbc;

    private final LocalDate thuHai = LocalDate.now().plusDays(60).with(DayOfWeek.MONDAY);

    private LichLamViecForm form(LocalDate tu, LocalDate den, String bd, String kt, EnumSet<DayOfWeek> thu) {
        LichLamViecForm f = new LichLamViecForm();
        f.setMaBacSi(BAC_SI);
        f.setTuNgay(tu);
        f.setDenNgay(den);
        f.setGioBatDau(LocalTime.parse(bd));
        f.setGioKetThuc(LocalTime.parse(kt));
        f.setCacThu(thu);
        return f;
    }

    @Test
    void taoHangLoatTheoCacThuDaChonVaBoQuaNgayTrung() {
        var thu = EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY);
        KetQuaTaoCa kq = service.taoHangLoat(form(thuHai, thuHai.plusDays(13), "08:00", "12:00", thu));
        assertThat(kq).isEqualTo(new KetQuaTaoCa(6, 0));

        // Chạy lại với ca giao nhau (10:00-14:00) thì bỏ qua cả 6 ngày
        KetQuaTaoCa lan2 = service.taoHangLoat(form(thuHai, thuHai.plusDays(13), "10:00", "14:00", thu));
        assertThat(lan2).isEqualTo(new KetQuaTaoCa(0, 6));

        // Ca chiều không giao với ca sáng thì tạo được
        KetQuaTaoCa chieu = service.taoHangLoat(form(thuHai, thuHai, "13:30", "17:30", thu));
        assertThat(chieu).isEqualTo(new KetQuaTaoCa(1, 0));

        // Mã ca theo mục 3.5.3.2: VARCHAR(10) có tiền tố, không trùng nhau
        List<String> cacMa = service.trongKhoang(BAC_SI, thuHai, thuHai.plusDays(13)).stream()
                .map(LichLamViec::getMaLLV).toList();
        assertThat(cacMa).hasSize(7).doesNotHaveDuplicates().allMatch(ma -> ma.matches("LLV\\d{4,7}"));
    }

    @Test
    void gioKetThucPhaiSauGioBatDau() {
        assertThatThrownBy(() -> service.taoHangLoat(form(thuHai, thuHai, "12:00", "08:00", EnumSet.allOf(DayOfWeek.class))))
                .hasFieldOrPropertyWithValue("truong", "gioKetThuc");
    }

    @Test
    void khongTaoQuaSoNgayToiDa() {
        assertThatThrownBy(() -> service.taoHangLoat(
                form(thuHai, thuHai.plusDays(LichLamViecService.SO_NGAY_TOI_DA), "08:00", "12:00", EnumSet.allOf(DayOfWeek.class))))
                .hasFieldOrPropertyWithValue("truong", "denNgay");
    }

    @Test
    void chiTaoCaChoBacSi() {
        LichLamViecForm f = form(thuHai, thuHai, "08:00", "12:00", EnumSet.allOf(DayOfWeek.class));
        f.setMaBacSi("TK0002");
        assertThatThrownBy(() -> service.taoHangLoat(f)).hasFieldOrPropertyWithValue("truong", "maBacSi");
    }

    @Test
    void khongXoaCaDaCoLichHen() {
        service.taoHangLoat(form(thuHai, thuHai, "08:00", "12:00", EnumSet.allOf(DayOfWeek.class)));
        LichLamViec ca = service.trongKhoang(BAC_SI, thuHai, thuHai).getFirst();

        jdbc.update("""
                INSERT INTO LichHen (MaLichHen, MaBacSi, NgayGioHen, Nguon, SoDienThoaiLienHe, TrangThai)
                VALUES ('LH9999', ?, ?, 'Trực tiếp', '0912000001', 'Đã xác nhận')""", BAC_SI, thuHai.atTime(9, 0));
        assertThatThrownBy(() -> service.xoa(ca.getMaLLV())).isInstanceOf(NghiepVuException.class);

        // Lịch hẹn đã hủy thì không chặn việc xóa ca
        jdbc.update("UPDATE LichHen SET TrangThai = 'Đã hủy' WHERE MaLichHen = 'LH9999'");
        service.xoa(ca.getMaLLV());
        assertThat(service.trongKhoang(BAC_SI, thuHai, thuHai)).isEmpty();
    }

    @Test
    void lichTrongKhoangCuaMoiBacSi() {
        List<LichLamViec> homNay = service.trongKhoang(null, LocalDate.now(), LocalDate.now().plusDays(6));
        assertThat(homNay).isNotEmpty().allMatch(ca -> ca.getBacSi().laBacSi());
    }
}
