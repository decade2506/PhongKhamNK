package com.nhom8.nhakhoa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Set;

/**
 * Tạo ca làm việc cho một bác sĩ trong một khoảng ngày, chỉ vào các thứ được chọn.
 * Tạo một ca lẻ: chọn "từ ngày" = "đến ngày".
 */
@Data
public class LichLamViecForm {

    @NotBlank(message = "Vui lòng chọn bác sĩ")
    private String maBacSi;

    @NotNull(message = "Vui lòng chọn ngày bắt đầu")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tuNgay;

    @NotNull(message = "Vui lòng chọn ngày kết thúc")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate denNgay;

    @NotNull(message = "Vui lòng nhập giờ bắt đầu")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime gioBatDau;

    @NotNull(message = "Vui lòng nhập giờ kết thúc")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime gioKetThuc;

    @NotEmpty(message = "Chọn ít nhất một ngày trong tuần")
    private Set<DayOfWeek> cacThu = EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.SATURDAY);
}
