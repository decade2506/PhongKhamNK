package com.nhom8.nhakhoa.entity.enums;

public enum VaiTro implements CoNhan {
    QUAN_TRI("Quản trị viên"),
    NHAN_VIEN("Nhân viên phòng khám"),
    BAC_SI("Bác sĩ");

    private final String nhan;

    VaiTro(String nhan) {
        this.nhan = nhan;
    }

    @Override
    public String getNhan() {
        return nhan;
    }
}
