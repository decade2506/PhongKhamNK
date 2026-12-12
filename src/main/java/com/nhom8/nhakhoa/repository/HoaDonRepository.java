package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.HoaDon;
import com.nhom8.nhakhoa.entity.enums.TrangThaiHoaDon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface HoaDonRepository extends JpaRepository<HoaDon, String> {

    /** Hóa đơn của bệnh nhân kèm các đợt thanh toán (để tính số tiền còn lại). */
    @Query("""
            SELECT DISTINCT h FROM HoaDon h LEFT JOIN FETCH h.thanhToans
            WHERE h.benhNhan.maBenhNhan = :ma ORDER BY h.ngayLap DESC
            """)
    List<HoaDon> cuaBenhNhan(@Param("ma") String maBenhNhan);

    /** Chi tiết hóa đơn kèm bệnh nhân, người lập và các dòng dịch vụ (thanh toán nạp riêng để tránh fetch hai bag). */
    @Query("""
            SELECT DISTINCT h FROM HoaDon h JOIN FETCH h.benhNhan JOIN FETCH h.nguoiLap
            LEFT JOIN FETCH h.chiTiets c LEFT JOIN FETCH c.dichVuThucHien d LEFT JOIN FETCH d.dichVu
            WHERE h.maHoaDon = :ma
            """)
    Optional<HoaDon> chiTiet(@Param("ma") String ma);

    String DIEU_KIEN_TIM_KIEM = """
            WHERE (:tuKhoa IS NULL
                   OR h.maHoaDon LIKE CONCAT('%', :tuKhoa, '%')
                   OR bn.maBenhNhan LIKE CONCAT('%', :tuKhoa, '%')
                   OR bn.hoTen LIKE CONCAT('%', :tuKhoa, '%')
                   OR bn.soDienThoai LIKE CONCAT('%', :tuKhoa, '%'))
              AND (:trangThai IS NULL OR h.trangThai = :trangThai)
              AND (:tu IS NULL OR h.ngayLap >= :tu)
              AND (:den IS NULL OR h.ngayLap < :den)
            """;

    /** UC25: tra cứu theo mã hóa đơn / bệnh nhân, trạng thái, khoảng ngày lập [tu, den). */
    @EntityGraph(attributePaths = {"benhNhan"})
    @Query(value = "SELECT h FROM HoaDon h JOIN h.benhNhan bn " + DIEU_KIEN_TIM_KIEM,
            countQuery = "SELECT COUNT(h) FROM HoaDon h JOIN h.benhNhan bn " + DIEU_KIEN_TIM_KIEM)
    Page<HoaDon> timKiem(@Param("tuKhoa") String tuKhoa, @Param("trangThai") TrangThaiHoaDon trangThai,
                         @Param("tu") LocalDateTime tu, @Param("den") LocalDateTime den, Pageable pageable);

    /** Tổng tiền các hóa đơn còn hiệu lực (không tính hóa đơn đã hủy) khớp tiêu chí tra cứu. */
    @Query("SELECT COALESCE(SUM(h.tongTien), 0) FROM HoaDon h JOIN h.benhNhan bn " + DIEU_KIEN_TIM_KIEM
            + " AND h.trangThai <> com.nhom8.nhakhoa.entity.enums.TrangThaiHoaDon.DA_HUY")
    BigDecimal tongTien(@Param("tuKhoa") String tuKhoa, @Param("trangThai") TrangThaiHoaDon trangThai,
                        @Param("tu") LocalDateTime tu, @Param("den") LocalDateTime den);

    /** Tổng số tiền đã thanh toán của các hóa đơn khớp tiêu chí tra cứu. */
    @Query("SELECT COALESCE(SUM(t.soTien), 0) FROM ThanhToan t JOIN t.hoaDon h JOIN h.benhNhan bn " + DIEU_KIEN_TIM_KIEM)
    BigDecimal tongDaThanhToan(@Param("tuKhoa") String tuKhoa, @Param("trangThai") TrangThaiHoaDon trangThai,
                               @Param("tu") LocalDateTime tu, @Param("den") LocalDateTime den);

    long countByTrangThai(TrangThaiHoaDon trangThai);

    /** Hóa đơn còn nợ lâu nhất trước (trang chủ nhân viên). */
    @EntityGraph(attributePaths = {"benhNhan"})
    List<HoaDon> findTop5ByTrangThaiInOrderByNgayLapAsc(Collection<TrangThaiHoaDon> trangThais);

    long countByTrangThaiIn(Collection<TrangThaiHoaDon> trangThais);
}
