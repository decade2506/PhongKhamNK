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
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Một ca làm việc của bác sĩ. */
@Entity
@Table(name = "LichLamViec")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LichLamViec {

    @Id
    @Column(name = "MaLLV", length = 10)
    private String maLLV;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaBacSi", nullable = false)
    @Setter
    private TaiKhoan bacSi;

    @Column(name = "Ngay", nullable = false)
    @Setter
    private LocalDate ngay;

    @Column(name = "GioBatDau", nullable = false)
    @Setter
    private LocalTime gioBatDau;

    @Column(name = "GioKetThuc", nullable = false)
    @Setter
    private LocalTime gioKetThuc;

    public LichLamViec(String maLLV, TaiKhoan bacSi, LocalDate ngay, LocalTime gioBatDau, LocalTime gioKetThuc) {
        if (!gioKetThuc.isAfter(gioBatDau)) {
            throw new IllegalArgumentException("Giờ kết thúc ca phải sau giờ bắt đầu");
        }
        this.maLLV = maLLV;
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
}
