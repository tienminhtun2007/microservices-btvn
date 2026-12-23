# Session 10 - Apache Kafka (Hiệu thuốc)

| Bài | Nội dung | Thư mục |
|---|---|---|
| 1 | Hạ tầng Kafka (KRaft, Docker) + 3 topic | `docker-compose.yml`, `pharmacy-service/configs/KafkaTopicConfig` |
| 2 | Producer gửi `OrderEvent` (key = medicineId) | `pharmacy-service` (8081) |
| 3 | Consumer trừ kho `inventory-group` | `inventory-service` (8082) |
| 4 | Fan-out thông báo `notification-group` | `notification-service` (8083) |

## Bài 1 - Chạy Kafka

```bash
cd session10
docker compose up -d
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --topic medicine-stock-events --partitions 3 --replication-factor 1
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --topic medicine-price-updates --partitions 1 --replication-factor 1
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --topic pharmacy-notifications --partitions 2 --replication-factor 1
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe
```

Kafka UI: http://localhost:8090

`medicine-price-updates` chỉ có 1 partition để giữ đúng thứ tự cập nhật giá.
`pharmacy-service` cũng tự tạo 3 topic này khi khởi động (bean `NewTopic`).

## Bài 2 - Producer

`POST http://localhost:8081/api/v1/orders/checkout`

```json
{ "medicineId": 1, "quantity": 2 }
```

Message key = `medicineId`, nên mọi đơn của cùng một loại thuốc luôn vào cùng một partition.

## Bài 3 - Consumer cập nhật kho

1. Tạo database `medicine_inventory_db` (`sql/create-databases-session10.sql`).
2. Chạy `inventory-service` để Hibernate tạo bảng, sau đó chạy `seed-medicines.sql`.
3. Gọi checkout ở bài 2, rồi kiểm tra:
   - `GET http://localhost:8082/api/v1/inventory/medicines`
   - `GET http://localhost:8082/api/v1/inventory/orders`

Kho được trừ bằng `UPDATE Medicine m SET m.stock = m.stock - :quantity WHERE m.id = :id AND m.stock >= :quantity`.
Đơn đã xử lý (theo `orderId`) sẽ được bỏ qua để không trừ kho hai lần.

## Bài 4 - Fan-out

`notification-service` nghe cùng topic `medicine-stock-events` nhưng với `group-id: notification-group` (khác `inventory-group`).
Một lần checkout sẽ làm cả hai service nhận sự kiện:

```
Hóa đơn cho đơn hàng [ORD-XXXXXXXX] đã được gửi tới khách hàng
```
