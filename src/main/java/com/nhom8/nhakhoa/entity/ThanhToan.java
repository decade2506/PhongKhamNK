package com.nhom8.nhakhoa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Một đợt thanh toán của hóa đơn. Tạo qua {@link HoaDon#ghiNhanThanhToan}. */
@Entity
@Table(name = "ThanhToan")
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

    protected ThanhToan() {
    }

    ThanhToan(String maThanhToan, HoaDon hoaDon, TaiKhoan nguoiGhiNhan, BigDecimal soTien, LocalDateTime thoiGian) {
        this.maThanhToan = maThanhToan;
        this.hoaDon = hoaDon;
        this.nguoiGhiNhan = nguoiGhiNhan;
        this.soTien = soTien;
        this.thoiGianThanhToan = thoiGian;
    }

    public String getMaThanhToan() { return maThanhToan; }
    public HoaDon getHoaDon() { return hoaDon; }
    public TaiKhoan getNguoiGhiNhan() { return nguoiGhiNhan; }
    public BigDecimal getSoTien() { return soTien; }
    public LocalDateTime getThoiGianThanhToan() { return thoiGianThanhToan; }
}
