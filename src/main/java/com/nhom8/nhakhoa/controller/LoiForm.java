package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.service.NghiepVuException;
import org.springframework.validation.BindingResult;

/** Gắn lỗi nghiệp vụ vào form để hiện ngay dưới ô nhập tương ứng. */
final class LoiForm {

    private LoiForm() {
    }

    static void gan(BindingResult ketQua, NghiepVuException ex) {
        if (ex.getTruong() != null) {
            ketQua.rejectValue(ex.getTruong(), "nghiepVu", ex.getMessage());
        } else {
            ketQua.reject("nghiepVu", ex.getMessage());
        }
    }
}
