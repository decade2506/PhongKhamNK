package com.nhom8.nhakhoa.entity;

import com.nhom8.nhakhoa.entity.enums.CoNhan;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** Phiếu nhập kho; mỗi phiếu là một lô có hạn sử dụng riêng. */
@Entity
@DiscriminatorValue(PhieuNhapKho.LOAI)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PhieuNhapKho extends PhieuKho {

    public static final String LOAI = "Nhập";

    /** Số ngày trước hạn sử dụng được coi là "sắp hết hạn". */
    public static final int SO_NGAY_CANH_BAO = 30;

    @Column(name = "HanSuDung")
    private LocalDate hanSuDung;

    /** Lập phiếu nhập và tăng tồn kho của vật tư (UC31). */
    public PhieuNhapKho(String maPhieu, VatTuYTe vatTu, TaiKhoan nguoiLap, LocalDate ngayNhap, int soLuong, LocalDate hanSuDung) {
        super(maPhieu, vatTu, nguoiLap, ngayNhap, soLuong);
        this.hanSuDung = hanSuDung;
        vatTu.tangTonKho(soLuong);
    }

    /** Tình trạng hạn sử dụng của lô tại ngày cho trước (UC34). */
    public TinhTrangHan kiemTraHanSuDung(LocalDate homNay) {
        if (hanSuDung == null) {
            return TinhTrangHan.KHONG_CO_HAN;
        }
        if (hanSuDung.isBefore(homNay)) {
            return TinhTrangHan.DA_HET_HAN;
        }
        if (!hanSuDung.isAfter(homNay.plusDays(SO_NGAY_CANH_BAO))) {
            return TinhTrangHan.SAP_HET_HAN;
        }
        return TinhTrangHan.CON_HAN;
    }

    @Override
    public String getLoaiPhieu() {
        return LOAI;
    }

    public enum TinhTrangHan implements CoNhan {
        CON_HAN("Còn hạn"),
        SAP_HET_HAN("Sắp hết hạn"),
        DA_HET_HAN("Đã hết hạn"),
        KHONG_CO_HAN("Không có hạn");

        private final String nhan;

        TinhTrangHan(String nhan) {
            this.nhan = nhan;
        }

        @Override
        public String getNhan() {
            return nhan;
        }
    }
}
