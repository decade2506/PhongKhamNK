package com.nhom8.nhakhoa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Vật tư y tế và số lượng tồn. */
@Entity
@Table(name = "VatTuYTe")
public class VatTuYTe {

    @Id
    @Column(name = "MaVatTu", length = 10)
    private String maVatTu;

    @Column(name = "TenVatTu", nullable = false, unique = true, length = 100)
    private String tenVatTu;

    @Column(name = "LoaiVatTu", nullable = false, length = 50)
    private String loaiVatTu;

    @Column(name = "DonViTinh", nullable = false, length = 20)
    private String donViTinh;

    @Column(name = "MucTonToiThieu", nullable = false)
    private int mucTonToiThieu;

    @Column(name = "SoLuongTon", nullable = false)
    private int soLuongTon;

    protected VatTuYTe() {
    }

    public VatTuYTe(String maVatTu, String tenVatTu, String loaiVatTu, String donViTinh, int mucTonToiThieu) {
        this.maVatTu = maVatTu;
        this.tenVatTu = tenVatTu;
        this.loaiVatTu = loaiVatTu;
        this.donViTinh = donViTinh;
        setMucTonToiThieu(mucTonToiThieu);
    }

    // ----- Nghiệp vụ (UC31 - UC33) -----

    public void tangTonKho(int soLuong) {
        if (soLuong <= 0) {
            throw new IllegalArgumentException("Số lượng nhập phải lớn hơn 0");
        }
        this.soLuongTon += soLuong;
    }

    public void giamTonKho(int soLuong) {
        if (soLuong <= 0) {
            throw new IllegalArgumentException("Số lượng xuất phải lớn hơn 0");
        }
        if (soLuong > soLuongTon) {
            throw new IllegalArgumentException("Số lượng xuất (" + soLuong + ") vượt quá tồn kho (" + soLuongTon + ")");
        }
        this.soLuongTon -= soLuong;
    }

    public boolean kiemTraDuoiMucToiThieu() {
        return soLuongTon < mucTonToiThieu;
    }

    // ----- Getter / setter -----

    public String getMaVatTu() { return maVatTu; }

    public String getTenVatTu() { return tenVatTu; }
    public void setTenVatTu(String tenVatTu) { this.tenVatTu = tenVatTu; }

    public String getLoaiVatTu() { return loaiVatTu; }
    public void setLoaiVatTu(String loaiVatTu) { this.loaiVatTu = loaiVatTu; }

    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }

    public int getMucTonToiThieu() { return mucTonToiThieu; }
    public void setMucTonToiThieu(int mucTonToiThieu) {
        if (mucTonToiThieu < 0) {
            throw new IllegalArgumentException("Mức tồn tối thiểu không được âm");
        }
        this.mucTonToiThieu = mucTonToiThieu;
    }

    public int getSoLuongTon() { return soLuongTon; }
}
