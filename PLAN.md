# Kế hoạch xây dựng — Phần mềm Quản lý Phòng khám Nha khoa

Nguồn yêu cầu: `UML_QuanLyPhongKhamNhaKhoa_ĐHKH.docx` (37 use case, 16 bảng ở mục 3.5).

## Stack đã chốt
- Java 25 (`<java.version>25</java.version>`, chạy được trên JDK 27 đã cài) + **Spring Boot 4.2** (dùng Maven Wrapper `mvnw`, không cần cài Maven)
- Spring Web, Thymeleaf, Spring Data JPA, Spring Security (BCrypt), Validation
- **MySQL 8** chạy bằng Docker (`docker-compose.yml`), `utf8mb4`
- **Flyway** quản lý schema: SQL viết tay theo mục 3.5, giữ nguyên các `CHECK`. Hibernate chỉ `ddl-auto=validate`
- Bootstrap 5 + Bootstrap Icons (WebJars), `fetch` + JSON cho vài chỗ cần cập nhật một phần trang (khung giờ trống, tìm bệnh nhân)
- Package: `com.nhom8.nhakhoa`, chia theo tầng: `entity`, `repository`, `service`, `controller`, `dto`, `config`

## Quy ước chung
- Mã dạng `VARCHAR(10)` có tiền tố: `TK0001`, `BN0001`, `LH0001`, `LK0001`, `KH0001`, `GD0001`, `DV0001`, `DVTH0001`, `HD0001`, `TT0001`, `VT0001`, `PK0001`. Có một `MaSinhService` để sinh mã kế tiếp.
- Trạng thái lưu tiếng Việt trong DB (khớp `CHECK`), trong Java là `enum` + `AttributeConverter`.
- Không xóa cứng lịch hẹn và hóa đơn: chỉ đổi trạng thái sang "Đã hủy".
- Thao tác quan trọng (hủy lịch, ngưng dịch vụ, hủy hóa đơn, xuất kho, khóa tài khoản) luôn có modal xác nhận và flash message kết quả.
- Mỗi giai đoạn bên dưới kết thúc bằng: chạy được, `./mvnw test` xanh, 1 commit.

---

## Giai đoạn 0 — Khởi tạo project
- [x] Tạo project Maven (Group `com.nhom8`, Artifact `nhakhoa`) + Maven Wrapper
- [x] `.gitignore` (target/, .idea/, .settings/, .classpath, .project, *.log)
- [x] `docker-compose.yml`: MySQL 8.4, DB `nhakhoa`, charset `utf8mb4_unicode_ci`
- [x] `application.properties` kết nối DB (ghi đè được bằng biến môi trường `DB_*`), Flyway bật
- [x] Cập nhật `README.md`: cách chạy (`docker compose up -d`, `./mvnw spring-boot:run`). Tài khoản mẫu bổ sung ở giai đoạn 1
- [x] Chuyển file .docx vào `docs/`

**Xong khi:** `./mvnw spring-boot:run` khởi động được, kết nối được MySQL.

## Giai đoạn 1 — CSDL + Entity
- [x] `V1__schema.sql`: 16 bảng đúng mục 3.5 (PK, FK, UNIQUE, CHECK, kể cả CHECK "chỉ một trong MaGiaiDoan/MaLanKham" của `DichVuThucHien` và CHECK của `PhieuKho`)
- [x] `V2__seed.sql`: 1 admin, 3 nhân viên (1 bị khóa), 3 bác sĩ, lịch làm việc 30 ngày, 13 dịch vụ (1 ngưng), 10 vật tư + phiếu kho, 8 bệnh nhân
- [x] Entity JPA + quan hệ (`TinhTrangRang`, `ChiTietHoaDon` dùng `@EmbeddedId`; `GiaiDoan_DichVu` là `@ManyToMany`; `PhieuNhapKho`/`PhieuXuatKho` kế thừa `PhieuKho`)
- [x] Phương thức nghiệp vụ theo sơ đồ lớp đặt trong entity (`HoaDon.ghiNhanThanhToan`, `VatTuYTe.giamTonKho`, `KeHoachDieuTri.layTienDo`...)
- [x] Enum trạng thái + converter
- [x] Repository + `MaSinhService` sinh mã `BN0001`, `HD0001`...
- [x] Test: entity khớp schema (`validate`), unit test nghiệp vụ, test CHECK và dữ liệu mẫu trên MySQL

## Giai đoạn 2 — Bảo mật + khung giao diện (UC01)
- [x] `SecurityConfig`: form login, BCrypt, 3 vai trò `QUAN_TRI`, `NHAN_VIEN`, `BAC_SI`
- [x] `UserDetailsService` đọc `TaiKhoan`; tài khoản "Bị khóa" thì không đăng nhập được, có thông báo riêng
- [x] Mở công khai: `/login`, `/dat-lich/**`, `/webjars/**`, `/css/**`, `/js/**`, `/img/**`
- [x] Phân quyền URL theo module (bảng ở cuối file)
- [x] `layout.html`: sidebar theo vai trò (thành offcanvas trên điện thoại), topbar có tên người dùng + đăng xuất, vùng flash message, modal xác nhận dùng chung (`data-confirm`)
- [x] Fragment dùng chung: badge trạng thái, phân trang, trạng thái trống, lỗi validation; helper `@ui` (màu badge, định dạng tiền)
- [x] Trang `/login` + trang chủ theo vai trò (lối tắt nhanh), trang lỗi 403/404/500
- [x] Bootstrap 5.3 + Bootstrap Icons qua WebJars (chạy được khi không có mạng)

## Giai đoạn 3 — Người dùng & phân quyền (UC35–37)
- [x] Danh sách tài khoản (tìm kiếm, lọc vai trò/trạng thái, phân trang), tạo mới, cập nhật (kiểm tra trùng tên đăng nhập, mật khẩu ≥ 6 ký tự, để trống = giữ nguyên)
- [x] Gán vai trò; trường "Chuyên môn" chỉ hiện và bắt buộc khi là bác sĩ; không tự đổi vai trò của mình
- [x] Khóa / kích hoạt có hộp thoại xác nhận (không cho tự khóa chính mình)
- [x] Lịch làm việc bác sĩ: bảng theo tuần (lọc bác sĩ, chuyển tuần), tạo ca hàng loạt theo khoảng ngày + các thứ (bỏ qua ngày trùng ca), xóa ca (chặn nếu đã có lịch hẹn chưa hủy). Bác sĩ chỉ xem, mặc định thấy lịch của mình

## Giai đoạn 4 — Bệnh nhân (UC02–04)
- [x] Thêm bệnh nhân; nếu trùng số điện thoại thì báo và đưa sang trang cập nhật (UC02 extend bởi UC03). Trùng CCCD cũng bị chặn
- [x] Cập nhật bệnh nhân (SĐT/CCCD không được trùng với bệnh nhân khác)
- [x] Tra cứu theo mã / họ tên / SĐT / CCCD, có phân trang, tìm không phân biệt dấu (collation `utf8mb4_unicode_ci`)
- [x] Trang hồ sơ bệnh nhân: thẻ thông tin + tiền sử bệnh nổi bật, các tab Lịch sử khám | Kế hoạch điều trị | Lịch hẹn | Hóa đơn. Tab "Dịch vụ chẩn đoán" và "Tiến trình" (UC06–07) thêm ở giai đoạn 7
- [x] Bác sĩ chỉ xem; nút thêm/sửa ẩn với bác sĩ và URL bị chặn 403

## Giai đoạn 5 — Lịch hẹn (UC08–13)
- [x] `LichHenService.layKhungGio(bacSi, ngay)`: chia ca làm việc thành khung 30 phút, đánh dấu khung đã có hẹn (lịch chưa hủy) hoặc đã qua (UC12)
- [x] Tạo lịch hẹn (UC08): tìm và chọn bệnh nhân, hoặc nhập tên + SĐT (tự gắn hồ sơ nếu SĐT đã có); chọn bác sĩ + ngày, khung giờ trống nạp bằng `fetch` (JSON) thay cho HTMX; lưu ở trạng thái "Chờ xác nhận"
- [x] Trang công khai `/dat-lich` (UC09): tối ưu cho điện thoại, kiểm tra định dạng SĐT, giờ trong giờ mở cửa, đặt trước tối đa 60 ngày; chỉ hiện tên + chuyên môn bác sĩ
- [x] Xác nhận / hủy (UC10): khi xác nhận kiểm tra lại ca làm việc và trùng lịch, bắt buộc đã có bác sĩ, tự gắn hồ sơ theo SĐT; lịch đã hủy giữ lại và giải phóng khung giờ
- [x] Cập nhật lịch hẹn (UC11), chặn khi đã hủy; chỉ kiểm tra lại khung giờ khi đổi bác sĩ hoặc thời gian
- [x] Tra cứu (UC13): lọc theo bệnh nhân/người hẹn, bác sĩ, trạng thái, khoảng ngày; lối tắt "Hôm nay", "Chờ xác nhận" (có số đếm). Bác sĩ mặc định thấy lịch của mình
- [x] Trang chi tiết lịch hẹn; nút "Tạo hồ sơ bệnh nhân" điền sẵn tên + SĐT cho người chưa có hồ sơ
- [x] `V3__seed_lich_hen.sql`: 8 lịch hẹn mẫu (đã xác nhận, chờ xác nhận, trực tuyến chưa chọn bác sĩ, đã hủy, đã qua)
- [x] Test: trùng khung giờ, lịch hủy không tính là trùng, ngoài ca / đã qua bị từ chối, xác nhận yêu cầu trực tuyến, phân quyền

## Giai đoạn 6 — Dịch vụ (UC20–22)
- [x] Danh sách (tìm theo tên/mã/mô tả, lọc trạng thái kèm số đếm), thêm, cập nhật thông tin và giá. Trùng tên kiểm tra không phân biệt hoa thường và dấu (giống ràng buộc UNIQUE của cột)
- [x] Giá là số nguyên đồng; khi đổi giá có thông báo "giá mới chỉ áp dụng cho hóa đơn lập sau" (chi tiết hóa đơn lưu đơn giá lúc lập)
- [x] Ngưng / kích hoạt có hộp thoại xác nhận; `DichVuService.dangHoatDong()` chỉ trả dịch vụ đang hoạt động để giai đoạn 7 dùng khi lập kế hoạch điều trị
- [x] Trang cập nhật hiển thị trạng thái và số lần dịch vụ đã được thực hiện

## Giai đoạn 7 — Khám & điều trị (UC14–19, rồi hoàn thiện UC05–07)
- [x] Danh sách "bệnh nhân hôm nay" (lịch đã xác nhận trong ngày, đánh dấu đã khám) + tìm bệnh nhân đến trực tiếp + lần khám gần đây. Nhân viên xem được của mọi bác sĩ
- [x] Ghi nhận lần khám (UC14): từ lịch hẹn hôm nay (đã xác nhận, đã có hồ sơ, chưa khám) hoặc khám trực tiếp; hiển thị tiền sử bệnh nổi bật
- [x] Kết quả và chẩn đoán (UC15): sơ đồ răng 32 răng FDI, bấm từng răng chọn tình trạng (9 loại, có màu) + ghi chú; chỉ bác sĩ khám được sửa
- [x] Dịch vụ chẩn đoán trong lần khám (phần UC17): chọn dịch vụ đang hoạt động, nhiều răng thì mỗi răng một bản ghi, nhập kết quả; bác sĩ hoặc nhân viên (phải chọn bác sĩ thực hiện)
- [x] Lập kế hoạch điều trị (UC16): nhiều giai đoạn, mỗi giai đoạn chọn dịch vụ đang hoạt động, tự tính chi phí dự kiến
- [x] Ghi nhận dịch vụ đã thực hiện theo giai đoạn của kế hoạch (phần còn lại của UC17)
- [x] Cập nhật trạng thái giai đoạn (UC18) theo sơ đồ trạng thái 2.3.3
- [x] Tra cứu hồ sơ điều trị (UC19)
- [x] Hoàn thiện các tab hồ sơ bệnh nhân: lịch sử khám (UC05), dịch vụ chẩn đoán (UC06), tiến trình dạng timeline (UC07)

## Giai đoạn 8 — Hóa đơn & thanh toán (UC23–28)
- [x] Lập hóa đơn (UC23): chọn các DVTH chưa lập hóa đơn của bệnh nhân, giá lấy từ bảng giá tại thời điểm lập
- [x] Ghi nhận thanh toán nhiều đợt (UC27): số tiền ≤ còn nợ, thời gian = giờ hệ thống, tự cập nhật trạng thái hóa đơn
- [x] Hủy hóa đơn (UC24): chỉ khi chưa có thanh toán
- [x] Tra cứu, đối chiếu (UC25); xem đã trả / còn nợ (UC26, UC28) trên chi tiết hóa đơn và danh sách
- [x] Unit test: tính còn nợ, chặn trả vượt, chặn hủy khi đã có thanh toán, chuyển trạng thái hóa đơn

## Giai đoạn 9 — Kho vật tư (UC29–34)
- [x] Thêm / cập nhật vật tư (kiểm tra trùng)
- [x] Phiếu nhập (UC31): mỗi phiếu nhập là một lô, có hạn sử dụng; cộng tồn
- [x] Phiếu xuất (UC32): bắt buộc lý do, không xuất vượt tồn khả dụng; trừ tồn
- [x] Tồn kho (UC33): lọc theo loại, highlight dưới mức tối thiểu
- [x] Hạn sử dụng (UC34): sắp hết hạn / đã hết hạn / cần thanh lý
- [x] Badge cảnh báo kho trên dashboard
- [x] Unit test: cập nhật tồn khi nhập/xuất, chặn xuất vượt

## Giai đoạn 10 — Hoàn thiện
- [x] Dashboard theo vai trò (lịch hôm nay, yêu cầu chờ xác nhận, hóa đơn còn nợ, cảnh báo kho)
- [x] Rà validation cho mọi form (thêm thông báo tiếng Việt khi nhập sai kiểu dữ liệu, siết quy tắc lập kế hoạch)
- [ ] Kiểm tra responsive, nhất là `/dat-lich` trên điện thoại — đã rà markup/CSS và chỉnh cho màn hình < 576px, **cần xem lại trên trình duyệt/điện thoại thật**
- [ ] Chụp màn hình các trang để đưa vào mục **3.6 Thiết kế giao diện** — danh sách 44 màn hình kèm URL, tài khoản và trạng thái cần dựng: [`docs/CHUP_MAN_HINH.md`](docs/CHUP_MAN_HINH.md)
- [x] Đối chiếu lại 37 use case, đánh dấu cái nào đã làm (bảng bên dưới)

## Đối chiếu 37 use case
Tất cả 37 use case đã có giao diện và được kiểm thử tự động (`./mvnw test`).

| UC | Tên | Màn hình | Kiểm thử |
|---|---|---|---|
| UC01 | Đăng nhập | `/login` | `BaoMatTest` |
| UC02 | Thêm bệnh nhân | `/benh-nhan/them` | `BenhNhanServiceTest`, `BenhNhanControllerTest` |
| UC03 | Cập nhật bệnh nhân | `/benh-nhan/{ma}/sua` | `BenhNhanServiceTest`, `BenhNhanControllerTest` |
| UC04 | Tra cứu bệnh nhân | `/benh-nhan` | `BenhNhanServiceTest`, `BenhNhanControllerTest` |
| UC05 | Xem lịch sử khám và điều trị | `/benh-nhan/{ma}` tab Lịch sử khám, Kế hoạch | `KeHoachControllerTest` |
| UC06 | Tra cứu dịch vụ chẩn đoán đã thực hiện | `/benh-nhan/{ma}` tab Dịch vụ chẩn đoán | `KeHoachControllerTest` |
| UC07 | Xem tiến trình điều trị theo thời gian | `/benh-nhan/{ma}` tab Tiến trình (lọc theo ngày) | `KeHoachControllerTest` |
| UC08 | Tạo lịch hẹn | `/lich-hen/tao` | `LichHenServiceTest`, `LichHenControllerTest` |
| UC09 | Gửi yêu cầu đặt lịch trực tuyến | `/dat-lich` (công khai) | `LichHenServiceTest`, `LichHenControllerTest` |
| UC10 | Xác nhận hoặc hủy lịch hẹn | `/lich-hen/{ma}` | `LichHenServiceTest`, `LichHenControllerTest` |
| UC11 | Cập nhật lịch hẹn | `/lich-hen/{ma}/sua` | `LichHenServiceTest`, `LichHenControllerTest` |
| UC12 | Kiểm tra lịch làm việc của bác sĩ | `/lich-lam-viec`, khung giờ ở `/lich-hen/tao` | `LichLamViecServiceTest`, `LichHenServiceTest` |
| UC13 | Tra cứu lịch hẹn | `/lich-hen` | `LichHenServiceTest`, `LichHenControllerTest` |
| UC14 | Ghi nhận thông tin khám bệnh | `/kham`, `/kham/moi` | `KhamServiceTest`, `KhamControllerTest` |
| UC15 | Ghi nhận kết quả khám và chẩn đoán | `/kham/{ma}` (sơ đồ răng FDI) | `KhamServiceTest`, `KhamControllerTest` |
| UC16 | Lập kế hoạch điều trị | `/ke-hoach/moi` | `KeHoachServiceTest`, `KeHoachControllerTest`, `DieuTriTest` |
| UC17 | Ghi nhận dịch vụ đã thực hiện | `/kham/{ma}` (chẩn đoán), `/ke-hoach/{ma}` (theo giai đoạn) | `KhamServiceTest`, `KeHoachServiceTest` |
| UC18 | Cập nhật trạng thái giai đoạn | `/ke-hoach/{ma}` | `KeHoachServiceTest`, `KeHoachControllerTest`, `DieuTriTest` |
| UC19 | Tra cứu hồ sơ điều trị | `/ke-hoach` | `KeHoachServiceTest`, `KeHoachControllerTest` |
| UC20 | Thêm dịch vụ | `/dich-vu/them` | `DichVuServiceTest`, `DichVuControllerTest` |
| UC21 | Cập nhật dịch vụ | `/dich-vu/{ma}/sua` | `DichVuServiceTest`, `DichVuControllerTest` |
| UC22 | Ngưng hoặc kích hoạt dịch vụ | `/dich-vu`, `/dich-vu/{ma}/sua` | `DichVuServiceTest`, `DichVuControllerTest` |
| UC23 | Lập hóa đơn | `/hoa-don/lap` | `HoaDonServiceTest`, `HoaDonControllerTest` |
| UC24 | Hủy hóa đơn | `/hoa-don/{ma}` | `HoaDonTest`, `HoaDonServiceTest`, `HoaDonControllerTest` |
| UC25 | Tra cứu và đối chiếu hóa đơn | `/hoa-don` | `HoaDonServiceTest`, `HoaDonControllerTest` |
| UC26 | Theo dõi số tiền còn phải thanh toán | `/hoa-don`, `/hoa-don/{ma}` | `HoaDonTest`, `HoaDonServiceTest` |
| UC27 | Ghi nhận thanh toán | `/hoa-don/{ma}` | `HoaDonTest`, `HoaDonServiceTest`, `HoaDonControllerTest` |
| UC28 | Theo dõi số tiền đã thanh toán | `/hoa-don/{ma}` (lịch sử thanh toán) | `HoaDonServiceTest`, `HoaDonControllerTest` |
| UC29 | Thêm vật tư y tế | `/kho/vat-tu/them` | `KhoServiceTest`, `KhoControllerTest` |
| UC30 | Cập nhật vật tư y tế | `/kho/vat-tu/{ma}/sua` | `KhoServiceTest`, `KhoControllerTest` |
| UC31 | Ghi nhận nhập kho | `/kho/nhap` | `KhoVatTuTest`, `KhoServiceTest`, `KhoControllerTest` |
| UC32 | Ghi nhận xuất kho | `/kho/xuat` | `KhoVatTuTest`, `KhoServiceTest`, `KhoPhanBoLoTest`, `KhoControllerTest` |
| UC33 | Theo dõi tồn kho | `/kho` | `KhoServiceTest`, `KhoControllerTest` |
| UC34 | Theo dõi hạn sử dụng vật tư | `/kho/han-su-dung` | `KhoPhanBoLoTest`, `KhoServiceTest`, `KhoControllerTest` |
| UC35 | Quản lý tài khoản người dùng | `/tai-khoan` | `TaiKhoanServiceTest`, `QuanTriControllerTest` |
| UC36 | Gán vai trò cho người dùng | `/tai-khoan/them`, `/tai-khoan/{ma}/sua` | `TaiKhoanServiceTest`, `QuanTriControllerTest` |
| UC37 | Khóa hoặc kích hoạt tài khoản | `/tai-khoan` | `TaiKhoanServiceTest`, `QuanTriControllerTest`, `BaoMatTest` |

Ngoài use case: trang chủ theo vai trò (`TongQuanServiceTest`, `TrangChuControllerTest`), phân quyền theo URL (`BaoMatTest` và các test controller).

---

## Phân quyền theo URL
| Đường dẫn | Quản trị viên | Nhân viên | Bác sĩ |
|---|:-:|:-:|:-:|
| `/tai-khoan/**` | ✓ | | |
| `/lich-lam-viec/**` | ✓ | ✓ | xem |
| `/benh-nhan/**` | | ✓ | xem |
| `/lich-hen/**` | | ✓ | xem |
| `/kham/**`, `/ke-hoach/**` | | xem, ghi DVTH | ✓ |
| `/dich-vu/**`, `/hoa-don/**`, `/kho/**` | | ✓ | |
| `/dat-lich/**` | công khai | | |

## Câu hỏi còn mở (sẽ tự giả định nếu chưa có câu trả lời)
1. **Độ dài một khung giờ hẹn:** giả định 30 phút.
2. **Ai nhập lịch làm việc bác sĩ:** giả định admin và nhân viên (giai đoạn 3).
3. ~~Yêu cầu đặt lịch trực tuyến từ người chưa có hồ sơ~~: đã có trong schema (`LichHen.MaBenhNhan` cho phép NULL, có `HoTenLienHe`, `SoDienThoaiLienHe`). Khi bệnh nhân đến, nhân viên tạo hồ sơ và gắn vào.
4. **Có commit file .docx vào repo không:** giả định có, để trong `docs/`.
