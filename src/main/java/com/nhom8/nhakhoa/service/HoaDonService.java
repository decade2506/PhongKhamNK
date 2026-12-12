package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.config.GiaoDienHelper;
import com.nhom8.nhakhoa.entity.BenhNhan;
import com.nhom8.nhakhoa.entity.DichVuThucHien;
import com.nhom8.nhakhoa.entity.HoaDon;
import com.nhom8.nhakhoa.entity.ThanhToan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiHoaDon;
import com.nhom8.nhakhoa.repository.DichVuThucHienRepository;
import com.nhom8.nhakhoa.repository.HoaDonRepository;
import com.nhom8.nhakhoa.service.MaSinhService.LoaiMa;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Hóa đơn và thanh toán: lập (UC23), hủy (UC24), tra cứu đối chiếu (UC25), thanh toán nhiều đợt (UC26 - UC28). */
@Service
@RequiredArgsConstructor
@Transactional
public class HoaDonService {

    private final HoaDonRepository hoaDonRepo;
    private final DichVuThucHienRepository dichVuThucHienRepo;
    private final BenhNhanService benhNhanService;
    private final TaiKhoanService taiKhoanService;
    private final MaSinhService maSinh;

    /** Bệnh nhân đang có dịch vụ chưa lập hóa đơn, kèm số dịch vụ và số tiền tạm tính theo giá hiện tại. */
    public record BenhNhanChoLap(BenhNhan benhNhan, int soDichVu, BigDecimal tamTinh, LocalDateTime ganNhat) {
    }

    /** Tiêu chí tra cứu hóa đơn (UC25); null là không lọc. */
    public record TieuChi(String tuKhoa, TrangThaiHoaDon trangThai, LocalDate tuNgay, LocalDate denNgay) {

        String tuKhoaChuan() {
            return tuKhoa == null || tuKhoa.isBlank() ? null : tuKhoa.trim();
        }

        LocalDateTime tu() {
            return tuNgay == null ? null : tuNgay.atStartOfDay();
        }

        LocalDateTime den() {
            return denNgay == null ? null : denNgay.plusDays(1).atStartOfDay();
        }
    }

    /** Đối chiếu tổng hóa đơn với tổng đã thanh toán trên tập kết quả tra cứu (UC25, UC26, UC28). */
    public record DoiChieu(BigDecimal tongTien, BigDecimal daThanhToan) {
        public BigDecimal conPhaiThu() {
            return tongTien.subtract(daThanhToan);
        }
    }

    // ----- UC23: lập hóa đơn -----

    @Transactional(readOnly = true)
    public List<BenhNhanChoLap> benhNhanChoLap() {
        Map<BenhNhan, List<DichVuThucHien>> theoBenhNhan = dichVuThucHienRepo.chuaLapHoaDon(null).stream()
                .collect(Collectors.groupingBy(DichVuThucHien::getBenhNhan, LinkedHashMap::new, Collectors.toList()));
        return theoBenhNhan.entrySet().stream()
                .map(e -> new BenhNhanChoLap(e.getKey(), e.getValue().size(), tamTinh(e.getValue()),
                        e.getValue().getLast().getThoiGianThucHien()))
                .sorted(Comparator.comparing(BenhNhanChoLap::ganNhat).reversed())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DichVuThucHien> dichVuChuaLap(String maBenhNhan) {
        return dichVuThucHienRepo.chuaLapHoaDon(benhNhanService.lay(maBenhNhan).getMaBenhNhan());
    }

    public static BigDecimal tamTinh(Collection<DichVuThucHien> ds) {
        return ds.stream().map(d -> d.getDichVu().getGia()).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Gom các dịch vụ đã chọn vào một hóa đơn "Chưa thanh toán". Đơn giá lấy theo bảng giá tại thời điểm lập;
     * chỉ nhận dịch vụ của chính bệnh nhân và chưa nằm trong hóa đơn còn hiệu lực.
     */
    public HoaDon lapHoaDon(String maBenhNhan, Collection<String> maDichVuThucHiens, String maNguoiLap) {
        Set<String> daChon = maDichVuThucHiens == null ? Set.of() : new LinkedHashSet<>(maDichVuThucHiens);
        if (daChon.isEmpty()) {
            throw new NghiepVuException("Vui lòng chọn ít nhất một dịch vụ để lập hóa đơn");
        }
        BenhNhan bn = benhNhanService.lay(maBenhNhan);
        Map<String, DichVuThucHien> coTheLap = dichVuThucHienRepo.chuaLapHoaDon(bn.getMaBenhNhan()).stream()
                .collect(Collectors.toMap(DichVuThucHien::getMaDichVuThucHien, Function.identity()));
        for (String ma : daChon) {
            if (!coTheLap.containsKey(ma)) {
                throw new NghiepVuException("Dịch vụ " + ma + " đã được lập hóa đơn hoặc không thuộc bệnh nhân này");
            }
        }

        HoaDon hd = new HoaDon(maSinh.sinhMa(LoaiMa.HOA_DON), bn, taiKhoanService.lay(maNguoiLap), LocalDateTime.now());
        daChon.stream().map(coTheLap::get)
                .sorted(Comparator.comparing(DichVuThucHien::getThoiGianThucHien))
                .forEach(hd::themChiTiet);
        return hoaDonRepo.saveAndFlush(hd);
    }

    // ----- UC24: hủy hóa đơn -----

    public HoaDon huy(String ma, String lyDo) {
        HoaDon hd = chiTiet(ma);
        if (hd.daHuy()) {
            throw new NghiepVuException("Hóa đơn " + ma + " đã bị hủy trước đó");
        }
        if (lyDo == null || lyDo.isBlank()) {
            throw new NghiepVuException("lyDo", "Vui lòng nhập lý do hủy hóa đơn");
        }
        if (!hd.getThanhToans().isEmpty()) {
            throw new NghiepVuException("Hóa đơn đã có " + hd.getThanhToans().size()
                    + " đợt thanh toán, không thể hủy");
        }
        hd.huy(lyDo.trim());
        return hd;
    }

    // ----- UC27: ghi nhận thanh toán -----

    /** Ghi nhận một đợt thanh toán; thời gian là giờ hệ thống, trạng thái hóa đơn tự cập nhật. */
    public ThanhToan ghiNhanThanhToan(String ma, BigDecimal soTien, String maNguoiGhiNhan) {
        HoaDon hd = chiTiet(ma);
        if (hd.daHuy()) {
            throw new NghiepVuException("Hóa đơn đã hủy, không thể ghi nhận thanh toán");
        }
        if (hd.getTrangThai() == TrangThaiHoaDon.DA_THANH_TOAN) {
            throw new NghiepVuException("Hóa đơn đã được thanh toán đủ");
        }
        if (soTien == null || soTien.signum() <= 0) {
            throw new NghiepVuException("soTien", "Số tiền thanh toán phải lớn hơn 0");
        }
        BigDecimal conLai = hd.tinhSoTienConLai();
        if (soTien.compareTo(conLai) > 0) {
            throw new NghiepVuException("soTien", "Số tiền vượt quá số còn phải thanh toán ("
                    + GiaoDienHelper.dinhDangTien(conLai) + ")");
        }
        ThanhToan tt = hd.ghiNhanThanhToan(maSinh.sinhMa(LoaiMa.THANH_TOAN), taiKhoanService.lay(maNguoiGhiNhan),
                soTien, LocalDateTime.now());
        hoaDonRepo.flush();   // để lần sinh mã kế tiếp (đọc bằng JDBC) thấy đợt vừa ghi
        return tt;
    }

    // ----- UC25, UC26, UC28: tra cứu, đối chiếu -----

    @Transactional(readOnly = true)
    public HoaDon chiTiet(String ma) {
        HoaDon hd = hoaDonRepo.chiTiet(ma).orElseThrow(() -> new KhongTimThayException("Không tìm thấy hóa đơn " + ma));
        hd.getThanhToans().forEach(t -> t.getNguoiGhiNhan().getHoTen());
        hd.getChiTiets().forEach(c -> {
            DichVuThucHien d = c.getDichVuThucHien();
            d.getBacSi().getHoTen();
            if (d.getGiaiDoan() != null) {
                d.getGiaiDoan().getKeHoach().getMaKeHoach();
            }
        });
        return hd;
    }

    @Transactional(readOnly = true)
    public Page<HoaDon> timKiem(TieuChi tc, Pageable pageable) {
        Page<HoaDon> trang = hoaDonRepo.timKiem(tc.tuKhoaChuan(), tc.trangThai(), tc.tu(), tc.den(), pageable);
        trang.forEach(h -> h.getThanhToans().size());   // để tính đã trả / còn nợ ngoài transaction
        return trang;
    }

    @Transactional(readOnly = true)
    public DoiChieu doiChieu(TieuChi tc) {
        return new DoiChieu(
                hoaDonRepo.tongTien(tc.tuKhoaChuan(), tc.trangThai(), tc.tu(), tc.den()),
                hoaDonRepo.tongDaThanhToan(tc.tuKhoaChuan(), tc.trangThai(), tc.tu(), tc.den()));
    }
}
