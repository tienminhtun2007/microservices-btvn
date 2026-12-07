# Bài 5 – Kiểm thử tính độc lập (Fault Tolerance Test)

## Môi trường

| Service | Port | Database |
|---|---|---|
| customer-service | 8081 | `customer_db` |
| product-service | 8082 | `product_db` |
| order-service | 8083 | `order_db` |

Ba service chạy đồng thời trong IntelliJ (3 cấu hình Run khác nhau), mỗi service là một JVM process riêng. Collection Postman: [postman-collection.json](postman-collection.json).

## Bước 1 – Luồng nghiệp vụ khi cả 3 service đều chạy

1. **Tạo Customer**

```
POST http://localhost:8081/api/v1/customers/register
{ "fullName": "Bui Tien Minh", "email": "minh@example.com", "password": "123456", "address": "Ha Noi" }
→ 201 { "id": 1, "fullName": "Bui Tien Minh", "email": "minh@example.com", "address": "Ha Noi" }
```

2. **Tạo Product**

```
POST http://localhost:8082/api/v1/products
{ "name": "iPhone 15", "price": 22990000, "stockQuantity": 50, "description": "128GB" }
→ 201 { "id": 1, "name": "iPhone 15", "price": 22990000.0, "stockQuantity": 50, "description": "128GB" }
```

3. **Tạo Order**

```
POST http://localhost:8083/api/v1/orders
{ "customerId": 1, "productId": 1, "quantity": 2 }
→ 201 { "id": 1, ..., "totalAmount": 45980000.0, "status": "PENDING" }
```

## Bước 2 – Thí nghiệm: tắt Product Service

Trong IntelliJ bấm **Stop** cấu hình `ProductServiceApplication` (port 8082 không còn lắng nghe).

| Request | Kết quả |
|---|---|
| `GET http://localhost:8081/api/v1/customers/1` | **200** – trả về khách hàng bình thường |
| `PUT http://localhost:8081/api/v1/customers/login` | **200** – đăng nhập bình thường |
| `GET http://localhost:8083/api/v1/orders/1` | **200** – đọc đơn hàng cũ bình thường (dữ liệu nằm ở `order_db`) |
| `GET http://localhost:8082/api/v1/products/1` | Không kết nối được (Connection refused) |
| `POST http://localhost:8083/api/v1/orders` | **503** `ApiResponseError` "Dịch vụ sản phẩm hiện không khả dụng, vui lòng thử lại sau" – order-service vẫn sống |

Khi bật lại Product Service, toàn bộ luồng tạo đơn hoạt động trở lại mà không cần khởi động lại Customer hay Order Service.

> Chụp màn hình Postman cho từng request ở bảng trên và chèn vào đây làm minh chứng.

## Trả lời câu hỏi: Hệ thống Customer có bị sập theo không?

**Không.** Customer Service vẫn trả dữ liệu bình thường vì:

- Nó là một process riêng (JVM riêng, port riêng); Product Service dừng không ảnh hưởng tới bộ nhớ hay thread của nó.
- Nó có database riêng `customer_db`; không đọc bảng của `product_db`.
- Nó không có lời gọi nào phụ thuộc Product Service → **cô lập lỗi (fault isolation)**.

Chỉ chức năng thực sự cần Product Service (tạo đơn hàng) bị ảnh hưởng, và ngay cả chức năng đó cũng trả lỗi có kiểm soát thay vì làm sập Order Service.

## So sánh với Monolith

| Tiêu chí | Monolith | Microservices (bài này) |
|---|---|---|
| Triển khai | Customer, Product, Order chung một ứng dụng, một process | 3 process độc lập |
| Khi module Product lỗi nặng (OutOfMemory, deadlock, server tắt) | Cả ứng dụng sập → Customer, Order cũng không dùng được | Chỉ Product ngừng; Customer vẫn chạy, Order trả lỗi có kiểm soát |
| Bảo trì / deploy lại Product | Phải dừng toàn bộ hệ thống | Chỉ dừng Product Service |
| Database | Thường dùng chung → bảo trì DB là dừng tất cả | Tách riêng → bảo trì `product_db` không ảnh hưởng `customer_db` |
| Đánh đổi | Đơn giản, gọi hàm trong bộ nhớ, không lo lỗi mạng | Phải xử lý lỗi mạng, timeout, fallback (Bài 6) |

**Kết luận:** thí nghiệm chứng minh ưu điểm cô lập lỗi của Microservices: một service sập không kéo sập các service khác, trong khi ở Monolith "sập server là sập tất cả". Đổi lại, các service phụ thuộc nhau qua mạng (Order → Product) phải được thiết kế để chịu lỗi.
