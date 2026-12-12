package com.nhom8.nhakhoa.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Phiếu xuất kho (UC32): lý do bắt buộc, ghi chú thêm tùy chọn (bắt buộc khi lý do là "Khác"). */
@Data
public class PhieuXuatForm {

    @NotBlank(message = "Vui lòng chọn vật tư")
    private String maVatTu;

    @NotNull(message = "Vui lòng nhập số lượng")
    @Min(value = 1, message = "Số lượng xuất phải lớn hơn 0")
    @Max(value = 1_000_000, message = "Số lượng quá lớn")
    private Integer soLuong;

    @NotBlank(message = "Vui lòng chọn lý do xuất")
    private String lyDo;

    @Size(max = 200, message = "Ghi chú tối đa 200 ký tự")
    private String ghiChu;
}
