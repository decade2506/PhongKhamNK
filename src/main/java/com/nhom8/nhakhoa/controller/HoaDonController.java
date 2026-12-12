package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.config.GiaoDienHelper;
import com.nhom8.nhakhoa.config.NguoiDungDangNhap;
import com.nhom8.nhakhoa.dto.HuyHoaDonForm;
import com.nhom8.nhakhoa.dto.ThanhToanForm;
import com.nhom8.nhakhoa.entity.HoaDon;
import com.nhom8.nhakhoa.entity.ThanhToan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiHoaDon;
import com.nhom8.nhakhoa.service.BenhNhanService;
import com.nhom8.nhakhoa.service.HoaDonService;
import com.nhom8.nhakhoa.service.HoaDonService.TieuChi;
import com.nhom8.nhakhoa.service.NghiepVuException;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/** Hóa đơn và thanh toán (UC23 - UC28), dành cho nhân viên phòng khám. */
@Controller
@RequestMapping("/hoa-don")
@RequiredArgsConstructor
public class HoaDonController {

    private static final int KICH_THUOC_TRANG = 10;

    private final HoaDonService hoaDonService;
    private final BenhNhanService benhNhanService;

    // ----- UC25, UC26, UC28: tra cứu và đối chiếu -----

    @GetMapping
    public String danhSach(@RequestParam(required = false) String tuKhoa,
                           @RequestParam(required = false) TrangThaiHoaDon trangThai,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        TieuChi tc = new TieuChi(tuKhoa, trangThai, tuNgay, denNgay);
        var pageable = PageRequest.of(Math.max(page, 0), KICH_THUOC_TRANG,
                Sort.by(Sort.Order.desc("ngayLap"), Sort.Order.desc("maHoaDon")));
        model.addAttribute("trang", hoaDonService.timKiem(tc, pageable));
        model.addAttribute("doiChieu", hoaDonService.doiChieu(tc));
        model.addAttribute("tuKhoa", tuKhoa);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        model.addAttribute("cacTrangThai", TrangThaiHoaDon.values());
        return "hoadon/danh-sach";
    }

    @GetMapping("/{ma}")
    public String chiTiet(@PathVariable String ma, Model model) {
        model.addAttribute("ttForm", new ThanhToanForm());
        model.addAttribute("huyForm", new HuyHoaDonForm());
        return hienChiTiet(ma, model);
    }

    // ----- UC23: lập hóa đơn -----

    /** Không chọn bệnh nhân: danh sách bệnh nhân đang có dịch vụ chưa lập hóa đơn. Có: chọn dịch vụ để lập. */
    @GetMapping("/lap")
    public String formLap(@RequestParam(required = false) String benhNhan, Model model) {
        if (benhNhan == null || benhNhan.isBlank()) {
            model.addAttribute("choLap", hoaDonService.benhNhanChoLap());
            return "hoadon/cho-lap";
        }
        return hienFormLap(benhNhan, List.of(), null, model);
    }

    @PostMapping("/lap")
    public String lapHoaDon(@RequestParam String maBenhNhan,
                            @RequestParam(name = "dichVu", required = false) List<String> dichVus,
                            @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model, RedirectAttributes ra) {
        try {
            HoaDon hd = hoaDonService.lapHoaDon(maBenhNhan, dichVus, nguoiDung.getMaTaiKhoan());
            ra.addFlashAttribute("thanhCong", "Đã lập hóa đơn " + hd.getMaHoaDon() + " gồm " + hd.getChiTiets().size()
                    + " dịch vụ, tổng " + GiaoDienHelper.dinhDangTien(hd.getTongTien()));
            return "redirect:/hoa-don/" + hd.getMaHoaDon();
        } catch (NghiepVuException ex) {
            return hienFormLap(maBenhNhan, dichVus == null ? List.of() : dichVus, ex.getMessage(), model);
        }
    }

    private String hienFormLap(String maBenhNhan, List<String> daChon, String loi, Model model) {
        model.addAttribute("benhNhan", benhNhanService.lay(maBenhNhan));
        model.addAttribute("cacDichVu", hoaDonService.dichVuChuaLap(maBenhNhan));
        model.addAttribute("daChon", daChon);
        model.addAttribute("loiLap", loi);
        return "hoadon/lap";
    }

    // ----- UC27: ghi nhận thanh toán -----

    @PostMapping("/{ma}/thanh-toan")
    public String thanhToan(@PathVariable String ma, @Valid @ModelAttribute("ttForm") ThanhToanForm ttForm, BindingResult ketQua,
                            @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                ThanhToan tt = hoaDonService.ghiNhanThanhToan(ma, ttForm.getSoTien(), nguoiDung.getMaTaiKhoan());
                HoaDon hd = tt.getHoaDon();
                ra.addFlashAttribute("thanhCong", "Đã ghi nhận thanh toán " + GiaoDienHelper.dinhDangTien(tt.getSoTien())
                        + ". Hóa đơn " + hd.getMaHoaDon() + ": " + hd.getTrangThai().getNhan());
                return "redirect:/hoa-don/" + ma;
            } catch (NghiepVuException ex) {
                LoiForm.gan(ketQua, ex);
            }
        }
        model.addAttribute("huyForm", new HuyHoaDonForm());
        return hienChiTiet(ma, model);
    }

    // ----- UC24: hủy hóa đơn -----

    @PostMapping("/{ma}/huy")
    public String huy(@PathVariable String ma, @Valid @ModelAttribute("huyForm") HuyHoaDonForm huyForm, BindingResult ketQua,
                      Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                hoaDonService.huy(ma, huyForm.getLyDo());
                ra.addFlashAttribute("thanhCong", "Đã hủy hóa đơn " + ma + ". Các dịch vụ trong hóa đơn có thể được lập lại");
                return "redirect:/hoa-don/" + ma;
            } catch (NghiepVuException ex) {
                LoiForm.gan(ketQua, ex);
            }
        }
        model.addAttribute("ttForm", new ThanhToanForm());
        model.addAttribute("moHuy", true);
        return hienChiTiet(ma, model);
    }

    private String hienChiTiet(String ma, Model model) {
        model.addAttribute("hd", hoaDonService.chiTiet(ma));
        return "hoadon/chi-tiet";
    }
}
