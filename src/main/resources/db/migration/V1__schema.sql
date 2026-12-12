-- =====================================================================
-- Schema CSDL Quản lý Phòng khám Nha khoa (theo mục 3.5 của báo cáo)
-- MySQL 8.4, utf8mb4
-- =====================================================================

-- ---------- Người dùng & phân quyền ----------
CREATE TABLE TaiKhoan (
    MaTaiKhoan      VARCHAR(10)  NOT NULL,
    TenDangNhap     VARCHAR(50)  NOT NULL,
    MatKhau         VARCHAR(255) NOT NULL,
    HoTen           VARCHAR(100) NOT NULL,
    ThongTinLienHe  VARCHAR(100),
    VaiTro          VARCHAR(30)  NOT NULL,
    ChuyenMon       VARCHAR(100),
    TrangThai       VARCHAR(20)  NOT NULL,
    CONSTRAINT PK_TaiKhoan PRIMARY KEY (MaTaiKhoan),
    CONSTRAINT UQ_TaiKhoan_TenDangNhap UNIQUE (TenDangNhap),
    CONSTRAINT CK_TaiKhoan_VaiTro CHECK (VaiTro IN ('Quản trị viên', 'Nhân viên phòng khám', 'Bác sĩ')),
    CONSTRAINT CK_TaiKhoan_TrangThai CHECK (TrangThai IN ('Đang hoạt động', 'Bị khóa'))
);

CREATE TABLE LichLamViec (
    MaLLV       INT          NOT NULL AUTO_INCREMENT,
    MaBacSi     VARCHAR(10)  NOT NULL,
    Ngay        DATE         NOT NULL,
    GioBatDau   TIME         NOT NULL,
    GioKetThuc  TIME         NOT NULL,
    CONSTRAINT PK_LichLamViec PRIMARY KEY (MaLLV),
    CONSTRAINT FK_LichLamViec_BacSi FOREIGN KEY (MaBacSi) REFERENCES TaiKhoan (MaTaiKhoan),
    CONSTRAINT CK_LichLamViec_Gio CHECK (GioKetThuc > GioBatDau),
    INDEX IX_LichLamViec_BacSi_Ngay (MaBacSi, Ngay)
);

-- ---------- Bệnh nhân & lịch hẹn ----------
CREATE TABLE BenhNhan (
    MaBenhNhan   VARCHAR(10)  NOT NULL,
    HoTen        VARCHAR(100) NOT NULL,
    GioiTinh     VARCHAR(10),
    NgaySinh     DATE,
    SoDienThoai  VARCHAR(15)  NOT NULL,
    CCCD         VARCHAR(12),
    Email        VARCHAR(100),
    DiaChi       VARCHAR(255),
    TienSuBenh   TEXT,
    NguoiGiamHo  VARCHAR(100),
    NgayTaoHoSo  DATE         NOT NULL,
    CONSTRAINT PK_BenhNhan PRIMARY KEY (MaBenhNhan),
    CONSTRAINT UQ_BenhNhan_SoDienThoai UNIQUE (SoDienThoai),
    CONSTRAINT UQ_BenhNhan_CCCD UNIQUE (CCCD),
    INDEX IX_BenhNhan_HoTen (HoTen)
);

CREATE TABLE LichHen (
    MaLichHen          VARCHAR(10)  NOT NULL,
    MaBenhNhan         VARCHAR(10),
    MaBacSi            VARCHAR(10),
    MaNguoiTao         VARCHAR(10),
    NgayGioHen         DATETIME     NOT NULL,
    LyDoKham           VARCHAR(255),
    GhiChu             VARCHAR(255),
    Nguon              VARCHAR(20)  NOT NULL,
    HoTenLienHe        VARCHAR(100),
    SoDienThoaiLienHe  VARCHAR(15)  NOT NULL,
    TrangThai          VARCHAR(20)  NOT NULL,
    CONSTRAINT PK_LichHen PRIMARY KEY (MaLichHen),
    CONSTRAINT FK_LichHen_BenhNhan FOREIGN KEY (MaBenhNhan) REFERENCES BenhNhan (MaBenhNhan),
    CONSTRAINT FK_LichHen_BacSi FOREIGN KEY (MaBacSi) REFERENCES TaiKhoan (MaTaiKhoan),
    CONSTRAINT FK_LichHen_NguoiTao FOREIGN KEY (MaNguoiTao) REFERENCES TaiKhoan (MaTaiKhoan),
    CONSTRAINT CK_LichHen_Nguon CHECK (Nguon IN ('Trực tiếp', 'Trực tuyến')),
    CONSTRAINT CK_LichHen_TrangThai CHECK (TrangThai IN ('Chờ xác nhận', 'Đã xác nhận', 'Đã hủy')),
    INDEX IX_LichHen_BacSi_NgayGio (MaBacSi, NgayGioHen),
    INDEX IX_LichHen_TrangThai (TrangThai)
);

-- ---------- Khám & điều trị ----------
CREATE TABLE LanKham (
    MaLanKham           VARCHAR(10)  NOT NULL,
    MaBenhNhan          VARCHAR(10)  NOT NULL,
    MaBacSi             VARCHAR(10)  NOT NULL,
    MaLichHen           VARCHAR(10),
    ThoiGianKham        DATETIME     NOT NULL,
    LyDoKham            VARCHAR(255),
    TrieuChung          TEXT,
    TinhTrangRangMieng  TEXT,
    KetQuaKham          TEXT,
    ChanDoan            TEXT,
    CONSTRAINT PK_LanKham PRIMARY KEY (MaLanKham),
    CONSTRAINT FK_LanKham_BenhNhan FOREIGN KEY (MaBenhNhan) REFERENCES BenhNhan (MaBenhNhan),
    CONSTRAINT FK_LanKham_BacSi FOREIGN KEY (MaBacSi) REFERENCES TaiKhoan (MaTaiKhoan),
    CONSTRAINT FK_LanKham_LichHen FOREIGN KEY (MaLichHen) REFERENCES LichHen (MaLichHen),
    CONSTRAINT UQ_LanKham_LichHen UNIQUE (MaLichHen)
);

CREATE TABLE TinhTrangRang (
    MaLanKham  VARCHAR(10)  NOT NULL,
    SoRang     INT          NOT NULL,
    TinhTrang  VARCHAR(50)  NOT NULL,
    GhiChu     VARCHAR(255),
    CONSTRAINT PK_TinhTrangRang PRIMARY KEY (MaLanKham, SoRang),
    CONSTRAINT FK_TinhTrangRang_LanKham FOREIGN KEY (MaLanKham) REFERENCES LanKham (MaLanKham),
    -- Hệ FDI: cung hàm 1-4, răng 1-8 (11..18, 21..28, 31..38, 41..48)
    CONSTRAINT CK_TinhTrangRang_SoRang CHECK (SoRang BETWEEN 11 AND 48 AND SoRang % 10 BETWEEN 1 AND 8)
);

CREATE TABLE DichVu (
    MaDichVu   VARCHAR(10)    NOT NULL,
    TenDichVu  VARCHAR(100)   NOT NULL,
    MoTa       TEXT,
    Gia        DECIMAL(12, 2) NOT NULL,
    TrangThai  VARCHAR(20)    NOT NULL,
    CONSTRAINT PK_DichVu PRIMARY KEY (MaDichVu),
    CONSTRAINT UQ_DichVu_TenDichVu UNIQUE (TenDichVu),
    CONSTRAINT CK_DichVu_Gia CHECK (Gia >= 0),
    CONSTRAINT CK_DichVu_TrangThai CHECK (TrangThai IN ('Đang hoạt động', 'Ngưng'))
);

CREATE TABLE KeHoachDieuTri (
    MaKeHoach     VARCHAR(10)    NOT NULL,
    MaBenhNhan    VARCHAR(10)    NOT NULL,
    MaBacSi       VARCHAR(10)    NOT NULL,
    NgayLap       DATE           NOT NULL,
    ChiPhiDuKien  DECIMAL(12, 2),
    TrangThai     VARCHAR(20)    NOT NULL,
    CONSTRAINT PK_KeHoachDieuTri PRIMARY KEY (MaKeHoach),
    CONSTRAINT FK_KeHoachDieuTri_BenhNhan FOREIGN KEY (MaBenhNhan) REFERENCES BenhNhan (MaBenhNhan),
    CONSTRAINT FK_KeHoachDieuTri_BacSi FOREIGN KEY (MaBacSi) REFERENCES TaiKhoan (MaTaiKhoan),
    CONSTRAINT CK_KeHoachDieuTri_ChiPhi CHECK (ChiPhiDuKien >= 0),
    CONSTRAINT CK_KeHoachDieuTri_TrangThai CHECK (TrangThai IN ('Đang điều trị', 'Hoàn thành'))
);

CREATE TABLE GiaiDoanDieuTri (
    MaGiaiDoan      VARCHAR(10)  NOT NULL,
    MaKeHoach       VARCHAR(10)  NOT NULL,
    ThuTu           INT          NOT NULL,
    TenGiaiDoan     VARCHAR(100) NOT NULL,
    ThoiGianDuKien  DATE,
    TrangThai       VARCHAR(20)  NOT NULL,
    CONSTRAINT PK_GiaiDoanDieuTri PRIMARY KEY (MaGiaiDoan),
    CONSTRAINT FK_GiaiDoanDieuTri_KeHoach FOREIGN KEY (MaKeHoach) REFERENCES KeHoachDieuTri (MaKeHoach),
    CONSTRAINT UQ_GiaiDoanDieuTri_ThuTu UNIQUE (MaKeHoach, ThuTu),
    CONSTRAINT CK_GiaiDoanDieuTri_TrangThai CHECK (TrangThai IN ('Chưa bắt đầu', 'Đang thực hiện', 'Hoàn thành'))
);

CREATE TABLE GiaiDoan_DichVu (
    MaGiaiDoan  VARCHAR(10) NOT NULL,
    MaDichVu    VARCHAR(10) NOT NULL,
    CONSTRAINT PK_GiaiDoan_DichVu PRIMARY KEY (MaGiaiDoan, MaDichVu),
    CONSTRAINT FK_GiaiDoan_DichVu_GiaiDoan FOREIGN KEY (MaGiaiDoan) REFERENCES GiaiDoanDieuTri (MaGiaiDoan),
    CONSTRAINT FK_GiaiDoan_DichVu_DichVu FOREIGN KEY (MaDichVu) REFERENCES DichVu (MaDichVu)
);

CREATE TABLE DichVuThucHien (
    MaDVTH            VARCHAR(10) NOT NULL,
    MaDichVu          VARCHAR(10) NOT NULL,
    MaBacSi           VARCHAR(10) NOT NULL,
    MaGiaiDoan        VARCHAR(10),
    MaLanKham         VARCHAR(10),
    ViTriRang         INT,
    KetQua            TEXT,
    ThoiGianThucHien  DATETIME    NOT NULL,
    CONSTRAINT PK_DichVuThucHien PRIMARY KEY (MaDVTH),
    CONSTRAINT FK_DichVuThucHien_DichVu FOREIGN KEY (MaDichVu) REFERENCES DichVu (MaDichVu),
    CONSTRAINT FK_DichVuThucHien_BacSi FOREIGN KEY (MaBacSi) REFERENCES TaiKhoan (MaTaiKhoan),
    CONSTRAINT FK_DichVuThucHien_GiaiDoan FOREIGN KEY (MaGiaiDoan) REFERENCES GiaiDoanDieuTri (MaGiaiDoan),
    CONSTRAINT FK_DichVuThucHien_LanKham FOREIGN KEY (MaLanKham) REFERENCES LanKham (MaLanKham),
    -- Chỉ một trong hai cột MaGiaiDoan, MaLanKham có giá trị
    CONSTRAINT CK_DichVuThucHien_NguonGoc CHECK ((MaGiaiDoan IS NULL) <> (MaLanKham IS NULL)),
    CONSTRAINT CK_DichVuThucHien_ViTriRang CHECK (ViTriRang IS NULL OR (ViTriRang BETWEEN 11 AND 48 AND ViTriRang % 10 BETWEEN 1 AND 8))
);

-- ---------- Hóa đơn & thanh toán ----------
CREATE TABLE HoaDon (
    MaHoaDon    VARCHAR(10)    NOT NULL,
    MaBenhNhan  VARCHAR(10)    NOT NULL,
    MaNguoiLap  VARCHAR(10)    NOT NULL,
    NgayLap     DATETIME       NOT NULL,
    TongTien    DECIMAL(12, 2) NOT NULL,
    TrangThai   VARCHAR(30)    NOT NULL,
    LyDoHuy     VARCHAR(255),
    CONSTRAINT PK_HoaDon PRIMARY KEY (MaHoaDon),
    CONSTRAINT FK_HoaDon_BenhNhan FOREIGN KEY (MaBenhNhan) REFERENCES BenhNhan (MaBenhNhan),
    CONSTRAINT FK_HoaDon_NguoiLap FOREIGN KEY (MaNguoiLap) REFERENCES TaiKhoan (MaTaiKhoan),
    CONSTRAINT CK_HoaDon_TongTien CHECK (TongTien >= 0),
    CONSTRAINT CK_HoaDon_TrangThai CHECK (TrangThai IN ('Chưa thanh toán', 'Thanh toán một phần', 'Đã thanh toán', 'Đã hủy'))
);

CREATE TABLE ChiTietHoaDon (
    MaHoaDon   VARCHAR(10)    NOT NULL,
    MaDVTH     VARCHAR(10)    NOT NULL,
    DonGia     DECIMAL(12, 2) NOT NULL,
    ThanhTien  DECIMAL(12, 2) NOT NULL,
    CONSTRAINT PK_ChiTietHoaDon PRIMARY KEY (MaHoaDon, MaDVTH),
    CONSTRAINT FK_ChiTietHoaDon_HoaDon FOREIGN KEY (MaHoaDon) REFERENCES HoaDon (MaHoaDon),
    CONSTRAINT FK_ChiTietHoaDon_DVTH FOREIGN KEY (MaDVTH) REFERENCES DichVuThucHien (MaDVTH),
    CONSTRAINT CK_ChiTietHoaDon_DonGia CHECK (DonGia >= 0),
    CONSTRAINT CK_ChiTietHoaDon_ThanhTien CHECK (ThanhTien >= 0)
);

CREATE TABLE ThanhToan (
    MaThanhToan        VARCHAR(10)    NOT NULL,
    MaHoaDon           VARCHAR(10)    NOT NULL,
    MaNguoiGhiNhan     VARCHAR(10)    NOT NULL,
    SoTien             DECIMAL(12, 2) NOT NULL,
    ThoiGianThanhToan  DATETIME       NOT NULL,
    CONSTRAINT PK_ThanhToan PRIMARY KEY (MaThanhToan),
    CONSTRAINT FK_ThanhToan_HoaDon FOREIGN KEY (MaHoaDon) REFERENCES HoaDon (MaHoaDon),
    CONSTRAINT FK_ThanhToan_NguoiGhiNhan FOREIGN KEY (MaNguoiGhiNhan) REFERENCES TaiKhoan (MaTaiKhoan),
    CONSTRAINT CK_ThanhToan_SoTien CHECK (SoTien > 0)
);

-- ---------- Kho vật tư y tế ----------
CREATE TABLE VatTuYTe (
    MaVatTu         VARCHAR(10)  NOT NULL,
    TenVatTu        VARCHAR(100) NOT NULL,
    LoaiVatTu       VARCHAR(50)  NOT NULL,
    DonViTinh       VARCHAR(20)  NOT NULL,
    MucTonToiThieu  INT          NOT NULL,
    SoLuongTon      INT          NOT NULL,
    CONSTRAINT PK_VatTuYTe PRIMARY KEY (MaVatTu),
    CONSTRAINT UQ_VatTuYTe_TenVatTu UNIQUE (TenVatTu),
    CONSTRAINT CK_VatTuYTe_MucTonToiThieu CHECK (MucTonToiThieu >= 0),
    CONSTRAINT CK_VatTuYTe_SoLuongTon CHECK (SoLuongTon >= 0)
);

CREATE TABLE PhieuKho (
    MaPhieu     VARCHAR(10)  NOT NULL,
    MaVatTu     VARCHAR(10)  NOT NULL,
    MaNguoiLap  VARCHAR(10)  NOT NULL,
    LoaiPhieu   VARCHAR(10)  NOT NULL,
    NgayLap     DATE         NOT NULL,
    SoLuong     INT          NOT NULL,
    HanSuDung   DATE,
    LyDoXuat    VARCHAR(255),
    CONSTRAINT PK_PhieuKho PRIMARY KEY (MaPhieu),
    CONSTRAINT FK_PhieuKho_VatTu FOREIGN KEY (MaVatTu) REFERENCES VatTuYTe (MaVatTu),
    CONSTRAINT FK_PhieuKho_NguoiLap FOREIGN KEY (MaNguoiLap) REFERENCES TaiKhoan (MaTaiKhoan),
    CONSTRAINT CK_PhieuKho_LoaiPhieu CHECK (LoaiPhieu IN ('Nhập', 'Xuất')),
    CONSTRAINT CK_PhieuKho_SoLuong CHECK (SoLuong > 0),
    -- Phiếu xuất bắt buộc có lý do và không có hạn sử dụng; phiếu nhập không có lý do xuất
    CONSTRAINT CK_PhieuKho_LoaiPhieu_Cot CHECK (
        (LoaiPhieu = 'Xuất' AND LyDoXuat IS NOT NULL AND HanSuDung IS NULL)
        OR (LoaiPhieu = 'Nhập' AND LyDoXuat IS NULL)
    ),
    INDEX IX_PhieuKho_HanSuDung (HanSuDung)
);
