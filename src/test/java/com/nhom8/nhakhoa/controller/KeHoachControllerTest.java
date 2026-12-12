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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Màn hình kế hoạch điều trị (UC16-UC19) và các tab hồ sơ bệnh nhân (UC05-UC07). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class KeHoachControllerTest {

    @Autowired MockMvc mvc;

    @Test
    @WithUserDetails("bacsi1")
    void bacSiLapKeHoachTuForm() throws Exception {
        mvc.perform(get("/ke-hoach/moi").param("benhNhan", "BN0002"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("tủy không hồi phục răng 36")))
                .andExpect(content().string(containsString("mauGiaiDoan")));

        mvc.perform(post("/ke-hoach/moi").with(csrf())
                        .param("maBenhNhan", "BN0002")
                        .param("giaiDoans[0].tenGiaiDoan", "Nhổ răng khôn 18")
                        .param("giaiDoans[0].maDichVus", "DV0007")
                        .param("giaiDoans[1].tenGiaiDoan", "Tẩy trắng")
                        .param("giaiDoans[1].thoiGianDuKien", "2030-01-15")
                        .param("giaiDoans[1].maDichVus", "DV0009"))
                .andExpect(redirectedUrl("/ke-hoach/KH0003"));

        mvc.perform(get("/ke-hoach/KH0003")).andExpect(status().isOk())
                .andExpect(content().string(containsString("GD0005")))
                .andExpect(content().string(containsString("4.500.000")));
    }

    @Test
    @WithUserDetails("bacsi1")
    void lapKeHoachLoiThiHienLaiForm() throws Exception {
        mvc.perform(post("/ke-hoach/moi").with(csrf())
                        .param("maBenhNhan", "BN0002")
                        .param("giaiDoans[0].tenGiaiDoan", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ít nhất một giai đoạn")));
    }

    @Test
    @WithUserDetails("bacsi1")
    void benhNhanChuaChanDoanThiQuayVeHoSo() throws Exception {
        mvc.perform(get("/ke-hoach/moi").param("benhNhan", "BN0001"))
                .andExpect(redirectedUrl("/benh-nhan/BN0001"))
                .andExpect(flash().attributeExists("loi"));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void nhanVienChiXemVaGhiNhanDichVu() throws Exception {
        mvc.perform(get("/ke-hoach/moi").param("benhNhan", "BN0002")).andExpect(status().isForbidden());
        mvc.perform(post("/ke-hoach/KH0001/giai-doan/GD0002/trang-thai").with(csrf()).param("trangThai", "HOAN_THANH"))
                .andExpect(status().isForbidden());

        mvc.perform(get("/ke-hoach/KH0001")).andExpect(status().isOk())
                .andExpect(content().string(containsString("GD0002")))
                .andExpect(content().string(not(containsString("name=\"trangThai\""))));

        mvc.perform(post("/ke-hoach/KH0001/giai-doan/GD0002/dich-vu").with(csrf())
                        .param("maDichVu", "DV0010").param("viTriRang", "36").param("maBacSi", "TK0004"))
                .andExpect(redirectedUrl("/ke-hoach/KH0001#GD0002"))
                .andExpect(flash().attributeExists("thanhCong"));

        // Thiếu bác sĩ thực hiện: hiện lại trang với lỗi ở form giai đoạn
        mvc.perform(post("/ke-hoach/KH0001/giai-doan/GD0002/dich-vu").with(csrf()).param("maDichVu", "DV0010"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("chọn bác sĩ")));
    }

    @Test
    @WithUserDetails("bacsi1")
    void bacSiPhuTrachDoiTrangThaiGiaiDoan() throws Exception {
        mvc.perform(post("/ke-hoach/KH0001/giai-doan/GD0003/trang-thai").with(csrf()).param("trangThai", "DANG_THUC_HIEN"))
                .andExpect(redirectedUrl("/ke-hoach/KH0001#GD0003"))
                .andExpect(flash().attributeExists("thanhCong"));
    }

    @Test
    @WithUserDetails("bacsi1")
    void dropdownChiHienTrangThaiKeTiepVaBackendChanNhayCoc() throws Exception {
        // GD0001 hoàn thành: không có form; GD0002 chỉ có Hoàn thành; GD0003 chỉ có Đang thực hiện
        mvc.perform(get("/ke-hoach/KH0001")).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/giai-doan/GD0001/trang-thai"))))
                .andExpect(content().string(containsString("/giai-doan/GD0002/trang-thai")))
                .andExpect(content().string(containsString("<option value=\"HOAN_THANH\">Hoàn thành</option>")))
                .andExpect(content().string(containsString("<option value=\"DANG_THUC_HIEN\">Đang thực hiện</option>")))
                .andExpect(content().string(not(containsString("<option value=\"CHUA_BAT_DAU\""))));

        mvc.perform(post("/ke-hoach/KH0001/giai-doan/GD0003/trang-thai").with(csrf()).param("trangThai", "HOAN_THANH"))
                .andExpect(redirectedUrl("/ke-hoach/KH0001#GD0003"))
                .andExpect(flash().attribute("loi", containsString("chỉ được chuyển sang Đang thực hiện")));
    }

    @Test
    @WithUserDetails("bacsi2")
    void bacSiKhacKhongDoiDuocTrangThai() throws Exception {
        mvc.perform(post("/ke-hoach/KH0001/giai-doan/GD0003/trang-thai").with(csrf()).param("trangThai", "DANG_THUC_HIEN"))
                .andExpect(redirectedUrl("/ke-hoach/KH0001#GD0003"))
                .andExpect(flash().attributeExists("loi"));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void traCuuHoSoDieuTri() throws Exception {
        mvc.perform(get("/ke-hoach").param("tuKhoa", "bich"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("KH0001")))
                .andExpect(content().string(not(containsString("KH0002"))));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void chiTietHoSoDieuTriCoKetQuaKhamVaChanDoan() throws Exception {
        // UC19 bước 4: kết quả khám, chẩn đoán cùng kế hoạch và giai đoạn
        mvc.perform(get("/ke-hoach/KH0001"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kết quả khám và chẩn đoán")))
                .andExpect(content().string(containsString("LK0001")))
                .andExpect(content().string(containsString("Răng 36 sâu lớn mặt nhai")))
                .andExpect(content().string(containsString("Viêm tủy không hồi phục răng 36")));
    }

    @Test
    @WithUserDetails("nhanvien1")
    void hoSoBenhNhanCoTabChanDoanVaTienTrinh() throws Exception {
        mvc.perform(get("/benh-nhan/BN0002"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("tab-chan-doan")))
                .andExpect(content().string(containsString("nk-moc-ke-hoach")))
                .andExpect(content().string(containsString("Chụp X-quang quanh chóp")));

        // Lọc tiến trình từ hôm qua: lần khám 7 ngày trước không còn trong dòng thời gian
        mvc.perform(get("/benh-nhan/BN0002").param("tuNgay", java.time.LocalDate.now().minusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("nk-moc-kham"))));
    }
}
