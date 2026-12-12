package com.nhom8.nhakhoa.entity;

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

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Một đợt thanh toán của hóa đơn. Tạo qua {@link HoaDon#ghiNhanThanhToan}. */
@Entity
@Table(name = "ThanhToan")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ThanhToan {

    @Id
    @Column(name = "MaThanhToan", length = 10)
    private String maThanhToan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaHoaDon", nullable = false)
    private HoaDon hoaDon;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaNguoiGhiNhan", nullable = false)
    private TaiKhoan nguoiGhiNhan;

    @Column(name = "SoTien", nullable = false, precision = 12, scale = 2)
    private BigDecimal soTien;

    @Column(name = "ThoiGianThanhToan", nullable = false)
    private LocalDateTime thoiGianThanhToan;

    ThanhToan(String maThanhToan, HoaDon hoaDon, TaiKhoan nguoiGhiNhan, BigDecimal soTien, LocalDateTime thoiGian) {
        this.maThanhToan = maThanhToan;
        this.hoaDon = hoaDon;
        this.nguoiGhiNhan = nguoiGhiNhan;
        this.soTien = soTien;
        this.thoiGianThanhToan = thoiGian;
    }
}
