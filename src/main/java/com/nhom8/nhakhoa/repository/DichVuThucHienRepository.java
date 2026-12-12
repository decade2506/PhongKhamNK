package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.DichVuThucHien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DichVuThucHienRepository extends JpaRepository<DichVuThucHien, String> {

    /** Số lần dịch vụ đã được thực hiện (hiển thị ở trang cập nhật dịch vụ). */
    long countByDichVu_MaDichVu(String maDichVu);

    /** Dịch vụ chẩn đoán đã thực hiện trong một lần khám, kèm dịch vụ và bác sĩ. */
    @Query("""
            SELECT d FROM DichVuThucHien d JOIN FETCH d.dichVu JOIN FETCH d.bacSi
            WHERE d.lanKham.maLanKham = :ma
            ORDER BY d.thoiGianThucHien, d.maDichVuThucHien
            """)
    List<DichVuThucHien> cuaLanKham(@Param("ma") String maLanKham);
}
