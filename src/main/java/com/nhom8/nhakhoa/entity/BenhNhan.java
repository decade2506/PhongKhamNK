package com.nhom8.nhakhoa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Bệnh nhân. Lớp HoSoDieuTri trong sơ đồ lớp không có bảng riêng:
 * mỗi bệnh nhân có đúng một hồ sơ, ngày tạo hồ sơ lưu ở {@link #ngayTaoHoSo},
 * nội dung hồ sơ là các LanKham và KeHoachDieuTri của bệnh nhân.
 */
@Entity
@Table(name = "BenhNhan")
public class BenhNhan {

    @Id
    @Column(name = "MaBenhNhan", length = 10)
    private String maBenhNhan;

    @Column(name = "HoTen", nullable = false, length = 100)
    private String hoTen;

    @Column(name = "GioiTinh", length = 10)
    private String gioiTinh;

    @Column(name = "NgaySinh")
    private LocalDate ngaySinh;

    @Column(name = "SoDienThoai", nullable = false, unique = true, length = 15)
    private String soDienThoai;

    @Column(name = "CCCD", unique = true, length = 12)
    private String cccd;

    @Column(name = "Email", length = 100)
    private String email;

    @Column(name = "DiaChi")
    private String diaChi;

    @Column(name = "TienSuBenh", columnDefinition = "TEXT")
    private String tienSuBenh;

    @Column(name = "NguoiGiamHo", length = 100)
    private String nguoiGiamHo;

    @Column(name = "NgayTaoHoSo", nullable = false)
    private LocalDate ngayTaoHoSo;

    protected BenhNhan() {
    }

    public BenhNhan(String maBenhNhan, String hoTen, String soDienThoai) {
        this.maBenhNhan = maBenhNhan;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.ngayTaoHoSo = LocalDate.now();
    }

    public String getMaBenhNhan() { return maBenhNhan; }
    public void setMaBenhNhan(String maBenhNhan) { this.maBenhNhan = maBenhNhan; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }

    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getCccd() { return cccd; }
    public void setCccd(String cccd) { this.cccd = cccd; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getTienSuBenh() { return tienSuBenh; }
    public void setTienSuBenh(String tienSuBenh) { this.tienSuBenh = tienSuBenh; }

    public String getNguoiGiamHo() { return nguoiGiamHo; }
    public void setNguoiGiamHo(String nguoiGiamHo) { this.nguoiGiamHo = nguoiGiamHo; }

    public LocalDate getNgayTaoHoSo() { return ngayTaoHoSo; }
    public void setNgayTaoHoSo(LocalDate ngayTaoHoSo) { this.ngayTaoHoSo = ngayTaoHoSo; }
}
