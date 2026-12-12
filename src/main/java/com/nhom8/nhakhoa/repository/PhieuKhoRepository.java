package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.PhieuKho;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PhieuKhoRepository extends JpaRepository<PhieuKho, String> {
    List<PhieuKho> findByVatTu_MaVatTuOrderByNgayLapDesc(String maVatTu);
}
