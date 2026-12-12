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

    /** Trạng thái kế tiếp theo sơ đồ trạng thái 2.3.3 (chỉ đi một chiều); null nếu đã hoàn thành. */
    public TrangThaiGiaiDoan keTiep() {
        return switch (this) {
            case CHUA_BAT_DAU -> DANG_THUC_HIEN;
            case DANG_THUC_HIEN -> HOAN_THANH;
            case HOAN_THANH -> null;
        };
    }
}
