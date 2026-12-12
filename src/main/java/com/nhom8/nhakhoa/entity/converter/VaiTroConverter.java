package com.nhom8.nhakhoa.entity.converter;

import com.nhom8.nhakhoa.entity.enums.VaiTro;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class VaiTroConverter extends NhanConverter<VaiTro> {

    public VaiTroConverter() {
        super(VaiTro.class);
    }
}
