package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.LichHen;
import com.nhom8.nhakhoa.entity.enums.TrangThaiLichHen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface LichHenRepository extends JpaRepository<LichHen, String> {
    List<LichHen> findByBacSi_MaTaiKhoanAndTrangThaiNotAndNgayGioHenBetween(String maBacSi, TrangThaiLichHen trangThai, LocalDateTime tu, LocalDateTime den);

    /** Bác sĩ có lịch hẹn chưa hủy trong khoảng [tu, den) không. */
    boolean existsByBacSi_MaTaiKhoanAndTrangThaiNotAndNgayGioHenGreaterThanEqualAndNgayGioHenLessThan(
            String maBacSi, TrangThaiLichHen trangThai, LocalDateTime tu, LocalDateTime den);

    /** Lịch hẹn của bệnh nhân, mới nhất trước, kèm bác sĩ. */
    @Query("SELECT l FROM LichHen l LEFT JOIN FETCH l.bacSi WHERE l.benhNhan.maBenhNhan = :ma ORDER BY l.ngayGioHen DESC")
    List<LichHen> cuaBenhNhan(@Param("ma") String maBenhNhan);
}
