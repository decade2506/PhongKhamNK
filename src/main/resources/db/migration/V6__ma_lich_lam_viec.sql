-- MaLLV dùng khóa VARCHAR(10) có tiền tố như mọi bảng khác (mục 3.5.3.2): 1 -> LLV0001.
-- MODIFY sang VARCHAR bỏ luôn AUTO_INCREMENT; mã mới do MaSinhService sinh.
ALTER TABLE LichLamViec MODIFY MaLLV VARCHAR(10) NOT NULL;

UPDATE LichLamViec
SET MaLLV = CONCAT('LLV', IF(CHAR_LENGTH(MaLLV) >= 4, MaLLV, LPAD(MaLLV, 4, '0')));
