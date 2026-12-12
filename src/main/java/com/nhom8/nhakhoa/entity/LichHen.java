package com.nhom8.nhakhoa.entity;

import com.nhom8.nhakhoa.entity.enums.NguonLichHen;
import com.nhom8.nhakhoa.entity.enums.TrangThaiLichHen;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Lịch hẹn khám do nhân viên tạo hoặc bệnh nhân gửi trực tuyến. */
@Entity
@Table(name = "LichHen")
public class LichHen {

    @Id
    @Column(name = "MaLichHen", length = 10)
    private String maLichHen;

    /** Trống nếu người đặt chưa có hồ sơ. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaBenhNhan")
    private BenhNhan benhNhan;

    /** Trống nếu bệnh nhân đặt trực tuyến mà chưa chọn bác sĩ. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaBacSi")
    private TaiKhoan bacSi;

    /** Nhân viên tạo; trống nếu đặt trực tuyến. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiTao")
    private TaiKhoan nguoiTao;

    @Column(name = "NgayGioHen", nullable = false)
    private LocalDateTime ngayGioHen;

    @Column(name = "LyDoKham")
    private String lyDoKham;

    @Column(name = "GhiChu")
    private String ghiChu;

    @Column(name = "Nguon", nullable = false, length = 20)
    private NguonLichHen nguon;

    @Column(name = "HoTenLienHe", length = 100)
    private String hoTenLienHe;

    @Column(name = "SoDienThoaiLienHe", nullable = false, length = 15)
    private String soDienThoaiLienHe;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiLichHen trangThai = TrangThaiLichHen.CHO_XAC_NHAN;

    protected LichHen() {
    }

    public LichHen(String maLichHen, NguonLichHen nguon, LocalDateTime ngayGioHen, String soDienThoaiLienHe) {
        this.maLichHen = maLichHen;
        this.nguon = nguon;
        this.ngayGioHen = ngayGioHen;
        this.soDienThoaiLienHe = soDienThoaiLienHe;
    }

    // ----- Nghiệp vụ (UC10) -----

    public void xacNhan() {
        if (trangThai == TrangThaiLichHen.DA_HUY) {
            throw new IllegalStateException("Không thể xác nhận lịch hẹn đã hủy");
        }
        this.trangThai = TrangThaiLichHen.DA_XAC_NHAN;
    }

    /** Hủy lịch hẹn: chỉ đổi trạng thái, không xóa. */
    public void huy() {
        this.trangThai = TrangThaiLichHen.DA_HUY;
    }

    public boolean daHuy() {
        return trangThai == TrangThaiLichHen.DA_HUY;
    }

    // ----- Getter / setter -----

    public String getMaLichHen() { return maLichHen; }

    public BenhNhan getBenhNhan() { return benhNhan; }
    public void setBenhNhan(BenhNhan benhNhan) { this.benhNhan = benhNhan; }

    public TaiKhoan getBacSi() { return bacSi; }
    public void setBacSi(TaiKhoan bacSi) { this.bacSi = bacSi; }

    public TaiKhoan getNguoiTao() { return nguoiTao; }
    public void setNguoiTao(TaiKhoan nguoiTao) { this.nguoiTao = nguoiTao; }

    public LocalDateTime getNgayGioHen() { return ngayGioHen; }
    public void setNgayGioHen(LocalDateTime ngayGioHen) { this.ngayGioHen = ngayGioHen; }

    public String getLyDoKham() { return lyDoKham; }
    public void setLyDoKham(String lyDoKham) { this.lyDoKham = lyDoKham; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public NguonLichHen getNguon() { return nguon; }

    public String getHoTenLienHe() { return hoTenLienHe; }
    public void setHoTenLienHe(String hoTenLienHe) { this.hoTenLienHe = hoTenLienHe; }

    public String getSoDienThoaiLienHe() { return soDienThoaiLienHe; }
    public void setSoDienThoaiLienHe(String soDienThoaiLienHe) { this.soDienThoaiLienHe = soDienThoaiLienHe; }

    public TrangThaiLichHen getTrangThai() { return trangThai; }
}
