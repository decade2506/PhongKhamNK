package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.LanKham;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LanKhamRepository extends JpaRepository<LanKham, String> {
    List<LanKham> findByBenhNhan_MaBenhNhanOrderByThoiGianKhamDesc(String maBenhNhan);
}
