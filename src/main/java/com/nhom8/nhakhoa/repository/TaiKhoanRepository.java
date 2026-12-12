package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiTaiKhoan;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, String> {
    Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);
    boolean existsByTenDangNhap(String tenDangNhap);
    List<TaiKhoan> findByVaiTroAndTrangThaiOrderByHoTen(VaiTro vaiTro, TrangThaiTaiKhoan trangThai);
    List<TaiKhoan> findByVaiTroOrderByHoTen(VaiTro vaiTro);

    /** Tìm theo họ tên / tên đăng nhập / mã, lọc theo vai trò và trạng thái (tham số null = bỏ qua). */
    @Query("""
            SELECT t FROM TaiKhoan t
            WHERE (:tuKhoa IS NULL
                   OR LOWER(t.hoTen) LIKE LOWER(CONCAT('%', :tuKhoa, '%'))
                   OR LOWER(t.tenDangNhap) LIKE LOWER(CONCAT('%', :tuKhoa, '%'))
                   OR LOWER(t.maTaiKhoan) LIKE LOWER(CONCAT('%', :tuKhoa, '%')))
              AND (:vaiTro IS NULL OR t.vaiTro = :vaiTro)
              AND (:trangThai IS NULL OR t.trangThai = :trangThai)
            """)
    Page<TaiKhoan> timKiem(@Param("tuKhoa") String tuKhoa, @Param("vaiTro") VaiTro vaiTro,
                           @Param("trangThai") TrangThaiTaiKhoan trangThai, Pageable pageable);

    long countByTrangThai(TrangThaiTaiKhoan trangThai);

    long countByVaiTro(VaiTro vaiTro);
}
