# Bài 4 – Order Service & Tư duy liên kết Microservices

Thư mục: `session03/order-service` · Port 8083 · Database `order_db`

## Thực thể

```
Order(id, customerId, productId, quantity, orderDate, totalAmount, status)
```

`customerId` và `productId` được lưu dưới dạng `Long`, không có `@ManyToOne` hay khóa ngoại.

## API

| Method | URL | Mô tả |
|---|---|---|
| POST | `/api/v1/orders` | Nhận `customerId, productId, quantity`; lấy giá từ Product Service; tính `totalAmount = price × quantity`; lưu vào `order_db` |
| GET | `/api/v1/orders/{id}` | Trả thông tin đơn hàng |

Giá sản phẩm được lấy bằng lời gọi HTTP thật sang `GET http://localhost:8082/api/v1/products/{id}` (class `ProductClient`), đồng thời kiểm tra tồn kho.

```
POST http://localhost:8083/api/v1/orders
{ "customerId": 1, "productId": 1, "quantity": 2 }
→ 201
{
  "id": 1, "customerId": 1, "productId": 1, "productName": "iPhone 15",
  "unitPrice": 22990000.0, "quantity": 2, "totalAmount": 45980000.0,
  "orderDate": "2026-12-07T21:00:00", "status": "PENDING"
}
```

## Xử lý lỗi

| Tình huống | Kết quả |
|---|---|
| `quantity` ≤ 0 hoặc thiếu trường | 400 `ApiResponseError` (Bean Validation) |
| Số lượng vượt tồn kho | 400 `ApiResponseError` |
| `productId` không tồn tại | 404 `ApiResponseError` |
| Product Service sập / timeout | 503 `ApiResponseError` (xem Bài 6) |
| Lưu vào `order_db` thất bại (`DataAccessException`) | 500 `ApiResponseError` "Không thể lưu đơn hàng vào cơ sở dữ liệu, vui lòng thử lại sau" |

```
POST http://localhost:8083/api/v1/orders
{ "customerId": 1, "productId": 1, "quantity": -1 }
→ 400 { "timestamp": "...", "status": 400, "error": "Bad Request", "message": "quantity: quantity phải lớn hơn 0" }
```

Thử lỗi 500: tắt PostgreSQL (hoặc `ALTER DATABASE order_db ALLOW_CONNECTIONS false;`) rồi gọi POST.

## Tại sao không dùng `@JoinColumn` / `@ManyToOne`?

- `@ManyToOne` + `@JoinColumn` yêu cầu hai bảng nằm **trong cùng một database** để Hibernate tạo khóa ngoại và JOIN. Ở đây `customers` thuộc `customer_db`, `products` thuộc `product_db`, `orders` thuộc `order_db` – ba database riêng, mỗi service chỉ có một datasource trỏ vào database của nó, nên không thể JOIN hay tạo khóa ngoại vật lý.
- Order Service không có (và không được có) class entity `Customer`, `Product`; nếu copy các entity này sang sẽ tạo phụ thuộc chặt giữa các service.
- Tính toàn vẹn dữ liệu được đảm bảo ở **tầng ứng dụng**: trước khi lưu, Order Service gọi API Product Service để xác thực sản phẩm, lấy giá và kiểm tra tồn kho.
- Đổi lại, hệ thống chấp nhận **eventual consistency**: nếu sản phẩm bị xóa sau đó, đơn hàng cũ vẫn giữ `productId` cùng giá tại thời điểm đặt.

Kết quả: dữ liệu đơn hàng được lưu thành công vào database thứ ba `order_db`, hoàn toàn tách biệt với `customer_db` và `product_db`.
