package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.DichVuChanDoanForm;
import com.nhom8.nhakhoa.dto.LanKhamForm;
import com.nhom8.nhakhoa.entity.BenhNhan;
import com.nhom8.nhakhoa.entity.DichVu;
import com.nhom8.nhakhoa.entity.DichVuThucHien;
import com.nhom8.nhakhoa.entity.LanKham;
import com.nhom8.nhakhoa.entity.LichHen;
import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.TinhTrangRang;
import com.nhom8.nhakhoa.entity.enums.TrangThaiLichHen;
import com.nhom8.nhakhoa.repository.DichVuThucHienRepository;
import com.nhom8.nhakhoa.repository.LanKhamRepository;
import com.nhom8.nhakhoa.repository.LichHenRepository;
import com.nhom8.nhakhoa.service.MaSinhService.LoaiMa;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Khám bệnh: lần khám (UC14), kết quả và chẩn đoán (UC15), dịch vụ chẩn đoán trong lần khám (UC17). */
@Service
@RequiredArgsConstructor
@Transactional
public class KhamService {

    /** Các tình trạng răng bác sĩ chọn trên sơ đồ răng. Thứ tự này quyết định màu (lớp CSS nk-rang-0..8). */
    public static final List<String> CAC_TINH_TRANG_RANG = List.of(
            "Sâu răng", "Đã trám", "Viêm tủy", "Cần nhổ", "Mất răng", "Răng sứ", "Implant", "Mọc lệch", "Khác");

    private final LanKhamRepository lanKhamRepo;
    private final LichHenRepository lichHenRepo;
    private final DichVuThucHienRepository dichVuThucHienRepo;
    private final BenhNhanService benhNhanService;
    private final LichHenService lichHenService;
    private final TaiKhoanService taiKhoanService;
    private final DichVuService dichVuService;
    private final MaSinhService maSinh;

    /** Một dòng của danh sách "bệnh nhân hôm nay": lịch hẹn đã xác nhận và lần khám (nếu đã khám). */
    public record LichKhamHomNay(LichHen lichHen, LanKham lanKham) {
        public boolean daKham() {
            return lanKham != null;
        }
    }

    /** Lần khám kèm các dịch vụ chẩn đoán đã thực hiện. */
    public record ChiTietKham(LanKham lanKham, List<DichVuThucHien> dichVuChanDoans) {
    }

    // ----- Tra cứu -----

    /** Lịch hẹn đã xác nhận trong ngày; maBacSi null = mọi bác sĩ. */
    @Transactional(readOnly = true)
    public List<LichKhamHomNay> homNay(String maBacSi) {
        LocalDate homNay = LocalDate.now();
        List<LichHen> cacLich = lichHenRepo.theoTrangThaiTrongKhoang(maBacSi, TrangThaiLichHen.DA_XAC_NHAN,
                homNay.atStartOfDay(), homNay.plusDays(1).atStartOfDay());
        if (cacLich.isEmpty()) {
            return List.of();
        }
        Map<String, LanKham> daKham = lanKhamRepo.theoLichHen(cacLich.stream().map(LichHen::getMaLichHen).toList())
                .stream().collect(Collectors.toMap(lk -> lk.getLichHen().getMaLichHen(), Function.identity()));
        return cacLich.stream().map(lh -> new LichKhamHomNay(lh, daKham.get(lh.getMaLichHen()))).toList();
    }

    @Transactional(readOnly = true)
    public List<LanKham> ganDay(String maBacSi, int soLuong) {
        return lanKhamRepo.ganDay(maBacSi, PageRequest.of(0, soLuong));
    }

    @Transactional(readOnly = true)
    public ChiTietKham chiTiet(String ma) {
        LanKham lk = lanKhamRepo.chiTiet(ma).orElseThrow(() -> new KhongTimThayException("Không tìm thấy lần khám " + ma));
        return new ChiTietKham(lk, dichVuThucHienRepo.cuaLanKham(ma));
    }

    // ----- UC14: ghi nhận lần khám -----

    /**
     * Tạo lần khám mới cho bệnh nhân đến theo lịch hẹn đã xác nhận trong ngày (maLichHen) hoặc đến trực tiếp
     * (maBenhNhan). Thời gian khám là giờ hệ thống.
     */
    public LanKham batDauKham(String maLichHen, String maBenhNhan, LanKhamForm form, String maBacSi) {
        TaiKhoan bacSi = taiKhoanService.lay(maBacSi);
        if (!bacSi.laBacSi()) {
            throw new NghiepVuException("Chỉ bác sĩ mới ghi nhận được lần khám");
        }
        LichHen lichHen = null;
        BenhNhan benhNhan;
        if (maLichHen != null && !maLichHen.isBlank()) {
            lichHen = kiemTraLichHenDeKham(maLichHen);
            benhNhan = lichHen.getBenhNhan();
        } else if (maBenhNhan != null && !maBenhNhan.isBlank()) {
            benhNhan = benhNhanService.lay(maBenhNhan);
        } else {
            throw new NghiepVuException("Vui lòng chọn bệnh nhân cần khám");
        }

        LanKham lk = new LanKham(maSinh.sinhMa(LoaiMa.LAN_KHAM), benhNhan, bacSi, LocalDateTime.now());
        lk.setLichHen(lichHen);
        lk.setLyDoKham(chuanHoa(form.getLyDoKham()));
        lk.setTrieuChung(chuanHoa(form.getTrieuChung()));
        lk.setTinhTrangRangMieng(chuanHoa(form.getTinhTrangRangMieng()));
        return lanKhamRepo.save(lk);
    }

    /** Lịch hẹn dùng để bắt đầu khám: đã xác nhận, trong ngày, đã gắn hồ sơ và chưa khám. */
    @Transactional(readOnly = true)
    public LichHen kiemTraLichHenDeKham(String maLichHen) {
        LichHen lh = lichHenService.lay(maLichHen);
        if (lh.getTrangThai() != TrangThaiLichHen.DA_XAC_NHAN) {
            throw new NghiepVuException("Chỉ khám theo lịch hẹn đã xác nhận");
        }
        if (!lh.getNgayGioHen().toLocalDate().equals(LocalDate.now())) {
            throw new NghiepVuException("Lịch hẹn " + maLichHen + " không phải lịch hẹn hôm nay");
        }
        if (lh.getBenhNhan() == null) {
            throw new NghiepVuException("Người hẹn chưa có hồ sơ bệnh nhân. Nhờ nhân viên tạo hồ sơ và cập nhật lịch hẹn trước khi khám");
        }
        if (lanKhamRepo.existsByLichHen_MaLichHen(maLichHen)) {
            throw new NghiepVuException("Lịch hẹn " + maLichHen + " đã được ghi nhận lần khám");
        }
        return lh;
    }

    // ----- UC15: kết quả khám, chẩn đoán, tình trạng từng răng -----

    /** Cập nhật lần khám; chỉ bác sĩ khám mới được sửa. */
    public LanKham capNhat(String ma, LanKhamForm form, String maNguoiThucHien) {
        LanKham lk = layDeSua(ma, maNguoiThucHien);

        Map<Integer, String[]> cacRang = docTinhTrangRang(form);
        lk.setLyDoKham(chuanHoa(form.getLyDoKham()));
        lk.setTrieuChung(chuanHoa(form.getTrieuChung()));
        lk.setTinhTrangRangMieng(chuanHoa(form.getTinhTrangRangMieng()));
        lk.ghiNhanKetQuaChanDoan(chuanHoa(form.getKetQuaKham()), chuanHoa(form.getChanDoan()));
        lk.chiGiuTinhTrangRang(cacRang.keySet());
        cacRang.forEach((soRang, tt) -> lk.ghiNhanTinhTrangRang(soRang, tt[0], tt[1]));
        return lk;
    }

    /** Đọc 3 danh sách song song thành map số răng → [tình trạng, ghi chú]; răng trùng thì lấy lần cuối. */
    private static Map<Integer, String[]> docTinhTrangRang(LanKhamForm form) {
        List<Integer> so = form.getSoRang();
        List<String> tt = form.getTinhTrang();
        List<String> gc = form.getGhiChuRang();
        if (so.size() != tt.size() || (!gc.isEmpty() && gc.size() != so.size())) {
            throw new NghiepVuException("Dữ liệu sơ đồ răng không hợp lệ, vui lòng tải lại trang");
        }
        Map<Integer, String[]> kq = new LinkedHashMap<>();
        for (int i = 0; i < so.size(); i++) {
            Integer soRang = so.get(i);
            String tinhTrang = chuanHoa(tt.get(i));
            String ghiChu = gc.isEmpty() ? null : chuanHoa(gc.get(i));
            if (soRang == null || !TinhTrangRang.laSoRangHopLe(soRang)) {
                throw new NghiepVuException("Số răng không hợp lệ theo hệ FDI: " + soRang);
            }
            if (tinhTrang == null || tinhTrang.length() > 50) {
                throw new NghiepVuException("Tình trạng của răng " + soRang + " không hợp lệ");
            }
            if (ghiChu != null && ghiChu.length() > 255) {
                throw new NghiepVuException("Ghi chú của răng " + soRang + " tối đa 255 ký tự");
            }
            kq.put(soRang, new String[]{tinhTrang, ghiChu});
        }
        return kq;
    }

    private LanKham layDeSua(String ma, String maNguoiThucHien) {
        LanKham lk = chiTiet(ma).lanKham();
        if (!lk.getBacSi().getMaTaiKhoan().equals(maNguoiThucHien)) {
            throw new NghiepVuException("Chỉ bác sĩ khám (" + lk.getBacSi().getHoTen() + ") mới được cập nhật lần khám này");
        }
        return lk;
    }

    // ----- UC17: dịch vụ chẩn đoán trong lần khám -----

    /**
     * Ghi nhận dịch vụ chẩn đoán đã thực hiện. Nhiều răng thì mỗi răng một bản ghi.
     * Bác sĩ đang đăng nhập mặc định là người thực hiện; nhân viên phải chọn bác sĩ.
     */
    public List<DichVuThucHien> ghiNhanDichVuChanDoan(String ma, DichVuChanDoanForm form, String maNguoiThucHien) {
        LanKham lk = chiTiet(ma).lanKham();
        DichVu dv = dichVuService.lay(form.getMaDichVu());
        if (!dv.dangHoatDong()) {
            throw new NghiepVuException("maDichVu", "Dịch vụ " + dv.getTenDichVu() + " đã ngưng");
        }
        TaiKhoan nguoiThucHien = taiKhoanService.lay(maNguoiThucHien);
        String maBacSi = (form.getMaBacSi() == null || form.getMaBacSi().isBlank())
                ? (nguoiThucHien.laBacSi() ? maNguoiThucHien : null)
                : form.getMaBacSi();
        if (maBacSi == null) {
            throw new NghiepVuException("maBacSi", "Vui lòng chọn bác sĩ thực hiện");
        }
        TaiKhoan bacSi = taiKhoanService.lay(maBacSi);
        if (!bacSi.laBacSi()) {
            throw new NghiepVuException("maBacSi", "Người thực hiện phải là bác sĩ");
        }

        List<Integer> cacRang = docViTriRang(form.getViTriRang());
        String ketQua = chuanHoa(form.getKetQua());
        LocalDateTime bayGio = LocalDateTime.now();
        List<DichVuThucHien> kq = new ArrayList<>();
        List<Integer> lap = cacRang.isEmpty() ? Collections.singletonList(null) : cacRang;
        for (int i = 0; i < lap.size(); i++) {
            DichVuThucHien d = DichVuThucHien.trongLanKham(maSinh.sinhMa(LoaiMa.DICH_VU_THUC_HIEN, i), dv, bacSi, lk, lap.get(i), bayGio);
            d.nhapKetQua(ketQua);
            kq.add(d);
        }
        return dichVuThucHienRepo.saveAll(kq);
    }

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

    private static String chuanHoa(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
