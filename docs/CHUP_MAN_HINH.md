# Danh sách màn hình cho mục 3.6 Thiết kế giao diện

## Chuẩn bị

### 1. Đưa CSDL về dữ liệu mẫu
```
docker compose down -v      # xóa volume, mất toàn bộ dữ liệu đã thêm/sửa
docker compose up -d        # MySQL mới, đợi container "healthy" (docker ps)
./mvnw spring-boot:run      # Flyway nạp lại schema và dữ liệu mẫu
```
- Dữ liệu mẫu tính ngày theo **lúc chạy lần đầu sau khi reset**. Ví dụ: lịch hẹn rơi vào các ngày làm việc sắp tới, lần khám cách 3 và 7 ngày trước, ca làm việc của bác sĩ phủ 30 ngày.
- Vì vậy, nên reset ngay trước buổi chụp để ngày tháng trên ảnh khớp với nhau.
- Nếu lỡ thao tác làm đổi dữ liệu (xem mục 5), chỉ cần reset lại.

### 2. Trình duyệt
- Ảnh desktop:
  - Cửa sổ rộng khoảng 1440px, zoom 90–100%. Dùng cùng một cỡ cửa sổ cho mọi ảnh.
  - Chụp vùng cửa sổ bằng `Win + Shift + S` → chế độ *Window* (hoặc *Rectangular* nếu chỉ muốn lấy phần trang, bỏ thanh địa chỉ).
- Ảnh điện thoại:
  - DevTools (`F12`) → *Toggle device toolbar* (`Ctrl + Shift + M`) → chọn **iPhone 12 Pro** (390px).
  - Để chụp đúng khung máy: menu ⋮ của DevTools → *Run command* (`Ctrl + Shift + P`) → gõ `Capture screenshot`.
- Tắt các tiện ích trình duyệt có hiện biểu tượng hoặc thanh công cụ đè lên trang.

### 3. Tài khoản
- Mật khẩu mọi tài khoản: `123456`.
  | Vai trò | Tài khoản |
  |---|---|
  | Quản trị viên | `admin` |
  | Nhân viên phòng khám | `nhanvien1` (`nhanvien3` đang bị khóa) |
  | Bác sĩ | `bacsi1` (Lê Minh Tâm), `bacsi2` |
- Mỗi trình duyệt chỉ giữ một phiên đăng nhập. Muốn dùng hai vai trò cùng lúc thì mở **một cửa sổ thường và một cửa sổ ẩn danh** (`Ctrl + Shift + N`). Ví dụ: cửa sổ thường đăng nhập `nhanvien1`, cửa sổ ẩn danh đăng nhập `bacsi1`.
- Cần vai trò thứ ba thì đăng xuất ở một trong hai cửa sổ rồi đăng nhập lại.
- Lịch làm việc chỉ nhân viên mở được. `admin` và `bacsi1` vào `/lich-lam-viec` sẽ gặp trang báo không có quyền.

### 4. Tạo lịch hẹn hôm nay cho các ảnh ★
Trang chủ bác sĩ, trang chủ nhân viên và màn hình khám chỉ có "bệnh nhân hôm nay" khi có lịch hẹn **đã xác nhận trong ngày**. Trước khi chụp các ảnh đánh dấu ★, làm theo các bước sau:
1. Đăng nhập `nhanvien1` → **Tạo lịch hẹn**.
2. Chọn bệnh nhân `BN0001`, bác sĩ Lê Minh Tâm, ngày **hôm nay**, rồi chọn một khung giờ còn trống → Lưu.
3. Mở lịch hẹn vừa tạo → **Xác nhận** → bấm "Xác nhận" trong hộp thoại.

Lưu ý:
- Khung giờ đã qua không chọn được. Bác sĩ hết ca lúc 17:30, nên phải làm bước này **trước khoảng 17:00**.
- Chủ nhật bác sĩ không có ca, nên không tạo được lịch hôm nay. Hãy chụp vào ngày khác.

### 5. Thứ tự chụp
Hầu hết các ảnh chỉ là xem, không làm đổi dữ liệu. Một số ảnh có thao tác cần lưu ý:

| Ảnh | Thao tác | Cách làm để dữ liệu không đổi |
|---|---|---|
| 15, 38b, 44 | Mở hộp thoại xác nhận (hủy lịch hẹn, xuất kho, khóa tài khoản) | Chụp xong bấm **"Quay lại"**, không bấm nút đồng ý |
| 23 | Form lập kế hoạch | Chụp xong rời trang, không bấm Lưu |
| 24 | Form ghi nhận dịch vụ, dropdown trạng thái giai đoạn | Chụp xong không bấm "Hoàn thành" hay "Cập nhật" |
| 14 | Gửi yêu cầu đặt lịch trực tuyến | **Có thêm một lịch hẹn mới.** Chụp ảnh 19 (tra cứu lịch hẹn) trước ảnh 14 nếu muốn danh sách giống dữ liệu mẫu |
| 31 | Lập hóa đơn | Chỉ chụp trang chọn dịch vụ. Nếu bấm lập hóa đơn (để chụp hộp thoại hủy hóa đơn) thì làm việc này **sau** ảnh 30 và 34 |

Thêm hai lưu ý:
- Khi bấm Lưu hay Xác nhận, nút chuyển sang "Đang xử lý…" trong lúc chờ. Hãy chụp **trước khi bấm**, hoặc đợi trang mới tải xong.
- Đề xuất chụp theo thứ tự: chưa đăng nhập (1, 13) → `admin` (4, 42, 43, 44) → `nhanvien1` (các ảnh xem trước, rồi 19 → 14 → 15) → tạo lịch hẹn hôm nay (mục 4) → ảnh ★ của `nhanvien1` và `bacsi1` → `bacsi1` (22–24) → hóa đơn (30 → 34 → 31).

## Danh sách
Cột "Gợi ý chú thích" có thể dùng thẳng làm tên hình trong báo cáo.

### Chung
| # | Tài khoản | URL | Trạng thái cần chụp | Gợi ý chú thích |
|---|---|---|---|---|
| 1 | (chưa đăng nhập) | `/login` | Thử nhập sai mật khẩu một lần để thấy thông báo lỗi | Màn hình đăng nhập (UC01) |
| 2 | `nhanvien1` ★ | `/` | | Trang chủ của nhân viên phòng khám |
| 3 | `bacsi1` ★ | `/` | | Trang chủ của bác sĩ |
| 4 | `admin` | `/` | | Trang chủ của quản trị viên |
| 5 | `bacsi1` | `/hoa-don` | Trang báo không có quyền | Thông báo không có quyền truy cập |

### Bệnh nhân (UC02 – UC07)
| # | Tài khoản | URL | Trạng thái cần chụp | Gợi ý chú thích |
|---|---|---|---|---|
| 6 | `nhanvien1` | `/benh-nhan` | | Danh sách và tra cứu bệnh nhân (UC04) |
| 7 | `nhanvien1` | `/benh-nhan/them` | Bấm Lưu khi để trống để thấy lỗi kiểm tra dữ liệu | Thêm bệnh nhân (UC02) |
| 8 | `nhanvien1` | `/benh-nhan/BN0002/sua` | | Cập nhật bệnh nhân (UC03) |
| 9 | `nhanvien1` | `/benh-nhan/BN0002` | Tab "Lịch sử khám" | Hồ sơ bệnh nhân – lịch sử khám và điều trị (UC05) |
| 10 | `nhanvien1` | `/benh-nhan/BN0002#tab-chan-doan` | | Dịch vụ chẩn đoán đã thực hiện (UC06) |
| 11 | `nhanvien1` | `/benh-nhan/BN0002#tab-tien-trinh` | | Tiến trình điều trị theo thời gian (UC07) |

### Lịch hẹn và lịch làm việc (UC08 – UC13, UC38)
| # | Tài khoản | URL | Trạng thái cần chụp | Gợi ý chú thích |
|---|---|---|---|---|
| 12 | `nhanvien1` | `/lich-hen/tao` | Chọn bác sĩ và ngày để hiện lưới khung giờ trống/bận | Tạo lịch hẹn theo khung giờ trống (UC08) |
| 13 | (chưa đăng nhập) | `/dat-lich` | Ảnh desktop và ảnh điện thoại | Đặt lịch hẹn trực tuyến (UC09) |
| 14 | (chưa đăng nhập) | `/dat-lich/thanh-cong` | Gửi một yêu cầu đặt lịch để tới trang này | Gửi yêu cầu đặt lịch thành công |
| 15 | `nhanvien1` | `/lich-hen/LH0004` | Yêu cầu trực tuyến đang chờ xác nhận; bấm "Hủy lịch hẹn" để hiện hộp thoại xác nhận | Xác nhận hoặc hủy lịch hẹn (UC10) |
| 16 | `nhanvien1` | `/lich-hen/LH0001/sua` | | Cập nhật lịch hẹn (UC11) |
| 17 | `nhanvien1` | `/lich-lam-viec` | | Lịch làm việc của bác sĩ theo tuần (UC12, UC38) |
| 18 | `nhanvien1` | `/lich-lam-viec/tao` | | Thiết lập lịch làm việc bác sĩ – tạo ca hàng loạt (UC38) |
| 19 | `nhanvien1` | `/lich-hen` | Lọc trạng thái "Chờ xác nhận" | Tra cứu lịch hẹn (UC13) |

### Khám và điều trị (UC14 – UC19)
| # | Tài khoản | URL | Trạng thái cần chụp | Gợi ý chú thích |
|---|---|---|---|---|
| 20 | `bacsi1` ★ | `/kham` | | Danh sách bệnh nhân khám hôm nay |
| 21 | `bacsi1` ★ | Bấm "Khám" ở lịch hẹn hôm nay | | Ghi nhận thông tin khám bệnh (UC14) |
| 22 | `bacsi1` | `/kham/LK0001` | Bấm vào một răng để mở hộp chọn tình trạng | Kết quả khám, chẩn đoán và sơ đồ răng (UC15) |
| 23 | `bacsi1` | `/ke-hoach/moi?benhNhan=BN0002` | Thêm 2 giai đoạn, tick vài dịch vụ để hiện chi phí dự kiến | Lập kế hoạch điều trị (UC16) |
| 24 | `bacsi1` | `/ke-hoach/KH0001` | Mở form "Ghi nhận dịch vụ" ở giai đoạn 2; dropdown trạng thái của mỗi giai đoạn chỉ có trạng thái kế tiếp | Ghi nhận dịch vụ đã thực hiện (UC17) và cập nhật trạng thái giai đoạn (UC18) |
| 25 | `nhanvien1` | `/ke-hoach` | | Tra cứu hồ sơ điều trị (UC19) |

### Dịch vụ (UC20 – UC22)
| # | Tài khoản | URL | Trạng thái cần chụp | Gợi ý chú thích |
|---|---|---|---|---|
| 26 | `nhanvien1` | `/dich-vu` | | Danh sách dịch vụ và bảng giá |
| 27 | `nhanvien1` | `/dich-vu/them` | | Thêm dịch vụ (UC20) |
| 28 | `nhanvien1` | `/dich-vu/DV0005/sua` | | Cập nhật dịch vụ (UC21) |
| 29 | `nhanvien1` | `/dich-vu/DV0013/sua` | Dịch vụ đang ngưng, có nút kích hoạt | Ngưng hoặc kích hoạt dịch vụ (UC22) |

### Hóa đơn và thanh toán (UC23 – UC28)
| # | Tài khoản | URL | Trạng thái cần chụp | Gợi ý chú thích |
|---|---|---|---|---|
| 30 | `nhanvien1` | `/hoa-don/lap` | | Chọn bệnh nhân cần lập hóa đơn |
| 31 | `nhanvien1` | `/hoa-don/lap?benhNhan=BN0002` | | Lập hóa đơn từ dịch vụ đã thực hiện (UC23) |
| 32 | `nhanvien1` | `/hoa-don/HD0002` | Nhập số tiền ở ô "Ghi nhận thanh toán" | Chi tiết hóa đơn, ghi nhận thanh toán, theo dõi đã trả/còn nợ (UC26 – UC28) |
| 33 | `nhanvien1` | `/hoa-don/HD0003` | Hóa đơn đã hủy, có lý do hủy | Hóa đơn đã hủy (UC24) |
| 34 | `nhanvien1` | `/hoa-don` | | Tra cứu và đối chiếu hóa đơn (UC25) |

Muốn chụp hộp thoại hủy hóa đơn: lập một hóa đơn mới cho BN0002 (ảnh 31) rồi bấm "Hủy hóa đơn".

### Kho vật tư (UC29 – UC34)
| # | Tài khoản | URL | Trạng thái cần chụp | Gợi ý chú thích |
|---|---|---|---|---|
| 35 | `nhanvien1` | `/kho/vat-tu/them` | | Thêm vật tư y tế (UC29) |
| 36 | `nhanvien1` | `/kho/vat-tu/VT0001/sua` | | Cập nhật vật tư y tế (UC30) |
| 37 | `nhanvien1` | `/kho/nhap?vatTu=VT0002` | | Ghi nhận nhập kho (UC31) |
| 38 | `nhanvien1` | `/kho/xuat?vatTu=VT0002` | Nhập số lượng 2, lý do "Dùng cho điều trị" | Ghi nhận xuất kho (UC32) |
| 38b | `nhanvien1` | `/kho/xuat?vatTu=VT0002` | Như ảnh 38, bấm "Xác nhận xuất kho" để hiện hộp thoại ghi rõ vật tư và số lượng; chụp xong bấm "Quay lại" | Xác nhận trước khi xuất kho |
| 38c | `nhanvien1` | `/kho/xuat?vatTu=VT0009` | Nhập số lượng 1, lý do "Dùng cho điều trị", bấm "Xác nhận xuất kho" rồi "Xuất kho" trong hộp thoại để thấy lỗi tồn khả dụng không đủ (lô đã hết hạn) | Không cho xuất vượt tồn kho khả dụng (UC32) |
| 39 | `nhanvien1` | `/kho` | | Theo dõi tồn kho (UC33) |
| 40 | `nhanvien1` | `/kho/vat-tu/VT0003` | | Chi tiết vật tư: các lô và lịch sử nhập xuất |
| 41 | `nhanvien1` | `/kho/han-su-dung?loc=CAN_THANH_LY` | Có thể chụp thêm bộ lọc "Sắp hết hạn" | Theo dõi hạn sử dụng vật tư (UC34) |

### Tài khoản (UC35 – UC37)
| # | Tài khoản | URL | Trạng thái cần chụp | Gợi ý chú thích |
|---|---|---|---|---|
| 42 | `admin` | `/tai-khoan` | | Quản lý tài khoản người dùng (UC35) |
| 43 | `admin` | `/tai-khoan/them` | Chọn vai trò Bác sĩ và nhập chuyên môn | Tạo tài khoản và gán vai trò (UC35, UC36) |
| 44 | `admin` | `/tai-khoan` | Bấm "Khóa" ở dòng `nhanvien2` để hiện hộp thoại xác nhận; dòng `nhanvien3` đang bị khóa có nút kích hoạt | Khóa hoặc kích hoạt tài khoản (UC37) |
