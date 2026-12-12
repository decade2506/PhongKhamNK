package com.nhom8.nhakhoa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** Phiếu xuất kho để dùng cho điều trị hoặc thanh lý. */
@Entity
@DiscriminatorValue(PhieuXuatKho.LOAI)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PhieuXuatKho extends PhieuKho {

    public static final String LOAI = "Xuất";

    @Column(name = "LyDoXuat")
    private String lyDoXuat;

    /** Lập phiếu xuất và giảm tồn kho; không cho xuất vượt tồn (UC32). */
    public PhieuXuatKho(String maPhieu, VatTuYTe vatTu, TaiKhoan nguoiLap, LocalDate ngayXuat, int soLuong, String lyDoXuat) {
        super(maPhieu, vatTu, nguoiLap, ngayXuat, soLuong);
        if (lyDoXuat == null || lyDoXuat.isBlank()) {
            throw new IllegalArgumentException("Phiếu xuất phải có lý do xuất");
        }
        this.lyDoXuat = lyDoXuat;
        vatTu.giamTonKho(soLuong);
    }

    @Override
    public String getLoaiPhieu() {
        return LOAI;
    }
}
