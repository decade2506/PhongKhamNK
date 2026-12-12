package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.DichVuChanDoanForm;
import com.nhom8.nhakhoa.dto.LanKhamForm;
import com.nhom8.nhakhoa.entity.DichVuThucHien;
import com.nhom8.nhakhoa.entity.LanKham;
import com.nhom8.nhakhoa.entity.LichHen;
import com.nhom8.nhakhoa.entity.TinhTrangRang;
import com.nhom8.nhakhoa.entity.enums.NguonLichHen;
import com.nhom8.nhakhoa.repository.BenhNhanRepository;
import com.nhom8.nhakhoa.repository.LichHenRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Khám bệnh (UC14, UC15, UC17 dịch vụ chẩn đoán). Bác sĩ TK0004 khám, TK0005 là bác sĩ khác, TK0002 là nhân viên. */
@SpringBootTest
@Transactional
class KhamServiceTest {

    private static final String BAC_SI = "TK0004";

    @Autowired KhamService service;
    @Autowired LichHenRepository lichHenRepo;
    @Autowired BenhNhanRepository benhNhanRepo;
    @Autowired TaiKhoanService taiKhoanService;

    /** Lịch hẹn hôm nay của BAC_SI cho bệnh nhân (null = chưa có hồ sơ), đã xác nhận nếu xacNhan. */
    private LichHen lichHomNay(String ma, String maBenhNhan, boolean xacNhan) {
        LichHen lh = new LichHen(ma, NguonLichHen.TRUC_TIEP, LocalDate.now().atTime(10, 0), "0912000001");
        lh.setBacSi(taiKhoanService.lay(BAC_SI));
        lh.setHoTenLienHe("Người hẹn");
        lh.setLyDoKham("Đau răng hàm trên");
        if (maBenhNhan != null) {
            lh.setBenhNhan(benhNhanRepo.findById(maBenhNhan).orElseThrow());
        }
        if (xacNhan) {
            lh.xacNhan();
        }
        return lichHenRepo.save(lh);
    }

    private static LanKhamForm formBanDau(String lyDo) {
        LanKhamForm f = new LanKhamForm();
        f.setLyDoKham(lyDo);
        f.setTrieuChung("Ê buốt khi uống lạnh");
        return f;
    }

    private static LanKhamForm formRang(List<Integer> so, List<String> tt, List<String> gc) {
        LanKhamForm f = formBanDau("Khám");
        f.setSoRang(so);
        f.setTinhTrang(tt);
        f.setGhiChuRang(gc);
        f.setChanDoan("Sâu ngà răng 16");
        return f;
    }

    @Test
    void batDauKhamTheoLichHenHomNay() {
        lichHomNay("LH0901", "BN0001", true);
        assertThat(service.homNay(BAC_SI)).anyMatch(d -> d.lichHen().getMaLichHen().equals("LH0901") && !d.daKham());

        LanKham lk = service.batDauKham("LH0901", null, formBanDau("Đau răng hàm trên"), BAC_SI);
        assertThat(lk.getMaLanKham()).isEqualTo("LK0001");
        assertThat(lk.getBenhNhan().getMaBenhNhan()).isEqualTo("BN0001");
        assertThat(lk.getLichHen().getMaLichHen()).isEqualTo("LH0901");
        assertThat(lk.getThoiGianKham()).isNotNull();

        assertThat(service.homNay(BAC_SI)).anyMatch(d -> d.lichHen().getMaLichHen().equals("LH0901") && d.daKham());
        assertThatThrownBy(() -> service.batDauKham("LH0901", null, formBanDau("x"), BAC_SI))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("đã được ghi nhận");
    }

    @Test
    void lichHenKhongDuDieuKienKham() {
        lichHomNay("LH0902", "BN0001", false);
        lichHomNay("LH0903", null, true);
        assertThatThrownBy(() -> service.batDauKham("LH0902", null, formBanDau("x"), BAC_SI))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("đã xác nhận");
        assertThatThrownBy(() -> service.batDauKham("LH0903", null, formBanDau("x"), BAC_SI))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("chưa có hồ sơ");
        // LH0001 (dữ liệu mẫu) đã xác nhận nhưng không phải hôm nay
        assertThatThrownBy(() -> service.batDauKham("LH0001", null, formBanDau("x"), BAC_SI))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("không phải lịch hẹn hôm nay");
    }

    @Test
    void khamTrucTiepChiBacSi() {
        LanKham lk = service.batDauKham(null, "BN0002", formBanDau("Khám định kỳ"), BAC_SI);
        assertThat(lk.getLichHen()).isNull();
        assertThatThrownBy(() -> service.batDauKham(null, "BN0002", formBanDau("x"), "TK0002"))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("Chỉ bác sĩ");
    }

    @Test
    void capNhatKetQuaVaSoDoRang() {
        String ma = service.batDauKham(null, "BN0003", formBanDau("Khám"), BAC_SI).getMaLanKham();

        service.capNhat(ma, formRang(List.of(16, 26), List.of("Sâu răng", "Đã trám"), List.of("Mặt nhai", "")), BAC_SI);
        LanKham lk = service.chiTiet(ma).lanKham();
        assertThat(lk.getChanDoan()).isEqualTo("Sâu ngà răng 16");
        assertThat(lk.getTinhTrangRangs()).extracting(TinhTrangRang::getSoRang).containsExactly(16, 26);

        // Bỏ đánh dấu răng 16, đổi ghi chú răng 26, thêm răng 36
        service.capNhat(ma, formRang(List.of(26, 36), List.of("Đã trám", "Cần nhổ"), List.of("Trám Composite", "")), BAC_SI);
        lk = service.chiTiet(ma).lanKham();
        assertThat(lk.getTinhTrangRangs()).extracting(TinhTrangRang::getSoRang).containsExactlyInAnyOrder(26, 36);
        assertThat(lk.getTinhTrangRangs()).filteredOn(r -> r.getSoRang() == 26)
                .extracting(TinhTrangRang::getGhiChu).containsExactly("Trám Composite");
    }

    @Test
    void capNhatBiTuChoi() {
        String ma = service.batDauKham(null, "BN0003", formBanDau("Khám"), BAC_SI).getMaLanKham();
        assertThatThrownBy(() -> service.capNhat(ma, formBanDau("x"), "TK0005"))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("Chỉ bác sĩ khám");
        assertThatThrownBy(() -> service.capNhat(ma, formRang(List.of(19), List.of("Sâu răng"), List.of("")), BAC_SI))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("FDI");
        assertThatThrownBy(() -> service.capNhat(ma, formRang(List.of(16, 17), List.of("Sâu răng"), List.of()), BAC_SI))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("sơ đồ răng");
    }

    @Test
    void dichVuChanDoanMoiRangMotBanGhi() {
        String ma = service.batDauKham(null, "BN0001", formBanDau("Khám"), BAC_SI).getMaLanKham();
        DichVuChanDoanForm f = new DichVuChanDoanForm();
        f.setMaDichVu("DV0002");
        f.setViTriRang("16, 26");
        f.setKetQua("Sâu ngà, chưa tổn thương tủy");

        List<DichVuThucHien> ds = service.ghiNhanDichVuChanDoan(ma, f, BAC_SI);
        assertThat(ds).extracting(DichVuThucHien::getMaDichVuThucHien).containsExactly("DVTH0001", "DVTH0002");
        assertThat(ds).extracting(DichVuThucHien::getViTriRang).containsExactly(16, 26);
        assertThat(ds).allMatch(d -> d.getBacSi().getMaTaiKhoan().equals(BAC_SI) && d.getKetQua() != null);
        assertThat(service.chiTiet(ma).dichVuChanDoans()).hasSize(2);

        // Toàn hàm: không theo răng
        f.setMaDichVu("DV0003");
        f.setViTriRang("");
        assertThat(service.ghiNhanDichVuChanDoan(ma, f, BAC_SI)).singleElement()
                .satisfies(d -> assertThat(d.getViTriRang()).isNull());
    }

    @Test
    void dichVuChanDoanKhongHopLe() {
        String ma = service.batDauKham(null, "BN0001", formBanDau("Khám"), BAC_SI).getMaLanKham();
        DichVuChanDoanForm f = new DichVuChanDoanForm();
        f.setMaDichVu("DV0002");

        // Nhân viên ghi nhận phải chọn bác sĩ thực hiện
        assertThatThrownBy(() -> service.ghiNhanDichVuChanDoan(ma, f, "TK0002"))
                .isInstanceOfSatisfying(NghiepVuException.class, ex -> assertThat(ex.getTruong()).isEqualTo("maBacSi"));
        f.setMaBacSi(BAC_SI);
        assertThat(service.ghiNhanDichVuChanDoan(ma, f, "TK0002")).hasSize(1);

        f.setViTriRang("19");
        assertThatThrownBy(() -> service.ghiNhanDichVuChanDoan(ma, f, BAC_SI))
                .isInstanceOfSatisfying(NghiepVuException.class, ex -> assertThat(ex.getTruong()).isEqualTo("viTriRang"));
        f.setViTriRang(null);
        f.setMaDichVu("DV0013");
        assertThatThrownBy(() -> service.ghiNhanDichVuChanDoan(ma, f, BAC_SI))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("đã ngưng");
    }
}
