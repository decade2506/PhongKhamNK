package com.nhom8.nhakhoa.dto;

import com.nhom8.nhakhoa.entity.BenhNhan;
import com.nhom8.nhakhoa.entity.HoaDon;
import com.nhom8.nhakhoa.entity.KeHoachDieuTri;
import com.nhom8.nhakhoa.entity.LanKham;
import com.nhom8.nhakhoa.entity.LichHen;

import java.util.List;

/**
 * Toàn bộ hồ sơ của một bệnh nhân cho trang chi tiết. Phần {@code lanKhams} + {@code keHoachs}
 * chính là lớp HoSoDieuTri trong sơ đồ lớp (không có bảng riêng).
 */
public record HoSoBenhNhan(
        BenhNhan benhNhan,
        List<LichHen> lichHens,
        List<LanKham> lanKhams,
        List<KeHoachDieuTri> keHoachs,
        List<HoaDon> hoaDons
) {
}
