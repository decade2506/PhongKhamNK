-- =====================================================================
-- Dữ liệu mẫu để chạy thử. Mọi tài khoản mẫu có mật khẩu: 123456
-- Tên người, số điện thoại đều là giả.
-- =====================================================================

-- ---------- Tài khoản ----------
INSERT INTO TaiKhoan (MaTaiKhoan, TenDangNhap, MatKhau, HoTen, ThongTinLienHe, VaiTro, ChuyenMon, TrangThai) VALUES
('TK0001', 'admin',     '$2a$10$hEKQB.B/ZESojM647gZC7eIXISPlBO.GwSca40vU/T8LO0VycSHxe', 'Trần Quốc Việt',     '0905000001', 'Quản trị viên',        NULL,                  'Đang hoạt động'),
('TK0002', 'nhanvien1', '$2a$10$hEKQB.B/ZESojM647gZC7eIXISPlBO.GwSca40vU/T8LO0VycSHxe', 'Nguyễn Thị Lan',     '0905000002', 'Nhân viên phòng khám', NULL,                  'Đang hoạt động'),
('TK0003', 'nhanvien2', '$2a$10$hEKQB.B/ZESojM647gZC7eIXISPlBO.GwSca40vU/T8LO0VycSHxe', 'Phạm Văn Hùng',      '0905000003', 'Nhân viên phòng khám', NULL,                  'Đang hoạt động'),
('TK0004', 'bacsi1',    '$2a$10$hEKQB.B/ZESojM647gZC7eIXISPlBO.GwSca40vU/T8LO0VycSHxe', 'Lê Minh Tâm',        '0905000004', 'Bác sĩ',               'Nha khoa tổng quát',  'Đang hoạt động'),
('TK0005', 'bacsi2',    '$2a$10$hEKQB.B/ZESojM647gZC7eIXISPlBO.GwSca40vU/T8LO0VycSHxe', 'Võ Thị Hồng Nhung',  '0905000005', 'Bác sĩ',               'Chỉnh nha',           'Đang hoạt động'),
('TK0006', 'bacsi3',    '$2a$10$hEKQB.B/ZESojM647gZC7eIXISPlBO.GwSca40vU/T8LO0VycSHxe', 'Đặng Quốc Bảo',      '0905000006', 'Bác sĩ',               'Phẫu thuật hàm mặt',  'Đang hoạt động'),
('TK0007', 'nhanvien3', '$2a$10$hEKQB.B/ZESojM647gZC7eIXISPlBO.GwSca40vU/T8LO0VycSHxe', 'Hồ Thị Mai',         '0905000007', 'Nhân viên phòng khám', NULL,                  'Bị khóa');

-- ---------- Lịch làm việc: 30 ngày kể từ ngày chạy migration ----------
-- Ca sáng 08:00-12:00, ca chiều 13:30-17:30. DAYOFWEEK: 1 = Chủ nhật, 7 = Thứ bảy.
INSERT INTO LichLamViec (MaBacSi, Ngay, GioBatDau, GioKetThuc)
WITH RECURSIVE ngay AS (
    SELECT CURDATE() AS d
    UNION ALL
    SELECT d + INTERVAL 1 DAY FROM ngay WHERE d < CURDATE() + INTERVAL 29 DAY
),
ca AS (
    -- bacsi1: sáng + chiều, thứ 2 - thứ 7
    SELECT 'TK0004' AS bs, '08:00:00' AS bd, '12:00:00' AS kt, 2 AS tu, 7 AS den
    UNION ALL SELECT 'TK0004', '13:30:00', '17:30:00', 2, 7
    -- bacsi2: sáng thứ 2 - thứ 6, chiều thứ 7
    UNION ALL SELECT 'TK0005', '08:00:00', '12:00:00', 2, 6
    UNION ALL SELECT 'TK0005', '13:30:00', '17:30:00', 7, 7
    -- bacsi3: chiều thứ 2 - thứ 6
    UNION ALL SELECT 'TK0006', '13:30:00', '17:30:00', 2, 6
)
SELECT ca.bs, ngay.d, ca.bd, ca.kt
FROM ngay JOIN ca ON DAYOFWEEK(ngay.d) BETWEEN ca.tu AND ca.den;

-- ---------- Dịch vụ ----------
INSERT INTO DichVu (MaDichVu, TenDichVu, MoTa, Gia, TrangThai) VALUES
('DV0001', 'Khám và tư vấn',                 'Khám tổng quát răng miệng, tư vấn hướng điều trị',     100000,   'Đang hoạt động'),
('DV0002', 'Chụp X-quang quanh chóp',        'Phim X-quang một vùng răng',                           100000,   'Đang hoạt động'),
('DV0003', 'Chụp X-quang toàn cảnh',         'Phim Panorama toàn hàm',                               250000,   'Đang hoạt động'),
('DV0004', 'Cạo vôi răng',                   'Cạo vôi và đánh bóng hai hàm',                         300000,   'Đang hoạt động'),
('DV0005', 'Trám răng Composite',            'Trám thẩm mỹ bằng vật liệu Composite, tính theo răng', 400000,   'Đang hoạt động'),
('DV0006', 'Nhổ răng thường',                'Nhổ răng một chân hoặc nhiều chân không phẫu thuật',   500000,   'Đang hoạt động'),
('DV0007', 'Nhổ răng khôn',                  'Tiểu phẫu nhổ răng khôn mọc lệch, mọc ngầm',          2000000,  'Đang hoạt động'),
('DV0008', 'Điều trị tủy răng',              'Lấy tủy, làm sạch và trám bít ống tủy',               1500000,  'Đang hoạt động'),
('DV0009', 'Tẩy trắng răng',                 'Tẩy trắng tại phòng khám bằng đèn',                   2500000,  'Đang hoạt động'),
('DV0010', 'Bọc răng sứ',                    'Mão sứ kim loại, tính theo răng',                     3000000,  'Đang hoạt động'),
('DV0011', 'Cấy ghép Implant',               'Trụ Implant và phục hình, tính theo răng',            18000000, 'Đang hoạt động'),
('DV0012', 'Niềng răng mắc cài kim loại',    'Trọn gói chỉnh nha mắc cài kim loại',                 30000000, 'Đang hoạt động'),
('DV0013', 'Trám răng Amalgam',              'Không còn sử dụng, thay bằng Composite',              200000,   'Ngưng');

-- ---------- Bệnh nhân ----------
INSERT INTO BenhNhan (MaBenhNhan, HoTen, GioiTinh, NgaySinh, SoDienThoai, CCCD, Email, DiaChi, TienSuBenh, NguoiGiamHo, NgayTaoHoSo) VALUES
('BN0001', 'Nguyễn Văn An',      'Nam', '1990-03-15', '0912000001', '046090000001', 'an.nguyen@example.com', '12 Lê Lợi, TP. Huế',            NULL,                         NULL,             CURDATE() - INTERVAL 90 DAY),
('BN0002', 'Trần Thị Bích',      'Nữ',  '1985-07-22', '0912000002', '046185000002', NULL,                    '45 Hùng Vương, TP. Huế',        'Dị ứng Penicillin',          NULL,             CURDATE() - INTERVAL 60 DAY),
('BN0003', 'Lê Hoàng Cường',     'Nam', '2001-11-02', '0912000003', NULL,           'cuong.le@example.com',  '8 Nguyễn Huệ, TP. Huế',         NULL,                         NULL,             CURDATE() - INTERVAL 45 DAY),
('BN0004', 'Phạm Ngọc Diệp',     'Nữ',  '2014-05-10', '0912000004', NULL,           NULL,                    '23 Trần Hưng Đạo, TP. Huế',     NULL,                         'Phạm Văn Đức',   CURDATE() - INTERVAL 30 DAY),
('BN0005', 'Hoàng Minh Đức',     'Nam', '1978-01-30', '0912000005', '046078000005', NULL,                    '67 Bà Triệu, TP. Huế',          'Tăng huyết áp, tiểu đường',  NULL,             CURDATE() - INTERVAL 20 DAY),
('BN0006', 'Võ Thị Giang',       'Nữ',  '1995-09-18', '0912000006', '046195000006', 'giang.vo@example.com',  '5 Đống Đa, TP. Huế',            NULL,                         NULL,             CURDATE() - INTERVAL 10 DAY),
('BN0007', 'Đỗ Quang Hải',       'Nam', '1988-12-05', '0912000007', NULL,           NULL,                    '90 Phan Đình Phùng, TP. Huế',   NULL,                         NULL,             CURDATE() - INTERVAL 5 DAY),
('BN0008', 'Bùi Thị Kim',        'Nữ',  '1969-04-25', '0912000008', '046169000008', NULL,                    '14 Chi Lăng, TP. Huế',          'Đang dùng thuốc chống đông',  NULL,             CURDATE());

-- ---------- Kho vật tư ----------
-- SoLuongTon = tổng nhập - tổng xuất của các phiếu bên dưới.
INSERT INTO VatTuYTe (MaVatTu, TenVatTu, LoaiVatTu, DonViTinh, MucTonToiThieu, SoLuongTon) VALUES
('VT0001', 'Găng tay y tế',            'Vật tư tiêu hao', 'Hộp',  10, 25),
('VT0002', 'Khẩu trang y tế',          'Vật tư tiêu hao', 'Hộp',  10, 6),
('VT0003', 'Thuốc tê Lidocaine 2%',    'Thuốc',           'Ống',  50, 120),
('VT0004', 'Composite trám răng A2',   'Vật liệu nha khoa','Tuýp', 5,  8),
('VT0005', 'Mũi khoan kim cương',      'Dụng cụ',         'Cái',  20, 15),
('VT0006', 'Chỉ khâu tự tiêu',         'Vật tư tiêu hao', 'Tép',  10, 30),
('VT0007', 'Cồn sát khuẩn 70 độ',      'Hóa chất',        'Chai', 5,  12),
('VT0008', 'Bông gòn y tế',            'Vật tư tiêu hao', 'Gói',  10, 40),
('VT0009', 'Thuốc tẩy trắng 35%',      'Thuốc',           'Bộ',   3,  4),
('VT0010', 'Phim X-quang quanh chóp',  'Vật tư tiêu hao', 'Tấm',  50, 200);

INSERT INTO PhieuKho (MaPhieu, MaVatTu, MaNguoiLap, LoaiPhieu, NgayLap, SoLuong, HanSuDung, LyDoXuat) VALUES
('PN0001', 'VT0001', 'TK0002', 'Nhập', CURDATE() - INTERVAL 40 DAY, 30,  CURDATE() + INTERVAL 700 DAY, NULL),
('PN0002', 'VT0002', 'TK0002', 'Nhập', CURDATE() - INTERVAL 40 DAY, 20,  CURDATE() + INTERVAL 500 DAY, NULL),
('PN0003', 'VT0003', 'TK0002', 'Nhập', CURDATE() - INTERVAL 35 DAY, 100, CURDATE() + INTERVAL 20 DAY,  NULL),
('PN0004', 'VT0003', 'TK0003', 'Nhập', CURDATE() - INTERVAL 5 DAY,  40,  CURDATE() + INTERVAL 400 DAY, NULL),
('PN0005', 'VT0004', 'TK0002', 'Nhập', CURDATE() - INTERVAL 30 DAY, 10,  CURDATE() + INTERVAL 300 DAY, NULL),
('PN0006', 'VT0005', 'TK0002', 'Nhập', CURDATE() - INTERVAL 30 DAY, 15,  NULL,                         NULL),
('PN0007', 'VT0006', 'TK0003', 'Nhập', CURDATE() - INTERVAL 25 DAY, 30,  CURDATE() + INTERVAL 365 DAY, NULL),
('PN0008', 'VT0007', 'TK0003', 'Nhập', CURDATE() - INTERVAL 25 DAY, 12,  CURDATE() + INTERVAL 600 DAY, NULL),
('PN0009', 'VT0008', 'TK0003', 'Nhập', CURDATE() - INTERVAL 20 DAY, 40,  NULL,                         NULL),
('PN0010', 'VT0009', 'TK0002', 'Nhập', CURDATE() - INTERVAL 200 DAY, 4,  CURDATE() - INTERVAL 3 DAY,   NULL),
('PN0011', 'VT0010', 'TK0002', 'Nhập', CURDATE() - INTERVAL 15 DAY, 200, CURDATE() + INTERVAL 900 DAY, NULL),
('PX0001', 'VT0001', 'TK0002', 'Xuất', CURDATE() - INTERVAL 10 DAY, 5,   NULL, 'Dùng cho điều trị'),
('PX0002', 'VT0002', 'TK0003', 'Xuất', CURDATE() - INTERVAL 8 DAY,  14,  NULL, 'Dùng cho điều trị'),
('PX0003', 'VT0003', 'TK0003', 'Xuất', CURDATE() - INTERVAL 3 DAY,  20,  NULL, 'Dùng cho điều trị'),
('PX0004', 'VT0004', 'TK0002', 'Xuất', CURDATE() - INTERVAL 2 DAY,  2,   NULL, 'Dùng cho điều trị');
