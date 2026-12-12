# Rà soát app so với báo cáo (UML_QuanLyPhongKhamNhaKhoa_ĐHKH.docx)

Lần rà soát này dùng bản docx nhóm đã cập nhật (có UC38). Đã đối chiếu:
- Toàn bộ phần chữ: mô tả bài toán, chương 1, 38 UC, mô tả 18 lớp, 16 bảng CSDL.
- Cả 44 ảnh trong docx: 7 sơ đồ use case, 12 sơ đồ hoạt động, 6 sơ đồ trạng thái, 8 sơ đồ tuần tự, 7 sơ đồ lớp, sơ đồ thành phần, sơ đồ triển khai và ERD.
- Code app: SecurityConfig, service, controller, template, `app.js`, `V1__schema.sql`.

---

## 1. Những điểm lần trước đã khớp

| Mục cũ | Hiện trạng |
|---|---|
| L1–L4 lịch làm việc | Docx đã có UC38 cho Nhân viên, và sơ đồ 2.1.2.3, 3.2.1.3, 3.2.1.7 đã có `LichLamViec`. App chỉ cho nhân viên vào |
| Q1–Q2 quyền bác sĩ | UC04–UC07 và UC13 có tác nhân Bác sĩ, sơ đồ 2.1.2.2 và 2.1.2.3 đã nối với Bác sĩ |
| N1 trạng thái giai đoạn | UC18 và sơ đồ 2.2.7 ghi "chỉ chuyển sang trạng thái kế tiếp"; app chặn ở cả giao diện lẫn backend |
| N2 tự chuyển giai đoạn | UC17, sơ đồ 2.2.6, 2.3.3 và 3.1.4 đều có bước "Chưa bắt đầu → Đang thực hiện" khi ghi nhận dịch vụ |
| N3 xác nhận xuất kho | App có hộp thoại xác nhận ghi rõ vật tư và số lượng |
| N4 trạng thái đang xử lý | `app.js` khóa nút và hiện "Đang xử lý…" cho mọi form, kể cả form lọc |
| N5 giờ đặt trực tuyến | UC09 đã ghi giờ 8:00–12:00, 13:30–17:30 và tối đa 60 ngày |
| N6 xác nhận lịch hẹn | UC10 và sơ đồ 2.2.2 có nhánh "Chưa có bác sĩ" và bước tự gắn hồ sơ theo SĐT |
| N7 bác sĩ phụ trách | Tiền điều kiện UC18 đã ghi "bác sĩ là người phụ trách kế hoạch" |

Cũng đã khớp:
- 7 sơ đồ use case, sơ đồ thành phần và sơ đồ triển khai.
- Các sơ đồ trạng thái hóa đơn, giai đoạn, vật tư, tài khoản và dịch vụ.
- Schema khớp mục 3.5 ở 15/16 bảng; bảng còn lại xem A3.

---

## 2. Những chỗ còn lệch

Ký hiệu nguồn:
- **App lỏng**: docx yêu cầu, app làm thiếu hoặc lỏng hơn.
- **Docx thiếu**: app có, docx chưa ghi.
- **Docx tự lệch**: lỗi nằm trong docx, không liên quan app.

### A. App lỏng hơn docx (nên sửa app)

| # | Lệch | Căn cứ trong docx | Hướng sửa app |
|---|---|---|---|
| A1 | Lịch hẹn **đã có lần khám** vẫn bấm được "Cập nhật" và "Hủy lịch hẹn". Sau khi hủy, lần khám trỏ tới một lịch hẹn "Đã hủy" | Sơ đồ trạng thái 2.3.1: "Đã xác nhận" đi tới trạng thái kết thúc (đã khám xong) | `LichHenService.capNhat` và `huy` chặn khi `lanKhamRepo.existsByLichHen_MaLichHen(ma)`. `lichhen/chi-tiet.html` ẩn hai nút và ghi "Lịch hẹn đã được khám". Thêm test |
| A2 | Trang chi tiết hồ sơ điều trị (`/ke-hoach/{ma}`) chỉ có kế hoạch, giai đoạn và dịch vụ. **Không có kết quả khám và chẩn đoán**; phải bấm sang hồ sơ bệnh nhân mới thấy | UC19 bước 4: "hiển thị kết quả khám, chẩn đoán, kế hoạch điều trị, trạng thái các giai đoạn và các dịch vụ đã thực hiện". `HoSoDieuTri.layChiTiet()` cũng ghi như vậy | `kehoach/chi-tiet.html` thêm thẻ "Kết quả khám và chẩn đoán": các lần khám của bệnh nhân (ngày, bác sĩ, kết quả, chẩn đoán, link `/kham/{ma}`). `KeHoachController` nạp `lanKhamRepo.cuaBenhNhan` |
| A3 | `LichLamViec.MaLLV` trong app là `INT AUTO_INCREMENT` | 3.2.2.3 ghi `maLLV: String`; 3.5.3.2 và ERD 3.5.1 ghi `VARCHAR(10)`, giống mọi bảng khác | **Sửa app (đề xuất):** migration V6 đổi cột sang `VARCHAR(10)`, mã dạng `LLV0001`; thêm `LoaiMa.LICH_LAM_VIEC` vào `MaSinhService`; đổi kiểu id ở entity, repository, `LichLamViecService.xoa`, controller, template xóa ca và test. **Hoặc sửa docx:** đổi 2 bảng chữ, ERD và sơ đồ lớp 3.2.1.3, 3.2.1.7. Hướng này phải sửa 3 sơ đồ nên tốn hơn |

### B. Docx mô tả nhưng app không làm

| # | Lệch | Hướng sửa |
|---|---|---|
| B1 | UC17, sơ đồ hoạt động 2.2.6 và tuần tự 3.1.4 đều ghi "nhập kết quả (mô tả hoặc **ảnh phim X-quang**)". App chỉ có ô chữ, không tải ảnh lên được | **Sửa docx (đề xuất):** đổi thành "nhập kết quả (ví dụ: mô tả phim X-quang)" ở UC17 và 2 sơ đồ. Cột `KetQua TEXT` và `ketQua: String` vốn đã là văn bản. **Hoặc sửa app:** thêm upload ảnh và lưu đường dẫn vào `KetQua`, tốn nhiều công hơn (lưu file, hiển thị, bảo vệ quyền xem) |

### C. App có quy tắc mà docx chưa ghi (giữ app; muốn thì thêm 1 câu vào docx)

Đây là các ràng buộc kiểm tra hợp lệ, không trái docx. Khi bảo vệ có thể bị hỏi "quy tắc này ở đâu trong báo cáo". Thêm hay không là tùy nhóm.

| # | Quy tắc trong app | Chỗ có thể thêm câu |
|---|---|---|
| C1 | Khung giờ phải nằm trong ca làm việc và ở tương lai; không xác nhận được lịch hẹn đã qua giờ | UC10 bước kiểm tra; UC08/UC11 đã ngầm có qua UC12 |
| C2 | Chỉ bác sĩ khám mới sửa được kết quả của lần khám đó | Tiền điều kiện UC15 |
| C3 | Kế hoạch: mỗi giai đoạn phải có ít nhất một dịch vụ; thời gian dự kiến không trước hôm nay | UC16 bước kiểm tra |
| C4 | Ghi nhận dịch vụ theo kế hoạch: chỉ chọn dịch vụ dự kiến của giai đoạn; giai đoạn đã Hoàn thành thì không ghi thêm | UC17 |
| C5 | Nhập kho: ngày nhập không sau hôm nay, hạn sử dụng phải sau ngày nhập, không nhập lô đã hết hạn | UC31 (xem thêm D2) |
| C6 | Xuất kho: lô đã hết hạn chỉ được xuất với lý do "Thanh lý"; tồn khả dụng = tồn kho − phần còn lại của các lô hết hạn; lý do "Khác" bắt buộc ghi chú | UC32 bước 5 |
| C7 | Tạo ca: tối đa 92 ngày mỗi lần | UC38 bước 4 |
| C8 | Tài khoản: mật khẩu tối thiểu 6 ký tự; bác sĩ bắt buộc có chuyên môn; không tự khóa mình và không tự đổi vai trò của mình | UC35, UC37 |
| C9 | Cập nhật vật tư cũng kiểm tra trùng tên (docx chỉ ghi khi thêm) | UC30 bước 5 |
| C10 | Trang chủ (dashboard) riêng cho từng vai trò, không có UC | Mục 3.6 Thiết kế giao diện (đang trống) |

### D. Docx tự lệch hoặc còn trống (không liên quan app)

| # | Vấn đề | Hướng sửa |
|---|---|---|
| D1 | Trang bìa ghi "Huế, 10/2022", nhưng năm học là 2026–2027 | Sửa ngày |
| D2 | UC31 và sơ đồ 2.2.12, 3.1.8: hệ thống không có bước kiểm tra, cũng không có nhánh "không hợp lệ" (bước kiểm tra nằm bên làn Nhân viên). App có kiểm tra (C5) | Thêm vào UC31: "Hệ thống kiểm tra tính hợp lệ; nếu không hợp lệ thì thông báo lỗi". Sơ đồ có thể giữ |
| D3 | 1.5 "Trình bày kế hoạch thực hiện", 3.6 "Thiết kế giao diện", Kết luận: mới có tiêu đề hoặc câu mẫu | Viết nội dung. 3.6 có thể dùng ảnh trong `docs/CHUP_MAN_HINH.md` |
| D4 | Mục lục: 3.5 và 3.6 chưa có số trang, số trang của các mục khác đã cũ | Cập nhật mục lục (References → Update Table) |

### E. Trong code

| # | Vấn đề | Hướng sửa |
|---|---|---|
| E1 | Javadoc `LichLamViecService` vẫn ghi "Báo cáo không có use case riêng… thiết lập sẵn" | Đổi thành "UC38: nhân viên thiết lập ca làm việc của bác sĩ" |

### Không phải lệch
- Tên phương thức trong sơ đồ tuần tự khác tên trong code (ví dụ `layKhungGioTrong()` so với `LichHenService.layKhungGio`). Sơ đồ ở mức thiết kế, chức năng tương đương.
- Nút bấm trong app ghi rõ hơn chữ "Lưu" của docx ("Thêm bệnh nhân", "Lưu lịch hẹn", "Lưu kế hoạch"…).
- `BacSi` và `HoSoDieuTri` không có bảng riêng; mục 3.5 đã ghi là gộp vào `TaiKhoan` và `BenhNhan.NgayTaoHoSo`.

---

## 3. Thứ tự đề xuất
1. **Đã sửa trong app:** A2 (thẻ "Kết quả khám và chẩn đoán" ở `/ke-hoach/{ma}`), A3 (migration V6, mã ca dạng `LLV0001`), E1.
2. A1: nhóm chọn bỏ qua, vì không hiện trong ảnh chụp.
3. Sửa docx: B1, D1, D2, D4; viết D3.
4. C1–C10: tùy nhóm.
