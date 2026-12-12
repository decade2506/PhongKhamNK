package com.nhom8.nhakhoa.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

/**
 * Đăng nhập bằng form và phân quyền theo vai trò (mục 1.4.5 của báo cáo).
 * Bảng phân quyền đầy đủ nằm cuối PLAN.md.
 */
@Configuration
public class SecurityConfig {

    private static final String QUAN_TRI = "QUAN_TRI";
    private static final String NHAN_VIEN = "NHAN_VIEN";
    private static final String BAC_SI = "BAC_SI";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Công khai: trang đăng nhập, biểu mẫu đặt lịch trực tuyến, tài nguyên tĩnh
                .requestMatchers("/login", "/dat-lich/**", "/error", "/favicon.ico").permitAll()
                .requestMatchers("/webjars/**", "/css/**", "/js/**", "/img/**").permitAll()

                // Người dùng và phân quyền: chỉ quản trị viên
                .requestMatchers("/tai-khoan/**").hasRole(QUAN_TRI)

                // Lịch làm việc: bác sĩ chỉ xem trang lịch tuần, không mở được form tạo ca
                .requestMatchers(HttpMethod.GET, "/lich-lam-viec").hasAnyRole(QUAN_TRI, NHAN_VIEN, BAC_SI)
                .requestMatchers("/lich-lam-viec/**").hasAnyRole(QUAN_TRI, NHAN_VIEN)

                // Bệnh nhân, lịch hẹn: nhân viên quản lý, bác sĩ xem (không mở được form thêm/sửa)
                .requestMatchers(HttpMethod.GET, "/benh-nhan/them", "/benh-nhan/*/sua",
                        "/lich-hen/tao", "/lich-hen/*/sua", "/lich-hen/khung-gio", "/lich-hen/tim-benh-nhan").hasRole(NHAN_VIEN)
                .requestMatchers(HttpMethod.GET, "/benh-nhan/**", "/lich-hen/**").hasAnyRole(NHAN_VIEN, BAC_SI)
                .requestMatchers("/benh-nhan/**", "/lich-hen/**").hasRole(NHAN_VIEN)

                // Khám và điều trị: bác sĩ ghi nhận, nhân viên xem.
                // UC17: dịch vụ đã thực hiện do bác sĩ hoặc nhân viên ghi nhận
                .requestMatchers(HttpMethod.GET, "/kham/moi", "/ke-hoach/moi").hasRole(BAC_SI)
                .requestMatchers(HttpMethod.POST, "/kham/*/dich-vu", "/ke-hoach/*/giai-doan/*/dich-vu").hasAnyRole(NHAN_VIEN, BAC_SI)
                .requestMatchers(HttpMethod.GET, "/kham/**", "/ke-hoach/**").hasAnyRole(NHAN_VIEN, BAC_SI)
                .requestMatchers("/kham/**", "/ke-hoach/**").hasRole(BAC_SI)

                // Dịch vụ, hóa đơn, kho: nhân viên
                .requestMatchers("/dich-vu/**", "/hoa-don/**", "/kho/**").hasRole(NHAN_VIEN)

                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .failureHandler(xuLyDangNhapThatBai())
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );
        return http.build();
    }

    /** Phân biệt "sai tài khoản/mật khẩu" với "tài khoản đã bị khóa" như UC01. */
    private AuthenticationFailureHandler xuLyDangNhapThatBai() {
        return (request, response, exception) -> {
            String thamSo = exception instanceof DisabledException ? "locked" : "error";
            response.sendRedirect(request.getContextPath() + "/login?" + thamSo);
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
