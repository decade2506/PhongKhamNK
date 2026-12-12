package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.dto.BenhNhanForm;
import com.nhom8.nhakhoa.entity.BenhNhan;
import com.nhom8.nhakhoa.service.BenhNhanDaTonTaiException;
import com.nhom8.nhakhoa.service.BenhNhanService;
import com.nhom8.nhakhoa.service.NghiepVuException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.LocalDate;
import java.util.List;

/**
 * Module Quản lý bệnh nhân (UC02 - UC04, trang hồ sơ).
 * Nhân viên thêm/sửa; bác sĩ chỉ tra cứu và xem hồ sơ (xem SecurityConfig).
 */
@Controller
@RequestMapping("/benh-nhan")
@RequiredArgsConstructor
public class BenhNhanController {

    private static final int KICH_THUOC_TRANG = 10;

    private final BenhNhanService benhNhanService;

    @ModelAttribute("cacGioiTinh")
    List<String> cacGioiTinh() {
        return List.of("Nam", "Nữ", "Khác");
    }

    /** UC04: tra cứu bệnh nhân. Mới tạo hồ sơ hiện trước. */
    @GetMapping
    public String danhSach(@RequestParam(required = false) String tuKhoa,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        var pageable = PageRequest.of(Math.max(page, 0), KICH_THUOC_TRANG,
                Sort.by(Sort.Order.desc("ngayTaoHoSo"), Sort.Order.desc("maBenhNhan")));
        model.addAttribute("trang", benhNhanService.timKiem(tuKhoa, pageable));
        model.addAttribute("tuKhoa", tuKhoa);
        return "benhnhan/danh-sach";
    }

    @GetMapping("/them")
    public String formThem(@RequestParam(required = false) String hoTen,
                           @RequestParam(required = false) String soDienThoai, Model model) {
        // Điền sẵn khi tạo hồ sơ từ một lịch hẹn của người chưa có hồ sơ
        BenhNhanForm form = new BenhNhanForm();
        form.setHoTen(hoTen);
        form.setSoDienThoai(soDienThoai);
        model.addAttribute("form", form);
        return "benhnhan/form";
    }

    /** UC02: thêm bệnh nhân; trùng số điện thoại thì gợi ý chuyển sang cập nhật hồ sơ đã có. */
    @PostMapping("/them")
    public String them(@Valid @ModelAttribute("form") BenhNhanForm form, BindingResult ketQua,
                       Model model, RedirectAttributes ra) {
        if (ketQua.hasErrors()) {
            return "benhnhan/form";
        }
        try {
            BenhNhan bn = benhNhanService.them(form);
            ra.addFlashAttribute("thanhCong", "Đã thêm bệnh nhân " + bn.getHoTen() + " (" + bn.getMaBenhNhan() + ")");
            return "redirect:/benh-nhan/" + bn.getMaBenhNhan();
        } catch (BenhNhanDaTonTaiException ex) {
            LoiForm.gan(ketQua, ex);
            model.addAttribute("benhNhanTrung", ex);
            return "benhnhan/form";
        } catch (NghiepVuException ex) {
            LoiForm.gan(ketQua, ex);
            return "benhnhan/form";
        }
    }

    /** Hồ sơ bệnh nhân: thông tin, lịch hẹn, lịch sử khám, kế hoạch điều trị, hóa đơn. */
    @GetMapping("/{ma}")
    public String chiTiet(@PathVariable String ma,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
                          Model model) {
        // tuNgay, denNgay: lọc tiến trình điều trị theo khoảng thời gian (UC07)
        model.addAttribute("hoSo", benhNhanService.hoSo(ma, tuNgay, denNgay));
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        return "benhnhan/chi-tiet";
    }

    @GetMapping("/{ma}/sua")
    public String formSua(@PathVariable String ma, Model model) {
        BenhNhan bn = benhNhanService.lay(ma);
        model.addAttribute("benhNhan", bn);
        model.addAttribute("form", BenhNhanForm.tu(bn));
        return "benhnhan/form";
    }

    /** UC03: cập nhật bệnh nhân. */
    @PostMapping("/{ma}/sua")
    public String sua(@PathVariable String ma, @Valid @ModelAttribute("form") BenhNhanForm form, BindingResult ketQua,
                      Model model, RedirectAttributes ra) {
        model.addAttribute("benhNhan", benhNhanService.lay(ma));
        if (ketQua.hasErrors()) {
            return "benhnhan/form";
        }
        try {
            BenhNhan bn = benhNhanService.capNhat(ma, form);
            ra.addFlashAttribute("thanhCong", "Đã cập nhật thông tin bệnh nhân " + bn.getHoTen());
            return "redirect:/benh-nhan/" + ma;
        } catch (NghiepVuException ex) {
            LoiForm.gan(ketQua, ex);
            return "benhnhan/form";
        }
    }
}
