package com.nhom8.nhakhoa.config;

import com.nhom8.nhakhoa.entity.enums.CoNhan;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponents;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;
import java.util.Map;

/**
 * Hàm tiện ích cho template, gọi bằng {@code ${@ui.ten(...)}}.
 * Ví dụ: {@code th:class="${@ui.badge(lichHen.trangThai)}"}, {@code th:text="${@ui.tien(hoaDon.tongTien)}"}.
 */
@Component("ui")
public class GiaoDienHelper {

    private static final Locale VI = Locale.forLanguageTag("vi-VN");

    /** Màu badge theo tên hằng enum trạng thái (dùng chung cho mọi loại trạng thái). */
    private static final Map<String, String> MAU = Map.ofEntries(
            Map.entry("DANG_HOAT_DONG", "success"),
            Map.entry("BI_KHOA", "secondary"),
            Map.entry("CHO_XAC_NHAN", "warning"),
            Map.entry("DA_XAC_NHAN", "success"),
            Map.entry("DA_HUY", "secondary"),
            Map.entry("DANG_DIEU_TRI", "primary"),
            Map.entry("CHUA_BAT_DAU", "secondary"),
            Map.entry("DANG_THUC_HIEN", "primary"),
            Map.entry("HOAN_THANH", "success"),
            Map.entry("NGUNG", "secondary"),
            Map.entry("CHUA_THANH_TOAN", "danger"),
            Map.entry("THANH_TOAN_MOT_PHAN", "warning"),
            Map.entry("DA_THANH_TOAN", "success"),
            Map.entry("CON_HAN", "success"),
            Map.entry("SAP_HET_HAN", "warning"),
            Map.entry("DA_HET_HAN", "danger"),
            Map.entry("KHONG_CO_HAN", "secondary"),
            Map.entry("HET_HANG", "danger"),
            Map.entry("DUOI_MUC", "warning"),
            Map.entry("DU", "success"),
            Map.entry("QUAN_TRI", "danger"),
            Map.entry("NHAN_VIEN", "info"),
            Map.entry("BAC_SI", "primary")
    );

    /** Lớp CSS cho badge trạng thái, ví dụ "badge badge-soft-success". */
    public String badge(Enum<?> trangThai) {
        String mau = trangThai == null ? "secondary" : MAU.getOrDefault(trangThai.name(), "secondary");
        return "badge badge-soft-" + mau;
    }

    /** Nhãn tiếng Việt của enum. */
    public String nhan(Object giaTri) {
        if (giaTri instanceof CoNhan c) {
            return c.getNhan();
        }
        return giaTri == null ? "" : giaTri.toString();
    }

    /** Định dạng tiền: 1500000 → "1.500.000 ₫". */
    public String tien(BigDecimal soTien) {
        return dinhDangTien(soTien);
    }

    /** Bản static để service dùng trong thông báo lỗi. */
    public static String dinhDangTien(BigDecimal soTien) {
        if (soTien == null) {
            return "";
        }
        NumberFormat nf = NumberFormat.getIntegerInstance(VI);
        return nf.format(soTien) + " ₫";
    }

    /** Tuổi tính đến hôm nay; null nếu chưa có ngày sinh. */
    public Integer tuoi(LocalDate ngaySinh) {
        return ngaySinh == null ? null : Period.between(ngaySinh, LocalDate.now()).getYears();
    }

    /** Tên thứ ngắn: thứ hai → "T2", chủ nhật → "CN". */
    public String thu(LocalDate ngay) {
        DayOfWeek d = ngay.getDayOfWeek();
        return d == DayOfWeek.SUNDAY ? "CN" : "T" + (d.getValue() + 1);
    }

    /** Tên thứ đầy đủ tiếng Việt: thứ hai → "Thứ hai", chủ nhật → "Chủ nhật". */
    public String thuDayDu(DayOfWeek d) {
        String[] ten = {"Thứ hai", "Thứ ba", "Thứ tư", "Thứ năm", "Thứ sáu", "Thứ bảy", "Chủ nhật"};
        return ten[d.getValue() - 1];
    }

    /** URL trang hiện tại với tham số page đổi thành {@code trang}, giữ nguyên các tham số khác. */
    public String urlTrang(int trang) {
        UriComponents u = ServletUriComponentsBuilder.fromCurrentRequest()
                .replaceQueryParam("page", Math.max(trang, 0))
                .build();
        return u.getPath() + (u.getQuery() != null ? "?" + u.getQuery() : "");
    }

    /** Chữ cái đầu của tên để làm avatar: "Lê Minh Tâm" → "T". */
    public String chuCaiDau(String hoTen) {
        if (hoTen == null || hoTen.isBlank()) {
            return "?";
        }
        String[] phan = hoTen.trim().split("\\s+");
        return phan[phan.length - 1].substring(0, 1).toUpperCase(VI);
    }
}
