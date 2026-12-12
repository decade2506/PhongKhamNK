package com.nhom8.nhakhoa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Một dịch vụ đã thực hiện cho bệnh nhân, làm căn cứ lập hóa đơn.
 * Gắn với đúng một trong hai: giai đoạn điều trị (làm theo kế hoạch)
 * hoặc lần khám (dịch vụ chẩn đoán như chụp X-quang).
 */
@Entity
@Table(name = "DichVuThucHien")
public class DichVuThucHien {

    @Id
    @Column(name = "MaDVTH", length = 10)
    private String maDichVuThucHien;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaDichVu", nullable = false)
    private DichVu dichVu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaBacSi", nullable = false)
    private TaiKhoan bacSi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaGiaiDoan")
    private GiaiDoanDieuTri giaiDoan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaLanKham")
    private LanKham lanKham;

    @Column(name = "ViTriRang")
    private Integer viTriRang;

    @Column(name = "KetQua", columnDefinition = "TEXT")
    private String ketQua;

    @Column(name = "ThoiGianThucHien", nullable = false)
    private LocalDateTime thoiGianThucHien;

    protected DichVuThucHien() {
    }

    private DichVuThucHien(String ma, DichVu dichVu, TaiKhoan bacSi, Integer viTriRang, LocalDateTime thoiGian) {
        if (viTriRang != null && !TinhTrangRang.laSoRangHopLe(viTriRang)) {
            throw new IllegalArgumentException("Vị trí răng không hợp lệ theo hệ FDI: " + viTriRang);
        }
        this.maDichVuThucHien = ma;
        this.dichVu = dichVu;
        this.bacSi = bacSi;
        this.viTriRang = viTriRang;
        this.thoiGianThucHien = thoiGian;
    }

    /** Dịch vụ thực hiện theo một giai đoạn của kế hoạch điều trị (UC17). */
    public static DichVuThucHien theoGiaiDoan(String ma, DichVu dichVu, TaiKhoan bacSi, GiaiDoanDieuTri giaiDoan,
                                              Integer viTriRang, LocalDateTime thoiGian) {
        DichVuThucHien d = new DichVuThucHien(ma, dichVu, bacSi, viTriRang, thoiGian);
        d.giaiDoan = giaiDoan;
        return d;
    }

    /** Dịch vụ chẩn đoán thực hiện trong một lần khám (UC17). */
    public static DichVuThucHien trongLanKham(String ma, DichVu dichVu, TaiKhoan bacSi, LanKham lanKham,
                                              Integer viTriRang, LocalDateTime thoiGian) {
        DichVuThucHien d = new DichVuThucHien(ma, dichVu, bacSi, viTriRang, thoiGian);
        d.lanKham = lanKham;
        return d;
    }

    /** Bệnh nhân của dịch vụ, lấy qua lần khám hoặc kế hoạch điều trị. */
    public BenhNhan getBenhNhan() {
        return lanKham != null ? lanKham.getBenhNhan() : giaiDoan.getKeHoach().getBenhNhan();
    }

    public void nhapKetQua(String ketQua) {
        this.ketQua = ketQua;
    }

    public String getMaDichVuThucHien() { return maDichVuThucHien; }
    public DichVu getDichVu() { return dichVu; }
    public TaiKhoan getBacSi() { return bacSi; }
    public GiaiDoanDieuTri getGiaiDoan() { return giaiDoan; }
    public LanKham getLanKham() { return lanKham; }
    public Integer getViTriRang() { return viTriRang; }
    public String getKetQua() { return ketQua; }
    public LocalDateTime getThoiGianThucHien() { return thoiGianThucHien; }
}
