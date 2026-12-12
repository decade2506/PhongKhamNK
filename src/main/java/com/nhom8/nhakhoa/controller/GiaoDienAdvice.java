package com.nhom8.nhakhoa.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Thuộc tính dùng chung cho mọi trang. */
@ControllerAdvice
public class GiaoDienAdvice {

    /** Đường dẫn hiện tại, để sidebar tô sáng mục đang mở. */
    @ModelAttribute("duongDan")
    public String duongDan(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }
}
