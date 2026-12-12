package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.config.NguoiDungDangNhap;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import com.nhom8.nhakhoa.service.KhoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class TrangChuController {

    private final KhoService khoService;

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
    public String trangChu(@AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model) {
        if (nguoiDung != null && nguoiDung.getVaiTro() == VaiTro.NHAN_VIEN) {
            model.addAttribute("canhBaoKho", khoService.canhBao());
        }
        return "index";
    }
}
