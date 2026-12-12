package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.BenhNhan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BenhNhanRepository extends JpaRepository<BenhNhan, String> {
    Optional<BenhNhan> findBySoDienThoai(String soDienThoai);
    boolean existsBySoDienThoai(String soDienThoai);
}
