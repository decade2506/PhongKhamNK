package com.nhom8.nhakhoa.entity.converter;

import com.nhom8.nhakhoa.entity.enums.CoNhan;
import jakarta.persistence.AttributeConverter;

/**
 * Chuyển enum {@link CoNhan} sang nhãn tiếng Việt khi lưu và ngược lại khi đọc.
 */
public abstract class NhanConverter<E extends Enum<E> & CoNhan> implements AttributeConverter<E, String> {

    private final Class<E> loai;

    protected NhanConverter(Class<E> loai) {
        this.loai = loai;
    }

    @Override
    public String convertToDatabaseColumn(E giaTri) {
        return giaTri == null ? null : giaTri.getNhan();
    }

    @Override
    public E convertToEntityAttribute(String nhan) {
        return CoNhan.tuNhan(loai, nhan);
    }
}
