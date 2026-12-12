package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.KeHoachDieuTri;
import com.nhom8.nhakhoa.entity.enums.TrangThaiKeHoach;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface KeHoachDieuTriRepository extends JpaRepository<KeHoachDieuTri, String> {

    /** Kế hoạch của bệnh nhân kèm bác sĩ và các giai đoạn (để tính tiến độ). */
    @Query("""
            SELECT DISTINCT k FROM KeHoachDieuTri k JOIN FETCH k.bacSi LEFT JOIN FETCH k.giaiDoans
            WHERE k.benhNhan.maBenhNhan = :ma ORDER BY k.ngayLap DESC
            """)
    List<KeHoachDieuTri> cuaBenhNhan(@Param("ma") String maBenhNhan);

    /** Chi tiết kế hoạch kèm bệnh nhân, bác sĩ, các giai đoạn. */
    @Query("""
            SELECT DISTINCT k FROM KeHoachDieuTri k
            JOIN FETCH k.benhNhan JOIN FETCH k.bacSi LEFT JOIN FETCH k.giaiDoans
            WHERE k.maKeHoach = :ma
            """)
    Optional<KeHoachDieuTri> chiTiet(@Param("ma") String ma);

    /** UC19: tra cứu hồ sơ điều trị theo bệnh nhân (mã, họ tên, SĐT), bác sĩ phụ trách, trạng thái kế hoạch. */
    @EntityGraph(attributePaths = {"benhNhan", "bacSi"})
    @Query(value = """
            SELECT k FROM KeHoachDieuTri k JOIN k.benhNhan bn JOIN k.bacSi bs
            WHERE (:tuKhoa IS NULL OR bn.maBenhNhan LIKE CONCAT('%', :tuKhoa, '%')
                   OR bn.hoTen LIKE CONCAT('%', :tuKhoa, '%') OR bn.soDienThoai LIKE CONCAT('%', :tuKhoa, '%')
                   OR k.maKeHoach LIKE CONCAT('%', :tuKhoa, '%'))
              AND (:maBacSi IS NULL OR bs.maTaiKhoan = :maBacSi)
              AND (:trangThai IS NULL OR k.trangThai = :trangThai)
            """)
    Page<KeHoachDieuTri> timKiem(@Param("tuKhoa") String tuKhoa, @Param("maBacSi") String maBacSi,
                                 @Param("trangThai") TrangThaiKeHoach trangThai, Pageable pageable);
}
