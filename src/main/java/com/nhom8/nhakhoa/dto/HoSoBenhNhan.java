package com.nhom8.nhakhoa.dto;

import com.nhom8.nhakhoa.entity.BenhNhan;
import com.nhom8.nhakhoa.entity.DichVuThucHien;
import com.nhom8.nhakhoa.entity.HoaDon;
import com.nhom8.nhakhoa.entity.KeHoachDieuTri;
import com.nhom8.nhakhoa.entity.LanKham;
import com.nhom8.nhakhoa.entity.LichHen;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Toàn bộ hồ sơ của một bệnh nhân cho trang chi tiết. Phần {@code lanKhams} + {@code keHoachs}
 * chính là lớp HoSoDieuTri trong sơ đồ lớp (không có bảng riêng).
 *
 * @param dichVuChanDoans UC06: dịch vụ chẩn đoán đã thực hiện trong các lần khám
 * @param tienTrinh       UC07: các mốc khám, lập kế hoạch, thực hiện dịch vụ theo thời gian (mới nhất trước)
 */
public record HoSoBenhNhan(
        BenhNhan benhNhan,
        List<LichHen> lichHens,
        List<LanKham> lanKhams,
        List<KeHoachDieuTri> keHoachs,
        List<HoaDon> hoaDons,
        List<DichVuThucHien> dichVuChanDoans,
        List<SuKien> tienTrinh
) {

    /** Một mốc trên dòng thời gian điều trị. loai: kham | ke-hoach | dich-vu | chan-doan (quyết định icon, màu). */
    public record SuKien(LocalDateTime thoiGian, String loai, String tieuDe, String moTa, String url) {
    }
}
