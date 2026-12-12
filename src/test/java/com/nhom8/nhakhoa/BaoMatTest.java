package com.nhom8.nhakhoa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Đăng nhập (UC01) và phân quyền theo vai trò (mục 1.4.5). Dùng tài khoản mẫu trong V2__seed.sql. */
@SpringBootTest
@AutoConfigureMockMvc
class BaoMatTest {

    @Autowired
    MockMvc mvc;

    // ----- Đăng nhập -----

    @Test
    void chuaDangNhapThiChuyenVeTrangDangNhap() throws Exception {
        mvc.perform(get("/")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @Test
    void trangDangNhapVaTaiNguyenTinhLaCongKhai() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(containsString("Đăng nhập")));
        mvc.perform(get("/webjars/bootstrap/css/bootstrap.min.css")).andExpect(status().isOk());
        mvc.perform(get("/css/app.css")).andExpect(status().isOk());
    }

    @Test
    void dangNhapDungThiVaoTrangChu() throws Exception {
        mvc.perform(formLogin().user("admin").password("123456")).andExpect(redirectedUrl("/"));
    }

    @Test
    void saiMatKhauThiBaoLoi() throws Exception {
        mvc.perform(formLogin().user("admin").password("sai")).andExpect(redirectedUrl("/login?error"));
        mvc.perform(formLogin().user("khongtontai").password("123456")).andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void taiKhoanBiKhoaKhongDangNhapDuoc() throws Exception {
        mvc.perform(formLogin().user("nhanvien3").password("123456")).andExpect(redirectedUrl("/login?locked"));
    }

    // ----- Trang chủ và sidebar theo vai trò -----

    @Test
    @WithUserDetails("admin")
    void trangChuQuanTriHienTenVaMenuQuanTri() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Trần Quốc Việt")))
                .andExpect(content().string(containsString("Quản lý tài khoản")))
                .andExpect(content().string(not(containsString("Kho vật tư"))));
    }

    @Test
    @WithUserDetails("bacsi1")
    void trangChuBacSiHienMenuKham() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Bệnh nhân hôm nay")))
                .andExpect(content().string(not(containsString("Quản lý tài khoản"))));
    }

    // ----- Phân quyền URL -----

    @Test
    @WithUserDetails("nhanvien1")
    void nhanVienKhongVaoDuocQuanLyTaiKhoan() throws Exception {
        mvc.perform(get("/tai-khoan")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("bacsi1")
    void bacSiChiXemBenhNhanKhongDuocSua() throws Exception {
        mvc.perform(post("/benh-nhan/them").with(csrf())).andExpect(status().isForbidden());
        mvc.perform(get("/hoa-don")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("admin")
    void quanTriKhongVaoDuocNghiepVuPhongKham() throws Exception {
        mvc.perform(get("/benh-nhan")).andExpect(status().isForbidden());
        mvc.perform(get("/kho")).andExpect(status().isForbidden());
    }

    @Test
    void datLichTrucTuyenKhongCanDangNhap() throws Exception {
        mvc.perform(get("/dat-lich")).andExpect(status().isOk());
        // Phần quản lý lịch hẹn vẫn phải đăng nhập
        mvc.perform(get("/lich-hen")).andExpect(status().is3xxRedirection());
    }
}
