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
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Màn hình hóa đơn và thanh toán (UC23 - UC28). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithUserDetails("nhanvien1")
class HoaDonControllerTest {

    @Autowired MockMvc mvc;

    @Test
    void danhSachCoDoiChieu() throws Exception {
        mvc.perform(get("/hoa-don"))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(containsString("HD0001"), containsString("HD0002"), containsString("HD0003"))))
                .andExpect(content().string(containsString("1.900.000")))   // tổng hóa đơn không tính HD0003 đã hủy
                .andExpect(content().string(containsString("1.300.000")));  // tổng đã thanh toán

        mvc.perform(get("/hoa-don").param("trangThai", "DA_HUY"))
                .andExpect(content().string(allOf(containsString("HD0003"), not(containsString("HD0002")))));
    }

    @Test
    void lapHoaDonTuDichVuChuaLap() throws Exception {
        mvc.perform(get("/hoa-don/lap"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("BN0002")))
                .andExpect(content().string(not(containsString("BN0005"))));

        mvc.perform(get("/hoa-don/lap").param("benhNhan", "BN0002"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("DVTH0003")))
                .andExpect(content().string(not(containsString("DVTH0001"))));

        mvc.perform(post("/hoa-don/lap").with(csrf()).param("maBenhNhan", "BN0002").param("dichVu", "DVTH0003"))
                .andExpect(redirectedUrl("/hoa-don/HD0004"))
                .andExpect(flash().attributeExists("thanhCong"));

        mvc.perform(get("/hoa-don/HD0004"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("3.000.000")))
                .andExpect(content().string(containsString("/hoa-don/HD0004/huy")));
    }

    @Test
    void lapKhongChonDichVuThiBaoLoi() throws Exception {
        mvc.perform(post("/hoa-don/lap").with(csrf()).param("maBenhNhan", "BN0002"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ít nhất một dịch vụ")));
    }

    @Test
    void ghiNhanThanhToan() throws Exception {
        mvc.perform(get("/hoa-don/HD0002"))
                .andExpect(content().string(allOf(containsString("Đợt 1"), containsString("600.000"), containsString("thanh-toan"))))
                .andExpect(content().string(not(containsString("/hoa-don/HD0002/huy"))));

        mvc.perform(post("/hoa-don/HD0002/thanh-toan").with(csrf()).param("soTien", "700000"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("vượt quá")));

        mvc.perform(post("/hoa-don/HD0002/thanh-toan").with(csrf()).param("soTien", "abc"))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(containsString("is-invalid"), containsString("Vui lòng nhập một số hợp lệ"))))
                .andExpect(content().string(not(containsString("Failed to convert"))));

        mvc.perform(post("/hoa-don/HD0002/thanh-toan").with(csrf()).param("soTien", "600000"))
                .andExpect(redirectedUrl("/hoa-don/HD0002"))
                .andExpect(flash().attribute("thanhCong", containsString("Đã thanh toán")));

        mvc.perform(get("/hoa-don/HD0002"))
                .andExpect(content().string(allOf(containsString("Đợt 2"), containsString("Khớp"))))
                .andExpect(content().string(not(containsString("/hoa-don/HD0002/thanh-toan"))));
    }

    @Test
    void huyHoaDon() throws Exception {
        mvc.perform(post("/hoa-don/HD0002/huy").with(csrf()).param("lyDo", "Lập sai"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("không thể hủy")));

        mvc.perform(post("/hoa-don/lap").with(csrf()).param("maBenhNhan", "BN0002").param("dichVu", "DVTH0003"));
        mvc.perform(post("/hoa-don/HD0004/huy").with(csrf()).param("lyDo", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vui lòng nhập lý do")));
        mvc.perform(post("/hoa-don/HD0004/huy").with(csrf()).param("lyDo", "Chọn nhầm dịch vụ"))
                .andExpect(redirectedUrl("/hoa-don/HD0004"));
        mvc.perform(get("/hoa-don/HD0004"))
                .andExpect(content().string(containsString("Chọn nhầm dịch vụ")))
                .andExpect(content().string(not(containsString("thanh-toan\""))));
    }

    @Test
    @WithUserDetails("bacsi1")
    void bacSiKhongVaoDuocHoaDon() throws Exception {
        mvc.perform(get("/hoa-don")).andExpect(status().isForbidden());
        mvc.perform(get("/hoa-don/lap")).andExpect(status().isForbidden());
    }
}
