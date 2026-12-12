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
import java.util.Objects;

/** Tình trạng của một răng (hệ FDI) trong một lần khám. */
@Entity
@Table(name = "TinhTrangRang")
public class TinhTrangRang {

    @EmbeddedId
    private Id id;

    @MapsId("maLanKham")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaLanKham")
    private LanKham lanKham;

    @Column(name = "TinhTrang", nullable = false, length = 50)
    private String tinhTrang;

    @Column(name = "GhiChu")
    private String ghiChu;

    protected TinhTrangRang() {
    }

    TinhTrangRang(LanKham lanKham, int soRang, String tinhTrang, String ghiChu) {
        if (!laSoRangHopLe(soRang)) {
            throw new IllegalArgumentException("Số răng không hợp lệ theo hệ FDI: " + soRang);
        }
        this.id = new Id(lanKham.getMaLanKham(), soRang);
        this.lanKham = lanKham;
        this.tinhTrang = tinhTrang;
        this.ghiChu = ghiChu;
    }

    /** Hệ FDI: cung hàm 1-4, răng 1-8. */
    public static boolean laSoRangHopLe(int soRang) {
        int cung = soRang / 10;
        int rang = soRang % 10;
        return cung >= 1 && cung <= 4 && rang >= 1 && rang <= 8;
    }

    public void capNhatTinhTrang(String tinhTrang, String ghiChu) {
        this.tinhTrang = tinhTrang;
        this.ghiChu = ghiChu;
    }

    public int getSoRang() { return id.soRang; }
    public LanKham getLanKham() { return lanKham; }
    public String getTinhTrang() { return tinhTrang; }
    public String getGhiChu() { return ghiChu; }

    @Embeddable
    public static class Id implements Serializable {

        @Column(name = "MaLanKham", length = 10)
        private String maLanKham;

        @Column(name = "SoRang")
        private int soRang;

        protected Id() {
        }

        public Id(String maLanKham, int soRang) {
            this.maLanKham = maLanKham;
            this.soRang = soRang;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Id other && soRang == other.soRang && Objects.equals(maLanKham, other.maLanKham);
        }

        @Override
        public int hashCode() {
            return Objects.hash(maLanKham, soRang);
        }
    }
}
