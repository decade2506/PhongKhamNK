package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.config.NguoiDungDangNhap;
import com.nhom8.nhakhoa.dto.DichVuThucHienForm;
import com.nhom8.nhakhoa.dto.LanKhamForm;
import com.nhom8.nhakhoa.entity.DichVuThucHien;
import com.nhom8.nhakhoa.entity.LanKham;
import com.nhom8.nhakhoa.entity.LichHen;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import com.nhom8.nhakhoa.service.BenhNhanService;
import com.nhom8.nhakhoa.service.DichVuService;
import com.nhom8.nhakhoa.service.KhamService;
import com.nhom8.nhakhoa.service.KhamService.ChiTietKham;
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

import java.util.List;

/**
 * Module Khám bệnh (UC14, UC15, UC17 cho dịch vụ chẩn đoán).
 * Bác sĩ ghi nhận; nhân viên xem và ghi nhận dịch vụ chẩn đoán (xem SecurityConfig).
 */
@Controller
@RequestMapping("/kham")
@RequiredArgsConstructor
public class KhamController {

    private static final int SO_LAN_KHAM_GAN_DAY = 10;

    private final KhamService khamService;
    private final BenhNhanService benhNhanService;
    private final DichVuService dichVuService;
    private final TaiKhoanService taiKhoanService;

    /** Bệnh nhân hôm nay (lịch hẹn đã xác nhận) + tìm bệnh nhân đến khám trực tiếp + lần khám gần đây. */
    @GetMapping
    public String homNay(@RequestParam(required = false) String tuKhoa,
                         @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model) {
        boolean laBacSi = nguoiDung.getVaiTro() == VaiTro.BAC_SI;
        String maBacSi = laBacSi ? nguoiDung.getMaTaiKhoan() : null;
        model.addAttribute("laBacSi", laBacSi);
        model.addAttribute("homNay", khamService.homNay(maBacSi));
        model.addAttribute("ganDay", khamService.ganDay(maBacSi, SO_LAN_KHAM_GAN_DAY));
        model.addAttribute("tuKhoa", tuKhoa);
        if (laBacSi && tuKhoa != null && !tuKhoa.isBlank()) {
            model.addAttribute("ketQuaTim", benhNhanService.timKiem(tuKhoa, PageRequest.of(0, 8, Sort.by("hoTen"))).getContent());
        }
        return "kham/hom-nay";
    }

    // ----- UC14 -----

    @GetMapping("/moi")
    public String formMoi(@RequestParam(required = false) String lichHen, @RequestParam(required = false) String benhNhan,
                          Model model, RedirectAttributes ra) {
        LanKhamForm form = new LanKhamForm();
        try {
            if (lichHen != null) {
                LichHen lh = khamService.kiemTraLichHenDeKham(lichHen);
                form.setLyDoKham(lh.getLyDoKham());
                model.addAttribute("lichHen", lh);
                model.addAttribute("benhNhan", lh.getBenhNhan());
            } else if (benhNhan != null) {
                model.addAttribute("benhNhan", benhNhanService.lay(benhNhan));
            } else {
                return "redirect:/kham";
            }
        } catch (NghiepVuException ex) {
            ra.addFlashAttribute("loi", ex.getMessage());
            return "redirect:/kham";
        }
        model.addAttribute("form", form);
        return "kham/moi";
    }

    @PostMapping("/moi")
    public String taoMoi(@RequestParam(required = false) String lichHen, @RequestParam(required = false) String benhNhan,
                         @Valid @ModelAttribute("form") LanKhamForm form, BindingResult ketQua,
                         @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model, RedirectAttributes ra) {
        if (ketQua.hasErrors()) {
            if (lichHen != null) {
                LichHen lh = khamService.kiemTraLichHenDeKham(lichHen);
                model.addAttribute("lichHen", lh);
                model.addAttribute("benhNhan", lh.getBenhNhan());
            } else {
                model.addAttribute("benhNhan", benhNhanService.lay(benhNhan));
            }
            return "kham/moi";
        }
        try {
            LanKham lk = khamService.batDauKham(lichHen, benhNhan, form, nguoiDung.getMaTaiKhoan());
            ra.addFlashAttribute("thanhCong", "Đã tạo lần khám " + lk.getMaLanKham() + ". Ghi nhận kết quả và chẩn đoán bên dưới");
            return "redirect:/kham/" + lk.getMaLanKham();
        } catch (NghiepVuException ex) {
            ra.addFlashAttribute("loi", ex.getMessage());
            return "redirect:/kham";
        }
    }

    // ----- UC15: chi tiết lần khám, kết quả và chẩn đoán -----

    @GetMapping("/{ma}")
    public String chiTiet(@PathVariable String ma, @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model) {
        ChiTietKham ct = khamService.chiTiet(ma);
        model.addAttribute("form", LanKhamForm.tu(ct.lanKham()));
        model.addAttribute("dvForm", new DichVuThucHienForm());
        return hienChiTiet(ct, nguoiDung, model);
    }

    @PostMapping("/{ma}")
    public String capNhat(@PathVariable String ma, @Valid @ModelAttribute("form") LanKhamForm form, BindingResult ketQua,
                          @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                khamService.capNhat(ma, form, nguoiDung.getMaTaiKhoan());
                ra.addFlashAttribute("thanhCong", "Đã lưu kết quả khám và chẩn đoán");
                return "redirect:/kham/" + ma;
            } catch (NghiepVuException ex) {
                LoiForm.gan(ketQua, ex);
            }
        }
        model.addAttribute("dvForm", new DichVuThucHienForm());
        return hienChiTiet(khamService.chiTiet(ma), nguoiDung, model);
    }

    // ----- UC17: dịch vụ chẩn đoán trong lần khám -----

    @PostMapping("/{ma}/dich-vu")
    public String ghiNhanDichVu(@PathVariable String ma, @Valid @ModelAttribute("dvForm") DichVuThucHienForm dvForm,
                                BindingResult ketQua, @AuthenticationPrincipal NguoiDungDangNhap nguoiDung,
                                Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                List<DichVuThucHien> ds = khamService.ghiNhanDichVuChanDoan(ma, dvForm, nguoiDung.getMaTaiKhoan());
                ra.addFlashAttribute("thanhCong", "Đã ghi nhận " + ds.size() + " dịch vụ " + ds.getFirst().getDichVu().getTenDichVu());
                return "redirect:/kham/" + ma + "#dich-vu";
            } catch (NghiepVuException ex) {
                LoiForm.gan(ketQua, ex);
            }
        }
        ChiTietKham ct = khamService.chiTiet(ma);
        model.addAttribute("form", LanKhamForm.tu(ct.lanKham()));
        return hienChiTiet(ct, nguoiDung, model);
    }

    private String hienChiTiet(ChiTietKham ct, NguoiDungDangNhap nguoiDung, Model model) {
        model.addAttribute("kham", ct.lanKham());
        model.addAttribute("dichVuChanDoans", ct.dichVuChanDoans());
        model.addAttribute("duocSua", ct.lanKham().getBacSi().getMaTaiKhoan().equals(nguoiDung.getMaTaiKhoan()));
        model.addAttribute("laBacSi", nguoiDung.getVaiTro() == VaiTro.BAC_SI);
        model.addAttribute("cacTinhTrang", KhamService.CAC_TINH_TRANG_RANG);
        model.addAttribute("cacDichVu", dichVuService.dangHoatDong());
        model.addAttribute("cacBacSi", taiKhoanService.bacSiDangHoatDong());
        return "kham/chi-tiet";
    }
}
