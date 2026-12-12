# DoAn_PhongKhamNK

Phần mềm **Quản lý Phòng khám Nha khoa** – đồ án môn Phân tích thiết kế hướng đối tượng, Nhóm 8, CNTT K48, Trường ĐH Khoa học Huế.

- Báo cáo (yêu cầu, use case, sơ đồ, thiết kế CSDL): [`docs/UML_QuanLyPhongKhamNhaKhoa_ĐHKH.docx`](docs/)
- Kế hoạch thực hiện: [`PLAN.md`](PLAN.md)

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

Trong Eclipse: **File → Import → Maven → Existing Maven Projects**, chọn thư mục repo, rồi chạy `NhaKhoaApplication` bằng **Run As → Java Application** (hoặc **Spring Boot App** nếu đã cài Spring Tools).

## Các lệnh hay dùng
| Việc | Lệnh |
|---|---|
| Chạy test (cần MySQL đang chạy) | `./mvnw test` |
| Tắt MySQL | `docker compose down` |
| Xóa sạch CSDL, về lại dữ liệu mẫu | `docker compose down -v` rồi `docker compose up -d` |
| Vào MySQL bằng dòng lệnh | `docker exec -it nhakhoa-mysql mysql -unhakhoa -pnhakhoa nhakhoa` |

## Thay đổi CSDL
Không sửa file migration đã commit. Muốn đổi schema thì thêm file mới trong `src/main/resources/db/migration`, đặt tên tăng dần: `V3__mo_ta_ngan.sql`, `V4__...`. Người khác pull về, chạy app là CSDL tự cập nhật.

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
