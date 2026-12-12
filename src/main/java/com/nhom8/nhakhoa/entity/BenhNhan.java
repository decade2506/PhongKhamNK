package com.nhom8.nhakhoa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Bệnh nhân. Lớp HoSoDieuTri trong sơ đồ lớp không có bảng riêng:
 * mỗi bệnh nhân có đúng một hồ sơ, ngày tạo hồ sơ lưu ở {@link #ngayTaoHoSo},
 * nội dung hồ sơ là các LanKham và KeHoachDieuTri của bệnh nhân.
 */
@Entity
@Table(name = "BenhNhan")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BenhNhan {

    @Id
    @Column(name = "MaBenhNhan", length = 10)
    private String maBenhNhan;

    @Column(name = "HoTen", nullable = false, length = 100)
    @Setter
    private String hoTen;

    @Column(name = "GioiTinh", length = 10)
    @Setter
    private String gioiTinh;

    @Column(name = "NgaySinh")
    @Setter
    private LocalDate ngaySinh;

    @Column(name = "SoDienThoai", nullable = false, unique = true, length = 15)
    @Setter
    private String soDienThoai;

    @Column(name = "CCCD", unique = true, length = 12)
    @Setter
    private String cccd;

    @Column(name = "Email", length = 100)
    @Setter
    private String email;

    @Column(name = "DiaChi")
    @Setter
    private String diaChi;

    @Column(name = "TienSuBenh", columnDefinition = "TEXT")
    @Setter
    private String tienSuBenh;

    @Column(name = "NguoiGiamHo", length = 100)
    @Setter
    private String nguoiGiamHo;

    @Column(name = "NgayTaoHoSo", nullable = false)
    @Setter
    private LocalDate ngayTaoHoSo;

    public BenhNhan(String maBenhNhan, String hoTen, String soDienThoai) {
        this.maBenhNhan = maBenhNhan;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.ngayTaoHoSo = LocalDate.now();
    }
}
