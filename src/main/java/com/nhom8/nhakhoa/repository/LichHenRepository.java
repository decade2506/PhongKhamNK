package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.LichHen;
import com.nhom8.nhakhoa.entity.enums.TrangThaiLichHen;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LichHenRepository extends JpaRepository<LichHen, String> {

    /** Bác sĩ có lịch hẹn chưa hủy trong khoảng [tu, den) không. */
    boolean existsByBacSi_MaTaiKhoanAndTrangThaiNotAndNgayGioHenGreaterThanEqualAndNgayGioHenLessThan(
            String maBacSi, TrangThaiLichHen trangThai, LocalDateTime tu, LocalDateTime den);

    /** Lịch hẹn chưa hủy của bác sĩ trong khoảng [tu, den), bỏ qua lịch hẹn boQua (khi cập nhật). */
    @Query("""
            SELECT l FROM LichHen l
            WHERE l.bacSi.maTaiKhoan = :maBacSi AND l.trangThai <> :daHuy
              AND l.ngayGioHen >= :tu AND l.ngayGioHen < :den
              AND (:boQua IS NULL OR l.maLichHen <> :boQua)
            ORDER BY l.ngayGioHen
            """)
    List<LichHen> daDangKy(@Param("maBacSi") String maBacSi, @Param("tu") LocalDateTime tu,
                           @Param("den") LocalDateTime den, @Param("boQua") String boQua,
                           @Param("daHuy") TrangThaiLichHen daHuy);

    /** Lịch hẹn của bệnh nhân, mới nhất trước, kèm bác sĩ. */
    @Query("SELECT l FROM LichHen l LEFT JOIN FETCH l.bacSi WHERE l.benhNhan.maBenhNhan = :ma ORDER BY l.ngayGioHen DESC")
    List<LichHen> cuaBenhNhan(@Param("ma") String maBenhNhan);

    /** Chi tiết lịch hẹn kèm bệnh nhân, bác sĩ, người tạo. */
    @Query("""
            SELECT l FROM LichHen l
            LEFT JOIN FETCH l.benhNhan LEFT JOIN FETCH l.bacSi LEFT JOIN FETCH l.nguoiTao
            WHERE l.maLichHen = :ma
            """)
    Optional<LichHen> chiTiet(@Param("ma") String ma);

    String DIEU_KIEN_TIM_KIEM = """
            WHERE (:tuKhoa IS NULL
                   OR l.maLichHen LIKE CONCAT('%', :tuKhoa, '%')
                   OR bn.maBenhNhan LIKE CONCAT('%', :tuKhoa, '%')
                   OR bn.hoTen LIKE CONCAT('%', :tuKhoa, '%')
                   OR l.hoTenLienHe LIKE CONCAT('%', :tuKhoa, '%')
                   OR l.soDienThoaiLienHe LIKE CONCAT('%', :tuKhoa, '%'))
              AND (:maBacSi IS NULL OR bs.maTaiKhoan = :maBacSi)
              AND (:trangThai IS NULL OR l.trangThai = :trangThai)
              AND (:tu IS NULL OR l.ngayGioHen >= :tu)
              AND (:den IS NULL OR l.ngayGioHen < :den)
            """;

    /** UC13: tra cứu theo bệnh nhân / người liên hệ, bác sĩ, trạng thái, khoảng thời gian [tu, den). */
    @EntityGraph(attributePaths = {"benhNhan", "bacSi"})
    @Query(value = "SELECT l FROM LichHen l LEFT JOIN l.benhNhan bn LEFT JOIN l.bacSi bs " + DIEU_KIEN_TIM_KIEM,
            countQuery = "SELECT COUNT(l) FROM LichHen l LEFT JOIN l.benhNhan bn LEFT JOIN l.bacSi bs " + DIEU_KIEN_TIM_KIEM)
    Page<LichHen> timKiem(@Param("tuKhoa") String tuKhoa, @Param("maBacSi") String maBacSi,
                          @Param("trangThai") TrangThaiLichHen trangThai,
                          @Param("tu") LocalDateTime tu, @Param("den") LocalDateTime den, Pageable pageable);

    long countByTrangThai(TrangThaiLichHen trangThai);

    /** Lịch hẹn theo trạng thái trong khoảng [tu, den), kèm bệnh nhân và bác sĩ; maBacSi null = mọi bác sĩ. */
    @Query("""
            SELECT l FROM LichHen l LEFT JOIN FETCH l.benhNhan JOIN FETCH l.bacSi b
            WHERE l.trangThai = :trangThai AND l.ngayGioHen >= :tu AND l.ngayGioHen < :den
              AND (:maBacSi IS NULL OR b.maTaiKhoan = :maBacSi)
            ORDER BY l.ngayGioHen
            """)
    List<LichHen> theoTrangThaiTrongKhoang(@Param("maBacSi") String maBacSi, @Param("trangThai") TrangThaiLichHen trangThai,
                                           @Param("tu") LocalDateTime tu, @Param("den") LocalDateTime den);
}
