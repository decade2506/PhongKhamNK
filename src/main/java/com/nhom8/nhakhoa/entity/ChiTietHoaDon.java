package com.nhom8.nhakhoa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/** Một dòng hóa đơn, ứng với một dịch vụ đã thực hiện. */
@Entity
@Table(name = "ChiTietHoaDon")
public class ChiTietHoaDon {

    @EmbeddedId
    private Id id;

    @MapsId("maHoaDon")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaHoaDon")
    private HoaDon hoaDon;

    @MapsId("maDVTH")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaDVTH")
    private DichVuThucHien dichVuThucHien;

    @Column(name = "DonGia", nullable = false, precision = 12, scale = 2)
    private BigDecimal donGia;

    @Column(name = "ThanhTien", nullable = false, precision = 12, scale = 2)
    private BigDecimal thanhTien;

    protected ChiTietHoaDon() {
    }

    ChiTietHoaDon(HoaDon hoaDon, DichVuThucHien dvth, BigDecimal donGia) {
        this.id = new Id(hoaDon.getMaHoaDon(), dvth.getMaDichVuThucHien());
        this.hoaDon = hoaDon;
        this.dichVuThucHien = dvth;
        this.donGia = donGia;
        tinhThanhTien();
    }

    /** Mỗi dòng là một lần thực hiện dịch vụ nên thành tiền bằng đơn giá. */
    public BigDecimal tinhThanhTien() {
        this.thanhTien = donGia;
        return thanhTien;
    }

    public HoaDon getHoaDon() { return hoaDon; }
    public DichVuThucHien getDichVuThucHien() { return dichVuThucHien; }
    public BigDecimal getDonGia() { return donGia; }
    public BigDecimal getThanhTien() { return thanhTien; }

    @Embeddable
    public static class Id implements Serializable {

        @Column(name = "MaHoaDon", length = 10)
        private String maHoaDon;

        @Column(name = "MaDVTH", length = 10)
        private String maDVTH;

        protected Id() {
        }

        public Id(String maHoaDon, String maDVTH) {
            this.maHoaDon = maHoaDon;
            this.maDVTH = maDVTH;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Id other && Objects.equals(maHoaDon, other.maHoaDon) && Objects.equals(maDVTH, other.maDVTH);
        }

        @Override
        public int hashCode() {
            return Objects.hash(maHoaDon, maDVTH);
        }
    }
}
