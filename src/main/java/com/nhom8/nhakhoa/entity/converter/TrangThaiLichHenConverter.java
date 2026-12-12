package com.nhom8.nhakhoa.entity.converter;

import com.nhom8.nhakhoa.entity.enums.TrangThaiLichHen;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TrangThaiLichHenConverter extends NhanConverter<TrangThaiLichHen> {

    public TrangThaiLichHenConverter() {
        super(TrangThaiLichHen.class);
    }
}
