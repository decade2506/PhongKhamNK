# Rà soát app so với báo cáo (UML_QuanLyPhongKhamNhaKhoa_ĐHKH.docx)

Đối chiếu các nguồn sau:
- Toàn bộ phần chữ của docx.
- Các ảnh sơ đồ trong `word/media`.
- File nguồn StarUML (`D:\College\Design_UML_Stuff\*.mdj`).
- Code app: SecurityConfig, controller, service, entity, template, `V1__schema.sql`.

Chưa dò từng bước của 12 sơ đồ hoạt động và 8 sơ đồ tuần tự. Mới xem các sơ đồ liên quan đến lịch hẹn: 2.2.2, 2.2.3, 3.1.1, 3.1.2.

---

## 1. Chức năng hiện có của app

### Vai trò và quyền truy cập
| Vai trò | Truy cập |
|---|---|
| Khách (không đăng nhập) | Trang đăng nhập; trang đặt lịch trực tuyến `/dat-lich` |
| Quản trị viên | Tài khoản; **lịch làm việc (xem, tạo ca, xóa ca)** |
| Nhân viên phòng khám | Bệnh nhân, lịch hẹn, lịch làm việc (xem, tạo ca, xóa ca), xem hồ sơ khám và kế hoạch, ghi nhận dịch vụ đã thực hiện, dịch vụ, hóa đơn, kho |
| Bác sĩ | Khám bệnh, kế hoạch điều trị, ghi nhận dịch vụ; **xem** bệnh nhân, lịch hẹn và lịch làm việc |

### Chức năng theo module
| Module | URL | Chức năng | UC trong docx |
|---|---|---|---|
| Đăng nhập | `/login` | Đăng nhập; phân biệt sai mật khẩu và tài khoản bị khóa; mật khẩu BCrypt | UC01 |
| Trang chủ | `/` | Dashboard riêng cho từng vai trò. Admin: thống kê tài khoản và ca làm việc hôm nay. Bác sĩ: ca hôm nay và bệnh nhân hôm nay | Không có |
| Bệnh nhân | `/benh-nhan` | Tra cứu theo mã, tên, SĐT, CCCD; thêm (trùng SĐT thì gợi ý chuyển sang cập nhật); cập nhật; hồ sơ gồm thông tin, lịch hẹn, lịch sử khám, dịch vụ chẩn đoán, tiến trình lọc theo khoảng ngày, kế hoạch, hóa đơn | UC02–UC07 |
| Lịch hẹn | `/lich-hen` | Tra cứu theo từ khóa, bác sĩ, trạng thái, khoảng ngày; tạo lịch (chọn bệnh nhân có hồ sơ hoặc nhập họ tên và SĐT); hiển thị khung giờ 30 phút còn trống theo ca làm việc; cập nhật; xác nhận hoặc hủy, có hộp thoại xác nhận | UC08, UC10–UC13 |
| Đặt lịch trực tuyến | `/dat-lich` | Bệnh nhân gửi yêu cầu (họ tên, SĐT, ngày giờ, bác sĩ nếu có, lý do); trạng thái Chờ xác nhận | UC09 |
| Lịch làm việc | `/lich-lam-viec` | Xem lịch theo tuần; tạo nhiều ca cùng lúc; xóa ca | **Không có UC** |
| Khám bệnh | `/kham` | Danh sách lịch hẹn đã xác nhận hôm nay; tìm bệnh nhân đến khám trực tiếp; tạo lần khám; ghi kết quả, chẩn đoán, tình trạng từng răng (FDI); ghi nhận dịch vụ chẩn đoán | UC14, UC15, UC17 |
| Kế hoạch điều trị | `/ke-hoach` | Tra cứu theo bệnh nhân, bác sĩ, trạng thái; lập kế hoạch có nhiều giai đoạn, chỉ chọn dịch vụ đang hoạt động, tự tính chi phí dự kiến; cập nhật trạng thái giai đoạn; ghi nhận dịch vụ theo giai đoạn; tự hoàn thành kế hoạch khi mọi giai đoạn hoàn thành | UC16–UC19 |
| Dịch vụ | `/dich-vu` | Danh sách, thêm, sửa (kiểm tra trùng tên), ngưng hoặc kích hoạt, có hộp thoại xác nhận | UC20–UC22 |
| Hóa đơn | `/hoa-don` | Danh sách bệnh nhân đang có dịch vụ chưa lập hóa đơn; lập hóa đơn từ các dịch vụ đã chọn; tra cứu và đối chiếu (tổng tiền, đã trả, còn lại); ghi nhận thanh toán nhiều đợt; hủy kèm lý do khi chưa có thanh toán | UC23–UC28 |
| Kho | `/kho` | Tồn kho (tìm kiếm, lọc theo loại và mức tồn, cảnh báo); thêm và sửa vật tư; nhập kho theo lô có HSD; xuất kho (điều trị, thanh lý, khác); theo dõi HSD (sắp hết hạn, đã hết hạn, cần thanh lý) | UC29–UC34 |
| Tài khoản | `/tai-khoan` | Danh sách, tạo, sửa, gán vai trò, nhập chuyên môn cho bác sĩ, khóa hoặc kích hoạt, có hộp thoại xác nhận | UC35–UC37 |

Schema CSDL (`V1__schema.sql`) **khớp mục 3.5** đến từng bảng, cột, kiểu dữ liệu và ràng buộc CHECK.

---

## 2. Các điểm mâu thuẫn với docx

Nguồn gốc của từng điểm:
- **Thêm**: app tự thêm, docx không có.
- **Thiếu**: app làm thiếu hoặc lỏng hơn docx.
- **Docx**: docx tự lệch với chính nó, không liên quan app.

### 2.1. Lịch làm việc
| # | Mâu thuẫn | Nguồn |
|---|---|---|
| L1 | App có trang tạo và xóa ca làm việc. Docx không có UC nào; UC12 chỉ ghi "bác sĩ đã có lịch làm việc **được thiết lập sẵn**" và mục 3.2.2.3 ghi "được thiết lập sẵn trong hệ thống" | Thêm |
| L2 | Quản trị viên vào được lịch làm việc: sidebar mục "Chung", thẻ ca hôm nay trên dashboard, nút "Tạo ca". Theo docx (2.1.1, 1.3.7, UC35–UC37), admin chỉ quản lý tài khoản | Thêm |
| L3 | Bác sĩ xem được trang lịch làm việc. Docx không nhắc tới | Thêm |
| L4 | Sơ đồ lớp tổng quát 3.2.1.1 và sơ đồ lớp module người dùng 3.2.1.7 có `LichLamViec`, nhưng sơ đồ lớp module lịch hẹn 3.2.1.3 thì không (chỉ có `BacSi.layLichLamViec()`) | Docx |

### 2.2. Quyền của bác sĩ
| # | Mâu thuẫn | Nguồn |
|---|---|---|
| Q1 | Bác sĩ xem được danh sách và hồ sơ bệnh nhân. Trong docx, tác nhân của UC04–UC07 chỉ là Nhân viên. Tuy vậy UC14 có bước "hệ thống hiển thị thông tin cơ bản và tiền sử bệnh của bệnh nhân" cho bác sĩ | Thêm |
| Q2 | Bác sĩ xem được danh sách lịch hẹn, mặc định là lịch của mình. Trong docx, tác nhân của UC13 chỉ là Nhân viên | Thêm |

### 2.3. Luồng nghiệp vụ
| # | Mâu thuẫn | Nguồn |
|---|---|---|
| N1 | Sơ đồ trạng thái giai đoạn 2.3.3 chỉ đi một chiều: Chưa bắt đầu → Đang thực hiện → Hoàn thành. App cho đổi sang **bất kỳ** trạng thái nào, kể cả lùi lại hoặc nhảy thẳng sang Hoàn thành | Thiếu |
| N2 | Ghi nhận dịch vụ vào giai đoạn Chưa bắt đầu thì app tự chuyển giai đoạn sang Đang thực hiện. Sơ đồ 2.3.3 chỉ có transition "Cập nhật" | Thêm |
| N3 | Mục 1.4.3 yêu cầu bước xác nhận cho thao tác **xuất kho**. App submit thẳng, không có hộp thoại (các thao tác khác trong danh sách đều đã có) | Thiếu |
| N4 | Mục 1.4.4 yêu cầu hiển thị trạng thái đang xử lý cho thao tác nặng. App chưa có spinner hay trạng thái chờ nào | Thiếu |
| N5 | UC09: app chỉ cho chọn giờ trong giờ mở cửa (8:00–12:00, 13:30–17:30) và đặt trước tối đa 60 ngày. Docx không nhắc | Thêm |
| N6 | UC10: yêu cầu chưa có bác sĩ thì không xác nhận được (phải cập nhật bác sĩ trước); khi xác nhận, app tự gắn hồ sơ nếu SĐT đã có. Docx không nhắc | Thêm |
| N7 | UC18: app chỉ cho **bác sĩ phụ trách kế hoạch** đổi trạng thái giai đoạn. Docx ghi "Bác sĩ" chung | Thêm |

### 2.4. Không phải mâu thuẫn
- Lớp `BacSi` và `HoSoDieuTri` không có bảng riêng. Mục 3.5 đã ghi rõ là gộp vào `TaiKhoan` và vào `BenhNhan.NgayTaoHoSo`; app làm theo CSDL.
- `BacSi.layLichLamViec()` được hiểu là lấy lịch của chính bác sĩ, nên giữ nguyên.
- Sơ đồ trạng thái lịch hẹn (2.3.1) và vật tư (2.3.4) khớp với app.

---

## 3. Hướng sửa

### 3.1. Lịch làm việc (L1–L4): chọn một trong ba hướng

**Hướng A: thêm UC "Thiết lập lịch làm việc bác sĩ" cho Nhân viên**
- App:
  - Bỏ quyền QUAN_TRI ở `/lich-lam-viec/**`.
  - Bỏ link lịch làm việc trong sidebar và dashboard admin.
  - Sửa test tương ứng.
- Docx (chữ):
  - Thêm UC38 vào 1.3.3, 2.1.1 và 2.1.3.
  - 3.2.2.3: thêm `taoCa()`, `xoaCa()`.
  - UC12: sửa tiền điều kiện.
- Sơ đồ:
  - 2.1.2.3: thêm use case nối với Nhân viên.
  - 3.2.1.3: thêm `LichLamViec`, không bắt buộc.

**Hướng B: giữ docx nguyên văn, ca làm việc "thiết lập sẵn"**
- App:
  - Bỏ trang tạo và xóa ca. Có thể giữ trang xem tuần ở dạng chỉ đọc vì phục vụ UC12.
  - Bỏ link của admin.
  - Seed ca làm việc phủ dài hơn, ví dụ 1 năm.
- Docx: không sửa.
- Rủi ro: khi bảo vệ có thể bị hỏi "ai thiết lập lịch làm việc?".

**Hướng C (đề xuất): gộp vào lịch hẹn, bỏ khái niệm ca làm việc**
- Quy tắc mới:
  - Khung giờ trống = giờ làm việc chung của phòng khám − lịch hẹn chưa hủy của bác sĩ.
  - UC12 đổi thành "Kiểm tra trùng lịch hẹn của bác sĩ".
- App:
  - `kiemTraKhungGio` dùng giờ mở cửa của phòng khám (đã có sẵn `KHUNG_GIO_TRUC_TUYEN`).
  - Xóa entity, controller, template và repository `LichLamViec`.
  - Sửa dashboard.
  - Thêm migration xóa bảng.
  - Cập nhật test.
- Docx (chữ), những chỗ có cụm "lịch làm việc":
  - Mô tả bài toán; 1.3.3; 1.4.6.
  - UC08, UC11, UC12 (đổi tên, bỏ tiền điều kiện "thiết lập sẵn").
  - Xóa 3.2.2.3, dòng `LichLamViec` trong bảng 3.5.2, mục 3.5.3.2, rồi đánh lại số.
  - Kết luận: thêm hướng phát triển "quản lý lịch làm việc và ngày nghỉ của bác sĩ".
  - Mô tả lớp `BacSi`: giữ nguyên.
- Sơ đồ cần sửa (đã kiểm từng ảnh):

| Mục | Ảnh | Sửa | File nguồn |
|---|---|---|---|
| 2.1.2.3 UC lịch hẹn | image4 | Đổi tên UC "Kiểm tra lịch làm việc của bác sĩ" | `UC_tong_the.mdj` (diagram `Quan_Ly_Lich_Hen`) |
| 2.2.3 HĐ cập nhật lịch hẹn | image11 | Bước "Hiển thị các khung giờ còn trống theo lịch làm việc của bác sĩ" | `HoatDong_UC09-UC31.mdj` |
| 3.1.2 TT cập nhật lịch hẹn | image28 | Message 12 "truy vấn lịch làm việc và lịch hẹn của bác sĩ" | **Chưa tìm thấy file nguồn** |
| 3.2.1.1 Lớp tổng quát | image35 | Xóa `LichLamViec` và quan hệ với `BacSi` | `ClassDiagrams_Mẫu (1).mdj` (diagram `TongThe`) |
| 3.2.1.7 Lớp người dùng | image41 | Xóa `LichLamViec` và quan hệ với `BacSi` | `ClassDiagrams_Mẫu (1).mdj` |
| 3.5.1 Sơ đồ CSDL | image44 | Xóa bảng `LichLamViec` | `ERD (2).mdj` |

- Không cần sửa: UC tổng quát 2.1.2.1, HĐ 2.2.2, TT 3.1.1, sơ đồ lớp 3.2.1.3, các sơ đồ trạng thái.

### 3.2. Quyền của bác sĩ (Q1, Q2)
- **(a) Sửa app:**
  - Bỏ menu Bệnh nhân và Lịch hẹn của bác sĩ.
  - Bác sĩ chỉ xem thông tin bệnh nhân qua màn khám và kế hoạch.
- **(b) Sửa docx:**
  - Thêm "Bác sĩ" vào tác nhân của UC04, UC05 (và UC06, UC07 nếu muốn) và UC13.
  - Sơ đồ 2.1.2.2 và 2.1.2.3: thêm đường nối từ Bác sĩ.

Đề xuất chọn (b), vì bác sĩ cần xem tiền sử bệnh và lịch hẹn của mình để làm việc.

### 3.3. Luồng nghiệp vụ
| # | Hướng sửa |
|---|---|
| N1 | **Sửa app:** chỉ cho chuyển sang trạng thái kế tiếp; dropdown chỉ hiện trạng thái kế tiếp |
| N2 | Chọn một trong hai: **sửa app** (bỏ tự chuyển trạng thái), hoặc **sửa sơ đồ** 2.3.3 (đổi nhãn transition đầu thành "Cập nhật / Ghi nhận dịch vụ", file nguồn `State.mdj` hoặc `State_V2.mdj`) |
| N3 | **Sửa app:** thêm `data-confirm` vào form trong `kho/xuat.html` |
| N4 | **Sửa app:** trong `static/js/app.js`, khi submit form thì khóa nút và hiện spinner "Đang xử lý…" |
| N5 | Chọn một: giữ app và thêm 1 câu vào bước kiểm tra của UC09; hoặc bỏ giới hạn trong app |
| N6 | Giữ app (không có bác sĩ thì không kiểm tra trùng lịch được, mà docx lại yêu cầu kiểm tra) và thêm 1–2 câu vào luồng UC10 |
| N7 | Chọn một: giữ app và thêm vào tiền điều kiện UC18; hoặc bỏ giới hạn trong app |

---

## 4. Việc cần nhóm quyết định
1. Lịch làm việc: hướng **A / B / C**.
2. Quyền bác sĩ: **(a) / (b)**.
3. N2, N5, N7: sửa app hay sửa docx.
4. File nguồn của sơ đồ tuần tự 3.1.2: không có trong `D:\College\Design_UML_Stuff`.
5. Xác nhận `ClassDiagrams_Mẫu (1).mdj` là bản chính. Đây là bản duy nhất có đủ 7 diagram module khớp với docx.
