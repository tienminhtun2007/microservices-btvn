# Bài tập về nhà – Phát triển Hệ thống Microservices với Spring Boot

Công nghệ: Java 21, Spring Boot 4.2.0, Gradle, Spring Data JPA, PostgreSQL, Lombok, MapStruct, Bean Validation.

## Chuẩn bị

1. Cài PostgreSQL (user `postgres`, password `123456`, port `5432`). Nếu máy bạn dùng mật khẩu khác thì sửa trong `src/main/resources/application.yaml` của từng project.
2. Tạo các database:

```bash
psql -U postgres -f sql/create-databases.sql
```

3. Mở IntelliJ IDEA → **File → Open** → chọn thư mục gốc `microservices-btvn` → **Open as Project** → chờ Gradle sync xong. IntelliJ sẽ nhận toàn bộ service của mọi session trong một cửa sổ.
4. Muốn chạy service nào thì mở class `*Application` của service đó và bấm nút ▶. Có thể chạy nhiều service cùng lúc (mỗi service một port).

## Cấu trúc

Đây là một Gradle multi-module project: một repo, một lần mở trong IntelliJ, nhưng mỗi service vẫn là một ứng dụng Spring Boot độc lập (đúng tinh thần microservices).

```
microservices-btvn
├── build.gradle          khai báo version Spring Boot dùng chung
├── settings.gradle       danh sách các module (include ...)
├── gradlew, gradle/      Gradle wrapper dùng chung
├── sql/                  script tạo database
├── session02/            BTVN buổi 2
└── session03/            BTVN buổi 3
```

Thêm bài của session mới: tạo thư mục service trong `sessionXX/`, copy `build.gradle` + `src/` từ một service có sẵn, rồi thêm một dòng `include 'sessionXX:ten-service'` vào `settings.gradle` và bấm **Reload Gradle Project**.

## Danh sách bài tập

### Buổi 2 – Thiết kế hệ thống Microservice

| Bài | Nội dung | Thư mục | Port |
|---|---|---|---|
| 1 | Chuẩn hóa cấu trúc thư mục & quy tắc đặt tên | `session02/bai01-order-service` | 8080 |
| 2 | Thiết kế DTO và Response chuẩn hóa | `session02/bai02-product-dto` | 8080 |
| 3 | Database riêng biệt (Physical Isolation) | `session02/bai03-database-per-service` | 8081, 8082 |
| 4 | Chuẩn hóa API Error Response | `session02/bai04-api-error-response` | 8080 |

Chi tiết: [session02/README.md](session02/README.md)

### Buổi 3 – Hệ thống kiến thức Session 01, 02

| Bài | Nội dung | Thư mục / Tài liệu |
|---|---|---|
| 1 | Thiết kế kiến trúc phân rã | [session03/docs/bai01-thiet-ke-phan-ra.md](session03/docs/bai01-thiet-ke-phan-ra.md) |
| 2 | Customer Service & chuẩn hóa API Error | `session03/customer-service` (port 8081) |
| 3 | Product Service & Bean Validation | `session03/product-service` (port 8082) |
| 4 | Order Service & tư duy liên kết Microservices | `session03/order-service` (port 8083), [giải thích](session03/docs/bai04-order-service.md) |
| 5 | Kiểm thử tính độc lập (Fault Tolerance) | [session03/docs/bai05-fault-tolerance-test.md](session03/docs/bai05-fault-tolerance-test.md) |
| 6 | Chống lỗi dây chuyền khi gọi inter-service | [session03/docs/bai06-chong-loi-day-chuyen.md](session03/docs/bai06-chong-loi-day-chuyen.md) |

Chi tiết: [session03/README.md](session03/README.md)
