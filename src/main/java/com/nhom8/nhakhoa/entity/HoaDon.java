package com.nhom8.nhakhoa.entity;

import com.nhom8.nhakhoa.entity.enums.TrangThaiHoaDon;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Hóa đơn của bệnh nhân, thanh toán được nhiều đợt. */
@Entity
@Table(name = "HoaDon")
public class HoaDon {

    @Id
    @Column(name = "MaHoaDon", length = 10)
    private String maHoaDon;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaBenhNhan", nullable = false)
    private BenhNhan benhNhan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaNguoiLap", nullable = false)
    private TaiKhoan nguoiLap;

    @Column(name = "NgayLap", nullable = false)
    private LocalDateTime ngayLap;

    @Column(name = "TongTien", nullable = false, precision = 12, scale = 2)
    private BigDecimal tongTien = BigDecimal.ZERO;

    @Column(name = "TrangThai", nullable = false, length = 30)
    private TrangThaiHoaDon trangThai = TrangThaiHoaDon.CHUA_THANH_TOAN;

    @Column(name = "LyDoHuy")
    private String lyDoHuy;

    @OneToMany(mappedBy = "hoaDon", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChiTietHoaDon> chiTiets = new ArrayList<>();

    @OneToMany(mappedBy = "hoaDon", cascade = CascadeType.ALL)
    @OrderBy("thoiGianThanhToan")
    private List<ThanhToan> thanhToans = new ArrayList<>();

    protected HoaDon() {
    }

    public HoaDon(String maHoaDon, BenhNhan benhNhan, TaiKhoan nguoiLap, LocalDateTime ngayLap) {
        this.maHoaDon = maHoaDon;
        this.benhNhan = benhNhan;
        this.nguoiLap = nguoiLap;
        this.ngayLap = ngayLap;
    }

    // ----- Nghiệp vụ (UC23 - UC28) -----

    /** Thêm một dòng hóa đơn với đơn giá là giá dịch vụ tại thời điểm lập, rồi tính lại tổng tiền. */
    public void themChiTiet(DichVuThucHien dvth) {
        chiTiets.add(new ChiTietHoaDon(this, dvth, dvth.getDichVu().getGia()));
        tinhTongTien();
    }

    public BigDecimal tinhTongTien() {
        this.tongTien = chiTiets.stream().map(ChiTietHoaDon::getThanhTien).reduce(BigDecimal.ZERO, BigDecimal::add);
        return tongTien;
    }

    public BigDecimal tinhSoTienDaThanhToan() {
        return thanhToans.stream().map(ThanhToan::getSoTien).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal tinhSoTienConLai() {
        return tongTien.subtract(tinhSoTienDaThanhToan());
    }

    /** Ghi nhận một đợt thanh toán; số tiền phải dương và không vượt số còn phải trả. */
    public ThanhToan ghiNhanThanhToan(String maThanhToan, TaiKhoan nguoiGhiNhan, BigDecimal soTien, LocalDateTime thoiGian) {
        if (trangThai == TrangThaiHoaDon.DA_HUY) {
            throw new IllegalStateException("Hóa đơn đã hủy, không thể thanh toán");
        }
        if (soTien == null || soTien.signum() <= 0) {
            throw new IllegalArgumentException("Số tiền thanh toán phải lớn hơn 0");
        }
        if (soTien.compareTo(tinhSoTienConLai()) > 0) {
            throw new IllegalArgumentException("Số tiền thanh toán vượt quá số tiền còn phải thanh toán");
        }
        ThanhToan tt = new ThanhToan(maThanhToan, this, nguoiGhiNhan, soTien, thoiGian);
        thanhToans.add(tt);
        capNhatTrangThai();
        return tt;
    }

    /** Tự xác định trạng thái theo số tiền đã thanh toán. */
    public void capNhatTrangThai() {
        if (trangThai == TrangThaiHoaDon.DA_HUY) {
            return;
        }
        BigDecimal daTra = tinhSoTienDaThanhToan();
        if (daTra.signum() == 0) {
            trangThai = TrangThaiHoaDon.CHUA_THANH_TOAN;
        } else if (daTra.compareTo(tongTien) >= 0) {
            trangThai = TrangThaiHoaDon.DA_THANH_TOAN;
        } else {
            trangThai = TrangThaiHoaDon.THANH_TOAN_MOT_PHAN;
        }
    }

    /** Hủy hóa đơn: chỉ khi chưa có khoản thanh toán nào; không xóa. */
    public void huy(String lyDo) {
        if (!thanhToans.isEmpty()) {
            throw new IllegalStateException("Hóa đơn đã có khoản thanh toán, không thể hủy");
        }
        this.trangThai = TrangThaiHoaDon.DA_HUY;
        this.lyDoHuy = lyDo;
    }

    public boolean daHuy() {
        return trangThai == TrangThaiHoaDon.DA_HUY;
    }

    // ----- Getter -----

    public String getMaHoaDon() { return maHoaDon; }
    public BenhNhan getBenhNhan() { return benhNhan; }
    public TaiKhoan getNguoiLap() { return nguoiLap; }
    public LocalDateTime getNgayLap() { return ngayLap; }
    public BigDecimal getTongTien() { return tongTien; }
    public TrangThaiHoaDon getTrangThai() { return trangThai; }
    public String getLyDoHuy() { return lyDoHuy; }
    public List<ChiTietHoaDon> getChiTiets() { return chiTiets; }
    public List<ThanhToan> getThanhToans() { return thanhToans; }
}
