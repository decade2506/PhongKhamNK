package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.entity.HoaDon;
import com.nhom8.nhakhoa.entity.KeHoachDieuTri;
import com.nhom8.nhakhoa.entity.LanKham;
import com.nhom8.nhakhoa.entity.LichHen;
import com.nhom8.nhakhoa.entity.enums.NguonLichHen;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import com.nhom8.nhakhoa.repository.BenhNhanRepository;
import com.nhom8.nhakhoa.repository.LichHenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/** Số liệu trang chủ theo vai trò, trên dữ liệu mẫu V2 - V5 cộng một lịch hẹn hôm nay tạo trong test. */
@SpringBootTest
@Transactional
class TongQuanServiceTest {

    @Autowired TongQuanService service;
    @Autowired LichHenRepository lichHenRepo;
    @Autowired BenhNhanRepository benhNhanRepo;
    @Autowired TaiKhoanService taiKhoanService;

    @BeforeEach
    void lichHenHomNay() {
        LichHen lh = new LichHen("LH0901", NguonLichHen.TRUC_TIEP, LocalDate.now().atTime(23, 30), "0912000005");
        lh.setBacSi(taiKhoanService.lay("TK0004"));
        lh.setBenhNhan(benhNhanRepo.findById("BN0005").orElseThrow());
        lh.setLyDoKham("Tái khám nướu");
        lh.xacNhan();
        lichHenRepo.save(lh);
    }

    @Test
    void nhanVien() {
        TongQuanService.NhanVien nv = service.nhanVien();

        assertThat(nv.lichHomNay()).extracting(LichHen::getMaLichHen).contains("LH0901");
        assertThat(nv.soDaXacNhanHomNay()).isGreaterThanOrEqualTo(1);
        assertThat(nv.soChoXacNhan()).isEqualTo(3);
        assertThat(nv.choXacNhan()).hasSize(3);
        assertThat(nv.soHoaDonConNo()).isEqualTo(1);
        assertThat(nv.tongConNo()).isEqualByComparingTo("600000");
        assertThat(nv.hoaDonConNo()).extracting(HoaDon::getMaHoaDon).containsExactly("HD0002");
        assertThat(nv.soBenhNhanChoLapHoaDon()).isEqualTo(1);
        assertThat(nv.kho().tong()).isEqualTo(4);
    }

    @Test
    void bacSi() {
        TongQuanService.BacSi bs = service.bacSi("TK0004");

        assertThat(bs.benhNhanHomNay()).extracting(d -> d.lichHen().getMaLichHen()).containsExactly("LH0901");
        assertThat(bs.soDaKham()).isZero();
        assertThat(bs.soKeHoachDangDieuTri()).isEqualTo(1);
        assertThat(bs.keHoachDangDieuTri()).extracting(KeHoachDieuTri::getMaKeHoach).containsExactly("KH0001");
        assertThat(bs.ganDay()).extracting(LanKham::getMaLanKham).containsExactly("LK0002", "LK0001");

        assertThat(service.bacSi("TK0005").keHoachDangDieuTri()).isEmpty();
    }

    @Test
    void quanTri() {
        TongQuanService.QuanTri qt = service.quanTri();

        assertThat(qt.theoVaiTro()).containsEntry(VaiTro.QUAN_TRI, 1L).containsEntry(VaiTro.NHAN_VIEN, 3L).containsEntry(VaiTro.BAC_SI, 3L);
        assertThat(qt.biKhoa()).isEqualTo(1);
        assertThat(qt.dangHoatDong()).isEqualTo(6);
    }
}
