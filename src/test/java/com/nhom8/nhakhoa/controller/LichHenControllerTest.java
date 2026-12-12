package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.entity.LichLamViec;
import com.nhom8.nhakhoa.repository.LichLamViecRepository;
import com.nhom8.nhakhoa.service.TaiKhoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Màn hình lịch hẹn (UC08, UC10 - UC13) và trang đặt lịch công khai (UC09). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LichHenControllerTest {

    private static final LocalDate NGAY = LocalDate.now().plusDays(45);

    @Autowired MockMvc mvc;
    @Autowired LichLamViecRepository lichLamViecRepo;
    @Autowired TaiKhoanService taiKhoanService;

    private void taoCaSang() {
        lichLamViecRepo.save(new LichLamViec("LLV9001", taiKhoanService.lay("TK0006"), NGAY, LocalTime.of(8, 0), LocalTime.of(12, 0)));
    }

    // ----- Nhân viên -----

    @Test
    @WithUserDetails("nhanvien1")
    void danhSachVaTabChoXacNhan() throws Exception {
        mvc.perform(get("/lich-hen")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Trần Văn Bình")))
                .andExpect(content().string(not(containsString("Trần Thị Bích"))))   // lịch đã qua, ẩn mặc định
                .andExpect(content().string(containsString("Tạo lịch hẹn")));
        mvc.perform(get("/lich-hen").param("trangThai", "CHO_XAC_NHAN")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Lê Thị Thu")))
                .andExpect(content().string(not(containsString("Võ Thị Giang"))));
        mvc.perform(get("/lich-hen").param("tuKhoa", "")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Trần Thị Bích")));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void taoLichHenQuaForm() throws Exception {
        taoCaSang();
        mvc.perform(get("/lich-hen/tao").param("benhNhan", "BN0001")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Nguyễn Văn An")));
        mvc.perform(get("/lich-hen/khung-gio").param("bacSi", "TK0006").param("ngay", NGAY.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.batDau == '08:00')].khungGios[0].gio").value("08:00"));

        mvc.perform(post("/lich-hen/tao").with(csrf())
                        .param("coHoSo", "true").param("maBenhNhan", "BN0001")
                        .param("maBacSi", "TK0006").param("ngay", NGAY.toString()).param("gio", "08:30")
                        .param("lyDoKham", "Ê buốt răng"))
                .andExpect(redirectedUrl("/lich-hen/LH0009"))
                .andExpect(flash().attribute("thanhCong", containsString("LH0009")));

        // Trùng khung giờ: hiện lại form với lỗi ở ô khung giờ
        mvc.perform(post("/lich-hen/tao").with(csrf())
                        .param("coHoSo", "true").param("maBenhNhan", "BN0002")
                        .param("maBacSi", "TK0006").param("ngay", NGAY.toString()).param("gio", "08:30"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "gio"))
                .andExpect(content().string(containsString("Trần Thị Bích")));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void xacNhanVaHuy() throws Exception {
        mvc.perform(get("/lich-hen/LH0004")).andExpect(status().isOk())
                .andExpect(content().string(containsString("chưa chọn bác sĩ")))
                .andExpect(content().string(containsString("Tạo hồ sơ bệnh nhân")));
        mvc.perform(post("/lich-hen/LH0004/xac-nhan").with(csrf()))
                .andExpect(redirectedUrl("/lich-hen/LH0004"))
                .andExpect(flash().attribute("loi", containsString("chưa có bác sĩ")));

        mvc.perform(post("/lich-hen/LH0003/huy").with(csrf()))
                .andExpect(flash().attribute("thanhCong", containsString("giải phóng")));
        mvc.perform(get("/lich-hen/LH0003/sua"))
                .andExpect(redirectedUrl("/lich-hen/LH0003"))
                .andExpect(flash().attributeExists("loi"));
        mvc.perform(get("/lich-hen/LH9999")).andExpect(status().isNotFound());
    }

    @Test
    @WithUserDetails("nhanvien1")
    void timBenhNhanVaTaoHoSoTuLichHen() throws Exception {
        mvc.perform(get("/lich-hen/tim-benh-nhan").param("q", "nguyen van"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ma").value("BN0001"));
        mvc.perform(get("/benh-nhan/them").param("hoTen", "Trần Văn Bình").param("soDienThoai", "0935111222"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("0935111222")));
    }

    // ----- Bác sĩ -----

    @Test
    @WithUserDetails("bacsi1")
    void bacSiChiXemLichHenCuaMinh() throws Exception {
        mvc.perform(get("/lich-hen")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Nguyễn Văn An")))
                .andExpect(content().string(not(containsString("Bùi Thị Kim"))))
                .andExpect(content().string(not(containsString("bi-calendar-plus"))));
        mvc.perform(get("/lich-hen/LH0001")).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Hủy lịch hẹn"))));
        mvc.perform(get("/lich-hen/tao")).andExpect(status().isForbidden());
        mvc.perform(get("/lich-hen/LH0001/sua")).andExpect(status().isForbidden());
        mvc.perform(get("/lich-hen/khung-gio").param("bacSi", "TK0004").param("ngay", NGAY.toString()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/lich-hen/LH0003/huy").with(csrf())).andExpect(status().isForbidden());
    }

    // ----- Trang công khai (UC09) -----

    @Test
    void datLichTrucTuyen() throws Exception {
        mvc.perform(get("/dat-lich")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Gửi yêu cầu")))
                .andExpect(content().string(containsString("Lê Minh Tâm")));

        mvc.perform(post("/dat-lich").with(csrf())
                        .param("hoTen", "Phan Thị Hoa").param("soDienThoai", "0977123456")
                        .param("ngay", LocalDate.now().plusDays(3).toString()).param("gio", "09:00")
                        .param("maBacSi", "").param("lyDoKham", "Đau răng"))
                .andExpect(redirectedUrl("/dat-lich/thanh-cong"))
                .andExpect(flash().attribute("maLichHen", "LH0009"));

        mvc.perform(post("/dat-lich").with(csrf())
                        .param("hoTen", "").param("soDienThoai", "123")
                        .param("ngay", LocalDate.now().minusDays(1).toString()).param("gio", "09:00"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "hoTen", "soDienThoai", "ngay"));

        mvc.perform(get("/dat-lich/thanh-cong")).andExpect(redirectedUrl("/dat-lich"));
    }
}
