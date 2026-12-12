package com.nhom8.nhakhoa.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TrangChuController {

    /** Trang đăng nhập; đã đăng nhập rồi thì về trang chủ. */
    @GetMapping("/login")
    public String dangNhap(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        return "login";
    }

    /** Trang chủ theo vai trò. Số liệu tổng hợp bổ sung ở giai đoạn 10. */
    @GetMapping("/")
    public String trangChu() {
        return "index";
    }
}
