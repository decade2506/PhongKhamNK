-- Dữ liệu mẫu hóa đơn và thanh toán (giai đoạn 8), lập từ các dịch vụ đã thực hiện ở V4.
-- HD0001 (BN0005): cạo vôi, đã thanh toán đủ một đợt.
-- HD0002 (BN0002): X-quang + điều trị tủy, thanh toán một phần.
-- HD0003 (BN0002): bọc sứ, lập sai nên đã hủy; DVTH0003 vì vậy vẫn chờ lập hóa đơn.

INSERT INTO HoaDon (MaHoaDon, MaBenhNhan, MaNguoiLap, NgayLap, TongTien, TrangThai, LyDoHuy) VALUES
('HD0001', 'BN0005', 'TK0002', TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '15:00:00'), 300000, 'Đã thanh toán', NULL),
('HD0002', 'BN0002', 'TK0002', TIMESTAMP(CURDATE() - INTERVAL 6 DAY, '11:00:00'), 1600000, 'Thanh toán một phần', NULL),
('HD0003', 'BN0002', 'TK0002', TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '15:00:00'), 3000000, 'Đã hủy',
 'Lập trước khi gắn sứ chính thức, sẽ lập lại khi hoàn thành giai đoạn');

INSERT INTO ChiTietHoaDon (MaHoaDon, MaDVTH, DonGia, ThanhTien) VALUES
('HD0001', 'DVTH0004', 300000, 300000),
('HD0002', 'DVTH0001', 100000, 100000),
('HD0002', 'DVTH0002', 1500000, 1500000),
('HD0003', 'DVTH0003', 3000000, 3000000);

INSERT INTO ThanhToan (MaThanhToan, MaHoaDon, MaNguoiGhiNhan, SoTien, ThoiGianThanhToan) VALUES
('TT0001', 'HD0001', 'TK0002', 300000, TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '15:05:00')),
('TT0002', 'HD0002', 'TK0002', 1000000, TIMESTAMP(CURDATE() - INTERVAL 6 DAY, '11:05:00'));
