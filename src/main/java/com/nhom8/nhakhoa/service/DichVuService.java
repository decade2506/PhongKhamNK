package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.DichVuForm;
import com.nhom8.nhakhoa.entity.DichVu;
import com.nhom8.nhakhoa.entity.enums.TrangThaiDichVu;
import com.nhom8.nhakhoa.repository.DichVuRepository;
import com.nhom8.nhakhoa.repository.DichVuThucHienRepository;
import com.nhom8.nhakhoa.service.MaSinhService.LoaiMa;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Quản lý dịch vụ nha khoa (UC20 - UC22). */
@Service
@RequiredArgsConstructor
@Transactional
public class DichVuService {

    private final DichVuRepository dichVuRepo;
    private final DichVuThucHienRepository dichVuThucHienRepo;
    private final MaSinhService maSinh;

    @Transactional(readOnly = true)
    public Page<DichVu> timKiem(String tuKhoa, TrangThaiDichVu trangThai, Pageable pageable) {
        String kw = (tuKhoa == null || tuKhoa.isBlank()) ? null : tuKhoa.trim();
        return dichVuRepo.timKiem(kw, trangThai, pageable);
    }

    @Transactional(readOnly = true)
    public DichVu lay(String ma) {
        return dichVuRepo.findById(ma).orElseThrow(() -> new KhongTimThayException("Không tìm thấy dịch vụ " + ma));
    }

    /** Dịch vụ chọn được khi lập kế hoạch điều trị mới (UC22: dịch vụ ngưng bị loại). */
    @Transactional(readOnly = true)
    public List<DichVu> dangHoatDong() {
        return dichVuRepo.findByTrangThaiOrderByTenDichVu(TrangThaiDichVu.DANG_HOAT_DONG);
    }

    @Transactional(readOnly = true)
    public long dem(TrangThaiDichVu trangThai) {
        return dichVuRepo.countByTrangThai(trangThai);
    }

    @Transactional(readOnly = true)
    public long soLanThucHien(String ma) {
        return dichVuThucHienRepo.countByDichVu_MaDichVu(ma);
    }

    /** UC20: thêm dịch vụ, trạng thái "Đang hoạt động". */
    public DichVu them(DichVuForm form) {
        String ten = form.getTenDichVu().trim();
        kiemTraTrungTen(ten, null);
        DichVu dv = new DichVu(maSinh.sinhMa(LoaiMa.DICH_VU), ten, form.getGia());
        dv.setMoTa(chuanHoa(form.getMoTa()));
        return dichVuRepo.save(dv);
    }

    /**
     * UC21: cập nhật tên, mô tả, giá. Giá mới chỉ áp dụng cho hóa đơn lập sau, vì chi tiết hóa đơn
     * đã lưu đơn giá tại thời điểm lập.
     */
    public DichVu capNhat(String ma, DichVuForm form) {
        DichVu dv = lay(ma);
        String ten = form.getTenDichVu().trim();
        kiemTraTrungTen(ten, ma);
        dv.setTenDichVu(ten);
        dv.setMoTa(chuanHoa(form.getMoTa()));
        dv.setGia(form.getGia());
        return dv;
    }

    /** UC22: ngưng dịch vụ. */
    public DichVu ngung(String ma) {
        DichVu dv = lay(ma);
        if (!dv.dangHoatDong()) {
            throw new NghiepVuException("Dịch vụ " + dv.getTenDichVu() + " đã ngưng trước đó");
        }
        dv.ngung();
        return dv;
    }

    /** UC22: kích hoạt lại dịch vụ đã ngưng. */
    public DichVu kichHoat(String ma) {
        DichVu dv = lay(ma);
        if (dv.dangHoatDong()) {
            throw new NghiepVuException("Dịch vụ " + dv.getTenDichVu() + " đang hoạt động");
        }
        dv.kichHoat();
        return dv;
    }

    private void kiemTraTrungTen(String ten, String maHienTai) {
        dichVuRepo.findByTenDichVu(ten)
                .filter(khac -> !khac.getMaDichVu().equals(maHienTai))
                .ifPresent(khac -> {
                    throw new NghiepVuException("tenDichVu",
                            "Tên dịch vụ đã tồn tại (" + khac.getMaDichVu() + " · " + khac.getTenDichVu() + ")");
                });
    }

    private static String chuanHoa(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
