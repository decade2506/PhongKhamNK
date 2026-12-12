package com.nhom8.nhakhoa.entity.converter;

import com.nhom8.nhakhoa.entity.enums.TrangThaiKeHoach;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TrangThaiKeHoachConverter extends NhanConverter<TrangThaiKeHoach> {

    public TrangThaiKeHoachConverter() {
        super(TrangThaiKeHoach.class);
    }
}
