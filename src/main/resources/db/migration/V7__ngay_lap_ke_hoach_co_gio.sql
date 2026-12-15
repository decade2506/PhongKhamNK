-- Ngày lập kế hoạch cần kèm giờ: kế hoạch thường lập ngay sau lần khám trong cùng ngày (UC16),
-- nếu chỉ lưu ngày thì tiến trình điều trị xếp kế hoạch lúc 00:00, tức trước cả lần khám.
ALTER TABLE KeHoachDieuTri MODIFY NgayLap DATETIME NOT NULL;

-- Dữ liệu cũ chỉ có ngày: đặt giờ lập là 30 phút sau lần khám muộn nhất cùng ngày của bệnh nhân (nếu có).
UPDATE KeHoachDieuTri kh
JOIN (SELECT kh2.MaKeHoach, MAX(lk.ThoiGianKham) AS LucKham
      FROM KeHoachDieuTri kh2
      JOIN LanKham lk ON lk.MaBenhNhan = kh2.MaBenhNhan AND DATE(lk.ThoiGianKham) = DATE(kh2.NgayLap)
      GROUP BY kh2.MaKeHoach) k ON k.MaKeHoach = kh.MaKeHoach
SET kh.NgayLap = k.LucKham + INTERVAL 30 MINUTE;
