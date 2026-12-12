package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.DatLichForm;
import com.nhom8.nhakhoa.dto.LichHenForm;
import com.nhom8.nhakhoa.entity.LichHen;
import com.nhom8.nhakhoa.entity.LichLamViec;
import com.nhom8.nhakhoa.entity.enums.NguonLichHen;
import com.nhom8.nhakhoa.entity.enums.TrangThaiLichHen;
import com.nhom8.nhakhoa.repository.LichLamViecRepository;
import com.nhom8.nhakhoa.service.LichHenService.CaKhungGio;
import com.nhom8.nhakhoa.service.LichHenService.KhungGio;
import com.nhom8.nhakhoa.service.LichHenService.TieuChi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Lịch hẹn (UC08 - UC13). Dùng bác sĩ TK0006 với một ca sáng 08:00-12:00 ở 45 ngày sau
 * để không đụng dữ liệu mẫu (lịch mẫu của TK0006 chỉ có ca chiều).
 */
@SpringBootTest
@Transactional
class LichHenServiceTest {

    private static final String BAC_SI = "TK0006";
    private static final String NHAN_VIEN = "TK0002";
    private static final LocalDate NGAY = LocalDate.now().plusDays(45);

    @Autowired LichHenService service;
    @Autowired TaiKhoanService taiKhoanService;
    @Autowired LichLamViecRepository lichLamViecRepo;

    @BeforeEach
    void taoCaSang() {
        lichLamViecRepo.save(new LichLamViec("LLV9001", taiKhoanService.lay(BAC_SI), NGAY, LocalTime.of(8, 0), LocalTime.of(12, 0)));
    }

    private static LichHenForm formCoHoSo(String maBenhNhan, String gio) {
        LichHenForm f = new LichHenForm();
        f.setMaBenhNhan(maBenhNhan);
        f.setMaBacSi(BAC_SI);
        f.setNgay(NGAY);
        f.setGio(LocalTime.parse(gio));
        return f;
    }

    private static DatLichForm formTrucTuyen(String hoTen, String sdt, String gio, String maBacSi) {
        DatLichForm f = new DatLichForm();
        f.setHoTen(hoTen);
        f.setSoDienThoai(sdt);
        f.setNgay(NGAY);
        f.setGio(LocalTime.parse(gio));
        f.setMaBacSi(maBacSi);
        return f;
    }

    private CaKhungGio caSang() {
        return service.layKhungGio(BAC_SI, NGAY, null).stream()
                .filter(ca -> ca.batDau().equals(LocalTime.of(8, 0)))
                .findFirst().orElseThrow();
    }

    private KhungGio khung(CaKhungGio ca, String gio) {
        return ca.khungGios().stream().filter(k -> k.gio().equals(LocalTime.parse(gio))).findFirst().orElseThrow();
    }

    @Test
    void khungGioTrongTheoCaVaLichDaDangKy() {
        assertThat(caSang().khungGios()).hasSize(8).allMatch(KhungGio::trong);

        service.taoLichHen(formCoHoSo("BN0001", "09:00"), NHAN_VIEN);

        CaKhungGio ca = caSang();
        assertThat(khung(ca, "09:00").lyDoBan()).isEqualTo("Đã có hẹn");
        assertThat(khung(ca, "08:30").trong()).isTrue();
        assertThat(khung(ca, "09:30").trong()).isTrue();
    }

    @Test
    void taoLichHenChoBenhNhanCoHoSo() {
        LichHen lh = service.taoLichHen(formCoHoSo("BN0002", "08:00"), NHAN_VIEN);

        assertThat(lh.getMaLichHen()).isEqualTo("LH0009");
        assertThat(lh.getTrangThai()).isEqualTo(TrangThaiLichHen.CHO_XAC_NHAN);
        assertThat(lh.getNguon()).isEqualTo(NguonLichHen.TRUC_TIEP);
        assertThat(lh.getSoDienThoaiLienHe()).isEqualTo("0912000002");
        assertThat(lh.getNguoiTao().getMaTaiKhoan()).isEqualTo(NHAN_VIEN);
    }

    @Test
    void tuChoiKhungGioTrungNgoaiCaHoacDaQua() {
        service.taoLichHen(formCoHoSo("BN0001", "09:00"), NHAN_VIEN);

        assertThatThrownBy(() -> service.taoLichHen(formCoHoSo("BN0002", "09:00"), NHAN_VIEN))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("đã có lịch hẹn khác");
        assertThatThrownBy(() -> service.taoLichHen(formCoHoSo("BN0002", "11:45"), NHAN_VIEN))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("không có ca làm việc");
        LichHenForm daQua = formCoHoSo("BN0002", "09:00");
        daQua.setNgay(LocalDate.now().minusDays(1));
        assertThatThrownBy(() -> service.taoLichHen(daQua, NHAN_VIEN))
                .isInstanceOfSatisfying(NghiepVuException.class, ex -> assertThat(ex.getTruong()).isEqualTo("gio"));
    }

    @Test
    void nguoiChuaCoHoSoTuGanTheoSoDienThoai() {
        LichHenForm f = formCoHoSo(null, "10:00");
        f.setCoHoSo(false);
        f.setHoTenLienHe("Tên gõ khác");
        f.setSoDienThoaiLienHe("0912000003");
        LichHen lh = service.taoLichHen(f, NHAN_VIEN);
        assertThat(lh.getBenhNhan().getMaBenhNhan()).isEqualTo("BN0003");

        LichHenForm thieuTen = formCoHoSo(null, "10:30");
        thieuTen.setCoHoSo(false);
        thieuTen.setSoDienThoaiLienHe("0999888777");
        assertThatThrownBy(() -> service.taoLichHen(thieuTen, NHAN_VIEN))
                .isInstanceOfSatisfying(NghiepVuException.class, ex -> assertThat(ex.getTruong()).isEqualTo("hoTenLienHe"));

        assertThatThrownBy(() -> service.taoLichHen(formCoHoSo(null, "10:30"), NHAN_VIEN))
                .isInstanceOfSatisfying(NghiepVuException.class, ex -> assertThat(ex.getTruong()).isEqualTo("maBenhNhan"));
    }

    @Test
    void huyGiaiPhongKhungGioVaKhongHuyHaiLan() {
        LichHen lh = service.taoLichHen(formCoHoSo("BN0001", "09:00"), NHAN_VIEN);
        service.huy(lh.getMaLichHen());

        assertThat(khung(caSang(), "09:00").trong()).isTrue();
        assertThat(service.taoLichHen(formCoHoSo("BN0002", "09:00"), NHAN_VIEN)).isNotNull();
        assertThatThrownBy(() -> service.huy(lh.getMaLichHen())).isInstanceOf(NghiepVuException.class);
    }

    @Test
    void capNhatKiemTraTrungLichTruChinhNo() {
        LichHen a = service.taoLichHen(formCoHoSo("BN0001", "09:00"), NHAN_VIEN);
        service.taoLichHen(formCoHoSo("BN0002", "10:00"), NHAN_VIEN);

        // Giữ nguyên khung giờ của chính nó, chỉ đổi ghi chú
        LichHenForm f = formCoHoSo("BN0001", "09:00");
        f.setGhiChu("Mang phim X-quang cũ");
        assertThat(service.capNhat(a.getMaLichHen(), f).getGhiChu()).isEqualTo("Mang phim X-quang cũ");

        // Dời sang khung 09:30 (giao với chính nó trước đây, nhưng được bỏ qua)
        assertThat(service.capNhat(a.getMaLichHen(), formCoHoSo("BN0001", "09:30")).getNgayGioHen().toLocalTime())
                .isEqualTo(LocalTime.of(9, 30));

        assertThatThrownBy(() -> service.capNhat(a.getMaLichHen(), formCoHoSo("BN0001", "10:00")))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("đã có lịch hẹn khác");

        service.huy(a.getMaLichHen());
        assertThatThrownBy(() -> service.capNhat(a.getMaLichHen(), formCoHoSo("BN0001", "11:00")))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("đã hủy");
    }

    @Test
    void xacNhanYeuCauTrucTuyen() {
        // Chưa chọn bác sĩ thì chưa xác nhận được
        LichHen khongBacSi = service.guiYeuCauTrucTuyen(formTrucTuyen("Khách A", "0977000111", "08:00", null));
        assertThat(khongBacSi.getNguon()).isEqualTo(NguonLichHen.TRUC_TUYEN);
        assertThat(khongBacSi.getNguoiTao()).isNull();
        assertThatThrownBy(() -> service.xacNhan(khongBacSi.getMaLichHen()))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("chưa có bác sĩ");

        // Có bác sĩ, số điện thoại trùng bệnh nhân BN0004 → xác nhận và tự gắn hồ sơ
        LichHen co = service.guiYeuCauTrucTuyen(formTrucTuyen("Mẹ bé Diệp", "0912000004", "09:00", BAC_SI));
        LichHen daXacNhan = service.xacNhan(co.getMaLichHen());
        assertThat(daXacNhan.getTrangThai()).isEqualTo(TrangThaiLichHen.DA_XAC_NHAN);
        assertThat(daXacNhan.getBenhNhan().getMaBenhNhan()).isEqualTo("BN0004");
        assertThatThrownBy(() -> service.xacNhan(co.getMaLichHen())).isInstanceOf(NghiepVuException.class);

        // Yêu cầu trực tuyến trùng giờ với lịch đã có: báo trùng khi xác nhận
        LichHen trung = service.guiYeuCauTrucTuyen(formTrucTuyen("Khách B", "0977000222", "09:00", BAC_SI));
        assertThatThrownBy(() -> service.xacNhan(trung.getMaLichHen()))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("cập nhật hoặc hủy");
    }

    @Test
    void yeuCauTrucTuyenKhongHopLe() {
        assertThatThrownBy(() -> service.guiYeuCauTrucTuyen(formTrucTuyen("A", "0977000111", "08:15", null)))
                .isInstanceOfSatisfying(NghiepVuException.class, ex -> assertThat(ex.getTruong()).isEqualTo("gio"));
        assertThatThrownBy(() -> service.guiYeuCauTrucTuyen(formTrucTuyen("A", "0977000111", "08:00", "TK0002")))
                .isInstanceOfSatisfying(NghiepVuException.class, ex -> assertThat(ex.getTruong()).isEqualTo("maBacSi"));
        DatLichForm xa = formTrucTuyen("A", "0977000111", "08:00", null);
        xa.setNgay(LocalDate.now().plusDays(61));
        assertThatThrownBy(() -> service.guiYeuCauTrucTuyen(xa))
                .isInstanceOfSatisfying(NghiepVuException.class, ex -> assertThat(ex.getTruong()).isEqualTo("ngay"));
    }

    @Test
    void traCuuTheoNhieuTieuChi() {
        PageRequest p = PageRequest.of(0, 50);
        assertThat(service.timKiem(new TieuChi("tran van binh", null, null, null, null), p).getContent())
                .extracting(LichHen::getMaLichHen).containsExactly("LH0004");
        assertThat(service.timKiem(new TieuChi(null, null, TrangThaiLichHen.CHO_XAC_NHAN, null, null), p).getContent())
                .extracting(LichHen::getMaLichHen).contains("LH0003", "LH0004", "LH0005").doesNotContain("LH0006");
        assertThat(service.timKiem(new TieuChi(null, "TK0005", null, null, null), p).getContent())
                .allMatch(lh -> lh.getBacSi().getMaTaiKhoan().equals("TK0005"));
        assertThat(service.timKiem(new TieuChi(null, null, null, LocalDate.now(), null), p).getContent())
                .extracting(LichHen::getMaLichHen).doesNotContain("LH0007");
        assertThat(service.demChoXacNhan()).isEqualTo(3);
    }
}
