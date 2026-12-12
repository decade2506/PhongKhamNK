package com.nhom8.nhakhoa.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Phiếu nhập kho (UC31): mỗi phiếu là một lô, hạn sử dụng có thể để trống với vật tư không có hạn. */
@Data
public class PhieuNhapForm {

    @NotBlank(message = "Vui lòng chọn vật tư")
    private String maVatTu;

    @NotNull(message = "Vui lòng nhập số lượng")
    @Min(value = 1, message = "Số lượng nhập phải lớn hơn 0")
    @Max(value = 1_000_000, message = "Số lượng quá lớn")
    private Integer soLuong;

    @NotNull(message = "Vui lòng chọn ngày nhập")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayNhap = LocalDate.now();

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hanSuDung;
}
