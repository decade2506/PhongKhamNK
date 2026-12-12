package com.nhom8.nhakhoa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * Sinh mã kế tiếp có tiền tố cho các bảng dùng khóa VARCHAR(10), ví dụ BN0001, HD0012.
 * Mã = tiền tố + số thứ tự (lớn nhất hiện có + 1), đệm số 0 cho đủ 4 chữ số.
 * Gọi trong cùng transaction với thao tác lưu.
 */
@Service
@RequiredArgsConstructor
public class MaSinhService {

    /** Bảng, cột khóa và tiền tố mã. */
    public enum LoaiMa {
        TAI_KHOAN("TaiKhoan", "MaTaiKhoan", "TK"),
        LICH_LAM_VIEC("LichLamViec", "MaLLV", "LLV"),
        BENH_NHAN("BenhNhan", "MaBenhNhan", "BN"),
        LICH_HEN("LichHen", "MaLichHen", "LH"),
        LAN_KHAM("LanKham", "MaLanKham", "LK"),
        KE_HOACH("KeHoachDieuTri", "MaKeHoach", "KH"),
        GIAI_DOAN("GiaiDoanDieuTri", "MaGiaiDoan", "GD"),
        DICH_VU("DichVu", "MaDichVu", "DV"),
        DICH_VU_THUC_HIEN("DichVuThucHien", "MaDVTH", "DVTH"),
        HOA_DON("HoaDon", "MaHoaDon", "HD"),
        THANH_TOAN("ThanhToan", "MaThanhToan", "TT"),
        VAT_TU("VatTuYTe", "MaVatTu", "VT"),
        PHIEU_NHAP("PhieuKho", "MaPhieu", "PN"),
        PHIEU_XUAT("PhieuKho", "MaPhieu", "PX");

        final String bang;
        final String cot;
        final String tienTo;

        LoaiMa(String bang, String cot, String tienTo) {
            this.bang = bang;
            this.cot = cot;
            this.tienTo = tienTo;
        }
    }

    private final JdbcTemplate jdbc;

    public String sinhMa(LoaiMa loai) {
        // Tên bảng/cột lấy từ enum cố định nên không có nguy cơ SQL injection.
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(" + loai.cot + ", ?) AS UNSIGNED)), 0) FROM " + loai.bang
                + " WHERE " + loai.cot + " REGEXP ?";
        Long max = jdbc.queryForObject(sql, Long.class, loai.tienTo.length() + 1, "^" + loai.tienTo + "[0-9]+$");
        return dinhDang(loai.tienTo, (max == null ? 0 : max) + 1);
    }

    /** Số tiếp theo cho nhiều mã liên tiếp trong cùng một lần lưu (ví dụ nhiều giai đoạn). */
    public String sinhMa(LoaiMa loai, int doLech) {
        String dau = sinhMa(loai);
        long so = Long.parseLong(dau.substring(loai.tienTo.length())) + doLech;
        return dinhDang(loai.tienTo, so);
    }

    static String dinhDang(String tienTo, long so) {
        return tienTo + String.format("%04d", so);
    }
}
