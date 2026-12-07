# Buổi 2 – Thiết kế hệ thống Microservice

Mọi project dùng chung cấu trúc package:

```
org.example.<service>
├── controllers            tầng tiếp nhận request (REST API)
├── exceptions             custom exception + GlobalExceptionHandler
└── models
    ├── constants          enum
    ├── entities           ánh xạ bảng database
    ├── dto
    │   ├── requests       dữ liệu client gửi lên
    │   ├── responses      dữ liệu trả về client
    │   └── wrappers       ApiResponse, ApiResponseError
    ├── mappers            MapStruct chuyển Entity <-> DTO
    ├── repositories       truy xuất dữ liệu (JpaRepository)
    └── services
        └── impl           logic nghiệp vụ
```

---

## Bài 1 – Chuẩn hóa cấu trúc thư mục & Quy tắc đặt tên

Thư mục: `bai01-order-service` · Database: `order_service_db` · Port: 8080

- Đủ các tầng: `controllers`, `models/services`, `models/repositories`, `models/entities`, `models/dto`, `exceptions`.
- Đặt tên đúng chuẩn: entity `Order`, repository `OrderRepository`, service `OrderService` (+ `OrderServiceImpl`), controller `OrderController`.
- Controller chỉ nhận request và trả response; logic nằm ở service; truy xuất dữ liệu nằm ở repository → không lẫn lộn nghiệp vụ và truy cập dữ liệu.

```
GET http://localhost:8080/api/v1/orders/health-check
→ 200  Order Service is Up
```

Các API bổ sung: `GET /api/v1/orders`, `GET /api/v1/orders/{id}`, `POST /api/v1/orders`.

---

## Bài 2 – Thiết kế DTO và Response chuẩn hóa

Thư mục: `bai02-product-dto` · Database: `product_dto_db` · Port: 8080

- `ProductEntity`: `id, name, sku, importPrice, sellPrice, stockQuantity` (+ `updatedAt`).
- `ProductResponseDTO`: chỉ `id, name, sellPrice`.
- `ProductMapper` (MapStruct) map Entity → DTO, controller chỉ trả về DTO.

Tại sao không trả Entity trực tiếp:
- Lộ dữ liệu nội bộ (giá nhập, mã kho, tồn kho, ngày cập nhật).
- API bị phụ thuộc cấu trúc bảng: đổi cột là vỡ client.
- Dễ lỗi vòng lặp JSON / lazy loading với quan hệ JPA.

Test:

```
POST http://localhost:8080/api/v1/products
{
  "name": "iPhone 15",
  "sku": "IP15-128",
  "importPrice": 18000000,
  "sellPrice": 22990000,
  "stockQuantity": 50
}

GET http://localhost:8080/api/v1/products/1
→ { "id": 1, "name": "iPhone 15", "sellPrice": 22990000.0 }
```

JSON trả về không có `sku`, `importPrice`, `stockQuantity`.

---

## Bài 3 – Thiết kế Database riêng biệt (Physical Isolation)

Thư mục: `bai03-database-per-service`

| Service | Port | Database | Bảng | Connection pool |
|---|---|---|---|---|
| user-service | 8081 | `user_db` | `users` | `UserServicePool` |
| inventory-service | 8082 | `inventory_db` | `products` | `InventoryServicePool` |

Chạy script tạo bảng + dữ liệu mẫu:

```bash
psql -U postgres -f bai03-database-per-service/create-tables.sql
```

API:

```
GET http://localhost:8081/api/v1/users
GET http://localhost:8082/api/v1/products
```

### Chứng minh không dùng chung kết nối

Mỗi service có endpoint `GET /api/v1/db-info` trả về thông tin connection thực tế:

```
GET http://localhost:8081/api/v1/db-info
{ "poolName": "UserServicePool", "jdbcUrl": "jdbc:postgresql://localhost:5432/user_db",
  "currentDatabase": "user_db", "backendPid": 12345 }

GET http://localhost:8082/api/v1/db-info
{ "poolName": "InventoryServicePool", "jdbcUrl": "jdbc:postgresql://localhost:5432/inventory_db",
  "currentDatabase": "inventory_db", "backendPid": 12401 }
```

- Hai service là hai process (JVM) khác nhau, mỗi bên có connection pool HikariCP riêng (`poolName` khác nhau).
- `current_database()` do PostgreSQL trả về khác nhau → mỗi kết nối gắn vào một database riêng.
- `backendPid` (process phía PostgreSQL phục vụ kết nối) khác nhau.
- Kiểm tra thêm bằng SQL: `SELECT datname, application_name, pid FROM pg_stat_activity WHERE datname IN ('user_db','inventory_db');`
- Thử nghiệm: tắt inventory-service (hoặc `ALTER DATABASE inventory_db ALLOW_CONNECTIONS false;`) → `GET :8081/api/v1/users` vẫn hoạt động bình thường.

---

## Bài 4 – Chuẩn hóa API Error Response (Custom Exception)

Thư mục: `bai04-api-error-response` · Database: `order_error_db` · Port: 8080

- `ApiResponseError`: `timestamp, status, error, message`.
- `ResourceNotFoundException`: ném khi không tìm thấy order.
- `GlobalExceptionHandler` dùng `@RestControllerAdvice` bắt `ResourceNotFoundException` (404), `MethodArgumentNotValidException` (400), `Exception` (500).

Test:

```
GET http://localhost:8080/api/v1/orders/999
→ 404
{
  "timestamp": "2026-12-07T21:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Order với ID 999 không tồn tại trên hệ thống!"
}
```
