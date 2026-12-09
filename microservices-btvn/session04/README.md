# Session 04 – Service Discovery với Eureka

## Các module

| Module | Port | Database | Ghi chú |
|---|---|---|---|
| `discovery-server` | 8761 | – | Eureka Server (`@EnableEurekaServer`) |
| `product-service` | `${PORT:8082}` | `product_db` | Eureka Client, log port khi xử lý `GET /api/v1/products/{id}` |
| `customer-service` | 8081 | `customer_db` | Eureka Client |
| `order-service` | 8083 | `order_db` | Eureka Client, gọi Product Service qua `DiscoveryClient` (Bài 3) và `@LoadBalanced RestTemplate` (Bài 4) |

## Thứ tự chạy

1. `DiscoveryServerApplication` (session04/discovery-server)
2. `ProductServiceApplication` (session04/product-service)
3. `CustomerServiceApplication` (session04/customer-service)
4. `OrderServiceApplication` (session04/order-service)

Hoặc bằng Gradle:

```bash
./gradlew :session04:discovery-server:bootRun
./gradlew :session04:product-service:bootRun
./gradlew :session04:customer-service:bootRun
./gradlew :session04:order-service:bootRun
```

Các service client cần khoảng 30 giây sau khi khởi động để Eureka cập nhật registry.

---

## Bài 1 – Eureka Server

- Dependency: `spring-cloud-starter-netflix-eureka-server`.
- `@EnableEurekaServer` trên `DiscoveryServerApplication`.
- `application.yaml`: `server.port: 8761`, `eureka.client.register-with-eureka: false`, `eureka.client.fetch-registry: false`.

**Kiểm tra:** mở http://localhost:8761 → Dashboard Eureka hiển thị, mục *Instances currently registered with Eureka* ban đầu trống.

## Bài 2 – Đăng ký 3 service làm Eureka Client

- Mỗi service thêm `spring-cloud-starter-netflix-eureka-client` + Spring Cloud BOM `2026.0.0` và `@EnableDiscoveryClient`.
- `application.yaml`:

```yaml
eureka:
  client:
    register-with-eureka: true
    fetch-registry: true
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
```

**Kiểm tra:** mở http://localhost:8761 → thấy 3 ứng dụng `CUSTOMER-SERVICE`, `PRODUCT-SERVICE`, `ORDER-SERVICE` ở trạng thái **UP**.

Có thể xem registry dạng JSON:

```http
GET http://localhost:8761/eureka/apps
Accept: application/json
```

## Bài 3 – Order Service dùng DiscoveryClient

- Đã xóa property `product-service.url`, không còn hard-code `http://localhost:8082`.
- `clients/ProductDiscoveryClient`:
  - `discoveryClient.getInstances("product-service")`.
  - Có nhiều instance → chọn ngẫu nhiên.
  - URL = `instance.getUri() + "/api/v1/products/{id}"`, gọi bằng `plainRestTemplate` (không `@LoadBalanced`).
  - Không có instance / sập / timeout / 5xx → `ServiceUnavailableException` → HTTP 503.
  - Product không tồn tại → HTTP 404.
- Endpoint test: `GET /api/v1/orders/discovery/products/{id}`.

### Test 1 – Gọi bình thường

```http
GET http://localhost:8083/api/v1/orders/discovery/products/1
```

```json
{
  "id": 1,
  "name": "Laptop Dell XPS 13",
  "price": 25000000.0,
  "stockQuantity": 10,
  "description": "Laptop cao cấp"
}
```

### Test 2 – Tắt Product Service → 503

Dừng `ProductServiceApplication`, đợi Eureka gỡ instance (hoặc gọi ngay khi instance vẫn còn trong cache – kết nối thất bại), rồi gọi lại:

```http
GET http://localhost:8083/api/v1/orders/discovery/products/1
```

```json
{
  "timestamp": "2026-12-10T10:00:00",
  "status": 503,
  "error": "Service Unavailable",
  "message": "Dịch vụ sản phẩm hiện không khả dụng, vui lòng thử lại sau"
}
```

### Test 3 – Product không tồn tại → 404

```http
GET http://localhost:8083/api/v1/orders/discovery/products/999
```

```json
{
  "timestamp": "2026-12-10T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Product với ID 999 không tồn tại trên hệ thống!"
}
```

### Test 4 – Đổi port Product Service, không sửa code Order

Chạy Product Service với biến môi trường `PORT=9090`:

- IntelliJ: Run Configuration của `ProductServiceApplication` → *Environment variables* → `PORT=9090`.
- Hoặc Gradle (PowerShell): `$env:PORT=9090; ./gradlew :session04:product-service:bootRun`

Trên Dashboard Eureka, `PRODUCT-SERVICE` hiển thị port 9090. Gọi lại `GET http://localhost:8083/api/v1/orders/discovery/products/1` → vẫn trả về sản phẩm, log Order Service in ra URL `http://<ip>:9090/api/v1/products/1`.

## Bài 4 – Client-side Load Balancing với @LoadBalanced

- `configs/RestTemplateConfig` có 2 bean:
  - `loadBalancedRestTemplate`: `@LoadBalanced` + `@Primary`, có connect/read timeout.
  - `plainRestTemplate`: không `@LoadBalanced`, dùng cho `ProductDiscoveryClient`.
- `clients/ProductClient` (dùng cho `POST /api/v1/orders`) gọi `http://product-service/api/v1/products/{id}` qua `loadBalancedRestTemplate`, Spring Cloud LoadBalancer tự chọn instance (round-robin).
- Product Service log port mỗi khi xử lý `GET /api/v1/products/{id}`:

```
Product Service port 8082 đang xử lý GET /api/v1/products/1
```

### Chạy 2 instance Product Service (8082 và 8084)

1. Chạy `ProductServiceApplication` lần 1 như bình thường (port 8082).
2. Mở *Run → Edit Configurations…* → chọn `ProductServiceApplication`.
3. *Modify options* → tích **Allow multiple instances**.
4. Ở ô **Program arguments** nhập `--server.port=8084` (hoặc tạo bản copy của configuration với argument này).
5. Run lần 2 → trên Dashboard Eureka, `PRODUCT-SERVICE` có 2 instance (8082 và 8084).

Hoặc bằng Gradle ở terminal thứ hai:

```bash
./gradlew :session04:product-service:bootRun --args='--server.port=8084'
```

### Test – Gọi tạo đơn hàng nhiều lần

```http
POST http://localhost:8083/api/v1/orders
Content-Type: application/json

{
  "customerId": 1,
  "productId": 1,
  "quantity": 1
}
```

Gửi request trên khoảng 6–10 lần (Postman Runner hoặc bấm Send liên tục), sau đó xem console 2 instance Product Service:

```
[instance 8082] Product Service port 8082 đang xử lý GET /api/v1/products/1
[instance 8084] Product Service port 8084 đang xử lý GET /api/v1/products/1
[instance 8082] Product Service port 8082 đang xử lý GET /api/v1/products/1
[instance 8084] Product Service port 8084 đang xử lý GET /api/v1/products/1
```

→ Request được chia đều luân phiên giữa 2 instance. Tắt 1 instance → request tiếp tục đi vào instance còn lại (sau khi Eureka/LoadBalancer cập nhật cache). Tắt cả 2 → `POST /api/v1/orders` trả 503 như session03.

## Postman

Import file `session04/postman-collection.json`.
