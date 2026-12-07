# Bài 6 – Giải pháp "sống sót" và Chống lỗi dây chuyền

## Yêu cầu 1 – Lý thuyết

**Cascading Failure (lỗi dây chuyền):** Order Service gọi đồng bộ sang Product Service. Nếu Product Service sập hoặc phản hồi rất chậm, mỗi request tạo đơn phải chờ; thread của Order Service bị giữ lại, connection pool cạn dần, request mới xếp hàng → Order Service treo theo, rồi các service gọi tới Order (API Gateway, Payment…) cũng treo. Một lỗi nhỏ lan ra toàn hệ thống.

| # | Giải pháp | Cách hoạt động | Ưu điểm | Lưu ý |
|---|---|---|---|---|
| 1 | **Timeout** | Đặt giới hạn thời gian kết nối và chờ phản hồi (ví dụ connect 2s, read 3s). Quá hạn → ném lỗi ngay. | Không để thread bị treo vô hạn, giải phóng tài nguyên nhanh. Là hàng rào bắt buộc đầu tiên. | Đặt quá ngắn → báo lỗi oan khi mạng chỉ hơi chậm. |
| 2 | **Retry** | Tự động gọi lại vài lần khi gặp lỗi tạm thời (timeout, 503), thường kèm backoff (chờ tăng dần 200ms → 400ms → 800ms). | Vượt qua lỗi chập chờn ngắn hạn mà người dùng không biết. | Chỉ retry thao tác idempotent (GET); retry ồ ạt khi service đang quá tải sẽ làm nó sập nặng hơn (retry storm). |
| 3 | **Circuit Breaker** | Giống cầu dao điện: đếm tỉ lệ lỗi; vượt ngưỡng (ví dụ 50%) → trạng thái **OPEN**, mọi lời gọi bị chặn và trả lỗi/fallback ngay không cần gọi mạng; sau một thời gian chuyển **HALF-OPEN** cho vài request thử; thành công → **CLOSED**. Thư viện: Resilience4j. | Fail-fast, không lãng phí tài nguyên vào service đã chết, cho service lỗi thời gian hồi phục. | Cần cấu hình ngưỡng hợp lý, thêm độ phức tạp. |
| 4 | **Fallback** | Khi lời gọi thất bại, trả về phương án dự phòng: dữ liệu cache, giá trị mặc định, hoặc thông báo lỗi có ý nghĩa. | Người dùng vẫn nhận phản hồi có kiểm soát, luồng nghiệp vụ có thể tiếp tục ở chế độ giảm chức năng (graceful degradation). | Dữ liệu dự phòng có thể không chính xác → phải đánh dấu để xử lý lại. |
| 5 | **Bulkhead** | Chia tài nguyên (thread pool, connection) riêng cho từng service được gọi, như các khoang kín của tàu thủy. | Product Service chậm chỉ làm cạn khoang của nó, các chức năng khác của Order vẫn chạy. | Cần phân bổ kích thước pool hợp lý. |
| 6 | **Giao tiếp bất đồng bộ** | Dùng message broker (Kafka, RabbitMQ): Order phát sự kiện, Product xử lý khi sẵn sàng. | Loại bỏ phụ thuộc thời gian thực giữa hai service. | Chỉ dùng được khi nghiệp vụ chấp nhận eventual consistency. |

Thực tế thường kết hợp: **Timeout + Retry (có giới hạn) + Circuit Breaker + Fallback**.

## Yêu cầu 2 – Thực hành

Code: `session03/order-service`

| Thành phần | Vai trò |
|---|---|
| `configs/RestTemplateConfig` | Tạo `RestTemplate` có **timeout** (connect 2000ms, read 3000ms, cấu hình trong `application.yaml`) |
| `clients/ProductClient` | Gọi `GET {product-service.url}/api/v1/products/{id}`; bắt từng loại lỗi; ghi log; áp dụng fallback |
| `exceptions/ServiceUnavailableException` | Ngoại lệ khi Product Service không khả dụng |
| `exceptions/GlobalExceptionHandler` | Chuyển ngoại lệ thành `ApiResponseError` |

Cách `ProductClient` xử lý:

| Lỗi khi gọi Product Service | Xử lý |
|---|---|
| Service sập / mất kết nối / timeout (`ResourceAccessException`) | Ghi log `ERROR` → fallback |
| Product Service trả 5xx (`HttpServerErrorException`) | Ghi log `ERROR` → fallback |
| Product Service trả 404 | 404 `ApiResponseError` "Product với ID … không tồn tại" |
| Lỗi REST khác (`RestClientException`) | Ghi log `ERROR` → fallback |

Fallback có hai chế độ, chọn trong `application.yaml`:

```yaml
product-service:
  url: http://localhost:8082
  connect-timeout-ms: 2000
  read-timeout-ms: 3000
  fallback:
    enabled: false
    default-price: 0
```

- `enabled: false` (mặc định): trả về **503** `ApiResponseError`:

```json
{
  "timestamp": "2026-12-07T21:00:00",
  "status": 503,
  "error": "Service Unavailable",
  "message": "Dịch vụ sản phẩm hiện không khả dụng, vui lòng thử lại sau"
}
```

- `enabled: true` (nâng cao): dùng **sản phẩm mặc định** "Sản phẩm tạm thời (chờ xác nhận giá)" với giá `default-price`, đơn hàng vẫn được lưu nhưng ở trạng thái `PENDING_PRICE_CONFIRMATION` để xác nhận lại khi Product Service hoạt động → luồng đặt hàng không bị ngắt hoàn toàn.

## Kiểm thử

1. Chạy cả 3 service, tạo customer và product, tạo order thành công (201).
2. **Stop** Product Service.
3. Gọi lại:

```
POST http://localhost:8083/api/v1/orders
{ "customerId": 1, "productId": 1, "quantity": 2 }
→ 503 ApiResponseError "Dịch vụ sản phẩm hiện không khả dụng, vui lòng thử lại sau"
```

4. Console của Order Service ghi nhận kết nối thất bại nhưng service vẫn chạy:

```
ERROR ... ProductClient : Kết nối tới Product Service thất bại (sập hoặc timeout) tại http://localhost:8082/api/v1/products/1: I/O error on GET request for "http://localhost:8082/api/v1/products/1": Connection refused
```

5. `GET http://localhost:8083/api/v1/orders/1` vẫn trả 200 → Order Service còn sống.
6. Đổi `fallback.enabled: true`, khởi động lại Order Service, lặp lại bước 3 → 201 với `status: PENDING_PRICE_CONFIRMATION`.
7. Bật lại Product Service → tạo đơn bình thường trở lại.

## Hướng nâng cấp

Thay xử lý thủ công bằng **Resilience4j** (`@CircuitBreaker(name = "productService", fallbackMethod = "...")`, `@Retry`, `@TimeLimiter`) kết hợp **OpenFeign** – sẽ học ở Session 07–08.
