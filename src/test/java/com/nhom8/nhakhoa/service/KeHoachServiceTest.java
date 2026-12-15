package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.DichVuThucHienForm;
import com.nhom8.nhakhoa.dto.KeHoachForm;
import com.nhom8.nhakhoa.entity.DichVuThucHien;
import com.nhom8.nhakhoa.entity.GiaiDoanDieuTri;
import com.nhom8.nhakhoa.entity.KeHoachDieuTri;
import com.nhom8.nhakhoa.entity.enums.TrangThaiGiaiDoan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiKeHoach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

/**
 * Kế hoạch điều trị (UC16-UC19). Dữ liệu mẫu V4: KH0001 của BN0002 do TK0004 lập, GD0001 hoàn thành (DV0008),
 * GD0002 đang thực hiện (DV0010), GD0003 chưa bắt đầu (DV0004). BN0001 chưa từng khám.
 */
@SpringBootTest
@Transactional
class KeHoachServiceTest {

    private static final String BAC_SI = "TK0004";

    @Autowired KeHoachService service;

    private static KeHoachForm.GiaiDoan giaiDoan(String ten, String... maDichVus) {
        KeHoachForm.GiaiDoan g = new KeHoachForm.GiaiDoan();
        g.setTenGiaiDoan(ten);
        g.setThoiGianDuKien(LocalDate.now().plusDays(7));
        g.setMaDichVus(List.of(maDichVus));
        return g;
    }

    private static KeHoachForm form(String maBenhNhan, KeHoachForm.GiaiDoan... giaiDoans) {
        KeHoachForm f = new KeHoachForm();
        f.setMaBenhNhan(maBenhNhan);
        f.setGiaiDoans(List.of(giaiDoans));
        return f;
    }

    private static DichVuThucHienForm dv(String maDichVu, String viTriRang) {
        DichVuThucHienForm f = new DichVuThucHienForm();
        f.setMaDichVu(maDichVu);
        f.setViTriRang(viTriRang);
        f.setKetQua("Đã thực hiện");
        return f;
    }

    @Test
    void lapKeHoachNhieuGiaiDoanTinhChiPhiTheoGia() {
        KeHoachForm f = form("BN0002",
                giaiDoan("Nhổ răng khôn 18", "DV0007"),
                new KeHoachForm.GiaiDoan(),                       // dòng trống bị bỏ qua
                giaiDoan("Trám và tẩy trắng", "DV0005", "DV0009"));

        KeHoachDieuTri kh = service.lapKeHoach(f, BAC_SI);

        assertThat(kh.getMaKeHoach()).isEqualTo("KH0003");
        assertThat(kh.getTrangThai()).isEqualTo(TrangThaiKeHoach.DANG_DIEU_TRI);
        assertThat(kh.getNgayLap()).isAfter(LocalDateTime.now().minusMinutes(1));
        assertThat(kh.getChiPhiDuKien()).isEqualByComparingTo(new BigDecimal("4900000"));
        assertThat(kh.getGiaiDoans()).extracting(GiaiDoanDieuTri::getMaGiaiDoan, GiaiDoanDieuTri::getThuTu)
                .containsExactly(tuple("GD0005", 1), tuple("GD0006", 2));
        assertThat(kh.getGiaiDoans()).allMatch(gd -> gd.getTrangThai() == TrangThaiGiaiDoan.CHUA_BAT_DAU);
    }

    @Test
    void khongLapKhiChuaCoChanDoanHoacKhongPhaiBacSi() {
        assertThatThrownBy(() -> service.lapKeHoach(form("BN0001", giaiDoan("Cạo vôi", "DV0004")), BAC_SI))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("chưa có kết quả khám");
        assertThatThrownBy(() -> service.lapKeHoach(form("BN0002", giaiDoan("Cạo vôi", "DV0004")), "TK0002"))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("Chỉ bác sĩ");
    }

    @Test
    void khongLapKeHoachRongThieuTenHoacDichVuNgung() {
        assertThatThrownBy(() -> service.lapKeHoach(form("BN0002", new KeHoachForm.GiaiDoan()), BAC_SI))
                .hasMessageContaining("ít nhất một giai đoạn");
        assertThatThrownBy(() -> service.lapKeHoach(form("BN0002", giaiDoan(" ", "DV0004")), BAC_SI))
                .hasMessageContaining("tên cho giai đoạn 1");
        assertThatThrownBy(() -> service.lapKeHoach(form("BN0002", giaiDoan("Trám", "DV0013")), BAC_SI))
                .hasMessageContaining("đã ngưng");
    }

    @Test
    void moiGiaiDoanPhaiCoDichVuVaNgayDuKienKhongOQuaKhu() {
        assertThatThrownBy(() -> service.lapKeHoach(form("BN0002", giaiDoan("Tái khám")), BAC_SI))
                .hasMessageContaining("Giai đoạn 1 chưa chọn dịch vụ");
        KeHoachForm.GiaiDoan quaKhu = giaiDoan("Cạo vôi", "DV0004");
        quaKhu.setThoiGianDuKien(LocalDate.now().minusDays(1));
        assertThatThrownBy(() -> service.lapKeHoach(form("BN0002", quaKhu), BAC_SI))
                .hasMessageContaining("không được trước hôm nay");
    }

    @Test
    void dichVuGuiTrungChiTinhMotLan() {
        KeHoachDieuTri kh = service.lapKeHoach(form("BN0002", giaiDoan("Cạo vôi", "DV0004", "DV0004")), BAC_SI);
        assertThat(kh.getGiaiDoans().getFirst().getDichVus()).hasSize(1);
        assertThat(kh.getChiPhiDuKien()).isEqualByComparingTo("300000");
    }

    @Test
    void hoanThanhMoiGiaiDoanThiKeHoachHoanThanh() {
        service.capNhatTrangThaiGiaiDoan("KH0001", "GD0002", TrangThaiGiaiDoan.HOAN_THANH, BAC_SI);
        assertThat(service.chiTiet("KH0001").keHoach().getTrangThai()).isEqualTo(TrangThaiKeHoach.DANG_DIEU_TRI);

        service.capNhatTrangThaiGiaiDoan("KH0001", "GD0003", TrangThaiGiaiDoan.DANG_THUC_HIEN, BAC_SI);
        service.capNhatTrangThaiGiaiDoan("KH0001", "GD0003", TrangThaiGiaiDoan.HOAN_THANH, BAC_SI);
        KeHoachDieuTri kh = service.chiTiet("KH0001").keHoach();
        assertThat(kh.getTrangThai()).isEqualTo(TrangThaiKeHoach.HOAN_THANH);
        assertThat(kh.layTienDo()).isEqualTo(100);
    }

    @Test
    void chiChuyenSangTrangThaiKeTiep() {
        // Nhảy cóc: Chưa bắt đầu -> Hoàn thành
        assertThatThrownBy(() -> service.capNhatTrangThaiGiaiDoan("KH0001", "GD0003", TrangThaiGiaiDoan.HOAN_THANH, BAC_SI))
                .isInstanceOf(NghiepVuException.class)
                .hasMessageContaining("chỉ được chuyển sang Đang thực hiện");
        // Lùi lại: Đang thực hiện -> Chưa bắt đầu
        assertThatThrownBy(() -> service.capNhatTrangThaiGiaiDoan("KH0001", "GD0002", TrangThaiGiaiDoan.CHUA_BAT_DAU, BAC_SI))
                .isInstanceOf(NghiepVuException.class)
                .hasMessageContaining("chỉ được chuyển sang Hoàn thành");
        // Đã hoàn thành thì không đổi nữa
        assertThatThrownBy(() -> service.capNhatTrangThaiGiaiDoan("KH0001", "GD0001", TrangThaiGiaiDoan.DANG_THUC_HIEN, BAC_SI))
                .isInstanceOf(NghiepVuException.class)
                .hasMessageContaining("đã hoàn thành");
        assertThat(service.chiTiet("KH0001").keHoach().getGiaiDoans())
                .extracting(gd -> gd.getTrangThai())
                .containsExactly(TrangThaiGiaiDoan.HOAN_THANH, TrangThaiGiaiDoan.DANG_THUC_HIEN, TrangThaiGiaiDoan.CHUA_BAT_DAU);
    }

    @Test
    void trangThaiKeTiepTheoSoDo() {
        assertThat(TrangThaiGiaiDoan.CHUA_BAT_DAU.keTiep()).isEqualTo(TrangThaiGiaiDoan.DANG_THUC_HIEN);
        assertThat(TrangThaiGiaiDoan.DANG_THUC_HIEN.keTiep()).isEqualTo(TrangThaiGiaiDoan.HOAN_THANH);
        assertThat(TrangThaiGiaiDoan.HOAN_THANH.keTiep()).isNull();
    }

    @Test
    void chiBacSiPhuTrachDoiTrangThaiVaKhongDoiTrungTrangThai() {
        assertThatThrownBy(() -> service.capNhatTrangThaiGiaiDoan("KH0001", "GD0002", TrangThaiGiaiDoan.HOAN_THANH, "TK0005"))
                .hasMessageContaining("Chỉ bác sĩ phụ trách");
        assertThatThrownBy(() -> service.capNhatTrangThaiGiaiDoan("KH0001", "GD0002", TrangThaiGiaiDoan.DANG_THUC_HIEN, BAC_SI))
                .hasMessageContaining("đang ở trạng thái");
        assertThatThrownBy(() -> service.capNhatTrangThaiGiaiDoan("KH0001", "GD0004", TrangThaiGiaiDoan.HOAN_THANH, BAC_SI))
                .isInstanceOf(KhongTimThayException.class);
    }

    @Test
    void ghiNhanDichVuGiaiDoanChuaBatDauThiChuyenDangThucHien() {
        List<DichVuThucHien> ds = service.ghiNhanDichVu("KH0001", "GD0003", dv("DV0004", ""), BAC_SI);

        assertThat(ds).hasSize(1);
        assertThat(ds.getFirst().getMaDichVuThucHien()).isEqualTo("DVTH0005");
        KeHoachService.ChiTietKeHoach ct = service.chiTiet("KH0001");
        assertThat(ct.keHoach().getGiaiDoans()).filteredOn(gd -> gd.getMaGiaiDoan().equals("GD0003"))
                .extracting(GiaiDoanDieuTri::getTrangThai).containsExactly(TrangThaiGiaiDoan.DANG_THUC_HIEN);
        assertThat(ct.soLan("GD0003", "DV0004")).isEqualTo(1);
        assertThat(ct.soLan("GD0001", "DV0008")).isEqualTo(1);
    }

    @Test
    void nhanVienGhiNhanPhaiChonBacSiMoiRang() {
        DichVuThucHienForm f = dv("DV0010", "35,37");
        assertThatThrownBy(() -> service.ghiNhanDichVu("KH0001", "GD0002", f, "TK0002"))
                .hasMessageContaining("chọn bác sĩ");

        f.setMaBacSi("TK0005");
        List<DichVuThucHien> ds = service.ghiNhanDichVu("KH0001", "GD0002", f, "TK0002");
        assertThat(ds).extracting(DichVuThucHien::getViTriRang).containsExactly(35, 37);
        assertThat(ds).allMatch(d -> d.getBacSi().getMaTaiKhoan().equals("TK0005"));
    }

    @Test
    void khongGhiNhanDichVuNgoaiKeHoachHoacGiaiDoanDaXong() {
        assertThatThrownBy(() -> service.ghiNhanDichVu("KH0001", "GD0002", dv("DV0004", null), BAC_SI))
                .isInstanceOf(NghiepVuException.class).hasMessageContaining("không thuộc giai đoạn");
        assertThatThrownBy(() -> service.ghiNhanDichVu("KH0001", "GD0001", dv("DV0008", "36"), BAC_SI))
                .hasMessageContaining("đã hoàn thành");
    }

    @Test
    void traCuuTheoTuKhoaBacSiVaTrangThai() {
        assertThat(service.timKiem("bich", null, null, PageRequest.of(0, 10)))
                .extracting(KeHoachDieuTri::getMaKeHoach).containsExactly("KH0001");
        assertThat(service.timKiem(null, BAC_SI, TrangThaiKeHoach.HOAN_THANH, PageRequest.of(0, 10)))
                .extracting(KeHoachDieuTri::getMaKeHoach).containsExactly("KH0002");
        assertThat(service.timKiem(null, "TK0005", null, PageRequest.of(0, 10))).isEmpty();
    }

    @Test
    void chanDoanGanNhatLayLanKhamCoChanDoan() {
        assertThat(service.chanDoanGanNhat("BN0002")).get()
                .satisfies(lk -> assertThat(lk.getMaLanKham()).isEqualTo("LK0001"))
                .satisfies(lk -> assertThat(lk.getTinhTrangRangs()).hasSize(3));
        assertThat(service.chanDoanGanNhat("BN0001")).isEmpty();
    }
}
