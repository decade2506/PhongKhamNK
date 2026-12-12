package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.LichLamViec;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LichLamViecRepository extends JpaRepository<LichLamViec, Integer> {
    List<LichLamViec> findByBacSi_MaTaiKhoanAndNgayOrderByGioBatDau(String maBacSi, LocalDate ngay);
}
