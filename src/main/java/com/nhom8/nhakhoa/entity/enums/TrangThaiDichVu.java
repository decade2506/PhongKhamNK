package com.nhom8.nhakhoa.entity.enums;

public enum TrangThaiDichVu implements CoNhan {
    DANG_HOAT_DONG("Đang hoạt động"),
    NGUNG("Ngưng");

    private final String nhan;

    TrangThaiDichVu(String nhan) {
        this.nhan = nhan;
    }

    @Override
    public String getNhan() {
        return nhan;
    }
}
