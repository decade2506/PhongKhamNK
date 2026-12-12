package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.DichVu;
import com.nhom8.nhakhoa.entity.enums.TrangThaiDichVu;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DichVuRepository extends JpaRepository<DichVu, String> {

    /** So sánh theo collation của cột (không phân biệt hoa thường và dấu), giống ràng buộc UNIQUE trong CSDL. */
    boolean existsByTenDichVu(String tenDichVu);

    Optional<DichVu> findByTenDichVu(String tenDichVu);

    List<DichVu> findByTrangThaiOrderByTenDichVu(TrangThaiDichVu trangThai);

    long countByTrangThai(TrangThaiDichVu trangThai);

    @Query("""
            SELECT d FROM DichVu d
            WHERE (:tuKhoa IS NULL OR d.maDichVu LIKE CONCAT('%', :tuKhoa, '%')
                   OR d.tenDichVu LIKE CONCAT('%', :tuKhoa, '%') OR d.moTa LIKE CONCAT('%', :tuKhoa, '%'))
              AND (:trangThai IS NULL OR d.trangThai = :trangThai)
            """)
    Page<DichVu> timKiem(@Param("tuKhoa") String tuKhoa, @Param("trangThai") TrangThaiDichVu trangThai, Pageable pageable);
}
