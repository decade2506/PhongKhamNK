package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.TaiKhoanForm;
import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiTaiKhoan;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** UC35 - UC37 trên CSDL thật; mỗi test rollback. TK0001 = admin, TK0004 = bacsi1 (dữ liệu mẫu). */
@SpringBootTest
@Transactional
class TaiKhoanServiceTest {

    @Autowired TaiKhoanService service;
    @Autowired PasswordEncoder passwordEncoder;

    private TaiKhoanForm form(String tenDangNhap, VaiTro vaiTro) {
        TaiKhoanForm f = new TaiKhoanForm();
        f.setTenDangNhap(tenDangNhap);
        f.setMatKhau("matkhau1");
        f.setHoTen("Người Dùng Mới");
        f.setVaiTro(vaiTro);
        return f;
    }

    @Test
    void taoTaiKhoanSinhMaVaMaHoaMatKhau() {
        TaiKhoan tk = service.tao(form("nhanvien9", VaiTro.NHAN_VIEN));
        assertThat(tk.getMaTaiKhoan()).isEqualTo("TK0008");
        assertThat(tk.getMatKhau()).isNotEqualTo("matkhau1");
        assertThat(passwordEncoder.matches("matkhau1", tk.getMatKhau())).isTrue();
        assertThat(tk.getTrangThai()).isEqualTo(TrangThaiTaiKhoan.DANG_HOAT_DONG);
    }

    @Test
    void khongChoTrungTenDangNhap() {
        assertThatThrownBy(() -> service.tao(form("admin", VaiTro.NHAN_VIEN)))
                .isInstanceOf(NghiepVuException.class)
                .hasFieldOrPropertyWithValue("truong", "tenDangNhap");
    }

    @Test
    void matKhauPhaiDuDai() {
        TaiKhoanForm f = form("nhanvien9", VaiTro.NHAN_VIEN);
        f.setMatKhau("123");
        assertThatThrownBy(() -> service.tao(f)).hasFieldOrPropertyWithValue("truong", "matKhau");
    }

    @Test
    void bacSiBatBuocCoChuyenMon() {
        assertThatThrownBy(() -> service.tao(form("bacsi9", VaiTro.BAC_SI)))
                .hasFieldOrPropertyWithValue("truong", "chuyenMon");

        TaiKhoanForm f = form("bacsi9", VaiTro.BAC_SI);
        f.setChuyenMon("Nha chu");
        assertThat(service.tao(f).getChuyenMon()).isEqualTo("Nha chu");
    }

    @Test
    void doiVaiTroKhoiBacSiThiXoaChuyenMon() {
        TaiKhoan bs = service.lay("TK0004");
        TaiKhoanForm f = TaiKhoanForm.tu(bs);
        f.setVaiTro(VaiTro.NHAN_VIEN);
        TaiKhoan sau = service.capNhat("TK0004", f, "TK0001");
        assertThat(sau.getVaiTro()).isEqualTo(VaiTro.NHAN_VIEN);
        assertThat(sau.getChuyenMon()).isNull();
    }

    @Test
    void capNhatDeTrongMatKhauThiGiuNguyen() {
        String cu = service.lay("TK0002").getMatKhau();
        TaiKhoanForm f = TaiKhoanForm.tu(service.lay("TK0002"));
        f.setHoTen("Nguyễn Thị Lan Anh");
        service.capNhat("TK0002", f, "TK0001");
        assertThat(service.lay("TK0002").getMatKhau()).isEqualTo(cu);
        assertThat(service.lay("TK0002").getHoTen()).isEqualTo("Nguyễn Thị Lan Anh");
    }

    @Test
    void khongTuDoiVaiTroCuaMinh() {
        TaiKhoanForm f = TaiKhoanForm.tu(service.lay("TK0001"));
        f.setVaiTro(VaiTro.NHAN_VIEN);
        assertThatThrownBy(() -> service.capNhat("TK0001", f, "TK0001"))
                .hasFieldOrPropertyWithValue("truong", "vaiTro");
    }

    @Test
    void khoaVaKichHoatTaiKhoan() {
        assertThat(service.khoa("TK0002", "TK0001").getTrangThai()).isEqualTo(TrangThaiTaiKhoan.BI_KHOA);
        assertThat(service.kichHoat("TK0002").getTrangThai()).isEqualTo(TrangThaiTaiKhoan.DANG_HOAT_DONG);
    }

    @Test
    void khongTuKhoaChinhMinh() {
        assertThatThrownBy(() -> service.khoa("TK0001", "TK0001")).isInstanceOf(NghiepVuException.class);
    }

    @Test
    void timKiemTheoTuKhoaVaVaiTro() {
        var trang = PageRequest.of(0, 20);
        assertThat(service.timKiem("bacsi", null, null, trang).getTotalElements()).isEqualTo(3);
        assertThat(service.timKiem(null, VaiTro.NHAN_VIEN, null, trang).getTotalElements()).isEqualTo(3);
        assertThat(service.timKiem(null, VaiTro.NHAN_VIEN, TrangThaiTaiKhoan.BI_KHOA, trang).getTotalElements()).isEqualTo(1);
        assertThat(service.timKiem("Hồng Nhung", null, null, trang).getContent())
                .extracting(TaiKhoan::getTenDangNhap).containsExactly("bacsi2");
    }
}
