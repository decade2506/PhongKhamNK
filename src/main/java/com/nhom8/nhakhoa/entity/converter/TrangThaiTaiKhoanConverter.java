package com.nhom8.nhakhoa.entity.converter;

import com.nhom8.nhakhoa.entity.enums.TrangThaiTaiKhoan;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TrangThaiTaiKhoanConverter extends NhanConverter<TrangThaiTaiKhoan> {

    public TrangThaiTaiKhoanConverter() {
        super(TrangThaiTaiKhoan.class);
    }
}
