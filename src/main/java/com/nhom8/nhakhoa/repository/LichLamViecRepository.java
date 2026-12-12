package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.LichLamViec;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface LichLamViecRepository extends JpaRepository<LichLamViec, Integer> {
    List<LichLamViec> findByBacSi_MaTaiKhoanAndNgayOrderByGioBatDau(String maBacSi, LocalDate ngay);

    /** Các ca trong khoảng ngày, kèm bác sĩ; maBacSi null = mọi bác sĩ. */
    @Query("""
            SELECT l FROM LichLamViec l JOIN FETCH l.bacSi b
            WHERE l.ngay BETWEEN :tu AND :den
              AND (:maBacSi IS NULL OR b.maTaiKhoan = :maBacSi)
            ORDER BY b.hoTen, l.ngay, l.gioBatDau
            """)
    List<LichLamViec> timTrongKhoang(@Param("maBacSi") String maBacSi, @Param("tu") LocalDate tu, @Param("den") LocalDate den);

    /** Có ca nào của bác sĩ trong ngày giao với khoảng [batDau, ketThuc) không. */
    @Query("""
            SELECT COUNT(l) > 0 FROM LichLamViec l
            WHERE l.bacSi.maTaiKhoan = :maBacSi AND l.ngay = :ngay
              AND l.gioBatDau < :ketThuc AND l.gioKetThuc > :batDau
            """)
    boolean coCaGiaoNhau(@Param("maBacSi") String maBacSi, @Param("ngay") LocalDate ngay,
                         @Param("batDau") LocalTime batDau, @Param("ketThuc") LocalTime ketThuc);
}
