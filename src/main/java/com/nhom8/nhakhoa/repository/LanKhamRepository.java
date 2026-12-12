package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.LanKham;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LanKhamRepository extends JpaRepository<LanKham, String> {

    /** UC05: các lần khám của bệnh nhân, mới nhất trước, kèm bác sĩ. */
    @Query("SELECT l FROM LanKham l JOIN FETCH l.bacSi WHERE l.benhNhan.maBenhNhan = :ma ORDER BY l.thoiGianKham DESC")
    List<LanKham> cuaBenhNhan(@Param("ma") String maBenhNhan);
}
