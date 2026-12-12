package com.nhom8.nhakhoa.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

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

/** Màn hình quản lý bệnh nhân (UC02 - UC04) và hồ sơ bệnh nhân. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BenhNhanControllerTest {

    @Autowired MockMvc mvc;

    @Test
    @WithUserDetails("nhanvien1")
    void danhSachVaTimKiem() throws Exception {
        mvc.perform(get("/benh-nhan")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Bùi Thị Kim")))
                .andExpect(content().string(containsString("Thêm bệnh nhân")));
        mvc.perform(get("/benh-nhan").param("tuKhoa", "tran thi")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Trần Thị Bích")))
                .andExpect(content().string(not(containsString("Bùi Thị Kim"))));
        mvc.perform(get("/benh-nhan").param("tuKhoa", "khongcoai")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Không tìm thấy bệnh nhân phù hợp")));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void themBenhNhanChuyenSangHoSo() throws Exception {
        mvc.perform(get("/benh-nhan/them")).andExpect(status().isOk());
        mvc.perform(post("/benh-nhan/them").with(csrf())
                        .param("hoTen", "Ngô Thị Hà").param("soDienThoai", "0987654321").param("gioiTinh", "Nữ"))
                .andExpect(redirectedUrl("/benh-nhan/BN0009"))
                .andExpect(flash().attribute("thanhCong", containsString("BN0009")));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void trungSoDienThoaiHienLienKetCapNhat() throws Exception {
        mvc.perform(post("/benh-nhan/them").with(csrf())
                        .param("hoTen", "Người khác").param("soDienThoai", "0912000001"))
                .andExpect(status().isOk())
                .andExpect(view().name("benhnhan/form"))
                .andExpect(model().attributeHasFieldErrors("form", "soDienThoai"))
                .andExpect(model().attributeExists("benhNhanTrung"))
                .andExpect(content().string(containsString("/benh-nhan/BN0001/sua")));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void loiNhapLieuHienLaiForm() throws Exception {
        mvc.perform(post("/benh-nhan/them").with(csrf())
                        .param("hoTen", "").param("soDienThoai", "12345").param("cccd", "123"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "hoTen", "soDienThoai", "cccd"));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void capNhatBenhNhan() throws Exception {
        mvc.perform(get("/benh-nhan/BN0002/sua")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Dị ứng Penicillin")));
        mvc.perform(post("/benh-nhan/BN0002/sua").with(csrf())
                        .param("hoTen", "Trần Thị Bích").param("soDienThoai", "0912000002")
                        .param("tienSuBenh", "Dị ứng Penicillin, Aspirin"))
                .andExpect(redirectedUrl("/benh-nhan/BN0002"));
        mvc.perform(get("/benh-nhan/BN0002"))
                .andExpect(content().string(containsString("Dị ứng Penicillin, Aspirin")));
    }

    @Test
    @WithUserDetails("bacsi1")
    void bacSiChiXemHoSo() throws Exception {
        mvc.perform(get("/benh-nhan/BN0002")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Trần Thị Bích")))
                .andExpect(content().string(containsString("Tiền sử bệnh")))
                .andExpect(content().string(not(containsString("/benh-nhan/BN0002/sua"))));
        mvc.perform(get("/benh-nhan")).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Thêm bệnh nhân"))));
        mvc.perform(get("/benh-nhan/them")).andExpect(status().isForbidden());
        mvc.perform(get("/benh-nhan/BN0002/sua")).andExpect(status().isForbidden());
        mvc.perform(post("/benh-nhan/them").with(csrf()).param("hoTen", "X").param("soDienThoai", "0987654321"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("admin")
    void quanTriKhongTruyCapBenhNhan() throws Exception {
        mvc.perform(get("/benh-nhan")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("nhanvien1")
    void benhNhanKhongTonTai() throws Exception {
        mvc.perform(get("/benh-nhan/BN9999")).andExpect(status().isNotFound());
    }
}
