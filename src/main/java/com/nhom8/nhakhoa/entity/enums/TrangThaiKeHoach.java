package com.nhom8.nhakhoa.entity.enums;

public enum TrangThaiKeHoach implements CoNhan {
    DANG_DIEU_TRI("Đang điều trị"),
    HOAN_THANH("Hoàn thành");

    private final String nhan;

    TrangThaiKeHoach(String nhan) {
        this.nhan = nhan;
    }

    @Override
    public String getNhan() {
        return nhan;
    }
}
