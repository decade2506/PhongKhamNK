package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.config.NguoiDungDangNhap;
import com.nhom8.nhakhoa.dto.LichHenForm;
import com.nhom8.nhakhoa.entity.BenhNhan;
import com.nhom8.nhakhoa.entity.LichHen;
import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiLichHen;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import com.nhom8.nhakhoa.service.BenhNhanService;
import com.nhom8.nhakhoa.service.LichHenService;
import com.nhom8.nhakhoa.service.LichHenService.TieuChi;
import com.nhom8.nhakhoa.service.NghiepVuException;
import com.nhom8.nhakhoa.service.TaiKhoanService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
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
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Module Lịch hẹn (UC08, UC10 - UC13). Nhân viên tạo/sửa/xác nhận/hủy; bác sĩ chỉ tra cứu và xem.
 * Trang đặt lịch trực tuyến (UC09) nằm ở {@link DatLichController}.
 */
@Controller
@RequestMapping("/lich-hen")
@RequiredArgsConstructor
public class LichHenController {

    private static final int KICH_THUOC_TRANG = 15;
    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private final LichHenService lichHenService;
    private final TaiKhoanService taiKhoanService;
    private final BenhNhanService benhNhanService;

    @ModelAttribute("cacBacSi")
    List<TaiKhoan> cacBacSi() {
        return taiKhoanService.bacSiDangHoatDong();
    }

    @ModelAttribute("cacTrangThai")
    TrangThaiLichHen[] cacTrangThai() {
        return TrangThaiLichHen.values();
    }

    /**
     * UC13: tra cứu lịch hẹn. Mở trang lần đầu (không có tham số) thì xem từ hôm nay trở đi;
     * bác sĩ mặc định chỉ thấy lịch hẹn của mình.
     */
    @GetMapping
    public String danhSach(@RequestParam(required = false) String tuKhoa,
                           @RequestParam(required = false) String bacSi,
                           @RequestParam(required = false) TrangThaiLichHen trangThai,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
                           @RequestParam(defaultValue = "0") int page,
                           @AuthenticationPrincipal NguoiDungDangNhap nguoiDung,
                           HttpServletRequest request, Model model) {
        if (request.getParameterMap().isEmpty()) {
            tuNgay = LocalDate.now();
            if (nguoiDung.getVaiTro() == VaiTro.BAC_SI) {
                bacSi = nguoiDung.getMaTaiKhoan();
            }
        }
        var pageable = PageRequest.of(Math.max(page, 0), KICH_THUOC_TRANG,
                Sort.by(Sort.Order.asc("ngayGioHen"), Sort.Order.asc("maLichHen")));
        model.addAttribute("trang", lichHenService.timKiem(new TieuChi(tuKhoa, bacSi, trangThai, tuNgay, denNgay), pageable));
        model.addAttribute("tuKhoa", tuKhoa);
        model.addAttribute("bacSi", bacSi);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        model.addAttribute("homNay", LocalDate.now());
        model.addAttribute("soChoXacNhan", lichHenService.demChoXacNhan());
        return "lichhen/danh-sach";
    }

    @GetMapping("/{ma}")
    public String chiTiet(@PathVariable String ma, Model model) {
        model.addAttribute("lichHen", lichHenService.lay(ma));
        return "lichhen/chi-tiet";
    }

    // ----- UC08: tạo lịch hẹn -----

    @GetMapping("/tao")
    public String formTao(@RequestParam(required = false) String benhNhan, Model model) {
        LichHenForm form = new LichHenForm();
        if (benhNhan != null) {
            form.setMaBenhNhan(benhNhanService.lay(benhNhan).getMaBenhNhan());
        }
        form.setNgay(LocalDate.now());
        return hienForm(form, model);
    }

    @PostMapping("/tao")
    public String tao(@Valid @ModelAttribute("form") LichHenForm form, BindingResult ketQua,
                      @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model, RedirectAttributes ra) {
        if (ketQua.hasErrors()) {
            return hienForm(form, model);
        }
        try {
            LichHen lh = lichHenService.taoLichHen(form, nguoiDung.getMaTaiKhoan());
            ra.addFlashAttribute("thanhCong", "Đã tạo lịch hẹn " + lh.getMaLichHen() + " cho " + lh.tenHienThi()
                    + ", đang chờ xác nhận");
            return "redirect:/lich-hen/" + lh.getMaLichHen();
        } catch (NghiepVuException ex) {
            LoiForm.gan(ketQua, ex);
            return hienForm(form, model);
        }
    }

    // ----- UC11: cập nhật lịch hẹn -----

    @GetMapping("/{ma}/sua")
    public String formSua(@PathVariable String ma, Model model, RedirectAttributes ra) {
        LichHen lh = lichHenService.lay(ma);
        if (lh.daHuy()) {
            ra.addFlashAttribute("loi", "Không thể cập nhật lịch hẹn đã hủy");
            return "redirect:/lich-hen/" + ma;
        }
        model.addAttribute("lichHen", lh);
        return hienForm(LichHenForm.tu(lh), model);
    }

    @PostMapping("/{ma}/sua")
    public String sua(@PathVariable String ma, @Valid @ModelAttribute("form") LichHenForm form, BindingResult ketQua,
                      Model model, RedirectAttributes ra) {
        model.addAttribute("lichHen", lichHenService.lay(ma));
        if (ketQua.hasErrors()) {
            return hienForm(form, model);
        }
        try {
            lichHenService.capNhat(ma, form);
            ra.addFlashAttribute("thanhCong", "Đã cập nhật lịch hẹn " + ma);
            return "redirect:/lich-hen/" + ma;
        } catch (NghiepVuException ex) {
            LoiForm.gan(ketQua, ex);
            return hienForm(form, model);
        }
    }

    private String hienForm(LichHenForm form, Model model) {
        model.addAttribute("form", form);
        if (form.getMaBenhNhan() != null && !form.getMaBenhNhan().isBlank()) {
            try {
                model.addAttribute("benhNhanChon", benhNhanService.lay(form.getMaBenhNhan()));
            } catch (RuntimeException ignored) {
                // Mã bệnh nhân sai: để người dùng chọn lại
            }
        }
        return "lichhen/form";
    }

    // ----- UC10: xác nhận / hủy -----

    @PostMapping("/{ma}/xac-nhan")
    public String xacNhan(@PathVariable String ma, RedirectAttributes ra) {
        try {
            LichHen lh = lichHenService.xacNhan(ma);
            ra.addFlashAttribute("thanhCong", "Đã xác nhận lịch hẹn " + ma + " của " + lh.tenHienThi());
        } catch (NghiepVuException ex) {
            ra.addFlashAttribute("loi", ex.getMessage());
        }
        return "redirect:/lich-hen/" + ma;
    }

    @PostMapping("/{ma}/huy")
    public String huy(@PathVariable String ma, RedirectAttributes ra) {
        try {
            lichHenService.huy(ma);
            ra.addFlashAttribute("thanhCong", "Đã hủy lịch hẹn " + ma + ". Khung giờ đã được giải phóng");
        } catch (NghiepVuException ex) {
            ra.addFlashAttribute("loi", ex.getMessage());
        }
        return "redirect:/lich-hen/" + ma;
    }

    // ----- Dữ liệu JSON cho form (gọi bằng fetch trong lich-hen.js) -----

    public record KhungGioJson(String gio, boolean trong, String lyDo) {
    }

    public record CaJson(String batDau, String ketThuc, List<KhungGioJson> khungGios) {
    }

    public record BenhNhanJson(String ma, String hoTen, String soDienThoai, Integer namSinh) {
    }

    /** UC12: khung giờ trống của bác sĩ trong ngày. */
    @GetMapping("/khung-gio")
    @ResponseBody
    public List<CaJson> khungGio(@RequestParam String bacSi,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay,
                                 @RequestParam(required = false) String boQua) {
        return lichHenService.layKhungGio(bacSi, ngay, boQua).stream()
                .map(ca -> new CaJson(ca.batDau().format(HH_MM), ca.ketThuc().format(HH_MM),
                        ca.khungGios().stream()
                                .map(k -> new KhungGioJson(k.gio().format(HH_MM), k.trong(), k.lyDoBan()))
                                .toList()))
                .toList();
    }

    /** Tìm nhanh bệnh nhân để chọn trong form lịch hẹn. */
    @GetMapping("/tim-benh-nhan")
    @ResponseBody
    public List<BenhNhanJson> timBenhNhan(@RequestParam(defaultValue = "") String q) {
        if (q.isBlank()) {
            return List.of();
        }
        return benhNhanService.timKiem(q, PageRequest.of(0, 8, Sort.by("hoTen"))).stream()
                .map(LichHenController::json)
                .toList();
    }

    private static BenhNhanJson json(BenhNhan bn) {
        return new BenhNhanJson(bn.getMaBenhNhan(), bn.getHoTen(), bn.getSoDienThoai(),
                bn.getNgaySinh() == null ? null : bn.getNgaySinh().getYear());
    }
}
