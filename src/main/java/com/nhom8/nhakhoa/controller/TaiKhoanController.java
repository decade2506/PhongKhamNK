package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.config.NguoiDungDangNhap;
import com.nhom8.nhakhoa.dto.TaiKhoanForm;
import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiTaiKhoan;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import com.nhom8.nhakhoa.service.NghiepVuException;
import com.nhom8.nhakhoa.service.TaiKhoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Module Người dùng và phân quyền (UC35 - UC37). Chỉ quản trị viên truy cập (xem SecurityConfig). */
@Controller
@RequestMapping("/tai-khoan")
@RequiredArgsConstructor
public class TaiKhoanController {

    private static final int KICH_THUOC_TRANG = 10;

    private final TaiKhoanService taiKhoanService;

    @ModelAttribute("cacVaiTro")
    VaiTro[] cacVaiTro() {
        return VaiTro.values();
    }

    @ModelAttribute("cacTrangThai")
    TrangThaiTaiKhoan[] cacTrangThai() {
        return TrangThaiTaiKhoan.values();
    }

    @GetMapping
    public String danhSach(@RequestParam(required = false) String tuKhoa,
                           @RequestParam(required = false) VaiTro vaiTro,
                           @RequestParam(required = false) TrangThaiTaiKhoan trangThai,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {
        var pageable = PageRequest.of(Math.max(page, 0), KICH_THUOC_TRANG, Sort.by("maTaiKhoan"));
        model.addAttribute("trang", taiKhoanService.timKiem(tuKhoa, vaiTro, trangThai, pageable));
        model.addAttribute("tuKhoa", tuKhoa);
        model.addAttribute("vaiTro", vaiTro);
        model.addAttribute("trangThai", trangThai);
        return "taikhoan/danh-sach";
    }

    @GetMapping("/them")
    public String formThem(Model model) {
        TaiKhoanForm form = new TaiKhoanForm();
        form.setVaiTro(VaiTro.NHAN_VIEN);
        model.addAttribute("form", form);
        return "taikhoan/form";
    }

    @PostMapping("/them")
    public String them(@Valid @ModelAttribute("form") TaiKhoanForm form, BindingResult ketQua, RedirectAttributes ra) {
        if (ketQua.hasErrors()) {
            return "taikhoan/form";
        }
        try {
            TaiKhoan tk = taiKhoanService.tao(form);
            ra.addFlashAttribute("thanhCong", "Đã tạo tài khoản " + tk.getTenDangNhap() + " (" + tk.getMaTaiKhoan() + ")");
            return "redirect:/tai-khoan";
        } catch (NghiepVuException ex) {
            LoiForm.gan(ketQua, ex);
            return "taikhoan/form";
        }
    }

    @GetMapping("/{ma}/sua")
    public String formSua(@PathVariable String ma, Model model) {
        TaiKhoan tk = taiKhoanService.lay(ma);
        model.addAttribute("taiKhoan", tk);
        model.addAttribute("form", TaiKhoanForm.tu(tk));
        return "taikhoan/form";
    }

    @PostMapping("/{ma}/sua")
    public String sua(@PathVariable String ma, @Valid @ModelAttribute("form") TaiKhoanForm form, BindingResult ketQua,
                      @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model, RedirectAttributes ra) {
        TaiKhoan tk = taiKhoanService.lay(ma);
        // Tên đăng nhập không đổi khi cập nhật (ô nhập chỉ đọc); service cũng không dùng giá trị này
        form.setTenDangNhap(tk.getTenDangNhap());
        model.addAttribute("taiKhoan", tk);
        if (ketQua.hasErrors()) {
            return "taikhoan/form";
        }
        try {
            taiKhoanService.capNhat(ma, form, nguoiDung.getMaTaiKhoan());
            ra.addFlashAttribute("thanhCong", "Đã cập nhật tài khoản " + tk.getTenDangNhap());
            return "redirect:/tai-khoan";
        } catch (NghiepVuException ex) {
            LoiForm.gan(ketQua, ex);
            return "taikhoan/form";
        }
    }

    @PostMapping("/{ma}/khoa")
    public String khoa(@PathVariable String ma, @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, RedirectAttributes ra) {
        try {
            TaiKhoan tk = taiKhoanService.khoa(ma, nguoiDung.getMaTaiKhoan());
            ra.addFlashAttribute("thanhCong", "Đã khóa tài khoản " + tk.getTenDangNhap());
        } catch (NghiepVuException ex) {
            ra.addFlashAttribute("loi", ex.getMessage());
        }
        return "redirect:/tai-khoan";
    }

    @PostMapping("/{ma}/kich-hoat")
    public String kichHoat(@PathVariable String ma, RedirectAttributes ra) {
        TaiKhoan tk = taiKhoanService.kichHoat(ma);
        ra.addFlashAttribute("thanhCong", "Đã kích hoạt tài khoản " + tk.getTenDangNhap());
        return "redirect:/tai-khoan";
    }
}
