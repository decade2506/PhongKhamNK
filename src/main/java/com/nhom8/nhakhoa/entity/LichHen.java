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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDateTime;

/** Lịch hẹn khám do nhân viên tạo hoặc bệnh nhân gửi trực tuyến. */
@Entity
@Table(name = "LichHen")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LichHen {

    @Id
    @Column(name = "MaLichHen", length = 10)
    private String maLichHen;

    /** Trống nếu người đặt chưa có hồ sơ. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaBenhNhan")
    @Setter
    private BenhNhan benhNhan;

    /** Trống nếu bệnh nhân đặt trực tuyến mà chưa chọn bác sĩ. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaBacSi")
    @Setter
    private TaiKhoan bacSi;

    /** Nhân viên tạo; trống nếu đặt trực tuyến. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiTao")
    @Setter
    private TaiKhoan nguoiTao;

    @Column(name = "NgayGioHen", nullable = false)
    @Setter
    private LocalDateTime ngayGioHen;

    @Column(name = "LyDoKham")
    @Setter
    private String lyDoKham;

    @Column(name = "GhiChu")
    @Setter
    private String ghiChu;

    @Column(name = "Nguon", nullable = false, length = 20)
    private NguonLichHen nguon;

    @Column(name = "HoTenLienHe", length = 100)
    @Setter
    private String hoTenLienHe;

    @Column(name = "SoDienThoaiLienHe", nullable = false, length = 15)
    @Setter
    private String soDienThoaiLienHe;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiLichHen trangThai = TrangThaiLichHen.CHO_XAC_NHAN;

    public LichHen(String maLichHen, NguonLichHen nguon, LocalDateTime ngayGioHen, String soDienThoaiLienHe) {
        this.maLichHen = maLichHen;
        this.nguon = nguon;
        this.ngayGioHen = ngayGioHen;
        this.soDienThoaiLienHe = soDienThoaiLienHe;
    }

    // ----- Nghiệp vụ (UC10, UC11) -----

    /** Thời lượng một lịch hẹn, cũng là bước của các khung giờ (UC12). */
    public static final int THOI_LUONG_PHUT = 30;

    /** Hai lịch hẹn trùng nhau khi khoảng [bắt đầu, bắt đầu + 30 phút) giao nhau. */
    public boolean giaoVoi(LocalDateTime batDau) {
        return Math.abs(Duration.between(ngayGioHen, batDau).toMinutes()) < THOI_LUONG_PHUT;
    }

    public void xacNhan() {
        if (trangThai != TrangThaiLichHen.CHO_XAC_NHAN) {
            throw new IllegalStateException("Chỉ xác nhận được lịch hẹn đang chờ xác nhận");
        }
        this.trangThai = TrangThaiLichHen.DA_XAC_NHAN;
    }

    /** Hủy lịch hẹn: chỉ đổi trạng thái, không xóa; khung giờ được giải phóng. */
    public void huy() {
        if (daHuy()) {
            throw new IllegalStateException("Lịch hẹn đã bị hủy trước đó");
        }
        this.trangThai = TrangThaiLichHen.DA_HUY;
    }

    /** UC11: đổi bác sĩ, ngày giờ, lý do hoặc ghi chú; lịch đã hủy không được sửa. */
    public void capNhat(TaiKhoan bacSi, LocalDateTime ngayGioHen, String lyDoKham, String ghiChu) {
        if (daHuy()) {
            throw new IllegalStateException("Không thể cập nhật lịch hẹn đã hủy");
        }
        this.bacSi = bacSi;
        this.ngayGioHen = ngayGioHen;
        this.lyDoKham = lyDoKham;
        this.ghiChu = ghiChu;
    }

    public boolean daHuy() {
        return trangThai == TrangThaiLichHen.DA_HUY;
    }

    public boolean choXacNhan() {
        return trangThai == TrangThaiLichHen.CHO_XAC_NHAN;
    }

    /** Tên hiển thị: tên bệnh nhân nếu đã có hồ sơ, ngược lại là tên người liên hệ. */
    public String tenHienThi() {
        return benhNhan != null ? benhNhan.getHoTen() : hoTenLienHe;
    }
}
