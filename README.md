# DoAn_PhongKhamNK

Phần mềm **Quản lý Phòng khám Nha khoa** – đồ án môn Phân tích thiết kế hướng đối tượng, Nhóm 8, CNTT K48, Trường ĐH Khoa học Huế.

- Báo cáo (yêu cầu, use case, sơ đồ, thiết kế CSDL): [`docs/UML_QuanLyPhongKhamNhaKhoa_ĐHKH.docx`](docs/)
- Kế hoạch thực hiện: [`PLAN.md`](PLAN.md) (kèm bảng đối chiếu 37 use case)
- Danh sách màn hình cần chụp cho mục 3.6: [`docs/CHUP_MAN_HINH.md`](docs/CHUP_MAN_HINH.md)

## Công nghệ
Java 25 · Spring Boot 4.2 (Web MVC, Thymeleaf, Data JPA, Security, Validation) · Flyway · MySQL 8.4 (Docker) · Bootstrap 5

## Yêu cầu cài đặt
- JDK 25 trở lên
- Docker Desktop
- Không cần cài Maven: dùng `mvnw` / `mvnw.cmd` có sẵn trong repo

## Chạy dự án
```bash
# 1. Bật MySQL (lần đầu sẽ tải image)
docker compose up -d

# 2. Chạy ứng dụng (Flyway tự tạo bảng và dữ liệu mẫu)
./mvnw spring-boot:run        # Git Bash / macOS / Linux
mvnw.cmd spring-boot:run      # cmd / PowerShell
```
Mở http://localhost:8080

### Tài khoản mẫu (mật khẩu đều là `123456`)
| Tên đăng nhập | Vai trò | Ghi chú |
|---|---|---|
| `admin` | Quản trị viên | |
| `nhanvien1`, `nhanvien2` | Nhân viên phòng khám | |
| `nhanvien3` | Nhân viên phòng khám | Đã bị khóa, dùng để thử đăng nhập bị từ chối |
| `bacsi1`, `bacsi2`, `bacsi3` | Bác sĩ | Có lịch làm việc 30 ngày kể từ lần chạy đầu |

Trong Eclipse: **File → Import → Maven → Existing Maven Projects**, chọn thư mục repo, rồi chạy `NhaKhoaApplication` bằng **Run As → Java Application** (hoặc **Spring Boot App** nếu đã cài Spring Tools).

Dự án dùng **Lombok** (`@Getter`, `@Setter`, `@RequiredArgsConstructor`). Maven tự xử lý khi build, nhưng Eclipse cần cài Lombok thì mới không báo lỗi thiếu getter. Chạy `java -jar lombok.jar`, chọn thư mục Eclipse rồi khởi động lại Eclipse. File `lombok.jar` nằm trong `~/.m2/repository/org/projectlombok/lombok/<phiên bản>/`. IntelliJ có sẵn hỗ trợ Lombok.

## Các lệnh hay dùng
| Việc | Lệnh |
|---|---|
| Chạy test (cần MySQL đang chạy) | `./mvnw test` |
| Tắt MySQL | `docker compose down` |
| Xóa sạch CSDL, về lại dữ liệu mẫu | `docker compose down -v` rồi `docker compose up -d` |
| Vào MySQL bằng dòng lệnh | `docker exec -it nhakhoa-mysql mysql -unhakhoa -pnhakhoa nhakhoa` |

## Thay đổi CSDL
Không sửa file migration đã commit. Muốn đổi schema thì thêm file mới trong `src/main/resources/db/migration`, đặt tên tăng dần: `V3__mo_ta_ngan.sql`, `V4__...`. Người khác pull về, chạy app là CSDL tự cập nhật.

## Ánh xạ sơ đồ lớp → CSDL
Phần lớn lớp trong sơ đồ lớp (mục 3.2) ứng với một bảng cùng tên. Các chỗ khác biệt:
| Sơ đồ lớp | Cách cài đặt |
|---|---|
| `BacSi` | Không có bảng riêng: là `TaiKhoan` có vai trò "Bác sĩ" và cột `ChuyenMon` |
| `HoSoDieuTri` | Không có bảng riêng: ngày tạo lưu ở `BenhNhan.NgayTaoHoSo`, nội dung là các `LanKham` và `KeHoachDieuTri` của bệnh nhân |
| `PhieuNhapKho`, `PhieuXuatKho` | Hai lớp con của `PhieuKho`, lưu chung bảng `PhieuKho`, phân biệt bằng cột `LoaiPhieu` |
| Quan hệ giai đoạn – dịch vụ dự kiến | Bảng trung gian `GiaiDoan_DichVu`, trong Java là `@ManyToMany` |

Các phương thức nghiệp vụ trong sơ đồ lớp (`ghiNhanThanhToan()`, `giamTonKho()`, `layTienDo()`...) được đặt trong entity tương ứng. Các trạng thái lưu trong CSDL bằng chữ tiếng Việt, đúng như ràng buộc CHECK. Trong Java, chúng là enum ở `entity/enums`.

## Cấu trúc mã nguồn
```
src/main/java/com/nhom8/nhakhoa/
├── entity/       lớp thực thể (ánh xạ bảng)
├── repository/   truy cập CSDL
├── service/      xử lý nghiệp vụ
├── controller/   nhận request, trả về trang
├── dto/          dữ liệu form
└── config/       cấu hình (bảo mật...)
src/main/resources/
├── db/migration/ script Flyway
├── templates/    giao diện Thymeleaf
└── static/       CSS, JS, ảnh
```
