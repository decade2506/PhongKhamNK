package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.config.NguoiDungDangNhap;
import com.nhom8.nhakhoa.service.TongQuanService;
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

    private final TongQuanService tongQuanService;

    /** Trang đăng nhập; đã đăng nhập rồi thì về trang chủ. */
    @GetMapping("/login")
    public String dangNhap(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        return "login";
    }

    /** Trang chủ theo vai trò: số liệu trong ngày và các việc cần xử lý. */
    @GetMapping("/")
    public String trangChu(@AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model) {
        switch (nguoiDung.getVaiTro()) {
            case NHAN_VIEN -> model.addAttribute("nv", tongQuanService.nhanVien());
            case BAC_SI -> model.addAttribute("bs", tongQuanService.bacSi(nguoiDung.getMaTaiKhoan()));
            case QUAN_TRI -> model.addAttribute("qt", tongQuanService.quanTri());
        }
        return "index";
    }
}
