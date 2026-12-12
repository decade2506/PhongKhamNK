package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.VatTuYTe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VatTuYTeRepository extends JpaRepository<VatTuYTe, String> {
    boolean existsByTenVatTu(String tenVatTu);
}
