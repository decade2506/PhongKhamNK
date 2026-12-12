package com.nhom8.nhakhoa.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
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

/** Màn hình kho vật tư (UC29 - UC34) và cảnh báo kho trên trang chủ. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithUserDetails("nhanvien1")
class KhoControllerTest {

    @Autowired MockMvc mvc;

    @Test
    void tonKhoVaLocDuoiMuc() throws Exception {
        mvc.perform(get("/kho"))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(containsString("VT0001"), containsString("VT0010"), containsString("0 khả dụng"))));

        mvc.perform(get("/kho").param("muc", "DUOI_MUC"))
                .andExpect(content().string(allOf(containsString("VT0002"), containsString("VT0005"), not(containsString("VT0001")))));
    }

    @Test
    void themVaCapNhatVatTu() throws Exception {
        mvc.perform(post("/kho/vat-tu/them").with(csrf())
                        .param("tenVatTu", "Ống hút nước bọt").param("loaiVatTu", "Vật tư tiêu hao")
                        .param("donViTinh", "Gói").param("mucTonToiThieu", "5"))
                .andExpect(redirectedUrl("/kho/vat-tu/VT0011"))
                .andExpect(flash().attributeExists("thanhCong"));

        mvc.perform(post("/kho/vat-tu/them").with(csrf())
                        .param("tenVatTu", "GĂNG TAY Y TẾ").param("loaiVatTu", "Vật tư tiêu hao")
                        .param("donViTinh", "Hộp").param("mucTonToiThieu", "5"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("VT0001")))
                .andExpect(content().string(containsString("is-invalid")));

        mvc.perform(post("/kho/vat-tu/VT0001/sua").with(csrf())
                        .param("tenVatTu", "Găng tay y tế").param("loaiVatTu", "Vật tư tiêu hao")
                        .param("donViTinh", "Hộp").param("mucTonToiThieu", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("tồn tối thiểu")));
    }

    @Test
    void nhapKho() throws Exception {
        mvc.perform(get("/kho/nhap").param("vatTu", "VT0002"))
                .andExpect(status().isOk())
                .andExpect(r -> assertThat(r.getResponse().getContentAsString()).containsPattern("value=\"VT0002\"[^>]*selected"));

        mvc.perform(post("/kho/nhap").with(csrf())
                        .param("maVatTu", "VT0002").param("soLuong", "20")
                        .param("ngayNhap", LocalDate.now().toString())
                        .param("hanSuDung", LocalDate.now().plusYears(1).toString()))
                .andExpect(redirectedUrl("/kho/vat-tu/VT0002"))
                .andExpect(flash().attribute("thanhCong", containsString("26")));

        mvc.perform(get("/kho/vat-tu/VT0002"))
                .andExpect(content().string(allOf(containsString("PN0012"), containsString("20/20"))));
    }

    @Test
    void xuatKhoChanVuotTon() throws Exception {
        mvc.perform(post("/kho/xuat").with(csrf())
                        .param("maVatTu", "VT0009").param("soLuong", "1").param("lyDo", "Dùng cho điều trị"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("không đủ")));

        mvc.perform(post("/kho/xuat").with(csrf())
                        .param("maVatTu", "VT0009").param("soLuong", "4").param("lyDo", "Thanh lý"))
                .andExpect(redirectedUrl("/kho/vat-tu/VT0009"))
                .andExpect(flash().attribute("thanhCong", containsString("Tồn kho: 0")));
    }

    @Test
    void hanSuDungVaThanhLy() throws Exception {
        mvc.perform(get("/kho/han-su-dung").param("loc", "CAN_THANH_LY"))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(containsString("PN0010"), not(containsString("PN0003")))))
                .andExpect(content().string(containsString("/kho/xuat?vatTu=VT0009&amp;soLuong=4")));

        mvc.perform(get("/kho/xuat").param("vatTu", "VT0009").param("soLuong", "4").param("lyDo", "Thanh lý"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"4\"")));

        mvc.perform(get("/kho/vat-tu/VT0003"))
                .andExpect(content().string(allOf(containsString("80/100"), containsString("PX0003"))));
    }

    @Test
    void trangChuNhanVienCoCanhBaoKho() throws Exception {
        mvc.perform(get("/"))
                .andExpect(content().string(allOf(containsString("2 dưới mức tối thiểu"), containsString("1 lô cần thanh lý"))));
    }

    @Test
    @WithUserDetails("bacsi1")
    void bacSiKhongVaoDuocKho() throws Exception {
        mvc.perform(get("/kho")).andExpect(status().isForbidden());
        mvc.perform(get("/")).andExpect(content().string(not(containsString("lô cần thanh lý"))));
    }
}
