package com.nhom8.nhakhoa.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Trang chủ theo vai trò. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TrangChuControllerTest {

    @Autowired MockMvc mvc;

    @Test
    @WithUserDetails("nhanvien1")
    void nhanVien() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(containsString("Hóa đơn còn nợ"), containsString("HD0002"),
                        containsString("600.000"), containsString("Trần Văn Bình"), containsString("1 bệnh nhân chờ lập hóa đơn"))))
                .andExpect(content().string(not(containsString("Kế hoạch đang điều trị"))));
    }

    @Test
    @WithUserDetails("bacsi1")
    void bacSi() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(containsString("Kế hoạch đang điều trị"), containsString("KH0001"),
                        containsString("Hoàng Minh Đức"))))
                .andExpect(content().string(not(containsString("Hóa đơn còn nợ"))));
    }

    @Test
    @WithUserDetails("admin")
    void quanTri() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(containsString("Bị khóa"), containsString("/tai-khoan?vaiTro=BAC_SI"))))
                .andExpect(content().string(not(containsString("Hóa đơn còn nợ"))))
                // Quản trị viên chỉ quản lý tài khoản, không thấy lịch làm việc
                .andExpect(content().string(not(containsString("Ca làm việc hôm nay"))));
    }
}
