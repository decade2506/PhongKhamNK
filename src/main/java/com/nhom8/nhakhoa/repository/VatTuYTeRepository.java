package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.VatTuYTe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VatTuYTeRepository extends JpaRepository<VatTuYTe, String> {

    boolean existsByTenVatTu(String tenVatTu);

    /** So khớp tên không phân biệt hoa thường / dấu (theo collation), để kiểm tra trùng (UC29, UC30). */
    Optional<VatTuYTe> findByTenVatTu(String tenVatTu);

    /** UC33: tìm theo mã hoặc tên, lọc theo loại; null là không lọc. */
    @Query("""
            SELECT v FROM VatTuYTe v
            WHERE (:tuKhoa IS NULL OR v.maVatTu LIKE CONCAT('%', :tuKhoa, '%') OR v.tenVatTu LIKE CONCAT('%', :tuKhoa, '%'))
              AND (:loai IS NULL OR v.loaiVatTu = :loai)
            ORDER BY v.loaiVatTu, v.tenVatTu
            """)
    List<VatTuYTe> timKiem(@Param("tuKhoa") String tuKhoa, @Param("loai") String loai);

    @Query("SELECT DISTINCT v.loaiVatTu FROM VatTuYTe v ORDER BY v.loaiVatTu")
    List<String> cacLoai();

    @Query("SELECT v FROM VatTuYTe v ORDER BY v.tenVatTu")
    List<VatTuYTe> theoTen();
}
