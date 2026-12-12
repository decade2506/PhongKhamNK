package com.nhom8.nhakhoa.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Màn hình quản lý tài khoản và lịch làm việc. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class QuanTriControllerTest {

    @Autowired MockMvc mvc;

    // ----- Tài khoản -----

    @Test
    @WithUserDetails("admin")
    void danhSachTaiKhoanVaLoc() throws Exception {
        mvc.perform(get("/tai-khoan")).andExpect(status().isOk())
                .andExpect(content().string(containsString("nhanvien1")))
                .andExpect(content().string(containsString("Võ Thị Hồng Nhung")))
                .andExpect(content().string(not(containsString("Không tìm thấy tài khoản phù hợp"))));
        mvc.perform(get("/tai-khoan").param("tuKhoa", "khongcoai")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Không tìm thấy tài khoản phù hợp")));
        mvc.perform(get("/tai-khoan").param("vaiTro", "BAC_SI")).andExpect(status().isOk())
                .andExpect(content().string(containsString("bacsi1")))
                .andExpect(content().string(not(containsString("@nhanvien1"))));
    }

    @Test
    @WithUserDetails("admin")
    void taoTaiKhoanThanhCong() throws Exception {
        mvc.perform(post("/tai-khoan/them").with(csrf())
                        .param("tenDangNhap", "bacsi4").param("matKhau", "matkhau1")
                        .param("hoTen", "Ngô Thanh Sơn").param("vaiTro", "BAC_SI").param("chuyenMon", "Nha chu"))
                .andExpect(redirectedUrl("/tai-khoan"))
                .andExpect(flash().attribute("thanhCong", containsString("bacsi4")));
    }

    @Test
    @WithUserDetails("admin")
    void taoTaiKhoanLoiHienLaiForm() throws Exception {
        mvc.perform(post("/tai-khoan/them").with(csrf())
                        .param("tenDangNhap", "admin").param("matKhau", "matkhau1")
                        .param("hoTen", "Trùng tên").param("vaiTro", "NHAN_VIEN"))
                .andExpect(status().isOk())
                .andExpect(view().name("taikhoan/form"))
                .andExpect(model().attributeHasFieldErrors("form", "tenDangNhap"))
                .andExpect(content().string(containsString("Tên đăng nhập đã tồn tại")));

        mvc.perform(post("/tai-khoan/them").with(csrf())
                        .param("tenDangNhap", "a b").param("hoTen", "").param("vaiTro", "NHAN_VIEN"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "tenDangNhap", "hoTen"));
    }

    @Test
    @WithUserDetails("admin")
    void suaTaiKhoan() throws Exception {
        mvc.perform(get("/tai-khoan/TK0002/sua")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Nguyễn Thị Lan")));
        mvc.perform(post("/tai-khoan/TK0002/sua").with(csrf())
                        .param("tenDangNhap", "nhanvien1").param("matKhau", "")
                        .param("hoTen", "Nguyễn Thị Lan Anh").param("vaiTro", "NHAN_VIEN"))
                .andExpect(redirectedUrl("/tai-khoan"));
        mvc.perform(get("/tai-khoan/TK9999/sua")).andExpect(status().isNotFound());
    }

    @Test
    @WithUserDetails("admin")
    void khoaChinhMinhBiTuChoi() throws Exception {
        mvc.perform(post("/tai-khoan/TK0001/khoa").with(csrf()))
                .andExpect(redirectedUrl("/tai-khoan"))
                .andExpect(flash().attributeExists("loi"));
        mvc.perform(post("/tai-khoan/TK0002/khoa").with(csrf()))
                .andExpect(flash().attributeExists("thanhCong"));
    }

    // ----- Lịch làm việc -----

    @Test
    @WithUserDetails("bacsi1")
    void bacSiKhongVaoDuocLichLamViec() throws Exception {
        mvc.perform(get("/lich-lam-viec")).andExpect(status().isForbidden());
        mvc.perform(get("/lich-lam-viec/tao")).andExpect(status().isForbidden());
        // Bác sĩ chỉ xem ca của mình qua thẻ trên trang chủ, sidebar không có link lịch làm việc
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Ca làm việc hôm nay")))
                .andExpect(content().string(not(containsString("/lich-lam-viec"))));
    }

    @Test
    @WithUserDetails("admin")
    void quanTriKhongVaoDuocLichLamViec() throws Exception {
        mvc.perform(get("/lich-lam-viec")).andExpect(status().isForbidden());
        mvc.perform(get("/lich-lam-viec/tao")).andExpect(status().isForbidden());
        mvc.perform(post("/lich-lam-viec/1/xoa").with(csrf())).andExpect(status().isForbidden());
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/lich-lam-viec"))))
                .andExpect(content().string(not(containsString("Tạo ca làm việc"))));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void nhanVienXemTatCaBacSiVaTaoCa() throws Exception {
        mvc.perform(get("/lich-lam-viec")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Thêm ca làm việc")))
                .andExpect(content().string(containsString("Đặng Quốc Bảo")));

        LocalDate thuHai = LocalDate.now().plusDays(70).with(DayOfWeek.MONDAY);
        mvc.perform(post("/lich-lam-viec/tao").with(csrf())
                        .param("maBacSi", "TK0005").param("tuNgay", thuHai.toString()).param("denNgay", thuHai.plusDays(4).toString())
                        .param("gioBatDau", "08:00").param("gioKetThuc", "12:00")
                        .param("cacThu", "MONDAY", "TUESDAY"))
                .andExpect(redirectedUrl("/lich-lam-viec?bacSi=TK0005&tuan=" + thuHai))
                .andExpect(flash().attribute("thanhCong", containsString("Đã tạo 2 ca")));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void taoCaLoiHienLaiForm() throws Exception {
        mvc.perform(post("/lich-lam-viec/tao").with(csrf())
                        .param("maBacSi", "TK0005").param("tuNgay", "2027-03-01").param("denNgay", "2027-03-01")
                        .param("gioBatDau", "12:00").param("gioKetThuc", "08:00").param("cacThu", "MONDAY"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "gioKetThuc"));
    }
}
