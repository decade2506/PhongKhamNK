package com.nhom8.nhakhoa.service;

import com.nhom8.nhakhoa.entity.BenhNhan;
import lombok.Getter;

/**
 * UC02: số điện thoại đã thuộc về một bệnh nhân khác. Mang theo bệnh nhân đó để giao diện
 * cho phép nhân viên chuyển sang cập nhật hồ sơ đã có (UC02 được extend bởi UC03).
 */
@Getter
public class BenhNhanDaTonTaiException extends NghiepVuException {

    private final String maBenhNhan;
    private final String hoTen;

    public BenhNhanDaTonTaiException(BenhNhan daCo) {
        super("soDienThoai", "Số điện thoại đã thuộc về bệnh nhân " + daCo.getHoTen() + " (" + daCo.getMaBenhNhan() + ")");
        this.maBenhNhan = daCo.getMaBenhNhan();
        this.hoTen = daCo.getHoTen();
    }
}
