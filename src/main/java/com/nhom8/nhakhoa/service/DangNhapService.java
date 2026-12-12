package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.config.NguoiDungDangNhap;
import com.nhom8.nhakhoa.repository.TaiKhoanRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Nạp tài khoản theo tên đăng nhập cho Spring Security (UC01). */
@Service
public class DangNhapService implements UserDetailsService {

    private final TaiKhoanRepository taiKhoanRepo;

    public DangNhapService(TaiKhoanRepository taiKhoanRepo) {
        this.taiKhoanRepo = taiKhoanRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String tenDangNhap) {
        return taiKhoanRepo.findByTenDangNhap(tenDangNhap)
                .map(NguoiDungDangNhap::new)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản"));
    }
}
