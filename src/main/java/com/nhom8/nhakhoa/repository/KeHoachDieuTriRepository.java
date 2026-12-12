package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.KeHoachDieuTri;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface KeHoachDieuTriRepository extends JpaRepository<KeHoachDieuTri, String> {

    /** Kế hoạch của bệnh nhân kèm bác sĩ và các giai đoạn (để tính tiến độ). */
    @Query("""
            SELECT DISTINCT k FROM KeHoachDieuTri k JOIN FETCH k.bacSi LEFT JOIN FETCH k.giaiDoans
            WHERE k.benhNhan.maBenhNhan = :ma ORDER BY k.ngayLap DESC
            """)
    List<KeHoachDieuTri> cuaBenhNhan(@Param("ma") String maBenhNhan);
}
