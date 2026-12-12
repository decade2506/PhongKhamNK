package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.DichVu;
import com.nhom8.nhakhoa.entity.enums.TrangThaiDichVu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DichVuRepository extends JpaRepository<DichVu, String> {
    boolean existsByTenDichVu(String tenDichVu);
    List<DichVu> findByTrangThaiOrderByTenDichVu(TrangThaiDichVu trangThai);
}
