package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.TaiKhoanForm;
import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiTaiKhoan;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import com.nhom8.nhakhoa.repository.TaiKhoanRepository;
import com.nhom8.nhakhoa.service.MaSinhService.LoaiMa;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Quản lý tài khoản người dùng (UC35 - UC37). */
@Service
@RequiredArgsConstructor
@Transactional
public class TaiKhoanService {

    private static final int DO_DAI_MAT_KHAU_TOI_THIEU = 6;

    private final TaiKhoanRepository taiKhoanRepo;
    private final MaSinhService maSinh;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public Page<TaiKhoan> timKiem(String tuKhoa, VaiTro vaiTro, TrangThaiTaiKhoan trangThai, Pageable pageable) {
        String kw = (tuKhoa == null || tuKhoa.isBlank()) ? null : tuKhoa.trim();
        return taiKhoanRepo.timKiem(kw, vaiTro, trangThai, pageable);
    }

    @Transactional(readOnly = true)
    public TaiKhoan lay(String ma) {
        return taiKhoanRepo.findById(ma).orElseThrow(() -> new KhongTimThayException("Không tìm thấy tài khoản " + ma));
    }

    /** Bác sĩ đang hoạt động, dùng cho các ô chọn bác sĩ. */
    @Transactional(readOnly = true)
    public List<TaiKhoan> bacSiDangHoatDong() {
        return taiKhoanRepo.findByVaiTroAndTrangThaiOrderByHoTen(VaiTro.BAC_SI, TrangThaiTaiKhoan.DANG_HOAT_DONG);
    }

    /** UC35: tạo tài khoản, kiểm tra trùng tên đăng nhập, mã hóa mật khẩu. */
    public TaiKhoan tao(TaiKhoanForm form) {
        String tenDangNhap = form.getTenDangNhap().trim();
        if (taiKhoanRepo.existsByTenDangNhap(tenDangNhap)) {
            throw new NghiepVuException("tenDangNhap", "Tên đăng nhập đã tồn tại");
        }
        kiemTraMatKhau(form.getMatKhau(), true);
        kiemTraChuyenMon(form);

        TaiKhoan tk = new TaiKhoan(maSinh.sinhMa(LoaiMa.TAI_KHOAN), tenDangNhap,
                passwordEncoder.encode(form.getMatKhau()), form.getHoTen().trim(), form.getVaiTro());
        tk.setThongTinLienHe(chuanHoa(form.getThongTinLienHe()));
        tk.setChuyenMon(form.getVaiTro() == VaiTro.BAC_SI ? chuanHoa(form.getChuyenMon()) : null);
        return taiKhoanRepo.save(tk);
    }

    /**
     * UC35 + UC36: cập nhật thông tin và gán vai trò. Tên đăng nhập không đổi.
     * Mật khẩu để trống thì giữ nguyên. Không cho tự đổi vai trò của chính mình.
     */
    public TaiKhoan capNhat(String ma, TaiKhoanForm form, String maNguoiThucHien) {
        TaiKhoan tk = lay(ma);
        if (ma.equals(maNguoiThucHien) && form.getVaiTro() != tk.getVaiTro()) {
            throw new NghiepVuException("vaiTro", "Không thể tự thay đổi vai trò của chính mình");
        }
        kiemTraChuyenMon(form);
        if (form.getMatKhau() != null && !form.getMatKhau().isEmpty()) {
            kiemTraMatKhau(form.getMatKhau(), false);
            tk.setMatKhau(passwordEncoder.encode(form.getMatKhau()));
        }
        tk.setHoTen(form.getHoTen().trim());
        tk.setThongTinLienHe(chuanHoa(form.getThongTinLienHe()));
        tk.ganVaiTro(form.getVaiTro());
        if (tk.laBacSi()) {
            tk.setChuyenMon(chuanHoa(form.getChuyenMon()));
        }
        return tk;
    }

    /** UC37: khóa tài khoản; không cho tự khóa chính mình. */
    public TaiKhoan khoa(String ma, String maNguoiThucHien) {
        if (ma.equals(maNguoiThucHien)) {
            throw new NghiepVuException("Không thể tự khóa tài khoản đang đăng nhập");
        }
        TaiKhoan tk = lay(ma);
        tk.khoaTaiKhoan();
        return tk;
    }

    /** UC37: kích hoạt lại tài khoản. */
    public TaiKhoan kichHoat(String ma) {
        TaiKhoan tk = lay(ma);
        tk.kichHoatTaiKhoan();
        return tk;
    }

    private void kiemTraMatKhau(String matKhau, boolean batBuoc) {
        if (matKhau == null || matKhau.isEmpty()) {
            if (batBuoc) {
                throw new NghiepVuException("matKhau", "Vui lòng nhập mật khẩu");
            }
            return;
        }
        if (matKhau.length() < DO_DAI_MAT_KHAU_TOI_THIEU) {
            throw new NghiepVuException("matKhau", "Mật khẩu phải có ít nhất " + DO_DAI_MAT_KHAU_TOI_THIEU + " ký tự");
        }
    }

    private void kiemTraChuyenMon(TaiKhoanForm form) {
        if (form.getVaiTro() == VaiTro.BAC_SI && chuanHoa(form.getChuyenMon()) == null) {
            throw new NghiepVuException("chuyenMon", "Tài khoản bác sĩ cần có chuyên môn");
        }
    }

    private static String chuanHoa(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
