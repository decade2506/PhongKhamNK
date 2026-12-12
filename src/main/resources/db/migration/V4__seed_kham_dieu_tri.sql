-- Dữ liệu mẫu khám và điều trị (giai đoạn 7).
-- BN0002 (Trần Thị Bích): khám theo lịch hẹn LH0007 cách đây 7 ngày, viêm tủy răng 36, kế hoạch 3 giai đoạn đang điều trị.
-- BN0005 (Hoàng Minh Đức): khám trực tiếp cách đây 3 ngày, cạo vôi, kế hoạch 1 giai đoạn đã hoàn thành.
-- Các dịch vụ đã thực hiện ở đây là dữ liệu để lập hóa đơn ở giai đoạn 8.

INSERT INTO LanKham (MaLanKham, MaBenhNhan, MaBacSi, MaLichHen, ThoiGianKham, LyDoKham, TrieuChung, TinhTrangRangMieng, KetQuaKham, ChanDoan) VALUES
('LK0001', 'BN0002', 'TK0004', 'LH0007', TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '09:05:00'),
 'Khám tổng quát', 'Đau nhức răng hàm dưới bên trái khi nhai, ê buốt khi uống lạnh',
 'Vệ sinh răng miệng trung bình, có vôi răng hai hàm',
 'Răng 36 sâu lớn mặt nhai, phim X-quang thấy tổn thương sát buồng tủy. Vôi răng độ 1.',
 'Viêm tủy không hồi phục răng 36; viêm nướu nhẹ'),
('LK0002', 'BN0005', 'TK0004', NULL, TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '14:00:00'),
 'Cạo vôi răng định kỳ', 'Chảy máu chân răng khi đánh răng',
 'Vôi răng nhiều mặt trong răng cửa dưới',
 'Vôi răng độ 2, nướu viền đỏ, chảy máu khi thăm khám. Răng 31 lung lay nhẹ.',
 'Viêm nướu do vôi răng');

INSERT INTO TinhTrangRang (MaLanKham, SoRang, TinhTrang, GhiChu) VALUES
('LK0001', 18, 'Mọc lệch', 'Răng khôn mọc lệch má, chưa đau'),
('LK0001', 36, 'Viêm tủy', 'Sâu lớn mặt nhai'),
('LK0001', 46, 'Đã trám', 'Trám Composite cũ, còn tốt'),
('LK0002', 31, 'Khác', 'Lung lay độ 1');

INSERT INTO KeHoachDieuTri (MaKeHoach, MaBenhNhan, MaBacSi, NgayLap, ChiPhiDuKien, TrangThai) VALUES
('KH0001', 'BN0002', 'TK0004', CURDATE() - INTERVAL 7 DAY, 4800000, 'Đang điều trị'),
('KH0002', 'BN0005', 'TK0004', CURDATE() - INTERVAL 3 DAY, 300000, 'Hoàn thành');

INSERT INTO GiaiDoanDieuTri (MaGiaiDoan, MaKeHoach, ThuTu, TenGiaiDoan, ThoiGianDuKien, TrangThai) VALUES
('GD0001', 'KH0001', 1, 'Điều trị tủy răng 36', CURDATE() - INTERVAL 6 DAY, 'Hoàn thành'),
('GD0002', 'KH0001', 2, 'Bọc răng sứ 36', CURDATE() + INTERVAL 7 DAY, 'Đang thực hiện'),
('GD0003', 'KH0001', 3, 'Cạo vôi răng', CURDATE() + INTERVAL 14 DAY, 'Chưa bắt đầu'),
('GD0004', 'KH0002', 1, 'Cạo vôi và đánh bóng', CURDATE() - INTERVAL 3 DAY, 'Hoàn thành');

INSERT INTO GiaiDoan_DichVu (MaGiaiDoan, MaDichVu) VALUES
('GD0001', 'DV0008'),
('GD0002', 'DV0010'),
('GD0003', 'DV0004'),
('GD0004', 'DV0004');

INSERT INTO DichVuThucHien (MaDVTH, MaDichVu, MaBacSi, MaGiaiDoan, MaLanKham, ViTriRang, KetQua, ThoiGianThucHien) VALUES
('DVTH0001', 'DV0002', 'TK0004', NULL, 'LK0001', 36, 'Thấu quang lớn sát buồng tủy răng 36, chưa thấy tổn thương quanh chóp',
 TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '09:15:00')),
('DVTH0002', 'DV0008', 'TK0004', 'GD0001', NULL, 36, 'Lấy tủy, sửa soạn và trám bít 3 ống tủy',
 TIMESTAMP(CURDATE() - INTERVAL 6 DAY, '10:00:00')),
('DVTH0003', 'DV0010', 'TK0004', 'GD0002', NULL, 36, 'Mài cùi, lấy dấu, gắn răng tạm; hẹn gắn sứ sau 7 ngày',
 TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '14:00:00')),
('DVTH0004', 'DV0004', 'TK0004', 'GD0004', NULL, NULL, 'Cạo vôi và đánh bóng hai hàm',
 TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '14:30:00'));
