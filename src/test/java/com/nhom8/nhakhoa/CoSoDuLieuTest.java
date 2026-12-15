package com.nhom8.nhakhoa;

import com.nhom8.nhakhoa.entity.PhieuKho;
import com.nhom8.nhakhoa.entity.PhieuNhapKho;
import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.VatTuYTe;
import com.nhom8.nhakhoa.entity.enums.TrangThaiDichVu;
import com.nhom8.nhakhoa.entity.enums.TrangThaiTaiKhoan;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import com.nhom8.nhakhoa.repository.DichVuRepository;
import com.nhom8.nhakhoa.repository.PhieuKhoRepository;
import com.nhom8.nhakhoa.repository.TaiKhoanRepository;
import com.nhom8.nhakhoa.repository.VatTuYTeRepository;
import com.nhom8.nhakhoa.service.MaSinhService;
import com.nhom8.nhakhoa.service.MaSinhService.LoaiMa;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Kiểm tra schema, dữ liệu mẫu và ánh xạ entity trên MySQL thật.
 * Mỗi test chạy trong transaction và được rollback, không làm bẩn CSDL.
 */
@SpringBootTest
@Transactional
class CoSoDuLieuTest {

    @Autowired TaiKhoanRepository taiKhoanRepo;
    @Autowired DichVuRepository dichVuRepo;
    @Autowired VatTuYTeRepository vatTuRepo;
    @Autowired PhieuKhoRepository phieuKhoRepo;
    @Autowired MaSinhService maSinh;
    @Autowired JdbcTemplate jdbc;

    @Test
    void docDuocTaiKhoanVaEnumTiengViet() {
        TaiKhoan admin = taiKhoanRepo.findByTenDangNhap("admin").orElseThrow();
        assertThat(admin.getVaiTro()).isEqualTo(VaiTro.QUAN_TRI);
        assertThat(admin.getHoTen()).isEqualTo("Trần Quốc Việt");

        List<TaiKhoan> bacSis = taiKhoanRepo.findByVaiTroAndTrangThaiOrderByHoTen(VaiTro.BAC_SI, TrangThaiTaiKhoan.DANG_HOAT_DONG);
        assertThat(bacSis).hasSize(3).allMatch(TaiKhoan::laBacSi);

        assertThat(taiKhoanRepo.findByTenDangNhap("nhanvien3").orElseThrow().dangHoatDong()).isFalse();
    }

    @Test
    void dichVuNgungKhongNamTrongDanhSachHoatDong() {
        assertThat(dichVuRepo.findByTrangThaiOrderByTenDichVu(TrangThaiDichVu.DANG_HOAT_DONG))
                .hasSize(12)
                .noneMatch(dv -> dv.getMaDichVu().equals("DV0013"));
    }

    @Test
    void tonKhoMauKhopVoiCacPhieu() {
        for (VatTuYTe vt : vatTuRepo.findAll()) {
            int tinhTuPhieu = phieuKhoRepo.findByVatTu_MaVatTuOrderByNgayLapDesc(vt.getMaVatTu()).stream()
                    .mapToInt(p -> p instanceof PhieuNhapKho ? p.getSoLuong() : -p.getSoLuong())
                    .sum();
            assertThat(vt.getSoLuongTon()).as(vt.getTenVatTu()).isEqualTo(tinhTuPhieu);
        }
    }

    @Test
    void phieuKhoDocDungLopCon() {
        List<PhieuKho> phieus = phieuKhoRepo.findByVatTu_MaVatTuOrderByNgayLapDesc("VT0003");
        assertThat(phieus).extracting(PhieuKho::getLoaiPhieu).containsExactly("Xuất", "Nhập", "Nhập");
    }

    @Test
    void sinhMaKeTiep() {
        assertThat(maSinh.sinhMa(LoaiMa.BENH_NHAN)).isEqualTo("BN0009");
        assertThat(maSinh.sinhMa(LoaiMa.TAI_KHOAN)).isEqualTo("TK0008");
        assertThat(maSinh.sinhMa(LoaiMa.PHIEU_NHAP)).isEqualTo("PN0012");
        assertThat(maSinh.sinhMa(LoaiMa.PHIEU_XUAT)).isEqualTo("PX0005");
        assertThat(maSinh.sinhMa(LoaiMa.HOA_DON)).isEqualTo("HD0004");   // V5 đã có HD0001-HD0003
        assertThat(maSinh.sinhMa(LoaiMa.GIAI_DOAN, 2)).isEqualTo("GD0007");   // V4 đã có GD0001-GD0004
    }

    @Test
    void checkDichVuThucHienChiGanMotNguonGoc() {
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO DichVuThucHien (MaDVTH, MaDichVu, MaBacSi, ThoiGianThucHien)
                VALUES ('DVTH9999', 'DV0001', 'TK0004', NOW())"""))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("CK_DichVuThucHien_NguonGoc");
    }

    @Test
    void checkPhieuXuatPhaiCoLyDo() {
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO PhieuKho (MaPhieu, MaVatTu, MaNguoiLap, LoaiPhieu, NgayLap, SoLuong)
                VALUES ('PX9999', 'VT0001', 'TK0002', 'Xuất', CURDATE(), 1)"""))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("CK_PhieuKho_LoaiPhieu_Cot");
    }

    @Test
    void checkSoRangTheoFdi() {
        jdbc.update("""
                INSERT INTO LanKham (MaLanKham, MaBenhNhan, MaBacSi, ThoiGianKham)
                VALUES ('LK9999', 'BN0001', 'TK0004', NOW())""");
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO TinhTrangRang (MaLanKham, SoRang, TinhTrang) VALUES ('LK9999', 19, 'Sâu')"))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("CK_TinhTrangRang_SoRang");
    }

    @Test
    void lichLamViecMauCoDuLieu() {
        Integer soCa = jdbc.queryForObject("SELECT COUNT(*) FROM LichLamViec WHERE Ngay >= CURDATE()", Integer.class);
        assertThat(soCa).isPositive();

        // V6: mã ca cũ (số tự tăng) đã đổi sang dạng LLV0001
        Integer saiDinhDang = jdbc.queryForObject(
                "SELECT COUNT(*) FROM LichLamViec WHERE MaLLV NOT REGEXP '^LLV[0-9]{4,7}$'", Integer.class);
        assertThat(saiDinhDang).isZero();
    }

    @Test
    void keHoachMauLapSauLanKhamCungNgay() {
        // V7: kế hoạch lập sau khi khám và chẩn đoán (UC16), không còn rơi vào 00:00 trước lần khám
        Integer lapTruocKham = jdbc.queryForObject("""
                SELECT COUNT(*) FROM KeHoachDieuTri kh
                JOIN LanKham lk ON lk.MaBenhNhan = kh.MaBenhNhan AND DATE(lk.ThoiGianKham) = DATE(kh.NgayLap)
                WHERE kh.NgayLap <= lk.ThoiGianKham""", Integer.class);
        assertThat(lapTruocKham).isZero();
    }
}
