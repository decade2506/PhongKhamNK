package com.nhom8.nhakhoa.dto;

import com.nhom8.nhakhoa.entity.BenhNhan;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Dữ liệu form thêm / cập nhật bệnh nhân (UC02, UC03). */
@Data
public class BenhNhanForm {

    /** Số điện thoại Việt Nam: bắt đầu bằng 0, 10-11 chữ số. Dùng chung cho form đặt lịch. */
    public static final String MAU_SO_DIEN_THOAI = "^0\\d{9,10}$";

    @NotBlank(message = "Vui lòng nhập họ tên")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String hoTen;

    @Pattern(regexp = "^(Nam|Nữ|Khác)?$", message = "Giới tính không hợp lệ")
    private String gioiTinh;

    @Past(message = "Ngày sinh phải trước hôm nay")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngaySinh;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = MAU_SO_DIEN_THOAI, message = "Số điện thoại gồm 10-11 chữ số, bắt đầu bằng 0")
    private String soDienThoai;

    @Pattern(regexp = "^(\\d{9}|\\d{12})?$", message = "CMND gồm 9 chữ số hoặc CCCD gồm 12 chữ số")
    private String cccd;

    @Email(message = "Email không hợp lệ")
    @Size(max = 100, message = "Email tối đa 100 ký tự")
    private String email;

    @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
    private String diaChi;

    @Size(max = 2000, message = "Tiền sử bệnh tối đa 2000 ký tự")
    private String tienSuBenh;

    @Size(max = 100, message = "Người giám hộ tối đa 100 ký tự")
    private String nguoiGiamHo;

    public static BenhNhanForm tu(BenhNhan bn) {
        BenhNhanForm f = new BenhNhanForm();
        f.hoTen = bn.getHoTen();
        f.gioiTinh = bn.getGioiTinh();
        f.ngaySinh = bn.getNgaySinh();
        f.soDienThoai = bn.getSoDienThoai();
        f.cccd = bn.getCccd();
        f.email = bn.getEmail();
        f.diaChi = bn.getDiaChi();
        f.tienSuBenh = bn.getTienSuBenh();
        f.nguoiGiamHo = bn.getNguoiGiamHo();
        return f;
    }
}
