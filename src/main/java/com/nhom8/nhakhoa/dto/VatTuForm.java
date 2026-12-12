package com.nhom8.nhakhoa.dto;

import com.nhom8.nhakhoa.entity.VatTuYTe;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Thêm / cập nhật vật tư y tế (UC29, UC30). Số lượng tồn không sửa ở đây mà qua phiếu nhập / xuất. */
@Data
public class VatTuForm {

    @NotBlank(message = "Vui lòng nhập tên vật tư")
    @Size(max = 100, message = "Tên vật tư tối đa 100 ký tự")
    private String tenVatTu;

    @NotBlank(message = "Vui lòng nhập loại vật tư")
    @Size(max = 50, message = "Loại vật tư tối đa 50 ký tự")
    private String loaiVatTu;

    @NotBlank(message = "Vui lòng nhập đơn vị tính")
    @Size(max = 20, message = "Đơn vị tính tối đa 20 ký tự")
    private String donViTinh;

    @NotNull(message = "Vui lòng nhập mức tồn tối thiểu")
    @Min(value = 0, message = "Mức tồn tối thiểu không được âm")
    @Max(value = 1_000_000, message = "Mức tồn tối thiểu quá lớn")
    private Integer mucTonToiThieu;

    public static VatTuForm tu(VatTuYTe vt) {
        VatTuForm f = new VatTuForm();
        f.tenVatTu = vt.getTenVatTu();
        f.loaiVatTu = vt.getLoaiVatTu();
        f.donViTinh = vt.getDonViTinh();
        f.mucTonToiThieu = vt.getMucTonToiThieu();
        return f;
    }
}
