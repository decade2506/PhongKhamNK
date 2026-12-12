package com.nhom8.nhakhoa.service;

import lombok.Getter;

/**
 * Vi phạm quy tắc nghiệp vụ (trùng tên đăng nhập, trùng ca làm việc...).
 * Nếu có {@link #truong}, controller gắn lỗi vào đúng ô nhập của form; nếu không thì hiện thông báo chung.
 */
@Getter
public class NghiepVuException extends RuntimeException {

    private final String truong;

    public NghiepVuException(String thongBao) {
        this(null, thongBao);
    }

    public NghiepVuException(String truong, String thongBao) {
        super(thongBao);
        this.truong = truong;
    }
}
