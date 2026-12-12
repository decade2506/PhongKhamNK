package com.nhom8.nhakhoa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Một ca làm việc của bác sĩ. */
@Entity
@Table(name = "LichLamViec")
public class LichLamViec {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaLLV")
    private Integer maLLV;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaBacSi", nullable = false)
    private TaiKhoan bacSi;

    @Column(name = "Ngay", nullable = false)
    private LocalDate ngay;

    @Column(name = "GioBatDau", nullable = false)
    private LocalTime gioBatDau;

    @Column(name = "GioKetThuc", nullable = false)
    private LocalTime gioKetThuc;

    protected LichLamViec() {
    }

    public LichLamViec(TaiKhoan bacSi, LocalDate ngay, LocalTime gioBatDau, LocalTime gioKetThuc) {
        if (!gioKetThuc.isAfter(gioBatDau)) {
            throw new IllegalArgumentException("Giờ kết thúc ca phải sau giờ bắt đầu");
        }
        this.bacSi = bacSi;
        this.ngay = ngay;
        this.gioBatDau = gioBatDau;
        this.gioKetThuc = gioKetThuc;
    }

    /**
     * Kiểm tra một khoảng [batDau, batDau + thoiLuongPhut) có nằm trọn trong ca hay không (UC12).
     */
    public boolean kiemTraTrongCa(LocalDateTime batDau, int thoiLuongPhut) {
        if (!batDau.toLocalDate().equals(ngay)) {
            return false;
        }
        LocalTime gio = batDau.toLocalTime();
        LocalTime ketThuc = gio.plusMinutes(thoiLuongPhut);
        return !gio.isBefore(gioBatDau) && !ketThuc.isAfter(gioKetThuc) && ketThuc.isAfter(gio);
    }

    public Integer getMaLLV() { return maLLV; }

    public TaiKhoan getBacSi() { return bacSi; }
    public void setBacSi(TaiKhoan bacSi) { this.bacSi = bacSi; }

    public LocalDate getNgay() { return ngay; }
    public void setNgay(LocalDate ngay) { this.ngay = ngay; }

    public LocalTime getGioBatDau() { return gioBatDau; }
    public void setGioBatDau(LocalTime gioBatDau) { this.gioBatDau = gioBatDau; }

    public LocalTime getGioKetThuc() { return gioKetThuc; }
    public void setGioKetThuc(LocalTime gioKetThuc) { this.gioKetThuc = gioKetThuc; }
}
