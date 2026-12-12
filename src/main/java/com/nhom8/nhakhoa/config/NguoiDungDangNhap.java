package com.nhom8.nhakhoa.config;

import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Người dùng đang đăng nhập, giữ trong phiên. Giao diện dùng
 * {@code sec:authentication="principal.hoTen"} để hiển thị tên.
 * Quyền có dạng ROLE_QUAN_TRI / ROLE_NHAN_VIEN / ROLE_BAC_SI.
 */
public class NguoiDungDangNhap implements UserDetails {

    private final String maTaiKhoan;
    private final String tenDangNhap;
    private final String matKhau;
    private final String hoTen;
    private final VaiTro vaiTro;
    private final boolean dangHoatDong;

    public NguoiDungDangNhap(TaiKhoan tk) {
        this.maTaiKhoan = tk.getMaTaiKhoan();
        this.tenDangNhap = tk.getTenDangNhap();
        this.matKhau = tk.getMatKhau();
        this.hoTen = tk.getHoTen();
        this.vaiTro = tk.getVaiTro();
        this.dangHoatDong = tk.dangHoatDong();
    }

    public String getMaTaiKhoan() { return maTaiKhoan; }
    public String getHoTen() { return hoTen; }
    public VaiTro getVaiTro() { return vaiTro; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + vaiTro.name()));
    }

    @Override
    public String getPassword() { return matKhau; }

    @Override
    public String getUsername() { return tenDangNhap; }

    /** Tài khoản "Bị khóa" thì Spring Security từ chối đăng nhập (DisabledException). */
    @Override
    public boolean isEnabled() { return dangHoatDong; }
}
