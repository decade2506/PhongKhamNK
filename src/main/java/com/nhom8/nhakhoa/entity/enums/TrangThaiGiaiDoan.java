package com.nhom8.nhakhoa.entity.enums;

public enum TrangThaiGiaiDoan implements CoNhan {
    CHUA_BAT_DAU("Chưa bắt đầu"),
    DANG_THUC_HIEN("Đang thực hiện"),
    HOAN_THANH("Hoàn thành");

    private final String nhan;

    TrangThaiGiaiDoan(String nhan) {
        this.nhan = nhan;
    }

    @Override
    public String getNhan() {
        return nhan;
    }
}
