package com.nhom8.nhakhoa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Lớp cha của PhieuNhapKho và PhieuXuatKho trong sơ đồ lớp.
 * Cả hai được lưu chung bảng PhieuKho, phân biệt bằng cột LoaiPhieu ("Nhập" / "Xuất").
 */
@Entity
@Table(name = "PhieuKho")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "LoaiPhieu", discriminatorType = DiscriminatorType.STRING, length = 10)
public abstract class PhieuKho {

    @Id
    @Column(name = "MaPhieu", length = 10)
    private String maPhieu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaVatTu", nullable = false)
    private VatTuYTe vatTu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaNguoiLap", nullable = false)
    private TaiKhoan nguoiLap;

    @Column(name = "NgayLap", nullable = false)
    private LocalDate ngayLap;

    @Column(name = "SoLuong", nullable = false)
    private int soLuong;

    protected PhieuKho() {
    }

    protected PhieuKho(String maPhieu, VatTuYTe vatTu, TaiKhoan nguoiLap, LocalDate ngayLap, int soLuong) {
        if (soLuong <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0");
        }
        this.maPhieu = maPhieu;
        this.vatTu = vatTu;
        this.nguoiLap = nguoiLap;
        this.ngayLap = ngayLap;
        this.soLuong = soLuong;
    }

    public abstract String getLoaiPhieu();

    public String getMaPhieu() { return maPhieu; }
    public VatTuYTe getVatTu() { return vatTu; }
    public TaiKhoan getNguoiLap() { return nguoiLap; }
    public LocalDate getNgayLap() { return ngayLap; }
    public int getSoLuong() { return soLuong; }
}
