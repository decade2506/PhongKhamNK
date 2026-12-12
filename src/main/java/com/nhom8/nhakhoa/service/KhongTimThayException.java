package com.nhom8.nhakhoa.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Không tìm thấy bản ghi theo mã; trả về trang 404. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class KhongTimThayException extends RuntimeException {

    public KhongTimThayException(String thongBao) {
        super(thongBao);
    }
}
