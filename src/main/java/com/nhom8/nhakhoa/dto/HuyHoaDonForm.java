package com.nhom8.nhakhoa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Lý do hủy hóa đơn lập sai (UC24). */
@Data
public class HuyHoaDonForm {

    @NotBlank(message = "Vui lòng nhập lý do hủy hóa đơn")
    @Size(max = 255, message = "Lý do hủy tối đa 255 ký tự")
    private String lyDo;
}
