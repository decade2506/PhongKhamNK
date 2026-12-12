package com.nhom8.nhakhoa.repository;

import com.nhom8.nhakhoa.entity.PhieuKho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PhieuKhoRepository extends JpaRepository<PhieuKho, String> {

    List<PhieuKho> findByVatTu_MaVatTuOrderByNgayLapDesc(String maVatTu);

    /** Lịch sử nhập / xuất của một vật tư kèm người lập, mới nhất trước. */
    @Query("""
            SELECT p FROM PhieuKho p JOIN FETCH p.nguoiLap
            WHERE p.vatTu.maVatTu = :ma ORDER BY p.ngayLap DESC, p.maPhieu DESC
            """)
    List<PhieuKho> lichSu(@Param("ma") String maVatTu);

    /** Mọi phiếu kèm vật tư (để tính số lượng còn lại của từng lô, UC34). */
    @Query("SELECT p FROM PhieuKho p JOIN FETCH p.vatTu")
    List<PhieuKho> tatCaKemVatTu();
}
