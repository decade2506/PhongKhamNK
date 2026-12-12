package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.BenhNhan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BenhNhanRepository extends JpaRepository<BenhNhan, String> {
    Optional<BenhNhan> findBySoDienThoai(String soDienThoai);
    boolean existsBySoDienThoai(String soDienThoai);
    Optional<BenhNhan> findByCccd(String cccd);

    /**
     * UC04: tìm theo mã, họ tên, số điện thoại hoặc CCCD (tuKhoa null = tất cả).
     * Cột dùng collation utf8mb4_unicode_ci nên tìm "nguyen" vẫn ra "Nguyễn".
     */
    @Query("""
            SELECT b FROM BenhNhan b
            WHERE :tuKhoa IS NULL
               OR b.maBenhNhan LIKE CONCAT('%', :tuKhoa, '%')
               OR b.hoTen LIKE CONCAT('%', :tuKhoa, '%')
               OR b.soDienThoai LIKE CONCAT('%', :tuKhoa, '%')
               OR b.cccd LIKE CONCAT('%', :tuKhoa, '%')
            """)
    Page<BenhNhan> timKiem(@Param("tuKhoa") String tuKhoa, Pageable pageable);
}
