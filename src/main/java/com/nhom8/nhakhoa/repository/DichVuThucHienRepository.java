package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.DichVuThucHien;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DichVuThucHienRepository extends JpaRepository<DichVuThucHien, String> {

    /** Số lần dịch vụ đã được thực hiện (hiển thị ở trang cập nhật dịch vụ). */
    long countByDichVu_MaDichVu(String maDichVu);
}
