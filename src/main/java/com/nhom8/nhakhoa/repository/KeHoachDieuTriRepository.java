package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.KeHoachDieuTri;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KeHoachDieuTriRepository extends JpaRepository<KeHoachDieuTri, String> {
    List<KeHoachDieuTri> findByBenhNhan_MaBenhNhanOrderByNgayLapDesc(String maBenhNhan);
}
