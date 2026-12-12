package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.HoaDon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HoaDonRepository extends JpaRepository<HoaDon, String> {
    List<HoaDon> findByBenhNhan_MaBenhNhanOrderByNgayLapDesc(String maBenhNhan);
}
