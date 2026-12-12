package com.nhom8.nhakhoa.entity;

import com.nhom8.nhakhoa.entity.enums.TrangThaiDichVu;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** Dịch vụ nha khoa trong bảng giá. */
@Entity
@Table(name = "DichVu")
public class DichVu {

    @Id
    @Column(name = "MaDichVu", length = 10)
    private String maDichVu;

    @Column(name = "TenDichVu", nullable = false, unique = true, length = 100)
    private String tenDichVu;

    @Column(name = "MoTa", columnDefinition = "TEXT")
    private String moTa;

    @Column(name = "Gia", nullable = false, precision = 12, scale = 2)
    private BigDecimal gia;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiDichVu trangThai = TrangThaiDichVu.DANG_HOAT_DONG;

    protected DichVu() {
    }

    public DichVu(String maDichVu, String tenDichVu, BigDecimal gia) {
        this.maDichVu = maDichVu;
        this.tenDichVu = tenDichVu;
        setGia(gia);
    }

    // ----- Nghiệp vụ (UC22) -----

    public void ngung() {
        this.trangThai = TrangThaiDichVu.NGUNG;
    }

    public void kichHoat() {
        this.trangThai = TrangThaiDichVu.DANG_HOAT_DONG;
    }

    public boolean dangHoatDong() {
        return trangThai == TrangThaiDichVu.DANG_HOAT_DONG;
    }

    // ----- Getter / setter -----

    public String getMaDichVu() { return maDichVu; }

    public String getTenDichVu() { return tenDichVu; }
    public void setTenDichVu(String tenDichVu) { this.tenDichVu = tenDichVu; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public BigDecimal getGia() { return gia; }
    public void setGia(BigDecimal gia) {
        if (gia == null || gia.signum() < 0) {
            throw new IllegalArgumentException("Giá dịch vụ phải lớn hơn hoặc bằng 0");
        }
        this.gia = gia;
    }

    public TrangThaiDichVu getTrangThai() { return trangThai; }
}
