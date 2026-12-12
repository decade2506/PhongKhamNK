package com.nhom8.nhakhoa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Ghi nhận dịch vụ đã thực hiện (UC17): dịch vụ chẩn đoán trong lần khám hoặc dịch vụ theo giai đoạn điều trị. */
@Data
public class DichVuThucHienForm {

    @NotBlank(message = "Vui lòng chọn dịch vụ")
    private String maDichVu;

    /** Một hoặc nhiều số răng FDI, cách nhau bằng dấu phẩy; mỗi răng được ghi nhận riêng. Để trống nếu không theo răng. */
    @Pattern(regexp = "^[\\d\\s,;]*$", message = "Chỉ nhập số răng, cách nhau bằng dấu phẩy (ví dụ: 16, 26)")
    private String viTriRang;

    /** Bác sĩ thực hiện; bác sĩ đang đăng nhập thì mặc định là chính mình. */
    private String maBacSi;

    @Size(max = 4000, message = "Kết quả tối đa 4000 ký tự")
    private String ketQua;
}
