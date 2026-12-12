# Danh sách màn hình cho mục 3.6 Thiết kế giao diện

## Chuẩn bị
1. Đưa CSDL về dữ liệu mẫu: `docker compose down -v` → `docker compose up -d` → `./mvnw spring-boot:run`.
   Dữ liệu mẫu tính ngày theo lúc chạy lần đầu (lịch hẹn ở các ngày làm việc tới, lần khám 3 và 7 ngày trước...), nên mỗi lần reset ảnh vẫn nhất quán.
2. Trình duyệt rộng khoảng 1440px, zoom 90–100%. Ảnh điện thoại: DevTools → Toggle device toolbar → iPhone 12 Pro (390px).
3. Mật khẩu mọi tài khoản: `123456`. Dùng cửa sổ ẩn danh để đăng nhập song song nhiều vai trò.
4. Trang chủ và màn hình khám chỉ có "bệnh nhân hôm nay" khi có lịch hẹn **đã xác nhận trong ngày**. Trước khi chụp các ảnh đánh dấu ★:
   đăng nhập `nhanvien1` → **Tạo lịch hẹn** cho `BN0001`, bác sĩ Lê Minh Tâm, ngày hôm nay, một khung giờ còn trống (nếu hôm nay là Chủ nhật thì bác sĩ không có ca, chọn ngày khác để chụp) → mở lịch hẹn vừa tạo → **Xác nhận**.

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

### Lịch hẹn và lịch làm việc (UC08 – UC13)
| # | Tài khoản | URL | Trạng thái cần chụp | Gợi ý chú thích |
|---|---|---|---|---|
| 12 | `nhanvien1` | `/lich-hen/tao` | Chọn bác sĩ và ngày để hiện lưới khung giờ trống/bận | Tạo lịch hẹn theo khung giờ trống (UC08) |
| 13 | (chưa đăng nhập) | `/dat-lich` | Ảnh desktop và ảnh điện thoại | Đặt lịch hẹn trực tuyến (UC09) |
| 14 | (chưa đăng nhập) | `/dat-lich/thanh-cong` | Gửi một yêu cầu đặt lịch để tới trang này | Gửi yêu cầu đặt lịch thành công |
| 15 | `nhanvien1` | `/lich-hen/LH0004` | Yêu cầu trực tuyến đang chờ xác nhận; bấm "Hủy lịch hẹn" để hiện hộp thoại xác nhận | Xác nhận hoặc hủy lịch hẹn (UC10) |
| 16 | `nhanvien1` | `/lich-hen/LH0001/sua` | | Cập nhật lịch hẹn (UC11) |
| 17 | `nhanvien1` | `/lich-lam-viec` | | Lịch làm việc của bác sĩ theo tuần (UC12) |
| 18 | `admin` | `/lich-lam-viec/tao` | | Tạo ca làm việc hàng loạt |
| 19 | `nhanvien1` | `/lich-hen` | Lọc trạng thái "Chờ xác nhận" | Tra cứu lịch hẹn (UC13) |

### Khám và điều trị (UC14 – UC19)
| # | Tài khoản | URL | Trạng thái cần chụp | Gợi ý chú thích |
|---|---|---|---|---|
| 20 | `bacsi1` ★ | `/kham` | | Danh sách bệnh nhân khám hôm nay |
| 21 | `bacsi1` ★ | Bấm "Khám" ở lịch hẹn hôm nay | | Ghi nhận thông tin khám bệnh (UC14) |
| 22 | `bacsi1` | `/kham/LK0001` | Bấm vào một răng để mở hộp chọn tình trạng | Kết quả khám, chẩn đoán và sơ đồ răng (UC15) |
| 23 | `bacsi1` | `/ke-hoach/moi?benhNhan=BN0002` | Thêm 2 giai đoạn, tick vài dịch vụ để hiện chi phí dự kiến | Lập kế hoạch điều trị (UC16) |
| 24 | `bacsi1` | `/ke-hoach/KH0001` | Mở form "Ghi nhận dịch vụ" ở giai đoạn 2 | Ghi nhận dịch vụ đã thực hiện (UC17) và cập nhật trạng thái giai đoạn (UC18) |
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
| 38 | `nhanvien1` | `/kho/xuat?vatTu=VT0009` | Nhập số lượng 1, lý do "Dùng cho điều trị", bấm xác nhận để thấy lỗi tồn khả dụng không đủ | Ghi nhận xuất kho (UC32) |
| 39 | `nhanvien1` | `/kho` | | Theo dõi tồn kho (UC33) |
| 40 | `nhanvien1` | `/kho/vat-tu/VT0003` | | Chi tiết vật tư: các lô và lịch sử nhập xuất |
| 41 | `nhanvien1` | `/kho/han-su-dung?loc=CAN_THANH_LY` | Có thể chụp thêm bộ lọc "Sắp hết hạn" | Theo dõi hạn sử dụng vật tư (UC34) |

### Tài khoản (UC35 – UC37)
| # | Tài khoản | URL | Trạng thái cần chụp | Gợi ý chú thích |
|---|---|---|---|---|
| 42 | `admin` | `/tai-khoan` | | Quản lý tài khoản người dùng (UC35) |
| 43 | `admin` | `/tai-khoan/them` | Chọn vai trò Bác sĩ và nhập chuyên môn | Tạo tài khoản và gán vai trò (UC35, UC36) |
| 44 | `admin` | `/tai-khoan` | Bấm "Khóa" ở dòng `nhanvien2` để hiện hộp thoại xác nhận; dòng `nhanvien3` đang bị khóa có nút kích hoạt | Khóa hoặc kích hoạt tài khoản (UC37) |
