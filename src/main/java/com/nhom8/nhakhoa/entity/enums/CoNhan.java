package com.nhom8.nhakhoa.entity.enums;

/**
 * Enum có nhãn tiếng Việt. Nhãn chính là giá trị được lưu trong CSDL
 * (khớp với các ràng buộc CHECK) và cũng là chữ hiển thị trên giao diện.
 */
public interface CoNhan {

    String getNhan();

    static <E extends Enum<E> & CoNhan> E tuNhan(Class<E> loai, String nhan) {
        if (nhan == null) {
            return null;
        }
        for (E e : loai.getEnumConstants()) {
            if (e.getNhan().equals(nhan)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Giá trị không hợp lệ cho " + loai.getSimpleName() + ": " + nhan);
    }
}
