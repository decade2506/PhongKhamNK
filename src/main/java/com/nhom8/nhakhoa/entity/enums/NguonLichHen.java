package com.nhom8.nhakhoa.entity.enums;

public enum NguonLichHen implements CoNhan {
    TRUC_TIEP("Trực tiếp"),
    TRUC_TUYEN("Trực tuyến");

    private final String nhan;

    NguonLichHen(String nhan) {
        this.nhan = nhan;
    }

    @Override
    public String getNhan() {
        return nhan;
    }
}
