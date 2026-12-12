package com.nhom8.nhakhoa.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Form lập kế hoạch điều trị (UC16): danh sách giai đoạn, mỗi giai đoạn chọn các dịch vụ đang hoạt động. */
@Data
public class KeHoachForm {

    private String maBenhNhan;

    @Valid
    private List<GiaiDoan> giaiDoans = new ArrayList<>(List.of(new GiaiDoan()));

    @Data
    public static class GiaiDoan {

        @Size(max = 100, message = "Tên giai đoạn tối đa 100 ký tự")
        private String tenGiaiDoan;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate thoiGianDuKien;

        private List<String> maDichVus = new ArrayList<>();

        /** Dòng trống hoàn toàn (người dùng thêm rồi bỏ) thì bỏ qua khi lưu. */
        public boolean trong() {
            return (tenGiaiDoan == null || tenGiaiDoan.isBlank()) && thoiGianDuKien == null
                    && (maDichVus == null || maDichVus.isEmpty());
        }
    }
}
