-- Dữ liệu mẫu lịch hẹn (giai đoạn 5).
-- Ngày hẹn lấy theo các ca làm việc mẫu ở V2 để luôn nằm trong ca; nếu lịch mẫu đã hết hạn thì lùi về ngày mai.

SET @bs1_n1 := COALESCE((SELECT MIN(Ngay) FROM LichLamViec WHERE MaBacSi = 'TK0004' AND Ngay > CURDATE()), CURDATE() + INTERVAL 1 DAY);
SET @bs1_n2 := COALESCE((SELECT MIN(Ngay) FROM LichLamViec WHERE MaBacSi = 'TK0004' AND Ngay > @bs1_n1), @bs1_n1 + INTERVAL 1 DAY);
SET @bs2_sang := COALESCE((SELECT MIN(Ngay) FROM LichLamViec WHERE MaBacSi = 'TK0005' AND Ngay > CURDATE() AND GioBatDau = '08:00:00'), CURDATE() + INTERVAL 1 DAY);
SET @bs3_chieu := COALESCE((SELECT MIN(Ngay) FROM LichLamViec WHERE MaBacSi = 'TK0006' AND Ngay > CURDATE()), CURDATE() + INTERVAL 1 DAY);

INSERT INTO LichHen (MaLichHen, MaBenhNhan, MaBacSi, MaNguoiTao, NgayGioHen, LyDoKham, GhiChu, Nguon, HoTenLienHe, SoDienThoaiLienHe, TrangThai) VALUES
('LH0001', 'BN0001', 'TK0004', 'TK0002', TIMESTAMP(@bs1_n1, '08:30:00'), 'Đau răng hàm dưới bên phải', NULL, 'Trực tiếp', 'Nguyễn Văn An', '0912000001', 'Đã xác nhận'),
('LH0002', 'BN0005', 'TK0004', 'TK0002', TIMESTAMP(@bs1_n1, '09:00:00'), 'Cạo vôi răng định kỳ', 'Bệnh nhân tăng huyết áp, đo huyết áp trước khi làm', 'Trực tiếp', 'Hoàng Minh Đức', '0912000005', 'Đã xác nhận'),
('LH0003', 'BN0003', 'TK0005', 'TK0003', TIMESTAMP(@bs2_sang, '08:00:00'), 'Tư vấn niềng răng', NULL, 'Trực tiếp', 'Lê Hoàng Cường', '0912000003', 'Chờ xác nhận'),
('LH0004', NULL, NULL, NULL, TIMESTAMP(@bs1_n2, '14:00:00'), 'Răng khôn mọc lệch, sưng nướu', NULL, 'Trực tuyến', 'Trần Văn Bình', '0935111222', 'Chờ xác nhận'),
('LH0005', NULL, 'TK0006', NULL, TIMESTAMP(@bs3_chieu, '15:00:00'), 'Nhổ răng khôn hàm trên', NULL, 'Trực tuyến', 'Lê Thị Thu', '0905333444', 'Chờ xác nhận'),
('LH0006', 'BN0006', 'TK0004', 'TK0002', TIMESTAMP(@bs1_n2, '10:00:00'), 'Trám răng sâu', 'Bệnh nhân báo bận đột xuất', 'Trực tiếp', 'Võ Thị Giang', '0912000006', 'Đã hủy'),
('LH0007', 'BN0002', 'TK0004', 'TK0002', TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '09:00:00'), 'Khám tổng quát', NULL, 'Trực tiếp', 'Trần Thị Bích', '0912000002', 'Đã xác nhận'),
('LH0008', 'BN0008', 'TK0005', 'TK0002', TIMESTAMP(@bs2_sang, '09:30:00'), 'Kiểm tra hàm giả tháo lắp', NULL, 'Trực tiếp', 'Bùi Thị Kim', '0912000008', 'Đã xác nhận');
