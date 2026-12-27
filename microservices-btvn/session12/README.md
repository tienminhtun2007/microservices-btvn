# Session 12 - Hệ thống kiến thức Session 10, 11

| Bài | Nội dung | Nơi làm |
|---|---|---|
| 1 | Redis Cache sản phẩm, TTL 30 phút, `@CacheEvict` khi admin cập nhật | `product-service` (8081) |
| 2 | Kafka: `order-service` gửi `OrderCreatedEvent` vào `order-events`; `email-service` và `inventory-service` nghe với group khác nhau | `order-service` (8083), `email-service` (8085), `inventory-service` (8086) |
| 3 | Chống bán lố bằng Redisson lock `lock:product:{id}`, unlock trong `finally` | `product-service` |
| 4 | Redis Pub/Sub `promotion-updates`: promotion-service gửi `productId`, product-service xóa cache | `promotion-service` (8084), `product-service` |

## Chuẩn bị

Tắt Kafka/Redis của session 10, 11 trước để không trùng cổng:

```bash
cd session10
docker compose stop
cd ../session11
docker compose stop
cd ../session12
docker compose up -d
```

Tạo 3 database trong `sql/create-databases-session12.sql`. Chạy `product-service` và `inventory-service` một lần để tạo bảng, rồi chạy:

- `seed-products.sql` trong `product_db_s12`
- `seed-inventories.sql` trong `inventory_db_s12`

## Bài 1 - Cache sản phẩm

1. `GET http://localhost:8081/api/v1/products/1` → log `Cache miss` + SQL.
2. Gọi lại → không SQL, vài ms.
3. `docker exec -it redis-s12 redis-cli TTL products::1` → khoảng 1800 giây.
4. `PUT http://localhost:8081/api/v1/products/1` → cache `products::1` bị xóa.

```json
{ "name": "iPhone 17 Pro", "description": "Điện thoại flagship", "imageUrl": "https://example.com/iphone17.png", "price": 30990000, "stock": 20 }
```

## Bài 2 - Đặt hàng bất đồng bộ

`POST http://localhost:8083/api/v1/orders`

```json
{ "productId": 1, "quantity": 2, "customerEmail": "khachhang@gmail.com" }
```

Phản hồi trả về ngay (`processingTimeMs` chỉ vài chục ms) dù `email-service` mất 2 giây để gửi mail.

- `email-service`: `Đã gửi email xác nhận đơn hàng #1 tới khachhang@gmail.com ...`
- `inventory-service`: `Đơn #1: sản phẩm id=1 số lượng=2 -> DEDUCTED`
- Kiểm tra: `GET http://localhost:8086/api/v1/inventories`

## Bài 3 - Flash Sale

Sản phẩm id = 2 chỉ còn 1 chiếc. `POST http://localhost:8081/api/v1/products/2/flash-sale?buyers=100`

```json
{ "buyers": 100, "success": 1, "failed": 99, "remainingStock": 0 }
```

Mua từng lần: `POST /api/v1/products/{id}/purchase?customer=Minh` (hết hàng trả 409 "Sản phẩm đã hết hàng").

## Bài 4 - Cập nhật giá khuyến mãi

1. `GET http://localhost:8081/api/v1/products/1` để sản phẩm nằm trong cache.
2. Đổi giá trực tiếp trong DB (giả lập admin chạy chương trình khuyến mãi):
   `UPDATE products SET price = 25990000 WHERE id = 1;`
3. `GET` lại → vẫn giá cũ (đang đọc cache).
4. `POST http://localhost:8084/api/v1/promotions/notify`

```json
{ "productId": 1, "campaign": "Sale cuối năm" }
```

5. Log `product-service`: `[promotion-updates] Nhận productId=1 -> đã xóa cache products::1`.
6. `GET` lại → SQL chạy lại, trả giá mới 25990000.
