package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.dto.LichLamViecForm;
import com.nhom8.nhakhoa.entity.LichLamViec;
import com.nhom8.nhakhoa.entity.TaiKhoan;
import com.nhom8.nhakhoa.entity.enums.TrangThaiLichHen;
import com.nhom8.nhakhoa.repository.LichHenRepository;
import com.nhom8.nhakhoa.repository.LichLamViecRepository;
import com.nhom8.nhakhoa.service.MaSinhService.LoaiMa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * UC38: nhân viên phòng khám thiết lập lịch làm việc (ca làm việc) của bác sĩ.
 * Lịch làm việc là căn cứ để tính khung giờ còn trống khi xếp lịch hẹn (UC12).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class LichLamViecService {

    /** Giới hạn số ngày cho một lần tạo hàng loạt, tránh nhập nhầm năm. */
    static final int SO_NGAY_TOI_DA = 92;

    private final LichLamViecRepository lichLamViecRepo;
    private final LichHenRepository lichHenRepo;
    private final TaiKhoanService taiKhoanService;
    private final MaSinhService maSinh;

    @Transactional(readOnly = true)
    public List<LichLamViec> trongKhoang(String maBacSi, LocalDate tu, LocalDate den) {
        return lichLamViecRepo.timTrongKhoang(maBacSi, tu, den);
    }

    /**
     * Tạo ca cho các ngày từ {@code tuNgay} đến {@code denNgay} rơi vào các thứ đã chọn.
     * Ngày đã có ca giao nhau thì bỏ qua (không báo lỗi cả lô).
     */
    public KetQuaTaoCa taoHangLoat(LichLamViecForm form) {
        if (!form.getGioKetThuc().isAfter(form.getGioBatDau())) {
            throw new NghiepVuException("gioKetThuc", "Giờ kết thúc phải sau giờ bắt đầu");
        }
        if (form.getDenNgay().isBefore(form.getTuNgay())) {
            throw new NghiepVuException("denNgay", "Ngày kết thúc phải từ ngày bắt đầu trở đi");
        }
        if (ChronoUnit.DAYS.between(form.getTuNgay(), form.getDenNgay()) >= SO_NGAY_TOI_DA) {
            throw new NghiepVuException("denNgay", "Mỗi lần chỉ tạo tối đa " + SO_NGAY_TOI_DA + " ngày");
        }
        TaiKhoan bacSi = taiKhoanService.lay(form.getMaBacSi());
        if (!bacSi.laBacSi()) {
            throw new NghiepVuException("maBacSi", "Tài khoản được chọn không phải bác sĩ");
        }

        int daTao = 0;
        int boQua = 0;
        for (LocalDate d = form.getTuNgay(); !d.isAfter(form.getDenNgay()); d = d.plusDays(1)) {
            if (!form.getCacThu().contains(d.getDayOfWeek())) {
                continue;
            }
            if (lichLamViecRepo.coCaGiaoNhau(bacSi.getMaTaiKhoan(), d, form.getGioBatDau(), form.getGioKetThuc())) {
                boQua++;
                continue;
            }
            // saveAndFlush để lần sinh mã kế tiếp (đọc bằng JDBC) thấy ca vừa lưu
            lichLamViecRepo.saveAndFlush(new LichLamViec(maSinh.sinhMa(LoaiMa.LICH_LAM_VIEC), bacSi, d,
                    form.getGioBatDau(), form.getGioKetThuc()));
            daTao++;
        }
        return new KetQuaTaoCa(daTao, boQua);
    }

    /** Xóa ca; không cho xóa nếu trong ca đã có lịch hẹn chưa hủy. */
    public void xoa(String maLLV) {
        LichLamViec ca = lichLamViecRepo.findById(maLLV)
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy ca làm việc"));
        boolean coLichHen = lichHenRepo.existsByBacSi_MaTaiKhoanAndTrangThaiNotAndNgayGioHenGreaterThanEqualAndNgayGioHenLessThan(
                ca.getBacSi().getMaTaiKhoan(), TrangThaiLichHen.DA_HUY,
                ca.getNgay().atTime(ca.getGioBatDau()), ca.getNgay().atTime(ca.getGioKetThuc()));
        if (coLichHen) {
            throw new NghiepVuException("Ca này đã có lịch hẹn, hãy dời hoặc hủy lịch hẹn trước khi xóa ca");
        }
        lichLamViecRepo.delete(ca);
    }

    public record KetQuaTaoCa(int daTao, int boQua) {
    }
}
