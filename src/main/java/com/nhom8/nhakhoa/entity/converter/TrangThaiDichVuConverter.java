package com.nhom8.nhakhoa.entity.converter;

import com.nhom8.nhakhoa.entity.enums.TrangThaiDichVu;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TrangThaiDichVuConverter extends NhanConverter<TrangThaiDichVu> {

    public TrangThaiDichVuConverter() {
        super(TrangThaiDichVu.class);
    }
}
