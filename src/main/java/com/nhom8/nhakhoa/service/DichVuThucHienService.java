package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.DichVuThucHienForm;
import com.nhom8.nhakhoa.entity.DichVu;
import com.nhom8.nhakhoa.entity.DichVuThucHien;
import com.nhom8.nhakhoa.entity.GiaiDoanDieuTri;
import com.nhom8.nhakhoa.entity.LanKham;
import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.TinhTrangRang;
import com.nhom8.nhakhoa.repository.DichVuThucHienRepository;
import com.nhom8.nhakhoa.service.MaSinhService.LoaiMa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * UC17: ghi nhận dịch vụ đã thực hiện, dùng chung cho dịch vụ chẩn đoán trong lần khám và dịch vụ theo giai đoạn.
 * Nhiều răng thì mỗi răng một bản ghi; thời gian thực hiện là giờ hệ thống.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class DichVuThucHienService {

    private final DichVuThucHienRepository dichVuThucHienRepo;
    private final TaiKhoanService taiKhoanService;
    private final MaSinhService maSinh;

    /** Ghi nhận cho đúng một trong hai: lần khám (lanKham) hoặc giai đoạn (giaiDoan). */
    public List<DichVuThucHien> ghiNhan(DichVuThucHienForm form, DichVu dv, LanKham lanKham, GiaiDoanDieuTri giaiDoan,
                                        String maNguoiThucHien) {
        TaiKhoan bacSi = xacDinhBacSi(form.getMaBacSi(), maNguoiThucHien);
        List<Integer> cacRang = docViTriRang(form.getViTriRang());
        String ketQua = (form.getKetQua() == null || form.getKetQua().isBlank()) ? null : form.getKetQua().trim();
        LocalDateTime bayGio = LocalDateTime.now();

        List<Integer> lap = cacRang.isEmpty() ? Collections.singletonList(null) : cacRang;
        List<DichVuThucHien> kq = new ArrayList<>();
        for (int i = 0; i < lap.size(); i++) {
            String ma = maSinh.sinhMa(LoaiMa.DICH_VU_THUC_HIEN, i);
            DichVuThucHien d = lanKham != null
                    ? DichVuThucHien.trongLanKham(ma, dv, bacSi, lanKham, lap.get(i), bayGio)
                    : DichVuThucHien.theoGiaiDoan(ma, dv, bacSi, giaiDoan, lap.get(i), bayGio);
            d.nhapKetQua(ketQua);
            kq.add(d);
        }
        return dichVuThucHienRepo.saveAll(kq);
    }

    /** Bác sĩ thực hiện: chọn trong form, hoặc chính người ghi nhận nếu đó là bác sĩ. */
    private TaiKhoan xacDinhBacSi(String maBacSiForm, String maNguoiThucHien) {
        String maBacSi = maBacSiForm;
        if (maBacSi == null || maBacSi.isBlank()) {
            TaiKhoan nguoi = taiKhoanService.lay(maNguoiThucHien);
            if (!nguoi.laBacSi()) {
                throw new NghiepVuException("maBacSi", "Vui lòng chọn bác sĩ thực hiện");
            }
            return nguoi;
        }
        TaiKhoan bacSi = taiKhoanService.lay(maBacSi);
        if (!bacSi.laBacSi()) {
            throw new NghiepVuException("maBacSi", "Người thực hiện phải là bác sĩ");
        }
        return bacSi;
    }

    /** "16, 26" → [16, 26]; kiểm tra hệ FDI, bỏ trùng. */
    static List<Integer> docViTriRang(String chuoi) {
        if (chuoi == null || chuoi.isBlank()) {
            return List.of();
        }
        Set<Integer> kq = new LinkedHashSet<>();
        for (String phan : chuoi.trim().split("[\\s,;]+")) {
            int so;
            try {
                so = Integer.parseInt(phan);
            } catch (NumberFormatException ex) {
                throw new NghiepVuException("viTriRang", "Số răng không hợp lệ: " + phan);
            }
            if (!TinhTrangRang.laSoRangHopLe(so)) {
                throw new NghiepVuException("viTriRang", "Số răng " + so + " không hợp lệ theo hệ FDI (11-18, 21-28, 31-38, 41-48)");
            }
            kq.add(so);
        }
        return List.copyOf(kq);
    }
}
