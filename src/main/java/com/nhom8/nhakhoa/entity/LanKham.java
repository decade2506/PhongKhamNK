package com.nhom8.nhakhoa.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Một lần khám: thông tin ban đầu, kết quả khám và chẩn đoán. */
@Entity
@Table(name = "LanKham")
public class LanKham {

    @Id
    @Column(name = "MaLanKham", length = 10)
    private String maLanKham;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaBenhNhan", nullable = false)
    private BenhNhan benhNhan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaBacSi", nullable = false)
    private TaiKhoan bacSi;

    /** Lịch hẹn dẫn tới lần khám (nếu có). */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaLichHen", unique = true)
    private LichHen lichHen;

    @Column(name = "ThoiGianKham", nullable = false)
    private LocalDateTime thoiGianKham;

    @Column(name = "LyDoKham")
    private String lyDoKham;

    @Column(name = "TrieuChung", columnDefinition = "TEXT")
    private String trieuChung;

    @Column(name = "TinhTrangRangMieng", columnDefinition = "TEXT")
    private String tinhTrangRangMieng;

    @Column(name = "KetQuaKham", columnDefinition = "TEXT")
    private String ketQuaKham;

    @Column(name = "ChanDoan", columnDefinition = "TEXT")
    private String chanDoan;

    @OneToMany(mappedBy = "lanKham", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id.soRang")
    private List<TinhTrangRang> tinhTrangRangs = new ArrayList<>();

    protected LanKham() {
    }

    public LanKham(String maLanKham, BenhNhan benhNhan, TaiKhoan bacSi, LocalDateTime thoiGianKham) {
        this.maLanKham = maLanKham;
        this.benhNhan = benhNhan;
        this.bacSi = bacSi;
        this.thoiGianKham = thoiGianKham;
    }

    // ----- Nghiệp vụ (UC15) -----

    public void ghiNhanKetQuaChanDoan(String ketQuaKham, String chanDoan) {
        this.ketQuaKham = ketQuaKham;
        this.chanDoan = chanDoan;
    }

    /** Thêm hoặc cập nhật tình trạng của một răng trong lần khám. */
    public void ghiNhanTinhTrangRang(int soRang, String tinhTrang, String ghiChu) {
        for (TinhTrangRang r : tinhTrangRangs) {
            if (r.getSoRang() == soRang) {
                r.capNhatTinhTrang(tinhTrang, ghiChu);
                return;
            }
        }
        tinhTrangRangs.add(new TinhTrangRang(this, soRang, tinhTrang, ghiChu));
    }

    // ----- Getter / setter -----

    public String getMaLanKham() { return maLanKham; }

    public BenhNhan getBenhNhan() { return benhNhan; }

    public TaiKhoan getBacSi() { return bacSi; }

    public LichHen getLichHen() { return lichHen; }
    public void setLichHen(LichHen lichHen) { this.lichHen = lichHen; }

    public LocalDateTime getThoiGianKham() { return thoiGianKham; }

    public String getLyDoKham() { return lyDoKham; }
    public void setLyDoKham(String lyDoKham) { this.lyDoKham = lyDoKham; }

    public String getTrieuChung() { return trieuChung; }
    public void setTrieuChung(String trieuChung) { this.trieuChung = trieuChung; }

    public String getTinhTrangRangMieng() { return tinhTrangRangMieng; }
    public void setTinhTrangRangMieng(String tinhTrangRangMieng) { this.tinhTrangRangMieng = tinhTrangRangMieng; }

    public String getKetQuaKham() { return ketQuaKham; }

    public String getChanDoan() { return chanDoan; }

    public List<TinhTrangRang> getTinhTrangRangs() { return tinhTrangRangs; }
}
