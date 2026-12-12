package com.nhom8.nhakhoa.entity.enums;

public enum TrangThaiLichHen implements CoNhan {
    CHO_XAC_NHAN("Chờ xác nhận"),
    DA_XAC_NHAN("Đã xác nhận"),
    DA_HUY("Đã hủy");

    private final String nhan;

    TrangThaiLichHen(String nhan) {
        this.nhan = nhan;
    }

    @Override
    public String getNhan() {
        return nhan;
    }
}
