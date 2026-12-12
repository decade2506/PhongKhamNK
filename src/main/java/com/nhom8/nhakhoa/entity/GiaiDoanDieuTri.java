package com.nhom8.nhakhoa.entity;

import com.nhom8.nhakhoa.entity.enums.TrangThaiGiaiDoan;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

/** Một giai đoạn của kế hoạch điều trị, kèm các dịch vụ dự kiến (bảng GiaiDoan_DichVu). */
@Entity
@Table(name = "GiaiDoanDieuTri")
public class GiaiDoanDieuTri {

    @Id
    @Column(name = "MaGiaiDoan", length = 10)
    private String maGiaiDoan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaKeHoach", nullable = false)
    private KeHoachDieuTri keHoach;

    @Column(name = "ThuTu", nullable = false)
    private int thuTu;

    @Column(name = "TenGiaiDoan", nullable = false, length = 100)
    private String tenGiaiDoan;

    @Column(name = "ThoiGianDuKien")
    private LocalDate thoiGianDuKien;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiGiaiDoan trangThai = TrangThaiGiaiDoan.CHUA_BAT_DAU;

    @ManyToMany
    @JoinTable(name = "GiaiDoan_DichVu",
            joinColumns = @JoinColumn(name = "MaGiaiDoan"),
            inverseJoinColumns = @JoinColumn(name = "MaDichVu"))
    private Set<DichVu> dichVus = new LinkedHashSet<>();

    protected GiaiDoanDieuTri() {
    }

    GiaiDoanDieuTri(String maGiaiDoan, KeHoachDieuTri keHoach, int thuTu, String tenGiaiDoan, LocalDate thoiGianDuKien) {
        this.maGiaiDoan = maGiaiDoan;
        this.keHoach = keHoach;
        this.thuTu = thuTu;
        this.tenGiaiDoan = tenGiaiDoan;
        this.thoiGianDuKien = thoiGianDuKien;
    }

    // ----- Nghiệp vụ (UC16, UC18) -----

    /** Thêm dịch vụ dự kiến; chỉ nhận dịch vụ đang hoạt động. */
    public void themDichVu(DichVu dichVu) {
        if (!dichVu.dangHoatDong()) {
            throw new IllegalArgumentException("Dịch vụ \"" + dichVu.getTenDichVu() + "\" đã ngưng, không thể đưa vào kế hoạch");
        }
        dichVus.add(dichVu);
    }

    /** Cập nhật trạng thái giai đoạn rồi kiểm tra kế hoạch đã hoàn thành chưa. */
    public void capNhatTrangThai(TrangThaiGiaiDoan trangThaiMoi) {
        this.trangThai = trangThaiMoi;
        keHoach.kiemTraHoanThanh();
    }

    // ----- Getter / setter -----

    public String getMaGiaiDoan() { return maGiaiDoan; }
    public KeHoachDieuTri getKeHoach() { return keHoach; }
    public int getThuTu() { return thuTu; }

    public String getTenGiaiDoan() { return tenGiaiDoan; }
    public void setTenGiaiDoan(String tenGiaiDoan) { this.tenGiaiDoan = tenGiaiDoan; }

    public LocalDate getThoiGianDuKien() { return thoiGianDuKien; }
    public void setThoiGianDuKien(LocalDate thoiGianDuKien) { this.thoiGianDuKien = thoiGianDuKien; }

    public TrangThaiGiaiDoan getTrangThai() { return trangThai; }
    public Set<DichVu> getDichVus() { return dichVus; }
}
