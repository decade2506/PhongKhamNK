package com.nhom8.nhakhoa.dto;

import com.nhom8.nhakhoa.entity.LanKham;
import com.nhom8.nhakhoa.entity.TinhTrangRang;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Form lần khám. Khi tạo (UC14) chỉ dùng 3 trường thông tin ban đầu; khi cập nhật (UC15) thêm kết quả,
 * chẩn đoán và tình trạng từng răng. Tình trạng răng gửi lên thành 3 danh sách song song cùng độ dài
 * (soRang[i], tinhTrang[i], ghiChuRang[i]), do sơ đồ răng trên trang tạo ra.
 */
@Data
public class LanKhamForm {

    @Size(max = 255, message = "Lý do khám tối đa 255 ký tự")
    private String lyDoKham;

    @Size(max = 2000, message = "Triệu chứng tối đa 2000 ký tự")
    private String trieuChung;

    @Size(max = 2000, message = "Tình trạng răng miệng tối đa 2000 ký tự")
    private String tinhTrangRangMieng;

    @Size(max = 4000, message = "Kết quả khám tối đa 4000 ký tự")
    private String ketQuaKham;

    @Size(max = 4000, message = "Chẩn đoán tối đa 4000 ký tự")
    private String chanDoan;

    private List<Integer> soRang = new ArrayList<>();
    private List<String> tinhTrang = new ArrayList<>();
    private List<String> ghiChuRang = new ArrayList<>();

    public static LanKhamForm tu(LanKham lk) {
        LanKhamForm f = new LanKhamForm();
        f.lyDoKham = lk.getLyDoKham();
        f.trieuChung = lk.getTrieuChung();
        f.tinhTrangRangMieng = lk.getTinhTrangRangMieng();
        f.ketQuaKham = lk.getKetQuaKham();
        f.chanDoan = lk.getChanDoan();
        for (TinhTrangRang r : lk.getTinhTrangRangs()) {
            f.soRang.add(r.getSoRang());
            f.tinhTrang.add(r.getTinhTrang());
            f.ghiChuRang.add(r.getGhiChu() == null ? "" : r.getGhiChu());
        }
        return f;
    }
}
