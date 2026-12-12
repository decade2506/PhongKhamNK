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

    /** Dịch vụ đã thực hiện theo các giai đoạn của một kế hoạch. */
    @Query("""
            SELECT d FROM DichVuThucHien d JOIN FETCH d.dichVu JOIN FETCH d.bacSi JOIN FETCH d.giaiDoan gd
            WHERE gd.keHoach.maKeHoach = :ma
            ORDER BY d.thoiGianThucHien, d.maDichVuThucHien
            """)
    List<DichVuThucHien> cuaKeHoach(@Param("ma") String maKeHoach);

    /** UC06, UC07: mọi dịch vụ đã thực hiện của bệnh nhân (chẩn đoán trong lần khám và theo kế hoạch), mới nhất trước. */
    @Query("""
            SELECT d FROM DichVuThucHien d JOIN FETCH d.dichVu JOIN FETCH d.bacSi
            LEFT JOIN FETCH d.lanKham lk LEFT JOIN FETCH d.giaiDoan gd LEFT JOIN gd.keHoach kh
            WHERE lk.benhNhan.maBenhNhan = :ma OR kh.benhNhan.maBenhNhan = :ma
            ORDER BY d.thoiGianThucHien DESC, d.maDichVuThucHien DESC
            """)
    List<DichVuThucHien> cuaBenhNhan(@Param("ma") String maBenhNhan);

    /**
     * UC23: dịch vụ đã thực hiện chưa nằm trong hóa đơn nào còn hiệu lực (hóa đơn đã hủy không tính, dịch vụ được lập lại).
     * maBenhNhan null = của mọi bệnh nhân.
     */
    @Query("""
            SELECT d FROM DichVuThucHien d JOIN FETCH d.dichVu JOIN FETCH d.bacSi
            LEFT JOIN FETCH d.lanKham lk LEFT JOIN FETCH lk.benhNhan
            LEFT JOIN FETCH d.giaiDoan gd LEFT JOIN FETCH gd.keHoach kh LEFT JOIN FETCH kh.benhNhan
            WHERE (:ma IS NULL OR lk.benhNhan.maBenhNhan = :ma OR kh.benhNhan.maBenhNhan = :ma)
              AND NOT EXISTS (SELECT c FROM ChiTietHoaDon c
                              WHERE c.dichVuThucHien = d AND c.hoaDon.trangThai <> com.nhom8.nhakhoa.entity.enums.TrangThaiHoaDon.DA_HUY)
            ORDER BY d.thoiGianThucHien, d.maDichVuThucHien
            """)
    List<DichVuThucHien> chuaLapHoaDon(@Param("ma") String maBenhNhan);
}
