package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.config.NguoiDungDangNhap;
import com.nhom8.nhakhoa.dto.DichVuThucHienForm;
import com.nhom8.nhakhoa.dto.KeHoachForm;
import com.nhom8.nhakhoa.entity.DichVuThucHien;
import com.nhom8.nhakhoa.entity.GiaiDoanDieuTri;
import com.nhom8.nhakhoa.entity.KeHoachDieuTri;
import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiGiaiDoan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiKeHoach;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import com.nhom8.nhakhoa.service.BenhNhanService;
import com.nhom8.nhakhoa.service.DichVuService;
import com.nhom8.nhakhoa.service.KeHoachService;
import com.nhom8.nhakhoa.service.KeHoachService.ChiTietKeHoach;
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
 * Kế hoạch điều trị (UC16 - UC19). Bác sĩ lập kế hoạch và cập nhật giai đoạn; bác sĩ hoặc nhân viên ghi nhận
 * dịch vụ đã thực hiện; cả hai tra cứu hồ sơ điều trị.
 */
@Controller
@RequestMapping("/ke-hoach")
@RequiredArgsConstructor
public class KeHoachController {

    private static final int KICH_THUOC_TRANG = 10;

    private final KeHoachService keHoachService;
    private final BenhNhanService benhNhanService;
    private final DichVuService dichVuService;
    private final TaiKhoanService taiKhoanService;

    @ModelAttribute("cacBacSi")
    List<TaiKhoan> cacBacSi() {
        return taiKhoanService.bacSiDangHoatDong();
    }

    // ----- UC19: tra cứu hồ sơ điều trị -----

    @GetMapping
    public String danhSach(@RequestParam(required = false) String tuKhoa,
                           @RequestParam(required = false) String bacSi,
                           @RequestParam(required = false) TrangThaiKeHoach trangThai,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        var pageable = PageRequest.of(Math.max(page, 0), KICH_THUOC_TRANG,
                Sort.by(Sort.Order.desc("ngayLap"), Sort.Order.desc("maKeHoach")));
        model.addAttribute("trang", keHoachService.timKiem(tuKhoa, bacSi, trangThai, pageable));
        model.addAttribute("tuKhoa", tuKhoa);
        model.addAttribute("bacSi", bacSi);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("cacTrangThai", TrangThaiKeHoach.values());
        return "kehoach/danh-sach";
    }

    @GetMapping("/{ma}")
    public String chiTiet(@PathVariable String ma, @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model) {
        model.addAttribute("dvForm", new DichVuThucHienForm());
        return hienChiTiet(keHoachService.chiTiet(ma), null, nguoiDung, model);
    }

    // ----- UC16: lập kế hoạch -----

    @GetMapping("/moi")
    public String formMoi(@RequestParam String benhNhan, Model model, RedirectAttributes ra) {
        KeHoachForm form = new KeHoachForm();
        form.setMaBenhNhan(benhNhanService.lay(benhNhan).getMaBenhNhan());
        if (keHoachService.chanDoanGanNhat(benhNhan).isEmpty()) {
            ra.addFlashAttribute("loi", "Bệnh nhân chưa có kết quả khám và chẩn đoán, chưa thể lập kế hoạch điều trị");
            return "redirect:/benh-nhan/" + benhNhan;
        }
        model.addAttribute("form", form);
        return hienFormMoi(form, model);
    }

    @PostMapping("/moi")
    public String lapKeHoach(@Valid @ModelAttribute("form") KeHoachForm form, BindingResult ketQua,
                             @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                KeHoachDieuTri kh = keHoachService.lapKeHoach(form, nguoiDung.getMaTaiKhoan());
                ra.addFlashAttribute("thanhCong", "Đã lập kế hoạch điều trị " + kh.getMaKeHoach() + " với "
                        + kh.getGiaiDoans().size() + " giai đoạn");
                return "redirect:/ke-hoach/" + kh.getMaKeHoach();
            } catch (NghiepVuException ex) {
                LoiForm.gan(ketQua, ex);
            }
        }
        return hienFormMoi(form, model);
    }

    private String hienFormMoi(KeHoachForm form, Model model) {
        model.addAttribute("benhNhan", benhNhanService.lay(form.getMaBenhNhan()));
        model.addAttribute("chanDoan", keHoachService.chanDoanGanNhat(form.getMaBenhNhan()).orElse(null));
        model.addAttribute("cacDichVu", dichVuService.dangHoatDong());
        return "kehoach/form";
    }

    // ----- UC18: trạng thái giai đoạn -----

    @PostMapping("/{ma}/giai-doan/{maGiaiDoan}/trang-thai")
    public String capNhatTrangThai(@PathVariable String ma, @PathVariable String maGiaiDoan,
                                   @RequestParam TrangThaiGiaiDoan trangThai,
                                   @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, RedirectAttributes ra) {
        try {
            GiaiDoanDieuTri gd = keHoachService.capNhatTrangThaiGiaiDoan(ma, maGiaiDoan, trangThai, nguoiDung.getMaTaiKhoan());
            String thongBao = "Giai đoạn \"" + gd.getTenGiaiDoan() + "\" chuyển sang " + gd.getTrangThai().getNhan();
            if (gd.getKeHoach().getTrangThai() == TrangThaiKeHoach.HOAN_THANH) {
                thongBao += ". Mọi giai đoạn đã hoàn thành, kế hoạch điều trị đã hoàn thành";
            }
            ra.addFlashAttribute("thanhCong", thongBao);
        } catch (NghiepVuException ex) {
            ra.addFlashAttribute("loi", ex.getMessage());
        }
        return "redirect:/ke-hoach/" + ma + "#" + maGiaiDoan;
    }

    // ----- UC17: dịch vụ đã thực hiện theo giai đoạn -----

    @PostMapping("/{ma}/giai-doan/{maGiaiDoan}/dich-vu")
    public String ghiNhanDichVu(@PathVariable String ma, @PathVariable String maGiaiDoan,
                                @Valid @ModelAttribute("dvForm") DichVuThucHienForm dvForm, BindingResult ketQua,
                                @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                List<DichVuThucHien> ds = keHoachService.ghiNhanDichVu(ma, maGiaiDoan, dvForm, nguoiDung.getMaTaiKhoan());
                ra.addFlashAttribute("thanhCong", "Đã ghi nhận " + ds.size() + " lần " + ds.getFirst().getDichVu().getTenDichVu());
                return "redirect:/ke-hoach/" + ma + "#" + maGiaiDoan;
            } catch (NghiepVuException ex) {
                LoiForm.gan(ketQua, ex);
            }
        }
        return hienChiTiet(keHoachService.chiTiet(ma), maGiaiDoan, nguoiDung, model);
    }

    /** giaiDoanLoi: giai đoạn có form ghi nhận dịch vụ vừa báo lỗi (để mở sẵn form đó). */
    private String hienChiTiet(ChiTietKeHoach ct, String giaiDoanLoi, NguoiDungDangNhap nguoiDung, Model model) {
        model.addAttribute("ct", ct);
        model.addAttribute("kh", ct.keHoach());
        model.addAttribute("giaiDoanLoi", giaiDoanLoi);
        model.addAttribute("laBacSi", nguoiDung.getVaiTro() == VaiTro.BAC_SI);
        model.addAttribute("laBacSiPhuTrach", ct.keHoach().getBacSi().getMaTaiKhoan().equals(nguoiDung.getMaTaiKhoan()));
        model.addAttribute("cacTrangThaiGiaiDoan", TrangThaiGiaiDoan.values());
        return "kehoach/chi-tiet";
    }
}
