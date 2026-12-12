package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.LichHen;
import com.nhom8.nhakhoa.entity.enums.TrangThaiLichHen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface LichHenRepository extends JpaRepository<LichHen, String> {
    List<LichHen> findByBacSi_MaTaiKhoanAndTrangThaiNotAndNgayGioHenBetween(String maBacSi, TrangThaiLichHen trangThai, LocalDateTime tu, LocalDateTime den);
}
