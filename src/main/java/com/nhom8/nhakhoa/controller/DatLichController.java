package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.dto.DatLichForm;
import com.nhom8.nhakhoa.entity.LichHen;
import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.service.LichHenService;
import com.nhom8.nhakhoa.service.NghiepVuException;
import com.nhom8.nhakhoa.service.TaiKhoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * UC09: trang đặt lịch trực tuyến công khai, không cần đăng nhập.
 * Chỉ hiển thị tên + chuyên môn bác sĩ, không lộ lịch hẹn hay dữ liệu bệnh nhân.
 */
@Controller
@RequestMapping("/dat-lich")
@RequiredArgsConstructor
public class DatLichController {

    private final LichHenService lichHenService;
    private final TaiKhoanService taiKhoanService;

    @ModelAttribute("cacBacSi")
    List<TaiKhoan> cacBacSi() {
        return taiKhoanService.bacSiDangHoatDong();
    }

    @ModelAttribute("cacGio")
    List<LocalTime> cacGio() {
        return LichHenService.KHUNG_GIO_TRUC_TUYEN;
    }

    @ModelAttribute("ngayToiThieu")
    LocalDate ngayToiThieu() {
        return LocalDate.now();
    }

    @ModelAttribute("ngayToiDa")
    LocalDate ngayToiDa() {
        return LocalDate.now().plusDays(LichHenService.SO_NGAY_DAT_TRUOC_TOI_DA);
    }

    @GetMapping
    public String form(Model model) {
        DatLichForm form = new DatLichForm();
        form.setNgay(LocalDate.now().plusDays(1));
        model.addAttribute("form", form);
        return "datlich/form";
    }

    @PostMapping
    public String gui(@Valid @ModelAttribute("form") DatLichForm form, BindingResult ketQua, RedirectAttributes ra) {
        if (ketQua.hasErrors()) {
            return "datlich/form";
        }
        try {
            LichHen lh = lichHenService.guiYeuCauTrucTuyen(form);
            ra.addFlashAttribute("maLichHen", lh.getMaLichHen());
            ra.addFlashAttribute("ngayGioHen", lh.getNgayGioHen());
            ra.addFlashAttribute("hoTen", lh.getHoTenLienHe());
            ra.addFlashAttribute("soDienThoai", lh.getSoDienThoaiLienHe());
            return "redirect:/dat-lich/thanh-cong";
        } catch (NghiepVuException ex) {
            LoiForm.gan(ketQua, ex);
            return "datlich/form";
        }
    }

    /** Chỉ xem được ngay sau khi gửi (dữ liệu lấy từ flash), tải lại trang thì quay về biểu mẫu. */
    @GetMapping("/thanh-cong")
    public String thanhCong(Model model) {
        if (!model.containsAttribute("maLichHen")) {
            return "redirect:/dat-lich";
        }
        return "datlich/thanh-cong";
    }
}
