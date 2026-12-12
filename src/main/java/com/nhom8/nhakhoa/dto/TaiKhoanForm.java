package com.nhom8.nhakhoa.dto;

import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Dữ liệu form tạo / cập nhật tài khoản (UC35, UC36).
 * Mật khẩu bắt buộc khi tạo; khi cập nhật để trống nghĩa là giữ mật khẩu cũ.
 */
@Data
@NoArgsConstructor
public class TaiKhoanForm {

    @NotBlank(message = "Vui lòng nhập tên đăng nhập")
    @Pattern(regexp = "^[a-zA-Z0-9._]{3,50}$",
            message = "Tên đăng nhập dài 3-50 ký tự, chỉ gồm chữ không dấu, số, dấu chấm và gạch dưới")
    private String tenDangNhap;

    @Size(max = 72, message = "Mật khẩu tối đa 72 ký tự")
    private String matKhau;

    @NotBlank(message = "Vui lòng nhập họ tên")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String hoTen;

    @Size(max = 100, message = "Thông tin liên hệ tối đa 100 ký tự")
    private String thongTinLienHe;

    @NotNull(message = "Vui lòng chọn vai trò")
    private VaiTro vaiTro;

    @Size(max = 100, message = "Chuyên môn tối đa 100 ký tự")
    private String chuyenMon;

    public static TaiKhoanForm tu(TaiKhoan tk) {
        TaiKhoanForm f = new TaiKhoanForm();
        f.tenDangNhap = tk.getTenDangNhap();
        f.hoTen = tk.getHoTen();
        f.thongTinLienHe = tk.getThongTinLienHe();
        f.vaiTro = tk.getVaiTro();
        f.chuyenMon = tk.getChuyenMon();
        return f;
    }
}
