# Buổi 3 – Hệ thống TMĐT gồm 3 Microservices

| Service | Port | Database | Thực thể |
|---|---|---|---|
| customer-service | 8081 | `customer_db` | `Customer(id, fullName, email, password, address)` |
| product-service | 8082 | `product_db` | `Product(id, name, price, stockQuantity, description)` |
| order-service | 8083 | `order_db` | `Order(id, customerId, productId, quantity, orderDate, totalAmount, status)` |

Ba project Spring Boot hoàn toàn độc lập: không dùng chung database, không import code của nhau, chỉ giao tiếp qua HTTP (order-service gọi product-service bằng `RestTemplate`).

Mọi lỗi đều trả về cùng định dạng `ApiResponseError`:

```json
{
  "timestamp": "2026-12-07T21:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Customer với ID 99 không tồn tại trên hệ thống!"
}
```

## Cách chạy

1. Tạo database: `psql -U postgres -f ../sql/create-databases.sql`
2. Mở thư mục gốc `microservices-btvn` trong IntelliJ (3 service đã nằm sẵn trong project).
3. Chạy 3 class `CustomerServiceApplication`, `ProductServiceApplication`, `OrderServiceApplication`.
4. Import file [docs/postman-collection.json](docs/postman-collection.json) vào Postman để test.

## Bài 2 – Customer Service

| Method | URL | Mô tả |
|---|---|---|
| POST | `/api/v1/customers/register` | Nhận `CustomerRequestDTO`, mã hóa mật khẩu bằng BCrypt, lưu DB, trả `CustomerResponseDTO` (không có password) |
| GET | `/api/v1/customers/{id}` | Trả `CustomerResponseDTO`, không thấy → 404 `ApiResponseError` |
| PUT | `/api/v1/customers/login` | Nhận `{email, password}`, đúng → `CustomerResponseDTO`, sai → 401 `"email or password incorrect"` |
| GET | `/api/v1/customers` | Danh sách khách hàng |
| PUT | `/api/v1/customers/{id}` | Cập nhật |
| DELETE | `/api/v1/customers/{id}` | Xóa |

```
POST http://localhost:8081/api/v1/customers/register
{ "fullName": "Bui Tien Minh", "email": "minh@example.com", "password": "123456", "address": "Ha Noi" }
→ 201 { "id": 1, "fullName": "Bui Tien Minh", "email": "minh@example.com", "address": "Ha Noi" }

GET http://localhost:8081/api/v1/customers/99
→ 404 { "timestamp": "...", "status": 404, "error": "Not Found", "message": "Customer với ID 99 không tồn tại trên hệ thống!" }

PUT http://localhost:8081/api/v1/customers/login
{ "email": "minh@example.com", "password": "sai-mat-khau" }
→ 401 { "timestamp": "...", "status": 401, "error": "Unauthorized", "message": "email or password incorrect" }
```

Trong database cột `password` lưu dạng `$2a$10$...` (BCrypt), không lưu mật khẩu gốc. Email trùng → 409 Conflict.

## Bài 3 – Product Service & Bean Validation

`ProductRequestDTO`: `name` `@NotBlank`, `price` `@Min(1)`, `stockQuantity` `@Min(0)`. `GlobalExceptionHandler` bắt `MethodArgumentNotValidException` và gom các thông báo lỗi vào trường `message`.

| Method | URL |
|---|---|
| POST | `/api/v1/products` |
| GET | `/api/v1/products/{id}` |
| GET | `/api/v1/products` |

```
POST http://localhost:8082/api/v1/products
{ "name": "iPhone 15", "price": -500, "stockQuantity": 10 }
→ 400
{
  "timestamp": "2026-12-07T21:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "price: Giá sản phẩm phải lớn hơn 0"
}
```

Request bị chặn ở tầng controller nên không có bản ghi nào được lưu vào `product_db`.

## Bài 4, 5, 6

- Bài 4 – Order Service: [docs/bai04-order-service.md](docs/bai04-order-service.md)
- Bài 5 – Kiểm thử tính độc lập: [docs/bai05-fault-tolerance-test.md](docs/bai05-fault-tolerance-test.md)
- Bài 6 – Chống lỗi dây chuyền: [docs/bai06-chong-loi-day-chuyen.md](docs/bai06-chong-loi-day-chuyen.md)
- Bài 1 – Thiết kế phân rã: [docs/bai01-thiet-ke-phan-ra.md](docs/bai01-thiet-ke-phan-ra.md)
