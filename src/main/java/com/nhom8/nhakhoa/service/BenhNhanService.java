package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.BenhNhanForm;
import com.nhom8.nhakhoa.dto.HoSoBenhNhan;
import com.nhom8.nhakhoa.entity.BenhNhan;
import com.nhom8.nhakhoa.repository.BenhNhanRepository;
import com.nhom8.nhakhoa.repository.HoaDonRepository;
import com.nhom8.nhakhoa.repository.KeHoachDieuTriRepository;
import com.nhom8.nhakhoa.repository.LanKhamRepository;
import com.nhom8.nhakhoa.repository.LichHenRepository;
import com.nhom8.nhakhoa.service.MaSinhService.LoaiMa;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Quản lý bệnh nhân (UC02 - UC04) và hồ sơ bệnh nhân. */
@Service
@RequiredArgsConstructor
@Transactional
public class BenhNhanService {

    private final BenhNhanRepository benhNhanRepo;
    private final LichHenRepository lichHenRepo;
    private final LanKhamRepository lanKhamRepo;
    private final KeHoachDieuTriRepository keHoachRepo;
    private final HoaDonRepository hoaDonRepo;
    private final MaSinhService maSinh;

    /** UC04: tìm theo mã, họ tên, số điện thoại hoặc CCCD. */
    @Transactional(readOnly = true)
    public Page<BenhNhan> timKiem(String tuKhoa, Pageable pageable) {
        String kw = (tuKhoa == null || tuKhoa.isBlank()) ? null : tuKhoa.trim();
        return benhNhanRepo.timKiem(kw, pageable);
    }

    @Transactional(readOnly = true)
    public BenhNhan lay(String ma) {
        return benhNhanRepo.findById(ma).orElseThrow(() -> new KhongTimThayException("Không tìm thấy bệnh nhân " + ma));
    }

    /** Hồ sơ đầy đủ cho trang chi tiết bệnh nhân. */
    @Transactional(readOnly = true)
    public HoSoBenhNhan hoSo(String ma) {
        BenhNhan bn = lay(ma);
        return new HoSoBenhNhan(bn,
                lichHenRepo.cuaBenhNhan(ma),
                lanKhamRepo.cuaBenhNhan(ma),
                keHoachRepo.cuaBenhNhan(ma),
                hoaDonRepo.cuaBenhNhan(ma));
    }

    /**
     * UC02: thêm bệnh nhân. Kiểm tra trùng theo số điện thoại; nếu trùng thì báo kèm bệnh nhân đã có
     * để nhân viên chuyển sang cập nhật. Mã bệnh nhân do hệ thống sinh.
     */
    public BenhNhan them(BenhNhanForm form) {
        String sdt = form.getSoDienThoai().trim();
        benhNhanRepo.findBySoDienThoai(sdt).ifPresent(daCo -> {
            throw new BenhNhanDaTonTaiException(daCo);
        });
        kiemTraTrungCccd(form.getCccd(), null);

        BenhNhan bn = new BenhNhan(maSinh.sinhMa(LoaiMa.BENH_NHAN), form.getHoTen().trim(), sdt);
        ganThongTin(bn, form);
        return benhNhanRepo.save(bn);
    }

    /** UC03: cập nhật thông tin; số điện thoại và CCCD vẫn không được trùng với bệnh nhân khác. */
    public BenhNhan capNhat(String ma, BenhNhanForm form) {
        BenhNhan bn = lay(ma);
        String sdt = form.getSoDienThoai().trim();
        benhNhanRepo.findBySoDienThoai(sdt)
                .filter(khac -> !khac.getMaBenhNhan().equals(ma))
                .ifPresent(khac -> {
                    throw new NghiepVuException("soDienThoai",
                            "Số điện thoại đã thuộc về bệnh nhân " + khac.getHoTen() + " (" + khac.getMaBenhNhan() + ")");
                });
        kiemTraTrungCccd(form.getCccd(), ma);

        bn.setHoTen(form.getHoTen().trim());
        bn.setSoDienThoai(sdt);
        ganThongTin(bn, form);
        return bn;
    }

    private void kiemTraTrungCccd(String cccd, String maHienTai) {
        String so = chuanHoa(cccd);
        if (so == null) {
            return;
        }
        benhNhanRepo.findByCccd(so)
                .filter(khac -> !khac.getMaBenhNhan().equals(maHienTai))
                .ifPresent(khac -> {
                    throw new NghiepVuException("cccd", "Số CCCD/CMND đã thuộc về bệnh nhân " + khac.getHoTen()
                            + " (" + khac.getMaBenhNhan() + ")");
                });
    }

    private static void ganThongTin(BenhNhan bn, BenhNhanForm form) {
        bn.setGioiTinh(chuanHoa(form.getGioiTinh()));
        bn.setNgaySinh(form.getNgaySinh());
        bn.setCccd(chuanHoa(form.getCccd()));
        bn.setEmail(chuanHoa(form.getEmail()));
        bn.setDiaChi(chuanHoa(form.getDiaChi()));
        bn.setTienSuBenh(chuanHoa(form.getTienSuBenh()));
        bn.setNguoiGiamHo(chuanHoa(form.getNguoiGiamHo()));
    }

    private static String chuanHoa(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
