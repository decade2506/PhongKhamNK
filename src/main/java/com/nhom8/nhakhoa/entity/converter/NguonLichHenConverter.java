package com.nhom8.nhakhoa.entity.converter;

import com.nhom8.nhakhoa.entity.enums.NguonLichHen;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class NguonLichHenConverter extends NhanConverter<NguonLichHen> {

    public NguonLichHenConverter() {
        super(NguonLichHen.class);
    }
}
