package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.DichVuThucHienForm;
import com.nhom8.nhakhoa.dto.KeHoachForm;
import com.nhom8.nhakhoa.entity.BenhNhan;
import com.nhom8.nhakhoa.entity.DichVu;
import com.nhom8.nhakhoa.entity.DichVuThucHien;
import com.nhom8.nhakhoa.entity.GiaiDoanDieuTri;
import com.nhom8.nhakhoa.entity.KeHoachDieuTri;
import com.nhom8.nhakhoa.entity.LanKham;
import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiGiaiDoan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiKeHoach;
import com.nhom8.nhakhoa.repository.DichVuThucHienRepository;
import com.nhom8.nhakhoa.repository.KeHoachDieuTriRepository;
import com.nhom8.nhakhoa.repository.LanKhamRepository;
import com.nhom8.nhakhoa.service.MaSinhService.LoaiMa;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Kế hoạch điều trị: lập (UC16), dịch vụ theo giai đoạn (UC17), trạng thái giai đoạn (UC18), tra cứu (UC19). */
@Service
@RequiredArgsConstructor
@Transactional
public class KeHoachService {

    private final KeHoachDieuTriRepository keHoachRepo;
    private final LanKhamRepository lanKhamRepo;
    private final DichVuThucHienRepository dichVuThucHienRepo;
    private final BenhNhanService benhNhanService;
    private final TaiKhoanService taiKhoanService;
    private final DichVuService dichVuService;
    private final DichVuThucHienService dichVuThucHienService;
    private final MaSinhService maSinh;

    /**
     * Hồ sơ điều trị (UC19): kế hoạch, các dịch vụ đã thực hiện theo giai đoạn, và các lần khám của bệnh nhân
     * (kết quả khám, chẩn đoán), mới nhất trước.
     */
    public record ChiTietKeHoach(KeHoachDieuTri keHoach, List<DichVuThucHien> daThucHien, List<LanKham> lanKhams) {
        /** Số lần một dịch vụ đã làm trong một giai đoạn (để hiện "đã làm 2 lần"). */
        public long soLan(String maGiaiDoan, String maDichVu) {
            return daThucHien.stream()
                    .filter(d -> d.getGiaiDoan().getMaGiaiDoan().equals(maGiaiDoan) && d.getDichVu().getMaDichVu().equals(maDichVu))
                    .count();
        }

        public List<DichVuThucHien> cuaGiaiDoan(String maGiaiDoan) {
            return daThucHien.stream().filter(d -> d.getGiaiDoan().getMaGiaiDoan().equals(maGiaiDoan)).toList();
        }
    }

    // ----- Tra cứu (UC19) -----

    @Transactional(readOnly = true)
    public Page<KeHoachDieuTri> timKiem(String tuKhoa, String maBacSi, TrangThaiKeHoach trangThai, Pageable pageable) {
        String kw = (tuKhoa == null || tuKhoa.isBlank()) ? null : tuKhoa.trim();
        String bs = (maBacSi == null || maBacSi.isBlank()) ? null : maBacSi;
        Page<KeHoachDieuTri> trang = keHoachRepo.timKiem(kw, bs, trangThai, pageable);
        trang.forEach(kh -> kh.getGiaiDoans().size());   // nạp giai đoạn để tính tiến độ ngoài transaction
        return trang;
    }

    @Transactional(readOnly = true)
    public ChiTietKeHoach chiTiet(String ma) {
        KeHoachDieuTri kh = keHoachRepo.chiTiet(ma).orElseThrow(() -> new KhongTimThayException("Không tìm thấy kế hoạch điều trị " + ma));
        kh.getGiaiDoans().forEach(gd -> gd.getDichVus().size());
        return new ChiTietKeHoach(kh, dichVuThucHienRepo.cuaKeHoach(ma),
                lanKhamRepo.cuaBenhNhan(kh.getBenhNhan().getMaBenhNhan()));
    }

    /** Lần khám gần nhất đã có chẩn đoán của bệnh nhân (tiền điều kiện của UC16), kèm tình trạng răng. */
    @Transactional(readOnly = true)
    public Optional<LanKham> chanDoanGanNhat(String maBenhNhan) {
        Optional<LanKham> lk = lanKhamRepo.cuaBenhNhan(maBenhNhan).stream().filter(l -> l.getChanDoan() != null).findFirst();
        lk.ifPresent(l -> l.getTinhTrangRangs().size());
        return lk;
    }

    // ----- UC16: lập kế hoạch -----

    /**
     * Lập kế hoạch với ít nhất một giai đoạn; chỉ nhận dịch vụ đang hoạt động, chi phí dự kiến lấy theo giá hiện tại.
     * Kế hoạch mới ở trạng thái "Đang điều trị".
     */
    public KeHoachDieuTri lapKeHoach(KeHoachForm form, String maBacSi) {
        TaiKhoan bacSi = taiKhoanService.lay(maBacSi);
        if (!bacSi.laBacSi()) {
            throw new NghiepVuException("Chỉ bác sĩ mới lập được kế hoạch điều trị");
        }
        BenhNhan bn = benhNhanService.lay(form.getMaBenhNhan());
        if (chanDoanGanNhat(bn.getMaBenhNhan()).isEmpty()) {
            throw new NghiepVuException("Bệnh nhân chưa có kết quả khám và chẩn đoán, chưa thể lập kế hoạch điều trị");
        }

        List<KeHoachForm.GiaiDoan> cacGiaiDoan = form.getGiaiDoans().stream().filter(gd -> !gd.trong()).toList();
        if (cacGiaiDoan.isEmpty()) {
            throw new NghiepVuException("Kế hoạch phải có ít nhất một giai đoạn");
        }

        KeHoachDieuTri kh = new KeHoachDieuTri(maSinh.sinhMa(LoaiMa.KE_HOACH), bn, bacSi, LocalDateTime.now());
        for (int i = 0; i < cacGiaiDoan.size(); i++) {
            KeHoachForm.GiaiDoan g = cacGiaiDoan.get(i);
            if (g.getTenGiaiDoan() == null || g.getTenGiaiDoan().isBlank()) {
                throw new NghiepVuException("Vui lòng nhập tên cho giai đoạn " + (i + 1));
            }
            if (g.getMaDichVus() == null || g.getMaDichVus().isEmpty()) {
                throw new NghiepVuException("Giai đoạn " + (i + 1) + " chưa chọn dịch vụ nào");
            }
            if (g.getThoiGianDuKien() != null && g.getThoiGianDuKien().isBefore(LocalDate.now())) {
                throw new NghiepVuException("Thời gian dự kiến của giai đoạn " + (i + 1) + " không được trước hôm nay");
            }
            GiaiDoanDieuTri gd = kh.themGiaiDoan(maSinh.sinhMa(LoaiMa.GIAI_DOAN, i), g.getTenGiaiDoan().trim(), g.getThoiGianDuKien());
            for (String maDv : g.getMaDichVus().stream().distinct().toList()) {
                DichVu dv = dichVuService.lay(maDv);
                if (!dv.dangHoatDong()) {
                    throw new NghiepVuException("Dịch vụ " + dv.getTenDichVu() + " đã ngưng, không thể đưa vào kế hoạch");
                }
                gd.themDichVu(dv);
            }
        }
        kh.tinhChiPhiDuKien();
        return keHoachRepo.save(kh);
    }

    // ----- UC18: trạng thái giai đoạn -----

    /**
     * Bác sĩ phụ trách kế hoạch chuyển giai đoạn sang trạng thái kế tiếp (Chưa bắt đầu → Đang thực hiện → Hoàn thành,
     * sơ đồ 2.3.3); mọi giai đoạn hoàn thành thì kế hoạch hoàn thành.
     */
    public GiaiDoanDieuTri capNhatTrangThaiGiaiDoan(String maKeHoach, String maGiaiDoan, TrangThaiGiaiDoan trangThaiMoi,
                                                   String maNguoiThucHien) {
        KeHoachDieuTri kh = chiTiet(maKeHoach).keHoach();
        if (!kh.getBacSi().getMaTaiKhoan().equals(maNguoiThucHien)) {
            throw new NghiepVuException("Chỉ bác sĩ phụ trách (" + kh.getBacSi().getHoTen() + ") mới cập nhật được trạng thái giai đoạn");
        }
        GiaiDoanDieuTri gd = layGiaiDoan(kh, maGiaiDoan);
        TrangThaiGiaiDoan keTiep = gd.getTrangThai().keTiep();
        if (keTiep == null) {
            throw new NghiepVuException("Giai đoạn \"" + gd.getTenGiaiDoan() + "\" đã hoàn thành, không đổi được trạng thái");
        }
        if (trangThaiMoi != keTiep) {
            throw new NghiepVuException("Giai đoạn đang ở trạng thái " + gd.getTrangThai().getNhan()
                    + ", chỉ được chuyển sang " + keTiep.getNhan());
        }
        gd.capNhatTrangThai(trangThaiMoi);
        return gd;
    }

    // ----- UC17: dịch vụ theo giai đoạn -----

    /**
     * Ghi nhận dịch vụ đã thực hiện của một giai đoạn. Chỉ các dịch vụ dự kiến của giai đoạn; giai đoạn đã hoàn thành
     * thì không ghi thêm. Giai đoạn chưa bắt đầu tự chuyển sang "Đang thực hiện".
     */
    public List<DichVuThucHien> ghiNhanDichVu(String maKeHoach, String maGiaiDoan, DichVuThucHienForm form, String maNguoiThucHien) {
        KeHoachDieuTri kh = chiTiet(maKeHoach).keHoach();
        GiaiDoanDieuTri gd = layGiaiDoan(kh, maGiaiDoan);
        if (gd.getTrangThai() == TrangThaiGiaiDoan.HOAN_THANH) {
            throw new NghiepVuException("Giai đoạn \"" + gd.getTenGiaiDoan() + "\" đã hoàn thành, không ghi nhận thêm dịch vụ");
        }
        DichVu dv = gd.getDichVus().stream()
                .filter(d -> d.getMaDichVu().equals(form.getMaDichVu()))
                .findFirst()
                .orElseThrow(() -> new NghiepVuException("maDichVu", "Dịch vụ không thuộc giai đoạn này"));

        List<DichVuThucHien> ds = dichVuThucHienService.ghiNhan(form, dv, null, gd, maNguoiThucHien);
        if (gd.getTrangThai() == TrangThaiGiaiDoan.CHUA_BAT_DAU) {
            gd.capNhatTrangThai(TrangThaiGiaiDoan.DANG_THUC_HIEN);
        }
        return ds;
    }

    private static GiaiDoanDieuTri layGiaiDoan(KeHoachDieuTri kh, String maGiaiDoan) {
        return kh.getGiaiDoans().stream()
                .filter(gd -> gd.getMaGiaiDoan().equals(maGiaiDoan))
                .findFirst()
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy giai đoạn " + maGiaiDoan + " trong kế hoạch " + kh.getMaKeHoach()));
    }
}
