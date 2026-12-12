package com.nhom8.nhakhoa.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

/** Biểu mẫu đặt lịch trực tuyến của bệnh nhân (UC09), không cần đăng nhập. */
@Data
public class DatLichForm {

    @NotBlank(message = "Vui lòng nhập họ tên")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String hoTen;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = BenhNhanForm.MAU_SO_DIEN_THOAI, message = "Số điện thoại gồm 10-11 chữ số, bắt đầu bằng 0")
    private String soDienThoai;

    @NotNull(message = "Vui lòng chọn ngày khám")
    @FutureOrPresent(message = "Ngày khám không được ở quá khứ")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngay;

    @NotNull(message = "Vui lòng chọn giờ khám")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime gio;

    /** Bác sĩ mong muốn, có thể bỏ trống. */
    private String maBacSi;

    @Size(max = 255, message = "Lý do khám tối đa 255 ký tự")
    private String lyDoKham;
}
