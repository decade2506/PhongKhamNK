package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.LanKham;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface LanKhamRepository extends JpaRepository<LanKham, String> {

    /** UC05: các lần khám của bệnh nhân, mới nhất trước, kèm bác sĩ. */
    @Query("SELECT l FROM LanKham l JOIN FETCH l.bacSi WHERE l.benhNhan.maBenhNhan = :ma ORDER BY l.thoiGianKham DESC")
    List<LanKham> cuaBenhNhan(@Param("ma") String maBenhNhan);

    /** Chi tiết lần khám kèm bệnh nhân, bác sĩ, lịch hẹn và tình trạng răng. */
    @Query("""
            SELECT DISTINCT l FROM LanKham l
            JOIN FETCH l.benhNhan JOIN FETCH l.bacSi LEFT JOIN FETCH l.lichHen LEFT JOIN FETCH l.tinhTrangRangs
            WHERE l.maLanKham = :ma
            """)
    Optional<LanKham> chiTiet(@Param("ma") String ma);

    boolean existsByLichHen_MaLichHen(String maLichHen);

    /** Lần khám đã tạo từ các lịch hẹn (để biết lịch hẹn nào đã khám). */
    @Query("SELECT l FROM LanKham l WHERE l.lichHen.maLichHen IN :cacMa")
    List<LanKham> theoLichHen(@Param("cacMa") Collection<String> cacMaLichHen);

    /** Lần khám gần đây, kèm bệnh nhân và bác sĩ; maBacSi null = mọi bác sĩ. */
    @Query("""
            SELECT l FROM LanKham l JOIN FETCH l.benhNhan JOIN FETCH l.bacSi b
            WHERE (:maBacSi IS NULL OR b.maTaiKhoan = :maBacSi)
            ORDER BY l.thoiGianKham DESC
            """)
    List<LanKham> ganDay(@Param("maBacSi") String maBacSi, Pageable pageable);
}
