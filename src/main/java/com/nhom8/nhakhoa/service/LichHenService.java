package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.DatLichForm;
import com.nhom8.nhakhoa.dto.LichHenForm;
import com.nhom8.nhakhoa.entity.BenhNhan;
import com.nhom8.nhakhoa.entity.LichHen;
import com.nhom8.nhakhoa.entity.LichLamViec;
import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.enums.NguonLichHen;
import com.nhom8.nhakhoa.entity.enums.TrangThaiLichHen;
import com.nhom8.nhakhoa.repository.BenhNhanRepository;
import com.nhom8.nhakhoa.repository.LichHenRepository;
import com.nhom8.nhakhoa.repository.LichLamViecRepository;
import com.nhom8.nhakhoa.service.MaSinhService.LoaiMa;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Lịch hẹn (UC08 - UC13). */
@Service
@RequiredArgsConstructor
@Transactional
public class LichHenService {

    public static final int THOI_LUONG_PHUT = LichHen.THOI_LUONG_PHUT;

    /** Số ngày tối đa bệnh nhân được đặt trước qua trang trực tuyến. */
    public static final int SO_NGAY_DAT_TRUOC_TOI_DA = 60;

    /** Các giờ bệnh nhân được chọn trên trang đặt lịch trực tuyến (giờ mở cửa của phòng khám). */
    public static final List<LocalTime> KHUNG_GIO_TRUC_TUYEN = Stream.concat(
                    Stream.iterate(LocalTime.of(8, 0), g -> g.isBefore(LocalTime.of(12, 0)), g -> g.plusMinutes(THOI_LUONG_PHUT)),
                    Stream.iterate(LocalTime.of(13, 30), g -> g.isBefore(LocalTime.of(17, 30)), g -> g.plusMinutes(THOI_LUONG_PHUT)))
            .toList();

    private final LichHenRepository lichHenRepo;
    private final LichLamViecRepository lichLamViecRepo;
    private final BenhNhanRepository benhNhanRepo;
    private final TaiKhoanService taiKhoanService;
    private final BenhNhanService benhNhanService;
    private final MaSinhService maSinh;

    /** Một khung giờ 30 phút; lyDoBan khác null nghĩa là không chọn được ("Đã có hẹn", "Đã qua"). */
    public record KhungGio(LocalTime gio, String lyDoBan) {
        public boolean trong() {
            return lyDoBan == null;
        }
    }

    /** Một ca làm việc trong ngày cùng các khung giờ của ca. */
    public record CaKhungGio(LocalTime batDau, LocalTime ketThuc, List<KhungGio> khungGios) {
    }

    /** Tiêu chí tra cứu lịch hẹn (UC13); các trường null thì bỏ qua. */
    public record TieuChi(String tuKhoa, String maBacSi, TrangThaiLichHen trangThai, LocalDate tuNgay, LocalDate denNgay) {
    }

    // ----- Tra cứu -----

    @Transactional(readOnly = true)
    public LichHen lay(String ma) {
        return lichHenRepo.chiTiet(ma).orElseThrow(() -> new KhongTimThayException("Không tìm thấy lịch hẹn " + ma));
    }

    /** UC13: tra cứu lịch hẹn. */
    @Transactional(readOnly = true)
    public Page<LichHen> timKiem(TieuChi tc, Pageable pageable) {
        String kw = (tc.tuKhoa() == null || tc.tuKhoa().isBlank()) ? null : tc.tuKhoa().trim();
        String bs = (tc.maBacSi() == null || tc.maBacSi().isBlank()) ? null : tc.maBacSi();
        LocalDateTime tu = tc.tuNgay() == null ? null : tc.tuNgay().atStartOfDay();
        LocalDateTime den = tc.denNgay() == null ? null : tc.denNgay().plusDays(1).atStartOfDay();
        return lichHenRepo.timKiem(kw, bs, tc.trangThai(), tu, den, pageable);
    }

    @Transactional(readOnly = true)
    public long demChoXacNhan() {
        return lichHenRepo.countByTrangThai(TrangThaiLichHen.CHO_XAC_NHAN);
    }

    /**
     * UC12: các ca làm việc của bác sĩ trong ngày, chia thành khung giờ 30 phút và đánh dấu khung đã có hẹn
     * hoặc đã qua. boQua là lịch hẹn đang được cập nhật (khung giờ của chính nó vẫn tính là trống).
     */
    @Transactional(readOnly = true)
    public List<CaKhungGio> layKhungGio(String maBacSi, LocalDate ngay, String boQua) {
        List<LichLamViec> cacCa = lichLamViecRepo.findByBacSi_MaTaiKhoanAndNgayOrderByGioBatDau(maBacSi, ngay);
        List<LichHen> daDangKy = daDangKyTrongNgay(maBacSi, ngay, boQua);
        LocalDateTime bayGio = LocalDateTime.now();

        List<CaKhungGio> ketQua = new ArrayList<>();
        for (LichLamViec ca : cacCa) {
            List<KhungGio> khung = new ArrayList<>();
            LocalDateTime ketThucCa = ngay.atTime(ca.getGioKetThuc());
            for (LocalDateTime t = ngay.atTime(ca.getGioBatDau());
                 !t.plusMinutes(THOI_LUONG_PHUT).isAfter(ketThucCa);
                 t = t.plusMinutes(THOI_LUONG_PHUT)) {
                LocalDateTime thoiDiem = t;
                String lyDo = null;
                if (!thoiDiem.isAfter(bayGio)) {
                    lyDo = "Đã qua";
                } else if (daDangKy.stream().anyMatch(lh -> lh.giaoVoi(thoiDiem))) {
                    lyDo = "Đã có hẹn";
                }
                khung.add(new KhungGio(thoiDiem.toLocalTime(), lyDo));
            }
            ketQua.add(new CaKhungGio(ca.getGioBatDau(), ca.getGioKetThuc(), khung));
        }
        return ketQua;
    }

    /** kiemTraTrungLich(): khung giờ có trùng lịch hẹn chưa hủy khác của bác sĩ không. */
    @Transactional(readOnly = true)
    public boolean kiemTraTrungLich(String maBacSi, LocalDateTime thoiDiem, String boQua) {
        return daDangKyTrongNgay(maBacSi, thoiDiem.toLocalDate(), boQua).stream().anyMatch(lh -> lh.giaoVoi(thoiDiem));
    }

    private List<LichHen> daDangKyTrongNgay(String maBacSi, LocalDate ngay, String boQua) {
        // Lấy rộng ra 1 khung giờ mỗi phía để bắt cả lịch hẹn bắt đầu trước nửa đêm
        return lichHenRepo.daDangKy(maBacSi, ngay.atStartOfDay().minusMinutes(THOI_LUONG_PHUT),
                ngay.plusDays(1).atStartOfDay(), boQua, TrangThaiLichHen.DA_HUY);
    }

    // ----- Tạo, cập nhật, xác nhận, hủy -----

    /** UC08: nhân viên tạo lịch hẹn, trạng thái "Chờ xác nhận". */
    public LichHen taoLichHen(LichHenForm form, String maNguoiTao) {
        LienHe lienHe = xacDinhNguoiHen(form);
        TaiKhoan bacSi = layBacSi(form.getMaBacSi());
        LocalDateTime thoiDiem = form.getNgay().atTime(form.getGio());
        kiemTraKhungGio(bacSi, thoiDiem, null);

        LichHen lh = new LichHen(maSinh.sinhMa(LoaiMa.LICH_HEN), NguonLichHen.TRUC_TIEP, thoiDiem, lienHe.soDienThoai());
        lh.setBenhNhan(lienHe.benhNhan());
        lh.setHoTenLienHe(lienHe.hoTen());
        lh.setBacSi(bacSi);
        lh.setNguoiTao(taiKhoanService.lay(maNguoiTao));
        lh.setLyDoKham(chuanHoa(form.getLyDoKham()));
        lh.setGhiChu(chuanHoa(form.getGhiChu()));
        return lichHenRepo.save(lh);
    }

    /**
     * UC09: bệnh nhân gửi yêu cầu đặt lịch trực tuyến. Chỉ kiểm tra thông tin bắt buộc, định dạng và thời gian;
     * khung giờ được nhân viên kiểm tra khi xác nhận.
     */
    public LichHen guiYeuCauTrucTuyen(DatLichForm form) {
        LocalDateTime thoiDiem = form.getNgay().atTime(form.getGio());
        if (!KHUNG_GIO_TRUC_TUYEN.contains(form.getGio())) {
            throw new NghiepVuException("gio", "Giờ khám không hợp lệ");
        }
        if (!thoiDiem.isAfter(LocalDateTime.now())) {
            throw new NghiepVuException("gio", "Giờ khám đã qua, vui lòng chọn giờ khác");
        }
        if (form.getNgay().isAfter(LocalDate.now().plusDays(SO_NGAY_DAT_TRUOC_TOI_DA))) {
            throw new NghiepVuException("ngay", "Chỉ nhận đặt lịch trước tối đa " + SO_NGAY_DAT_TRUOC_TOI_DA + " ngày");
        }
        TaiKhoan bacSi = null;
        if (form.getMaBacSi() != null && !form.getMaBacSi().isBlank()) {
            bacSi = taiKhoanService.bacSiDangHoatDong().stream()
                    .filter(bs -> bs.getMaTaiKhoan().equals(form.getMaBacSi()))
                    .findFirst()
                    .orElseThrow(() -> new NghiepVuException("maBacSi", "Bác sĩ không hợp lệ"));
        }

        LichHen lh = new LichHen(maSinh.sinhMa(LoaiMa.LICH_HEN), NguonLichHen.TRUC_TUYEN, thoiDiem,
                form.getSoDienThoai().trim());
        lh.setHoTenLienHe(form.getHoTen().trim());
        lh.setBacSi(bacSi);
        lh.setLyDoKham(chuanHoa(form.getLyDoKham()));
        return lichHenRepo.save(lh);
    }

    /** UC11: cập nhật lịch hẹn; chỉ kiểm tra lại khung giờ khi bác sĩ hoặc thời gian thay đổi. */
    public LichHen capNhat(String ma, LichHenForm form) {
        LichHen lh = lay(ma);
        if (lh.daHuy()) {
            throw new NghiepVuException("Không thể cập nhật lịch hẹn đã hủy");
        }
        LienHe lienHe = xacDinhNguoiHen(form);
        TaiKhoan bacSi = layBacSi(form.getMaBacSi());
        LocalDateTime thoiDiem = form.getNgay().atTime(form.getGio());
        boolean doiKhungGio = lh.getBacSi() == null
                || !lh.getBacSi().getMaTaiKhoan().equals(bacSi.getMaTaiKhoan())
                || !lh.getNgayGioHen().equals(thoiDiem);
        if (doiKhungGio) {
            kiemTraKhungGio(bacSi, thoiDiem, ma);
        }

        lh.capNhat(bacSi, thoiDiem, chuanHoa(form.getLyDoKham()), chuanHoa(form.getGhiChu()));
        lh.setBenhNhan(lienHe.benhNhan());
        lh.setHoTenLienHe(lienHe.hoTen());
        lh.setSoDienThoaiLienHe(lienHe.soDienThoai());
        return lh;
    }

    /**
     * UC10: xác nhận lịch hẹn đang chờ. Kiểm tra lại ca làm việc và trùng lịch (yêu cầu trực tuyến chưa được
     * kiểm tra lúc gửi). Nếu chưa gắn hồ sơ mà số điện thoại trùng một bệnh nhân thì tự gắn.
     */
    public LichHen xacNhan(String ma) {
        LichHen lh = lay(ma);
        if (!lh.choXacNhan()) {
            throw new NghiepVuException("Chỉ xác nhận được lịch hẹn đang chờ xác nhận");
        }
        if (lh.getBacSi() == null) {
            throw new NghiepVuException("Lịch hẹn chưa có bác sĩ. Hãy cập nhật lịch hẹn để chọn bác sĩ và khung giờ trước khi xác nhận");
        }
        try {
            kiemTraKhungGio(lh.getBacSi(), lh.getNgayGioHen(), ma);
        } catch (NghiepVuException ex) {
            throw new NghiepVuException(ex.getMessage() + ". Hãy cập nhật hoặc hủy lịch hẹn");
        }
        if (lh.getBenhNhan() == null) {
            benhNhanRepo.findBySoDienThoai(lh.getSoDienThoaiLienHe()).ifPresent(lh::setBenhNhan);
        }
        lh.xacNhan();
        return lh;
    }

    /** UC10: hủy lịch hẹn; không xóa, khung giờ được giải phóng. */
    public LichHen huy(String ma) {
        LichHen lh = lay(ma);
        if (lh.daHuy()) {
            throw new NghiepVuException("Lịch hẹn đã bị hủy trước đó");
        }
        lh.huy();
        return lh;
    }

    // ----- Hỗ trợ -----

    private record LienHe(BenhNhan benhNhan, String hoTen, String soDienThoai) {
    }

    /** Người hẹn: bệnh nhân đã có hồ sơ, hoặc họ tên + số điện thoại (tự gắn hồ sơ nếu số điện thoại đã có). */
    private LienHe xacDinhNguoiHen(LichHenForm form) {
        if (form.isCoHoSo()) {
            if (form.getMaBenhNhan() == null || form.getMaBenhNhan().isBlank()) {
                throw new NghiepVuException("maBenhNhan", "Vui lòng chọn bệnh nhân");
            }
            BenhNhan bn = benhNhanService.lay(form.getMaBenhNhan());
            return new LienHe(bn, bn.getHoTen(), bn.getSoDienThoai());
        }
        String hoTen = chuanHoa(form.getHoTenLienHe());
        String sdt = chuanHoa(form.getSoDienThoaiLienHe());
        if (hoTen == null) {
            throw new NghiepVuException("hoTenLienHe", "Vui lòng nhập họ tên người hẹn");
        }
        if (sdt == null) {
            throw new NghiepVuException("soDienThoaiLienHe", "Vui lòng nhập số điện thoại liên hệ");
        }
        BenhNhan daCo = benhNhanRepo.findBySoDienThoai(sdt).orElse(null);
        return new LienHe(daCo, daCo != null ? daCo.getHoTen() : hoTen, sdt);
    }

    private TaiKhoan layBacSi(String maBacSi) {
        TaiKhoan bs = taiKhoanService.lay(maBacSi);
        if (!bs.laBacSi() || !bs.dangHoatDong()) {
            throw new NghiepVuException("maBacSi", "Bác sĩ không hợp lệ hoặc đã bị khóa");
        }
        return bs;
    }

    /** Khung giờ phải ở tương lai, nằm trọn trong một ca làm việc và không trùng lịch hẹn khác (UC08, UC11, UC12). */
    private void kiemTraKhungGio(TaiKhoan bacSi, LocalDateTime thoiDiem, String boQua) {
        if (!thoiDiem.isAfter(LocalDateTime.now())) {
            throw new NghiepVuException("gio", "Khung giờ đã qua, vui lòng chọn khung giờ khác");
        }
        boolean trongCa = lichLamViecRepo
                .findByBacSi_MaTaiKhoanAndNgayOrderByGioBatDau(bacSi.getMaTaiKhoan(), thoiDiem.toLocalDate()).stream()
                .anyMatch(ca -> ca.kiemTraTrongCa(thoiDiem, THOI_LUONG_PHUT));
        if (!trongCa) {
            throw new NghiepVuException("gio", "Bác sĩ " + bacSi.getHoTen() + " không có ca làm việc vào khung giờ này");
        }
        if (kiemTraTrungLich(bacSi.getMaTaiKhoan(), thoiDiem, boQua)) {
            throw new NghiepVuException("gio", "Khung giờ đã có lịch hẹn khác của bác sĩ, vui lòng chọn khung giờ khác");
        }
    }

    private static String chuanHoa(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
