package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.PhieuNhapForm;
import com.nhom8.nhakhoa.dto.PhieuXuatForm;
import com.nhom8.nhakhoa.dto.VatTuForm;
import com.nhom8.nhakhoa.entity.PhieuKho;
import com.nhom8.nhakhoa.entity.PhieuNhapKho;
import com.nhom8.nhakhoa.entity.PhieuNhapKho.TinhTrangHan;
import com.nhom8.nhakhoa.entity.PhieuXuatKho;
import com.nhom8.nhakhoa.entity.VatTuYTe;
import com.nhom8.nhakhoa.entity.enums.CoNhan;
import com.nhom8.nhakhoa.repository.PhieuKhoRepository;
import com.nhom8.nhakhoa.repository.VatTuYTeRepository;
import com.nhom8.nhakhoa.service.MaSinhService.LoaiMa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Kho vật tư y tế (UC29 - UC34).
 * <p>
 * Phiếu xuất không gắn với lô, nên số lượng còn lại của từng lô (phiếu nhập) được suy ra bằng cách phân bổ lần lượt
 * các phiếu xuất theo thời gian: xuất dùng cho điều trị lấy lô còn hạn, gần hết hạn trước; xuất thanh lý lấy lô đã
 * hết hạn trước. Tồn khả dụng = tồn kho trừ phần còn lại của các lô đã hết hạn (phần này chỉ được xuất để thanh lý).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class KhoService {

    public static final String LY_DO_DIEU_TRI = "Dùng cho điều trị";
    public static final String LY_DO_THANH_LY = "Thanh lý";
    public static final String LY_DO_KHAC = "Khác";
    public static final List<String> CAC_LY_DO_XUAT = List.of(LY_DO_DIEU_TRI, LY_DO_THANH_LY, LY_DO_KHAC);

    private final VatTuYTeRepository vatTuRepo;
    private final PhieuKhoRepository phieuRepo;
    private final TaiKhoanService taiKhoanService;
    private final MaSinhService maSinh;

    /** Mức tồn so với mức tối thiểu (UC33). */
    public enum MucTon implements CoNhan {
        HET_HANG("Hết hàng"), DUOI_MUC("Dưới mức tối thiểu"), DU("Đủ hàng");

        private final String nhan;

        MucTon(String nhan) {
            this.nhan = nhan;
        }

        @Override
        public String getNhan() {
            return nhan;
        }
    }

    /** Bộ lọc theo dõi hạn sử dụng (UC34). */
    public enum LocHan implements CoNhan {
        CON_HANG("Lô còn hàng"), SAP_HET_HAN("Sắp hết hạn"), DA_HET_HAN("Đã hết hạn"), CAN_THANH_LY("Cần thanh lý");

        private final String nhan;

        LocHan(String nhan) {
            this.nhan = nhan;
        }

        @Override
        public String getNhan() {
            return nhan;
        }
    }

    /** Một lô (phiếu nhập) với số lượng còn lại và tình trạng hạn tại ngày xét. soNgay: số ngày đến hạn (âm là đã quá). */
    public record Lo(PhieuNhapKho phieu, int conLai, TinhTrangHan tinhTrang, Long soNgay) {
        public boolean canThanhLy() {
            return tinhTrang == TinhTrangHan.DA_HET_HAN && conLai > 0;
        }

        public boolean sapHetHan() {
            return tinhTrang == TinhTrangHan.SAP_HET_HAN && conLai > 0;
        }
    }

    /** Tồn kho của một vật tư kèm các lô. */
    public record TonKho(VatTuYTe vatTu, List<Lo> cacLo) {
        public int hetHan() {
            return cacLo.stream().filter(l -> l.tinhTrang() == TinhTrangHan.DA_HET_HAN).mapToInt(Lo::conLai).sum();
        }

        public int sapHetHan() {
            return cacLo.stream().filter(Lo::sapHetHan).mapToInt(Lo::conLai).sum();
        }

        public int khaDung() {
            return Math.max(0, vatTu.getSoLuongTon() - hetHan());
        }

        public MucTon mucTon() {
            if (vatTu.getSoLuongTon() == 0) {
                return MucTon.HET_HANG;
            }
            return vatTu.kiemTraDuoiMucToiThieu() ? MucTon.DUOI_MUC : MucTon.DU;
        }

        /** Lô còn hàng, mới hết hạn / gần hết hạn trước. */
        public List<Lo> loConHang() {
            return cacLo.stream().filter(l -> l.conLai() > 0).sorted(THU_TU_HAN).toList();
        }
    }

    /** Số liệu cảnh báo cho trang chủ. */
    public record CanhBaoKho(long hetHang, long duoiMuc, long loSapHetHan, long loCanThanhLy) {
        public long tong() {
            return hetHang + duoiMuc + loSapHetHan + loCanThanhLy;
        }
    }

    private static final Comparator<Lo> THU_TU_HAN = Comparator
            .comparing((Lo l) -> l.phieu().getHanSuDung(), Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(l -> l.phieu().getMaPhieu());

    // ----- Phân bổ phiếu xuất vào các lô -----

    /** Số lượng còn lại của từng lô của MỘT vật tư sau khi phân bổ mọi phiếu xuất (theo thứ tự thời gian). */
    static List<Lo> phanBoLo(Collection<PhieuKho> phieus, LocalDate homNay) {
        Comparator<PhieuKho> theoNgay = Comparator.comparing(PhieuKho::getNgayLap).thenComparing(PhieuKho::getMaPhieu);
        Map<PhieuNhapKho, Integer> conLai = new LinkedHashMap<>();
        phieus.stream().filter(p -> p instanceof PhieuNhapKho).sorted(theoNgay)
                .forEach(p -> conLai.put((PhieuNhapKho) p, p.getSoLuong()));

        phieus.stream().filter(p -> p instanceof PhieuXuatKho).sorted(theoNgay).forEach(p -> {
            PhieuXuatKho px = (PhieuXuatKho) p;
            LocalDate ngay = px.getNgayLap();
            boolean thanhLy = px.getLyDoXuat().startsWith(LY_DO_THANH_LY);
            // Điều trị: lô còn hạn trước (lô hết hạn chỉ dùng khi dữ liệu cũ thiếu); thanh lý: lô hết hạn trước.
            Comparator<PhieuNhapKho> uuTien = Comparator
                    .comparing((PhieuNhapKho n) -> hetHanVao(n, ngay) != thanhLy)
                    .thenComparing(PhieuNhapKho::getHanSuDung, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(PhieuKho::getNgayLap);
            List<PhieuNhapKho> cacLo = conLai.keySet().stream()
                    .filter(n -> !n.getNgayLap().isAfter(ngay) && conLai.get(n) > 0)
                    .sorted(uuTien).toList();
            int canXuat = px.getSoLuong();
            for (PhieuNhapKho n : cacLo) {
                if (canXuat == 0) {
                    break;
                }
                int lay = Math.min(canXuat, conLai.get(n));
                conLai.put(n, conLai.get(n) - lay);
                canXuat -= lay;
            }
        });

        return conLai.entrySet().stream().map(e -> {
            PhieuNhapKho n = e.getKey();
            Long soNgay = n.getHanSuDung() == null ? null : ChronoUnit.DAYS.between(homNay, n.getHanSuDung());
            return new Lo(n, e.getValue(), n.kiemTraHanSuDung(homNay), soNgay);
        }).toList();
    }

    private static boolean hetHanVao(PhieuNhapKho n, LocalDate ngay) {
        return n.getHanSuDung() != null && n.getHanSuDung().isBefore(ngay);
    }

    private Map<String, List<PhieuKho>> phieuTheoVatTu() {
        return phieuRepo.tatCaKemVatTu().stream().collect(Collectors.groupingBy(p -> p.getVatTu().getMaVatTu()));
    }

    private TonKho tinhTon(VatTuYTe vt, List<PhieuKho> phieus) {
        return new TonKho(vt, phanBoLo(phieus == null ? List.of() : phieus, LocalDate.now()));
    }

    // ----- UC33: theo dõi tồn kho -----

    @Transactional(readOnly = true)
    public List<TonKho> tonKho(String tuKhoa, String loai, MucTon mucTon) {
        String kw = tuKhoa == null || tuKhoa.isBlank() ? null : tuKhoa.trim();
        String l = loai == null || loai.isBlank() ? null : loai;
        Map<String, List<PhieuKho>> phieus = phieuTheoVatTu();
        return vatTuRepo.timKiem(kw, l).stream()
                .map(vt -> tinhTon(vt, phieus.get(vt.getMaVatTu())))
                .filter(t -> mucTon == null || t.mucTon() == mucTon
                        || (mucTon == MucTon.DUOI_MUC && t.mucTon() == MucTon.HET_HANG))
                .toList();
    }

    @Transactional(readOnly = true)
    public TonKho chiTiet(String ma) {
        VatTuYTe vt = lay(ma);
        return tinhTon(vt, phieuRepo.findByVatTu_MaVatTuOrderByNgayLapDesc(ma));
    }

    @Transactional(readOnly = true)
    public List<PhieuKho> lichSu(String ma) {
        return phieuRepo.lichSu(ma);
    }

    @Transactional(readOnly = true)
    public CanhBaoKho canhBao() {
        List<TonKho> tatCa = tonKho(null, null, null);
        List<Lo> cacLo = tatCa.stream().flatMap(t -> t.cacLo().stream()).toList();
        return new CanhBaoKho(
                tatCa.stream().filter(t -> t.mucTon() == MucTon.HET_HANG).count(),
                tatCa.stream().filter(t -> t.mucTon() == MucTon.DUOI_MUC).count(),
                cacLo.stream().filter(Lo::sapHetHan).count(),
                cacLo.stream().filter(Lo::canThanhLy).count());
    }

    // ----- UC34: theo dõi hạn sử dụng -----

    /** Các lô có hạn sử dụng theo bộ lọc (mặc định: lô còn hàng), hết hạn / gần hết hạn trước. */
    @Transactional(readOnly = true)
    public List<Lo> hanSuDung(LocHan loc) {
        LocHan l = loc == null ? LocHan.CON_HANG : loc;
        return phieuTheoVatTu().values().stream()
                .flatMap(ds -> phanBoLo(ds, LocalDate.now()).stream())
                .filter(lo -> lo.phieu().getHanSuDung() != null)
                .filter(lo -> switch (l) {
                    case CON_HANG -> lo.conLai() > 0;
                    case SAP_HET_HAN -> lo.sapHetHan();
                    case DA_HET_HAN -> lo.tinhTrang() == TinhTrangHan.DA_HET_HAN;
                    case CAN_THANH_LY -> lo.canThanhLy();
                })
                .sorted(THU_TU_HAN)
                .toList();
    }

    // ----- UC29, UC30: thêm / cập nhật vật tư -----

    @Transactional(readOnly = true)
    public VatTuYTe lay(String ma) {
        return vatTuRepo.findById(ma).orElseThrow(() -> new KhongTimThayException("Không tìm thấy vật tư " + ma));
    }

    @Transactional(readOnly = true)
    public List<VatTuYTe> theoTen() {
        return vatTuRepo.theoTen();
    }

    @Transactional(readOnly = true)
    public List<String> cacLoai() {
        return vatTuRepo.cacLoai();
    }

    /** Vật tư mới có tồn ban đầu bằng 0; tên không được trùng (không phân biệt hoa thường, dấu). */
    public VatTuYTe them(VatTuForm form) {
        kiemTraTrungTen(form.getTenVatTu(), null);
        VatTuYTe vt = new VatTuYTe(maSinh.sinhMa(LoaiMa.VAT_TU), form.getTenVatTu().trim(), form.getLoaiVatTu().trim(),
                form.getDonViTinh().trim(), form.getMucTonToiThieu());
        return vatTuRepo.save(vt);
    }

    public VatTuYTe capNhat(String ma, VatTuForm form) {
        VatTuYTe vt = lay(ma);
        kiemTraTrungTen(form.getTenVatTu(), ma);
        vt.setTenVatTu(form.getTenVatTu().trim());
        vt.setLoaiVatTu(form.getLoaiVatTu().trim());
        vt.setDonViTinh(form.getDonViTinh().trim());
        vt.setMucTonToiThieu(form.getMucTonToiThieu());
        return vt;
    }

    private void kiemTraTrungTen(String ten, String maHienTai) {
        vatTuRepo.findByTenVatTu(ten.trim())
                .filter(v -> !v.getMaVatTu().equals(maHienTai))
                .ifPresent(v -> {
                    throw new NghiepVuException("tenVatTu", "Vật tư \"" + v.getTenVatTu() + "\" đã tồn tại (" + v.getMaVatTu() + ")");
                });
    }

    // ----- UC31: nhập kho -----

    public PhieuNhapKho nhapKho(PhieuNhapForm form, String maNguoiLap) {
        VatTuYTe vt = lay(form.getMaVatTu());
        LocalDate homNay = LocalDate.now();
        if (form.getNgayNhap().isAfter(homNay)) {
            throw new NghiepVuException("ngayNhap", "Ngày nhập không được sau hôm nay");
        }
        LocalDate han = form.getHanSuDung();
        if (han != null && !han.isAfter(form.getNgayNhap())) {
            throw new NghiepVuException("hanSuDung", "Hạn sử dụng phải sau ngày nhập");
        }
        if (han != null && han.isBefore(homNay)) {
            throw new NghiepVuException("hanSuDung", "Lô hàng đã hết hạn sử dụng, không nhập kho");
        }
        PhieuNhapKho pn = new PhieuNhapKho(maSinh.sinhMa(LoaiMa.PHIEU_NHAP), vt, taiKhoanService.lay(maNguoiLap),
                form.getNgayNhap(), form.getSoLuong(), han);
        return phieuRepo.saveAndFlush(pn);
    }

    // ----- UC32: xuất kho -----

    /**
     * Xuất kho ngày hôm nay. Dùng cho điều trị / khác: không vượt tồn khả dụng (không tính lô đã hết hạn);
     * thanh lý: không vượt tồn kho.
     */
    public PhieuXuatKho xuatKho(PhieuXuatForm form, String maNguoiLap) {
        if (!CAC_LY_DO_XUAT.contains(form.getLyDo())) {
            throw new NghiepVuException("lyDo", "Vui lòng chọn lý do xuất");
        }
        String ghiChu = form.getGhiChu() == null ? "" : form.getGhiChu().trim();
        if (LY_DO_KHAC.equals(form.getLyDo()) && ghiChu.isEmpty()) {
            throw new NghiepVuException("ghiChu", "Vui lòng ghi rõ lý do xuất");
        }
        TonKho ton = chiTiet(form.getMaVatTu());
        VatTuYTe vt = ton.vatTu();
        boolean thanhLy = LY_DO_THANH_LY.equals(form.getLyDo());
        int toiDa = thanhLy ? vt.getSoLuongTon() : ton.khaDung();
        if (form.getSoLuong() > toiDa) {
            String dvt = " " + vt.getDonViTinh().toLowerCase();
            String loi = thanhLy
                    ? "Số lượng tồn kho không đủ: chỉ còn " + toiDa + dvt
                    : "Số lượng tồn kho khả dụng không đủ: chỉ còn " + toiDa + dvt + " khả dụng";
            if (!thanhLy && ton.hetHan() > 0) {
                loi += " (" + ton.hetHan() + dvt + " thuộc lô đã hết hạn chỉ được xuất để thanh lý)";
            }
            throw new NghiepVuException("soLuong", loi);
        }
        String lyDo = ghiChu.isEmpty() ? form.getLyDo() : form.getLyDo() + ": " + ghiChu;
        PhieuXuatKho px = new PhieuXuatKho(maSinh.sinhMa(LoaiMa.PHIEU_XUAT), vt, taiKhoanService.lay(maNguoiLap),
                LocalDate.now(), form.getSoLuong(), lyDo);
        return phieuRepo.saveAndFlush(px);
    }
}
