package com.nhom8.nhakhoa.entity.converter;

import com.nhom8.nhakhoa.entity.enums.TrangThaiGiaiDoan;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TrangThaiGiaiDoanConverter extends NhanConverter<TrangThaiGiaiDoan> {

    public TrangThaiGiaiDoanConverter() {
        super(TrangThaiGiaiDoan.class);
    }
}
