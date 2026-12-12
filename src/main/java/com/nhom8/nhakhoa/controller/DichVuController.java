package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.dto.DichVuForm;
import com.nhom8.nhakhoa.entity.DichVu;
import com.nhom8.nhakhoa.entity.enums.TrangThaiDichVu;
import com.nhom8.nhakhoa.service.DichVuService;
import com.nhom8.nhakhoa.service.NghiepVuException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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

/** Module Quản lý dịch vụ (UC20 - UC22), chỉ nhân viên phòng khám. */
@Controller
@RequestMapping("/dich-vu")
@RequiredArgsConstructor
public class DichVuController {

    private static final int KICH_THUOC_TRANG = 15;

    private final DichVuService dichVuService;

    @ModelAttribute("cacTrangThai")
    TrangThaiDichVu[] cacTrangThai() {
        return TrangThaiDichVu.values();
    }

    @GetMapping
    public String danhSach(@RequestParam(required = false) String tuKhoa,
                           @RequestParam(required = false) TrangThaiDichVu trangThai,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        var pageable = PageRequest.of(Math.max(page, 0), KICH_THUOC_TRANG,
                Sort.by(Sort.Order.asc("trangThai"), Sort.Order.asc("maDichVu")));
        model.addAttribute("trang", dichVuService.timKiem(tuKhoa, trangThai, pageable));
        model.addAttribute("tuKhoa", tuKhoa);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("soDangHoatDong", dichVuService.dem(TrangThaiDichVu.DANG_HOAT_DONG));
        model.addAttribute("soNgung", dichVuService.dem(TrangThaiDichVu.NGUNG));
        return "dichvu/danh-sach";
    }

    // ----- UC20 -----

    @GetMapping("/them")
    public String formThem(Model model) {
        model.addAttribute("form", new DichVuForm());
        return "dichvu/form";
    }

    @PostMapping("/them")
    public String them(@Valid @ModelAttribute("form") DichVuForm form, BindingResult ketQua, RedirectAttributes ra) {
        if (ketQua.hasErrors()) {
            return "dichvu/form";
        }
        try {
            DichVu dv = dichVuService.them(form);
            ra.addFlashAttribute("thanhCong", "Đã thêm dịch vụ " + dv.getTenDichVu() + " (" + dv.getMaDichVu() + ")");
            return "redirect:/dich-vu";
        } catch (NghiepVuException ex) {
            LoiForm.gan(ketQua, ex);
            return "dichvu/form";
        }
    }

    // ----- UC21 -----

    @GetMapping("/{ma}/sua")
    public String formSua(@PathVariable String ma, Model model) {
        DichVu dv = dichVuService.lay(ma);
        model.addAttribute("form", DichVuForm.tu(dv));
        return hienFormSua(dv, model);
    }

    @PostMapping("/{ma}/sua")
    public String sua(@PathVariable String ma, @Valid @ModelAttribute("form") DichVuForm form, BindingResult ketQua,
                      Model model, RedirectAttributes ra) {
        DichVu dv = dichVuService.lay(ma);
        if (ketQua.hasErrors()) {
            return hienFormSua(dv, model);
        }
        try {
            boolean doiGia = dv.getGia().compareTo(form.getGia()) != 0;
            dichVuService.capNhat(ma, form);
            ra.addFlashAttribute("thanhCong", "Đã cập nhật dịch vụ " + form.getTenDichVu().trim()
                    + (doiGia ? ". Giá mới áp dụng cho các hóa đơn lập từ bây giờ" : ""));
            return "redirect:/dich-vu";
        } catch (NghiepVuException ex) {
            LoiForm.gan(ketQua, ex);
            return hienFormSua(dv, model);
        }
    }

    private String hienFormSua(DichVu dv, Model model) {
        model.addAttribute("dichVu", dv);
        model.addAttribute("soLanThucHien", dichVuService.soLanThucHien(dv.getMaDichVu()));
        return "dichvu/form";
    }

    // ----- UC22 -----

    @PostMapping("/{ma}/ngung")
    public String ngung(@PathVariable String ma, @RequestParam(required = false) String quayLai,
                        RedirectAttributes ra) {
        try {
            DichVu dv = dichVuService.ngung(ma);
            ra.addFlashAttribute("thanhCong", "Đã ngưng dịch vụ " + dv.getTenDichVu()
                    + ". Dịch vụ không còn được chọn khi lập kế hoạch điều trị mới");
        } catch (NghiepVuException ex) {
            ra.addFlashAttribute("loi", ex.getMessage());
        }
        return "redirect:" + veTrang(ma, quayLai);
    }

    @PostMapping("/{ma}/kich-hoat")
    public String kichHoat(@PathVariable String ma, @RequestParam(required = false) String quayLai,
                           RedirectAttributes ra) {
        try {
            DichVu dv = dichVuService.kichHoat(ma);
            ra.addFlashAttribute("thanhCong", "Đã kích hoạt lại dịch vụ " + dv.getTenDichVu());
        } catch (NghiepVuException ex) {
            ra.addFlashAttribute("loi", ex.getMessage());
        }
        return "redirect:" + veTrang(ma, quayLai);
    }

    /** Thao tác từ trang cập nhật thì quay về trang đó, ngược lại về danh sách. */
    private static String veTrang(String ma, String quayLai) {
        return "sua".equals(quayLai) ? "/dich-vu/" + ma + "/sua" : "/dich-vu";
    }
}
