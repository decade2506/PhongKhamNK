package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.config.NguoiDungDangNhap;
import com.nhom8.nhakhoa.dto.LichLamViecForm;
import com.nhom8.nhakhoa.entity.LichLamViec;
import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import com.nhom8.nhakhoa.service.LichLamViecService;
import com.nhom8.nhakhoa.service.LichLamViecService.KetQuaTaoCa;
import com.nhom8.nhakhoa.service.NghiepVuException;
import com.nhom8.nhakhoa.service.TaiKhoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
import org.springframework.web.util.UriComponentsBuilder;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/** Lịch làm việc bác sĩ theo tuần. Quản trị viên và nhân viên thêm/xóa ca, bác sĩ chỉ xem. */
@Controller
@RequestMapping("/lich-lam-viec")
@RequiredArgsConstructor
public class LichLamViecController {

    private final LichLamViecService lichLamViecService;
    private final TaiKhoanService taiKhoanService;

    @ModelAttribute("cacBacSi")
    List<TaiKhoan> cacBacSi() {
        return taiKhoanService.bacSiDangHoatDong();
    }

    @GetMapping
    public String theoTuan(@RequestParam(required = false) String bacSi,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuan,
                           @AuthenticationPrincipal NguoiDungDangNhap nguoiDung,
                           Model model) {
        // Bác sĩ mở trang lần đầu thì mặc định xem lịch của chính mình
        if (bacSi == null && nguoiDung.getVaiTro() == VaiTro.BAC_SI) {
            bacSi = nguoiDung.getMaTaiKhoan();
        }
        String maBacSi = (bacSi == null || bacSi.isBlank()) ? null : bacSi;
        LocalDate thuHai = (tuan == null ? LocalDate.now() : tuan).with(DayOfWeek.MONDAY);
        List<LocalDate> cacNgay = IntStream.range(0, 7).mapToObj(thuHai::plusDays).toList();

        List<LichLamViec> cacCa = lichLamViecService.trongKhoang(maBacSi, thuHai, thuHai.plusDays(6));
        List<TaiKhoan> bacSiHienThi = maBacSi == null
                ? cacBacSi()
                : List.of(taiKhoanService.lay(maBacSi));

        List<HangLich> hang = new ArrayList<>();
        for (TaiKhoan bs : bacSiHienThi) {
            List<List<LichLamViec>> theoNgay = cacNgay.stream()
                    .map(ngay -> cacCa.stream()
                            .filter(ca -> ca.getBacSi().getMaTaiKhoan().equals(bs.getMaTaiKhoan()) && ca.getNgay().equals(ngay))
                            .toList())
                    .toList();
            hang.add(new HangLich(bs, theoNgay));
        }

        model.addAttribute("bacSi", maBacSi);
        model.addAttribute("thuHai", thuHai);
        model.addAttribute("cacNgay", cacNgay);
        model.addAttribute("homNay", LocalDate.now());
        model.addAttribute("hang", hang);
        return "lichlamviec/tuan";
    }

    @GetMapping("/tao")
    public String formTao(@RequestParam(required = false) String bacSi,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuan,
                          Model model) {
        LocalDate thuHai = (tuan == null ? LocalDate.now() : tuan).with(DayOfWeek.MONDAY);
        LichLamViecForm form = new LichLamViecForm();
        form.setMaBacSi(bacSi);
        form.setTuNgay(thuHai);
        form.setDenNgay(thuHai.plusWeeks(4).minusDays(1));
        form.setGioBatDau(LocalTime.of(8, 0));
        form.setGioKetThuc(LocalTime.of(12, 0));
        model.addAttribute("form", form);
        model.addAttribute("cacThu", DayOfWeek.values());
        return "lichlamviec/tao";
    }

    @PostMapping("/tao")
    public String tao(@Valid @ModelAttribute("form") LichLamViecForm form, BindingResult ketQua,
                      Model model, RedirectAttributes ra) {
        model.addAttribute("cacThu", DayOfWeek.values());
        if (ketQua.hasErrors()) {
            return "lichlamviec/tao";
        }
        try {
            KetQuaTaoCa kq = lichLamViecService.taoHangLoat(form);
            String thongBao = "Đã tạo " + kq.daTao() + " ca làm việc";
            if (kq.boQua() > 0) {
                thongBao += ", bỏ qua " + kq.boQua() + " ngày đã có ca trùng giờ";
            }
            ra.addFlashAttribute(kq.daTao() > 0 ? "thanhCong" : "loi", thongBao);
            return "redirect:" + urlTuan(form.getMaBacSi(), form.getTuNgay());
        } catch (NghiepVuException ex) {
            LoiForm.gan(ketQua, ex);
            return "lichlamviec/tao";
        }
    }

    @PostMapping("/{maLLV}/xoa")
    public String xoa(@PathVariable Integer maLLV,
                      @RequestParam(required = false) String bacSi,
                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuan,
                      RedirectAttributes ra) {
        try {
            lichLamViecService.xoa(maLLV);
            ra.addFlashAttribute("thanhCong", "Đã xóa ca làm việc");
        } catch (NghiepVuException ex) {
            ra.addFlashAttribute("loi", ex.getMessage());
        }
        return "redirect:" + urlTuan(bacSi, tuan);
    }

    private static String urlTuan(String bacSi, LocalDate tuan) {
        return UriComponentsBuilder.fromPath("/lich-lam-viec")
                .queryParamIfPresent("bacSi", Optional.ofNullable(bacSi).filter(s -> !s.isBlank()))
                .queryParamIfPresent("tuan", Optional.ofNullable(tuan).map(t -> t.with(DayOfWeek.MONDAY)))
                .build().toUriString();
    }

    /** Một hàng của bảng tuần: bác sĩ và danh sách ca theo từng ngày (thứ hai → chủ nhật). */
    public record HangLich(TaiKhoan bacSi, List<List<LichLamViec>> theoNgay) {
    }
}
