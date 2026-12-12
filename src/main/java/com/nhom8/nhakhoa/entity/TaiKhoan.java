package com.nhom8.nhakhoa.entity;

import com.nhom8.nhakhoa.entity.enums.TrangThaiTaiKhoan;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Tài khoản người dùng. Lớp BacSi trong sơ đồ lớp được lưu chung bảng này:
 * bác sĩ là tài khoản có vai trò {@link VaiTro#BAC_SI} và có thêm chuyên môn.
 */
@Entity
@Table(name = "TaiKhoan")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TaiKhoan {

    @Id
    @Column(name = "MaTaiKhoan", length = 10)
    private String maTaiKhoan;

    @Column(name = "TenDangNhap", nullable = false, unique = true, length = 50)
    @Setter
    private String tenDangNhap;

    @Column(name = "MatKhau", nullable = false)
    @Setter
    private String matKhau;

    @Column(name = "HoTen", nullable = false, length = 100)
    @Setter
    private String hoTen;

    @Column(name = "ThongTinLienHe", length = 100)
    @Setter
    private String thongTinLienHe;

    @Column(name = "VaiTro", nullable = false, length = 30)
    private VaiTro vaiTro;

    @Column(name = "ChuyenMon", length = 100)
    @Setter
    private String chuyenMon;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiTaiKhoan trangThai = TrangThaiTaiKhoan.DANG_HOAT_DONG;

    public TaiKhoan(String maTaiKhoan, String tenDangNhap, String matKhau, String hoTen, VaiTro vaiTro) {
        this.maTaiKhoan = maTaiKhoan;
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
        this.hoTen = hoTen;
        this.vaiTro = vaiTro;
    }

    // ----- Nghiệp vụ (UC36, UC37) -----

    /** Gán vai trò; chuyên môn chỉ giữ lại khi là bác sĩ. */
    public void ganVaiTro(VaiTro vaiTroMoi) {
        this.vaiTro = vaiTroMoi;
        if (vaiTroMoi != VaiTro.BAC_SI) {
            this.chuyenMon = null;
        }
    }

    public void khoaTaiKhoan() {
        this.trangThai = TrangThaiTaiKhoan.BI_KHOA;
    }

    public void kichHoatTaiKhoan() {
        this.trangThai = TrangThaiTaiKhoan.DANG_HOAT_DONG;
    }

    public boolean laBacSi() {
        return vaiTro == VaiTro.BAC_SI;
    }

    public boolean dangHoatDong() {
        return trangThai == TrangThaiTaiKhoan.DANG_HOAT_DONG;
    }
}
