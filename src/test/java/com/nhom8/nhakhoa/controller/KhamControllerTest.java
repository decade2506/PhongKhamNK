package com.nhom8.nhakhoa.controller;

import com.nhom8.nhakhoa.dto.LanKhamForm;
import com.nhom8.nhakhoa.entity.LichHen;
import com.nhom8.nhakhoa.entity.enums.NguonLichHen;
import com.nhom8.nhakhoa.repository.BenhNhanRepository;
import com.nhom8.nhakhoa.repository.LichHenRepository;
import com.nhom8.nhakhoa.service.KhamService;
import com.nhom8.nhakhoa.service.TaiKhoanService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Màn hình khám bệnh (UC14, UC15, UC17 dịch vụ chẩn đoán). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class KhamControllerTest {

    @Autowired MockMvc mvc;
    @Autowired LichHenRepository lichHenRepo;
    @Autowired BenhNhanRepository benhNhanRepo;
    @Autowired TaiKhoanService taiKhoanService;
    @Autowired KhamService khamService;

    @BeforeEach
    void lichHenHomNay() {
        LichHen lh = new LichHen("LH0901", NguonLichHen.TRUC_TIEP, LocalDate.now().atTime(10, 0), "0912000005");
        lh.setBacSi(taiKhoanService.lay("TK0004"));
        lh.setBenhNhan(benhNhanRepo.findById("BN0005").orElseThrow());
        lh.setLyDoKham("Cạo vôi răng định kỳ");
        lh.xacNhan();
        lichHenRepo.save(lh);
    }

    @Test
    @WithUserDetails("bacsi1")
    void bacSiKhamTuLichHenDenLuuSoDoRang() throws Exception {
        mvc.perform(get("/kham")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Hoàng Minh Đức")))
                .andExpect(content().string(containsString("/kham/moi?lichHen=LH0901")));
        mvc.perform(get("/kham/moi").param("lichHen", "LH0901")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Tăng huyết áp")))           // tiền sử bệnh nổi bật
                .andExpect(content().string(containsString("value=\"Cạo v&ocirc;i răng định kỳ\"")));   // lý do lấy từ lịch hẹn (Thymeleaf mã hóa "ô" trong thuộc tính)

        mvc.perform(post("/kham/moi").with(csrf()).param("lichHen", "LH0901")
                        .param("lyDoKham", "Cạo vôi răng định kỳ").param("trieuChung", "Chảy máu chân răng"))
                .andExpect(redirectedUrl("/kham/LK0001"));

        mvc.perform(get("/kham/LK0001")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Lưu lần khám")))
                .andExpect(content().string(containsString("data-so=\"48\"")));
        mvc.perform(post("/kham/LK0001").with(csrf())
                        .param("lyDoKham", "Cạo vôi răng định kỳ").param("chanDoan", "Viêm nướu do vôi răng")
                        .param("soRang", "16", "36").param("tinhTrang", "Sâu răng", "Mất răng").param("ghiChuRang", "", ""))
                .andExpect(redirectedUrl("/kham/LK0001"))
                .andExpect(flash().attributeExists("thanhCong"));
        mvc.perform(get("/kham/LK0001"))
                .andExpect(content().string(containsString("nướu do v")))
                .andExpect(content().string(containsString("value=\"Mất răng\"")));

        mvc.perform(get("/kham")).andExpect(content().string(containsString("Đã khám")));
    }

    @Test
    @WithUserDetails("bacsi1")
    void timBenhNhanKhamTrucTiep() throws Exception {
        mvc.perform(get("/kham").param("tuKhoa", "bich")).andExpect(status().isOk())
                .andExpect(content().string(containsString("/kham/moi?benhNhan=BN0002")));
        mvc.perform(post("/kham/moi").with(csrf()).param("benhNhan", "BN0002").param("lyDoKham", "Khám tổng quát"))
                .andExpect(redirectedUrl("/kham/LK0001"));
        mvc.perform(get("/kham/moi").param("lichHen", "LH0001"))
                .andExpect(redirectedUrl("/kham"))
                .andExpect(flash().attribute("loi", containsString("không phải lịch hẹn hôm nay")));
    }

    /** Lần khám do bacsi1 (TK0004) tạo cho BN0002, dùng để kiểm tra quyền của người khác. */
    private String lanKhamCuaBacSi1() {
        LanKhamForm f = new LanKhamForm();
        f.setLyDoKham("Khám tổng quát");
        return khamService.batDauKham(null, "BN0002", f, "TK0004").getMaLanKham();
    }

    @Test
    @WithUserDetails("bacsi2")
    void bacSiKhacChiXem() throws Exception {
        String ma = lanKhamCuaBacSi1();
        mvc.perform(get("/kham/" + ma)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Chỉ xem")))
                .andExpect(content().string(not(containsString("Lưu lần khám"))));
        mvc.perform(post("/kham/" + ma).with(csrf()).param("chanDoan", "Sửa trái phép"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chỉ bác sĩ khám")));
        mvc.perform(get("/kham/LK9999")).andExpect(status().isNotFound());
    }

    @Test
    @WithUserDetails("nhanvien1")
    void nhanVienXemVaGhiNhanDichVuChanDoan() throws Exception {
        mvc.perform(get("/kham")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Hoàng Minh Đức")))
                .andExpect(content().string(not(containsString("Bắt đầu khám"))));
        mvc.perform(get("/kham/moi").param("benhNhan", "BN0001")).andExpect(status().isForbidden());
        mvc.perform(post("/kham/moi").with(csrf()).param("benhNhan", "BN0001")).andExpect(status().isForbidden());

        String ma = lanKhamCuaBacSi1();
        mvc.perform(post("/kham/" + ma + "/dich-vu").with(csrf())
                        .param("maDichVu", "DV0003").param("maBacSi", "TK0004").param("ketQua", "Phim toàn cảnh bình thường"))
                .andExpect(redirectedUrl("/kham/" + ma + "#dich-vu"))
                .andExpect(flash().attribute("thanhCong", containsString("Chụp X-quang toàn cảnh")));
        mvc.perform(post("/kham/" + ma + "/dich-vu").with(csrf()).param("maDichVu", "DV0003"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vui lòng chọn bác sĩ thực hiện")));
        mvc.perform(get("/kham/" + ma)).andExpect(content().string(containsString("Phim toàn cảnh bình thường")));
        mvc.perform(post("/kham/" + ma).with(csrf()).param("chanDoan", "x")).andExpect(status().isForbidden());
    }
}
