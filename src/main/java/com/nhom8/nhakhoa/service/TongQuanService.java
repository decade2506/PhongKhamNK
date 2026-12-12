package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.entity.HoaDon;
import com.nhom8.nhakhoa.entity.KeHoachDieuTri;
import com.nhom8.nhakhoa.entity.LanKham;
import com.nhom8.nhakhoa.entity.LichHen;
import com.nhom8.nhakhoa.entity.LichLamViec;
import com.nhom8.nhakhoa.entity.enums.TrangThaiHoaDon;
import com.nhom8.nhakhoa.entity.enums.TrangThaiKeHoach;
import com.nhom8.nhakhoa.entity.enums.TrangThaiLichHen;
import com.nhom8.nhakhoa.entity.enums.TrangThaiTaiKhoan;
import com.nhom8.nhakhoa.entity.enums.VaiTro;
import com.nhom8.nhakhoa.repository.HoaDonRepository;
import com.nhom8.nhakhoa.repository.LichHenRepository;
import com.nhom8.nhakhoa.repository.LichLamViecRepository;
import com.nhom8.nhakhoa.repository.TaiKhoanRepository;
import com.nhom8.nhakhoa.service.KhamService.LichKhamHomNay;
import com.nhom8.nhakhoa.service.KhoService.CanhBaoKho;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Số liệu trang chủ theo vai trò. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TongQuanService {

    private static final List<TrangThaiHoaDon> CON_NO = List.of(TrangThaiHoaDon.CHUA_THANH_TOAN, TrangThaiHoaDon.THANH_TOAN_MOT_PHAN);

    private final LichHenRepository lichHenRepo;
    private final LichLamViecRepository lichLamViecRepo;
    private final HoaDonRepository hoaDonRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final LichHenService lichHenService;
    private final KhamService khamService;
    private final KeHoachService keHoachService;
    private final HoaDonService hoaDonService;
    private final KhoService khoService;

    /** Nhân viên: lịch hẹn hôm nay, yêu cầu chờ xác nhận, hóa đơn còn nợ, dịch vụ chờ lập hóa đơn, cảnh báo kho. */
    public record NhanVien(List<LichHen> lichHomNay, long soChoXacNhan, List<LichHen> choXacNhan,
                           long soHoaDonConNo, BigDecimal tongConNo, List<HoaDon> hoaDonConNo,
                           int soBenhNhanChoLapHoaDon, CanhBaoKho kho) {
        public long soDaXacNhanHomNay() {
            return lichHomNay.stream().filter(l -> l.getTrangThai() == TrangThaiLichHen.DA_XAC_NHAN).count();
        }
    }

    /** Bác sĩ: ca làm việc và bệnh nhân hôm nay, kế hoạch đang điều trị, lần khám gần đây. */
    public record BacSi(List<LichLamViec> caHomNay, List<LichKhamHomNay> benhNhanHomNay,
                        long soKeHoachDangDieuTri, List<KeHoachDieuTri> keHoachDangDieuTri, List<LanKham> ganDay) {
        public long soDaKham() {
            return benhNhanHomNay.stream().filter(LichKhamHomNay::daKham).count();
        }
    }

    /** Quản trị viên: số tài khoản theo vai trò / trạng thái, bác sĩ có ca hôm nay. */
    public record QuanTri(Map<VaiTro, Long> theoVaiTro, long dangHoatDong, long biKhoa, List<LichLamViec> caHomNay) {
    }

    public NhanVien nhanVien() {
        LocalDate homNay = LocalDate.now();
        List<LichHen> lichHomNay = lichHenRepo.timKiem(null, null, null, homNay.atStartOfDay(), homNay.plusDays(1).atStartOfDay(),
                        PageRequest.of(0, 100, Sort.by("ngayGioHen")))
                .stream().filter(l -> l.getTrangThai() != TrangThaiLichHen.DA_HUY).toList();
        Page<LichHen> choXacNhan = lichHenService.timKiem(
                new LichHenService.TieuChi(null, null, TrangThaiLichHen.CHO_XAC_NHAN, homNay, null),
                PageRequest.of(0, 5, Sort.by("ngayGioHen")));
        List<HoaDon> conNo = hoaDonRepo.findTop5ByTrangThaiInOrderByNgayLapAsc(CON_NO);
        conNo.forEach(h -> h.getThanhToans().size());
        return new NhanVien(lichHomNay, choXacNhan.getTotalElements(), choXacNhan.getContent(),
                hoaDonRepo.countByTrangThaiIn(CON_NO),
                hoaDonService.doiChieu(new HoaDonService.TieuChi(null, null, null, null)).conPhaiThu(),
                conNo, hoaDonService.benhNhanChoLap().size(), khoService.canhBao());
    }

    public BacSi bacSi(String maBacSi) {
        Page<KeHoachDieuTri> keHoach = keHoachService.timKiem(null, maBacSi, TrangThaiKeHoach.DANG_DIEU_TRI,
                PageRequest.of(0, 5, Sort.by(Sort.Order.desc("ngayLap"))));
        return new BacSi(lichLamViecRepo.findByBacSi_MaTaiKhoanAndNgayOrderByGioBatDau(maBacSi, LocalDate.now()),
                khamService.homNay(maBacSi), keHoach.getTotalElements(), keHoach.getContent(), khamService.ganDay(maBacSi, 5));
    }

    public QuanTri quanTri() {
        Map<VaiTro, Long> theoVaiTro = new EnumMap<>(VaiTro.class);
        for (VaiTro v : VaiTro.values()) {
            theoVaiTro.put(v, taiKhoanRepo.countByVaiTro(v));
        }
        LocalDate homNay = LocalDate.now();
        return new QuanTri(theoVaiTro, taiKhoanRepo.countByTrangThai(TrangThaiTaiKhoan.DANG_HOAT_DONG),
                taiKhoanRepo.countByTrangThai(TrangThaiTaiKhoan.BI_KHOA), lichLamViecRepo.timTrongKhoang(null, homNay, homNay));
    }
}
