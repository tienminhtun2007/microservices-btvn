# Session 11 - Redis cho cache & giao tiếp (Hiệu thuốc)

| Bài | Nội dung | Nơi làm |
|---|---|---|
| 1 | Cache chi tiết thuốc `@Cacheable(value = "medicines", key = "#id")` | `medicine-service` |
| 2 | TTL 60 phút + `@CacheEvict(value = "medicines", key = "#medicine.id")` khi sửa thuốc | `medicine-service` |
| 3 | Redis Pub/Sub channel `pharmacy-alerts` | publisher: `medicine-service`, subscriber: `dashboard-service` |
| 4 | Distributed Lock `lock:medicine:{id}`, `tryLock(3, 5, SECONDS)` | `medicine-service` |

## Chuẩn bị

```bash
cd session11
docker compose up -d
```

- Redis: `localhost:6379`
- RedisInsight (xem key trên giao diện): http://localhost:5540, thêm database `redis-s11:6379`

Tạo database `medicine_cache_db` (`sql/create-databases-session11.sql`), chạy `medicine-service` (8081) để tạo bảng, rồi chạy `seed-medicines.sql`.
Chạy `dashboard-service` (8082).

## Bài 1 - Cache

1. `GET http://localhost:8081/api/v1/medicines/1` → log có `Cache miss` và câu SQL `select ... from medicines`.
2. Gọi lại → không có SQL, thời gian trong Postman giảm còn vài ms.
3. `docker exec -it redis-s11 redis-cli KEYS *` → thấy `medicines::1`.

## Bài 2 - TTL và xóa cache

- `docker exec -it redis-s11 redis-cli TTL medicines::1` → khoảng 3600 giây.
- `PUT http://localhost:8081/api/v1/medicines/1`

```json
{ "name": "Panadol Extra", "manufacturer": "GSK", "price": 30000, "stock": 50 }
```

- `KEYS *` → `medicines::1` đã biến mất.
- `GET /api/v1/medicines/1` → SQL xuất hiện lại, giá mới 30000.

## Bài 3 - Pub/Sub

`POST http://localhost:8081/api/v1/medicines/imports`

```json
{ "medicineId": 1, "quantity": 100 }
```

Console `dashboard-service`:

```
============ PHARMACY DASHBOARD ============
Loại thông báo : IMPORT
Nội dung       : Đã nhập 100 hộp Panadol Extra
============================================
```

Message gửi đi: `{"type":"IMPORT","message":"Đã nhập 100 hộp Panadol Extra"}` (chuyển bằng `ObjectMapper`).

## Bài 4 - Distributed Lock

Thuốc id = 3 chỉ còn 1 hộp.

`POST http://localhost:8081/api/v1/medicines/3/sell/race` → 2 luồng (Nhân viên A, Nhân viên B) cùng bán:

```json
[
  { "staff": "Nhân viên A", "success": true,  "message": "Thanh toán thành công 1 hộp Orphan X 10mg", "remainingStock": 0 },
  { "staff": "Nhân viên B", "success": false, "message": "Thuốc Orphan X 10mg đã hết hàng", "remainingStock": 0 }
]
```

Bán lẻ từng lần: `POST /api/v1/medicines/{id}/sell?staff=Lan` (hết hàng trả 409).
