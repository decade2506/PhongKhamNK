package com.nhom8.nhakhoa.entity;

import com.nhom8.nhakhoa.entity.enums.TrangThaiTaiKhoan;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Tài khoản người dùng. Lớp BacSi trong sơ đồ lớp được lưu chung bảng này:
 * bác sĩ là tài khoản có vai trò {@link VaiTro#BAC_SI} và có thêm chuyên môn.
 */
@Entity
@Table(name = "TaiKhoan")
public class TaiKhoan {

    @Id
    @Column(name = "MaTaiKhoan", length = 10)
    private String maTaiKhoan;

    @Column(name = "TenDangNhap", nullable = false, unique = true, length = 50)
    private String tenDangNhap;

    @Column(name = "MatKhau", nullable = false)
    private String matKhau;

    @Column(name = "HoTen", nullable = false, length = 100)
    private String hoTen;

    @Column(name = "ThongTinLienHe", length = 100)
    private String thongTinLienHe;

    @Column(name = "VaiTro", nullable = false, length = 30)
    private VaiTro vaiTro;

    @Column(name = "ChuyenMon", length = 100)
    private String chuyenMon;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiTaiKhoan trangThai = TrangThaiTaiKhoan.DANG_HOAT_DONG;

    protected TaiKhoan() {
    }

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

    // ----- Getter / setter -----

    public String getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(String maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }

    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }

    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getThongTinLienHe() { return thongTinLienHe; }
    public void setThongTinLienHe(String thongTinLienHe) { this.thongTinLienHe = thongTinLienHe; }

    public VaiTro getVaiTro() { return vaiTro; }

    public String getChuyenMon() { return chuyenMon; }
    public void setChuyenMon(String chuyenMon) { this.chuyenMon = chuyenMon; }

    public TrangThaiTaiKhoan getTrangThai() { return trangThai; }
}
