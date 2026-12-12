package com.nhom8.nhakhoa.dto;

import com.nhom8.nhakhoa.entity.LichHen;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Form tạo / cập nhật lịch hẹn của nhân viên (UC08, UC11).
 * Bệnh nhân đã có hồ sơ thì chọn maBenhNhan; chưa có thì nhập họ tên + số điện thoại liên hệ.
 */
@Data
public class LichHenForm {

    private boolean coHoSo = true;

    private String maBenhNhan;

    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String hoTenLienHe;

    @Pattern(regexp = "^(0\\d{9,10})?$", message = "Số điện thoại gồm 10-11 chữ số, bắt đầu bằng 0")
    private String soDienThoaiLienHe;

    @NotBlank(message = "Vui lòng chọn bác sĩ")
    private String maBacSi;

    @NotNull(message = "Vui lòng chọn ngày khám")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngay;

    @NotNull(message = "Vui lòng chọn khung giờ")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime gio;

    @Size(max = 255, message = "Lý do khám tối đa 255 ký tự")
    private String lyDoKham;

    @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
    private String ghiChu;

    public static LichHenForm tu(LichHen lh) {
        LichHenForm f = new LichHenForm();
        f.coHoSo = lh.getBenhNhan() != null;
        f.maBenhNhan = lh.getBenhNhan() != null ? lh.getBenhNhan().getMaBenhNhan() : null;
        f.hoTenLienHe = lh.getHoTenLienHe();
        f.soDienThoaiLienHe = lh.getSoDienThoaiLienHe();
        f.maBacSi = lh.getBacSi() != null ? lh.getBacSi().getMaTaiKhoan() : null;
        f.ngay = lh.getNgayGioHen().toLocalDate();
        f.gio = lh.getNgayGioHen().toLocalTime();
        f.lyDoKham = lh.getLyDoKham();
        f.ghiChu = lh.getGhiChu();
        return f;
    }
}
