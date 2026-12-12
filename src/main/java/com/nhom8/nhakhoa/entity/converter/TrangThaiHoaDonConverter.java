package com.nhom8.nhakhoa.entity.converter;

import com.nhom8.nhakhoa.entity.enums.TrangThaiHoaDon;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TrangThaiHoaDonConverter extends NhanConverter<TrangThaiHoaDon> {

    public TrangThaiHoaDonConverter() {
        super(TrangThaiHoaDon.class);
    }
}
