package com.nhom8.nhakhoa.dto;

import com.nhom8.nhakhoa.entity.DichVu;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Form thêm / cập nhật dịch vụ (UC20, UC21). Giá tính bằng đồng, không có phần lẻ. */
@Data
public class DichVuForm {

    @NotBlank(message = "Vui lòng nhập tên dịch vụ")
    @Size(max = 100, message = "Tên dịch vụ tối đa 100 ký tự")
    private String tenDichVu;

    @Size(max = 2000, message = "Mô tả tối đa 2000 ký tự")
    private String moTa;

    @NotNull(message = "Vui lòng nhập giá dịch vụ")
    @DecimalMin(value = "0", message = "Giá dịch vụ không được âm")
    @DecimalMax(value = "9999999999", message = "Giá dịch vụ quá lớn")
    @Digits(integer = 10, fraction = 0, message = "Giá dịch vụ là số nguyên (đồng)")
    private BigDecimal gia;

    public static DichVuForm tu(DichVu dv) {
        DichVuForm f = new DichVuForm();
        f.tenDichVu = dv.getTenDichVu();
        f.moTa = dv.getMoTa();
        // Cột Gia là DECIMAL(12,2): bỏ phần ".00" để ô nhập hiện "100000" thay vì "100000.00"
        f.gia = dv.getGia().setScale(0, RoundingMode.HALF_UP);
        return f;
    }
}
