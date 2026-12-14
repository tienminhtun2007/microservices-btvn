# Buổi 5 – API Gateway cơ bản

Project: `session05/api-gateway` (port 8080). Dùng lại `session04/discovery-server` (8761) và `session04/customer-service` (8081).

Thư viện: `spring-cloud-starter-gateway-server-webflux` + `spring-cloud-starter-netflix-eureka-client` (Spring Cloud 2026.0.0).

## Thứ tự chạy

1. `session04/discovery-server` → http://localhost:8761
2. `session04/customer-service` (cần database `customer_db`)
3. `session05/api-gateway`

## Bài 1 – Định tuyến tĩnh

File `application-static.yaml`: route `/api/v1/customers/**` → `http://localhost:8081` (ghi cứng địa chỉ).

Chạy gateway với profile `static`: Run Configuration của `ApiGatewayApplication` → **Modify options → Add VM options / Active profiles** → nhập `static` (hoặc Program arguments `--spring.profiles.active=static`).

```
GET http://localhost:8080/api/v1/customers/1
→ 200, dữ liệu customer lấy từ customer-service (8081)
```

## Bài 2 – Định tuyến động kết hợp Eureka

File `application.yaml` (chạy bình thường, không cần profile): route `/api/v1/customers/**` → `lb://customer-service`, gateway hỏi Eureka để biết customer-service đang ở đâu. Bật thêm `discovery.locator` để tự tạo route theo tên service, ví dụ `http://localhost:8080/customer-service/api/v1/customers/1`.

Kiểm chứng: đổi port customer-service (Program arguments `--server.port=9091`), chạy lại → `GET http://localhost:8080/api/v1/customers/1` vẫn thành công, không sửa gateway.

## Bài 3 – Pre-Filter ghi log

`filters/LoggingFilter` (`@Component`, `GlobalFilter`, `Ordered`): mỗi request đi qua gateway, console hiện:

```
Incoming request to: /api/v1/customers/1 | Method: GET | Time: 2026-12-14T20:00:00.123
```

## Bài 4 – Post-Filter thêm Response Header

Thêm header `X-System-Name: Api-Gateway-System` vào mọi response theo 2 cách:

1. **Cấu hình**: `application.yaml` → `default-filters: SetResponseHeader=X-System-Name, Api-Gateway-System`
2. **Code**: `filters/AddResponseHeaderFilter` dùng `exchange.getResponse().beforeCommit(...)` để set header ngay trước khi trả response về client.

Cả hai đều *set* (ghi đè) nên response chỉ có một giá trị. Kiểm tra: Postman → gọi `GET http://localhost:8080/api/v1/customers/1` → tab **Headers** có `X-System-Name: Api-Gateway-System`.
