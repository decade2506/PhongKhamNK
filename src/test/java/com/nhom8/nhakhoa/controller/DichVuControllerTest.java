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

/** Màn hình quản lý dịch vụ (UC20 - UC22). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DichVuControllerTest {

    @Autowired MockMvc mvc;

    @Test
    @WithUserDetails("nhanvien1")
    void danhSachVaLoc() throws Exception {
        mvc.perform(get("/dich-vu")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Cấy ghép Implant")))
                .andExpect(content().string(containsString("18.000.000 ₫")))
                .andExpect(content().string(containsString("Trám răng Amalgam")));
        mvc.perform(get("/dich-vu").param("trangThai", "NGUNG")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Trám răng Amalgam")))
                .andExpect(content().string(not(containsString("Cấy ghép Implant"))));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void themDichVu() throws Exception {
        mvc.perform(get("/dich-vu/them")).andExpect(status().isOk());
        mvc.perform(post("/dich-vu/them").with(csrf())
                        .param("tenDichVu", "Máng chống nghiến").param("gia", "1200000").param("moTa", "Làm theo dấu hàm"))
                .andExpect(redirectedUrl("/dich-vu"))
                .andExpect(flash().attribute("thanhCong", containsString("DV0014")));

        mvc.perform(post("/dich-vu/them").with(csrf()).param("tenDichVu", "Cạo vôi răng").param("gia", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "tenDichVu"));
        mvc.perform(post("/dich-vu/them").with(csrf()).param("tenDichVu", "").param("gia", "-5"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "tenDichVu", "gia"));
        mvc.perform(post("/dich-vu/them").with(csrf()).param("tenDichVu", "Lẻ tiền").param("gia", "100.5"))
                .andExpect(model().attributeHasFieldErrors("form", "gia"));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void capNhatGia() throws Exception {
        mvc.perform(get("/dich-vu/DV0004/sua")).andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"300000\"")))
                .andExpect(content().string(containsString("Giá mới chỉ áp dụng")));
        mvc.perform(post("/dich-vu/DV0004/sua").with(csrf()).param("tenDichVu", "Cạo vôi răng").param("gia", "350000"))
                .andExpect(redirectedUrl("/dich-vu"))
                .andExpect(flash().attribute("thanhCong", containsString("Giá mới áp dụng")));
        mvc.perform(get("/dich-vu/DV9999/sua")).andExpect(status().isNotFound());
    }

    @Test
    @WithUserDetails("nhanvien1")
    void ngungVaKichHoat() throws Exception {
        mvc.perform(post("/dich-vu/DV0009/ngung").with(csrf()))
                .andExpect(redirectedUrl("/dich-vu"))
                .andExpect(flash().attribute("thanhCong", containsString("Tẩy trắng răng")));
        mvc.perform(post("/dich-vu/DV0009/ngung").with(csrf()))
                .andExpect(flash().attributeExists("loi"));
        mvc.perform(post("/dich-vu/DV0009/kich-hoat").with(csrf()).param("quayLai", "sua"))
                .andExpect(redirectedUrl("/dich-vu/DV0009/sua"))
                .andExpect(flash().attributeExists("thanhCong"));
    }

    @Test
    @WithUserDetails("bacsi1")
    void bacSiKhongQuanLyDichVu() throws Exception {
        mvc.perform(get("/dich-vu")).andExpect(status().isForbidden());
        mvc.perform(post("/dich-vu/DV0009/ngung").with(csrf())).andExpect(status().isForbidden());
    }
}
