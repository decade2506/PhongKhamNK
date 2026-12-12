package com.nhom8.nhakhoa.entity;

import com.nhom8.nhakhoa.entity.enums.TrangThaiGiaiDoan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiKeHoach;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Kế hoạch điều trị gồm nhiều giai đoạn. */
@Entity
@Table(name = "KeHoachDieuTri")
public class KeHoachDieuTri {

    @Id
    @Column(name = "MaKeHoach", length = 10)
    private String maKeHoach;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaBenhNhan", nullable = false)
    private BenhNhan benhNhan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaBacSi", nullable = false)
    private TaiKhoan bacSi;

    @Column(name = "NgayLap", nullable = false)
    private LocalDate ngayLap;

    @Column(name = "ChiPhiDuKien", precision = 12, scale = 2)
    private BigDecimal chiPhiDuKien;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiKeHoach trangThai = TrangThaiKeHoach.DANG_DIEU_TRI;

    @OneToMany(mappedBy = "keHoach", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("thuTu")
    private List<GiaiDoanDieuTri> giaiDoans = new ArrayList<>();

    protected KeHoachDieuTri() {
    }

    public KeHoachDieuTri(String maKeHoach, BenhNhan benhNhan, TaiKhoan bacSi, LocalDate ngayLap) {
        this.maKeHoach = maKeHoach;
        this.benhNhan = benhNhan;
        this.bacSi = bacSi;
        this.ngayLap = ngayLap;
    }

    // ----- Nghiệp vụ (UC16, UC18) -----

    /** Thêm giai đoạn mới vào cuối kế hoạch, thứ tự tự tăng. */
    public GiaiDoanDieuTri themGiaiDoan(String maGiaiDoan, String tenGiaiDoan, LocalDate thoiGianDuKien) {
        GiaiDoanDieuTri gd = new GiaiDoanDieuTri(maGiaiDoan, this, giaiDoans.size() + 1, tenGiaiDoan, thoiGianDuKien);
        giaiDoans.add(gd);
        return gd;
    }

    /** Tổng giá các dịch vụ dự kiến của mọi giai đoạn; lưu vào chiPhiDuKien. */
    public BigDecimal tinhChiPhiDuKien() {
        BigDecimal tong = BigDecimal.ZERO;
        for (GiaiDoanDieuTri gd : giaiDoans) {
            for (DichVu dv : gd.getDichVus()) {
                tong = tong.add(dv.getGia());
            }
        }
        this.chiPhiDuKien = tong;
        return tong;
    }

    /** Chuyển sang Hoàn thành khi mọi giai đoạn đã hoàn thành, ngược lại là Đang điều trị. */
    public void kiemTraHoanThanh() {
        boolean xong = !giaiDoans.isEmpty()
                && giaiDoans.stream().allMatch(gd -> gd.getTrangThai() == TrangThaiGiaiDoan.HOAN_THANH);
        this.trangThai = xong ? TrangThaiKeHoach.HOAN_THANH : TrangThaiKeHoach.DANG_DIEU_TRI;
    }

    /** Tiến độ theo phần trăm số giai đoạn đã hoàn thành (0-100). */
    public int layTienDo() {
        if (giaiDoans.isEmpty()) {
            return 0;
        }
        long xong = giaiDoans.stream().filter(gd -> gd.getTrangThai() == TrangThaiGiaiDoan.HOAN_THANH).count();
        return (int) (xong * 100 / giaiDoans.size());
    }

    // ----- Getter -----

    public String getMaKeHoach() { return maKeHoach; }
    public BenhNhan getBenhNhan() { return benhNhan; }
    public TaiKhoan getBacSi() { return bacSi; }
    public LocalDate getNgayLap() { return ngayLap; }
    public BigDecimal getChiPhiDuKien() { return chiPhiDuKien; }
    public TrangThaiKeHoach getTrangThai() { return trangThai; }
    public List<GiaiDoanDieuTri> getGiaiDoans() { return giaiDoans; }
}
