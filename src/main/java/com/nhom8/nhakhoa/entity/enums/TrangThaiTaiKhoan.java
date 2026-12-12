package com.nhom8.nhakhoa.entity.enums;

public enum TrangThaiTaiKhoan implements CoNhan {
    DANG_HOAT_DONG("Đang hoạt động"),
    BI_KHOA("Bị khóa");

    private final String nhan;

    TrangThaiTaiKhoan(String nhan) {
        this.nhan = nhan;
    }

    @Override
    public String getNhan() {
        return nhan;
    }
}
