package com.nhom8.nhakhoa.entity;

import com.nhom8.nhakhoa.entity.enums.TrangThaiDichVu;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Dịch vụ nha khoa trong bảng giá. */
@Entity
@Table(name = "DichVu")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DichVu {

    @Id
    @Column(name = "MaDichVu", length = 10)
    private String maDichVu;

    @Column(name = "TenDichVu", nullable = false, unique = true, length = 100)
    @Setter
    private String tenDichVu;

    @Column(name = "MoTa", columnDefinition = "TEXT")
    @Setter
    private String moTa;

    @Column(name = "Gia", nullable = false, precision = 12, scale = 2)
    private BigDecimal gia;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiDichVu trangThai = TrangThaiDichVu.DANG_HOAT_DONG;

    public DichVu(String maDichVu, String tenDichVu, BigDecimal gia) {
        this.maDichVu = maDichVu;
        this.tenDichVu = tenDichVu;
        setGia(gia);
    }

    // ----- Nghiệp vụ (UC22) -----

    /** Ngưng: không chọn được khi lập kế hoạch mới, dịch vụ đã thực hiện vẫn lập hóa đơn bình thường. */
    public void ngung() {
        if (!dangHoatDong()) {
            throw new IllegalStateException("Dịch vụ đã ngưng trước đó");
        }
        this.trangThai = TrangThaiDichVu.NGUNG;
    }

    public void kichHoat() {
        if (dangHoatDong()) {
            throw new IllegalStateException("Dịch vụ đang hoạt động");
        }
        this.trangThai = TrangThaiDichVu.DANG_HOAT_DONG;
    }

    public boolean dangHoatDong() {
        return trangThai == TrangThaiDichVu.DANG_HOAT_DONG;
    }

    public void setGia(BigDecimal gia) {
        if (gia == null || gia.signum() < 0) {
            throw new IllegalArgumentException("Giá dịch vụ phải lớn hơn hoặc bằng 0");
        }
        this.gia = gia;
    }
}
