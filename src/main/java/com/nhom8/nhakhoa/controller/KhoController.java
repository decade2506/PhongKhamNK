package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.config.NguoiDungDangNhap;
import com.nhom8.nhakhoa.dto.PhieuNhapForm;
import com.nhom8.nhakhoa.dto.PhieuXuatForm;
import com.nhom8.nhakhoa.dto.VatTuForm;
import com.nhom8.nhakhoa.entity.PhieuNhapKho;
import com.nhom8.nhakhoa.entity.PhieuXuatKho;
import com.nhom8.nhakhoa.entity.VatTuYTe;
import com.nhom8.nhakhoa.service.KhoService;
import com.nhom8.nhakhoa.service.KhoService.LocHan;
import com.nhom8.nhakhoa.service.KhoService.MucTon;
import com.nhom8.nhakhoa.service.KhoService.TonKho;
import com.nhom8.nhakhoa.service.NghiepVuException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Kho vật tư y tế (UC29 - UC34), dành cho nhân viên phòng khám. */
@Controller
@RequestMapping("/kho")
@RequiredArgsConstructor
public class KhoController {

    private final KhoService khoService;

    // ----- UC33: theo dõi tồn kho -----

    @GetMapping
    public String tonKho(@RequestParam(required = false) String tuKhoa,
                         @RequestParam(required = false) String loai,
                         @RequestParam(required = false) MucTon muc, Model model) {
        model.addAttribute("dsTon", khoService.tonKho(tuKhoa, loai, muc));
        model.addAttribute("canhBao", khoService.canhBao());
        model.addAttribute("cacLoai", khoService.cacLoai());
        model.addAttribute("tuKhoa", tuKhoa);
        model.addAttribute("loai", loai);
        model.addAttribute("muc", muc);
        return "kho/ton-kho";
    }

    @GetMapping("/vat-tu/{ma}")
    public String chiTiet(@PathVariable String ma, Model model) {
        model.addAttribute("ton", khoService.chiTiet(ma));
        model.addAttribute("lichSu", khoService.lichSu(ma));
        return "kho/chi-tiet";
    }

    // ----- UC29, UC30: thêm / cập nhật vật tư -----

    @GetMapping("/vat-tu/them")
    public String formThem(Model model) {
        model.addAttribute("form", new VatTuForm());
        return hienFormVatTu(null, model);
    }

    @PostMapping("/vat-tu/them")
    public String them(@Valid @ModelAttribute("form") VatTuForm form, BindingResult ketQua, Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                VatTuYTe vt = khoService.them(form);
                ra.addFlashAttribute("thanhCong", "Đã thêm vật tư " + vt.getTenVatTu() + " (" + vt.getMaVatTu()
                        + ") với tồn ban đầu bằng 0. Lập phiếu nhập để đưa hàng vào kho");
                return "redirect:/kho/vat-tu/" + vt.getMaVatTu();
            } catch (NghiepVuException ex) {
                LoiForm.gan(ketQua, ex);
            }
        }
        return hienFormVatTu(null, model);
    }

    @GetMapping("/vat-tu/{ma}/sua")
    public String formSua(@PathVariable String ma, Model model) {
        VatTuYTe vt = khoService.lay(ma);
        model.addAttribute("form", VatTuForm.tu(vt));
        return hienFormVatTu(vt, model);
    }

    @PostMapping("/vat-tu/{ma}/sua")
    public String capNhat(@PathVariable String ma, @Valid @ModelAttribute("form") VatTuForm form, BindingResult ketQua,
                          Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                VatTuYTe vt = khoService.capNhat(ma, form);
                ra.addFlashAttribute("thanhCong", "Đã cập nhật vật tư " + vt.getTenVatTu());
                return "redirect:/kho/vat-tu/" + ma;
            } catch (NghiepVuException ex) {
                LoiForm.gan(ketQua, ex);
            }
        }
        return hienFormVatTu(khoService.lay(ma), model);
    }

    private String hienFormVatTu(VatTuYTe vt, Model model) {
        model.addAttribute("vatTu", vt);
        model.addAttribute("cacLoai", khoService.cacLoai());
        return "kho/vat-tu-form";
    }

    // ----- UC31: nhập kho -----

    @GetMapping("/nhap")
    public String formNhap(@RequestParam(required = false) String vatTu, Model model) {
        PhieuNhapForm form = new PhieuNhapForm();
        form.setMaVatTu(vatTu);
        model.addAttribute("form", form);
        return hienFormNhap(model);
    }

    @PostMapping("/nhap")
    public String nhap(@Valid @ModelAttribute("form") PhieuNhapForm form, BindingResult ketQua,
                       @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                PhieuNhapKho pn = khoService.nhapKho(form, nguoiDung.getMaTaiKhoan());
                VatTuYTe vt = pn.getVatTu();
                ra.addFlashAttribute("thanhCong", "Đã nhập kho " + pn.getSoLuong() + " " + vt.getDonViTinh().toLowerCase()
                        + " " + vt.getTenVatTu() + " (phiếu " + pn.getMaPhieu() + "). Tồn kho: " + vt.getSoLuongTon());
                return "redirect:/kho/vat-tu/" + vt.getMaVatTu();
            } catch (NghiepVuException ex) {
                LoiForm.gan(ketQua, ex);
            }
        }
        return hienFormNhap(model);
    }

    private String hienFormNhap(Model model) {
        model.addAttribute("nhomTon", nhomTheoLoai());
        return "kho/nhap";
    }

    // ----- UC32: xuất kho -----

    /** Có thể mở sẵn từ trang hạn sử dụng: ?vatTu=VT0009&soLuong=4&lyDo=Thanh lý */
    @GetMapping("/xuat")
    public String formXuat(@RequestParam(required = false) String vatTu,
                           @RequestParam(required = false) Integer soLuong,
                           @RequestParam(required = false) String lyDo, Model model) {
        PhieuXuatForm form = new PhieuXuatForm();
        form.setMaVatTu(vatTu);
        form.setSoLuong(soLuong);
        form.setLyDo(lyDo == null ? KhoService.LY_DO_DIEU_TRI : lyDo);
        model.addAttribute("form", form);
        return hienFormXuat(model);
    }

    @PostMapping("/xuat")
    public String xuat(@Valid @ModelAttribute("form") PhieuXuatForm form, BindingResult ketQua,
                       @AuthenticationPrincipal NguoiDungDangNhap nguoiDung, Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                PhieuXuatKho px = khoService.xuatKho(form, nguoiDung.getMaTaiKhoan());
                VatTuYTe vt = px.getVatTu();
                ra.addFlashAttribute("thanhCong", "Đã xuất kho " + px.getSoLuong() + " " + vt.getDonViTinh().toLowerCase()
                        + " " + vt.getTenVatTu() + " (phiếu " + px.getMaPhieu() + "). Tồn kho: " + vt.getSoLuongTon());
                return "redirect:/kho/vat-tu/" + vt.getMaVatTu();
            } catch (NghiepVuException ex) {
                LoiForm.gan(ketQua, ex);
            }
        }
        return hienFormXuat(model);
    }

    private String hienFormXuat(Model model) {
        model.addAttribute("nhomTon", nhomTheoLoai());
        model.addAttribute("cacLyDo", KhoService.CAC_LY_DO_XUAT);
        return "kho/xuat";
    }

    /** Vật tư nhóm theo loại cho ô chọn (optgroup). */
    private Map<String, List<TonKho>> nhomTheoLoai() {
        return khoService.tonKho(null, null, null).stream()
                .collect(Collectors.groupingBy(t -> t.vatTu().getLoaiVatTu(), LinkedHashMap::new, Collectors.toList()));
    }

    // ----- UC34: theo dõi hạn sử dụng -----

    @GetMapping("/han-su-dung")
    public String hanSuDung(@RequestParam(required = false) LocHan loc, Model model) {
        LocHan l = loc == null ? LocHan.CON_HANG : loc;
        model.addAttribute("cacLo", khoService.hanSuDung(l));
        model.addAttribute("loc", l);
        model.addAttribute("cacLoc", LocHan.values());
        model.addAttribute("canhBao", khoService.canhBao());
        return "kho/han-su-dung";
    }
}
