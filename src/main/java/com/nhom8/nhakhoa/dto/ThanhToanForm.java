package com.nhom8.nhakhoa.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

/** Một đợt thanh toán (UC27). Số tiền tính bằng đồng; thời gian do hệ thống ghi nhận. */
@Data
public class ThanhToanForm {

    @NotNull(message = "Vui lòng nhập số tiền thanh toán")
    @Positive(message = "Số tiền thanh toán phải lớn hơn 0")
    @DecimalMax(value = "9999999999", message = "Số tiền quá lớn")
    @Digits(integer = 10, fraction = 0, message = "Số tiền là số nguyên (đồng)")
    private BigDecimal soTien;
}
