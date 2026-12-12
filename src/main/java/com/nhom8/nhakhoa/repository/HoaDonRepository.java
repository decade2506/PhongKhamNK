package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.HoaDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HoaDonRepository extends JpaRepository<HoaDon, String> {

    /** Hóa đơn của bệnh nhân kèm các đợt thanh toán (để tính số tiền còn lại). */
    @Query("""
            SELECT DISTINCT h FROM HoaDon h LEFT JOIN FETCH h.thanhToans
            WHERE h.benhNhan.maBenhNhan = :ma ORDER BY h.ngayLap DESC
            """)
    List<HoaDon> cuaBenhNhan(@Param("ma") String maBenhNhan);
}
