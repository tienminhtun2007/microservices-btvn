# Buổi 9 – Chuỗi hiệu thuốc (Config Server + Resilience4j) – Bài 1 → 4

| Project | Port | Vai trò |
|---|---|---|
| `config-server` | 8888 | Đọc cấu hình từ thư mục Git `pharmacy-config-repo` |
| `warehouse-service` | 8086 | Kho tổng (dữ liệu mẫu trong code, không cần database) |
| `pharmacy-service` | 8084 | Nhà thuốc, lấy toàn bộ cấu hình từ Config Server, database `pharmacy_db` |

Chuẩn bị: tạo database `pharmacy_db` (`sql/create-databases-session09.sql`).

Config Server đọc file **đã commit** trong `session09/pharmacy-config-repo` của chính repo này (giống Buổi 7). Sửa file cấu hình → **commit** (không cần push).

Thứ tự chạy: `config-server` → `warehouse-service` → `pharmacy-service`. Tắt config-server của Buổi 7 trước (trùng port 8888).

## Bài 1 – Quản trị cấu hình tập trung
`pharmacy-config-repo/pharmacy-service.properties` chứa `spring.datasource.*`, `app.branch-name=Nha Thuoc So 1`, `app.hotline=1900xxxx`. `application.yaml` của pharmacy-service chỉ có tên ứng dụng và địa chỉ Config Server.

- http://localhost:8888/pharmacy-service/default → JSON cấu hình
- Khi pharmacy-service khởi động, `configs/BranchInfoPrinter` (dùng `@Value`) in:
```
>>> Chi nhánh: Nha Thuoc So 1
>>> Hotline: 1900xxxx
```
- `GET http://localhost:8084/api/v1/pharmacy/info`

## Bài 2 – Cập nhật VAT "nóng" với @RefreshScope
`BillController` (`@RefreshScope`) tính: **tổng tiền = tiền thuốc + tiền thuốc × VAT%**.
```
POST http://localhost:8084/api/v1/bill
{
  "items": [
    { "medicineName": "Paracetamol 500mg", "price": 2000, "quantity": 10 },
    { "medicineName": "Vitamin C 1000mg", "price": 5000, "quantity": 4 }
  ]
}
→ { "subtotal": 40000, "vatRate": 5, "vatAmount": 2000, "total": 42000, ... }
```
Đổi `pharmacy.vat-rate=5` thành `8` trong `pharmacy-service.properties` → commit → mở Command Prompt:
```
curl -X POST http://localhost:8084/actuator/refresh
```
Gọi lại API → `vatRate: 8`, `total: 43200`, không khởi động lại pharmacy-service.

## Bài 3 – Circuit Breaker cho kho tổng
Cấu hình Resilience4j nằm **trên Git** (`pharmacy-service.properties`): `failure-rate-threshold=50`, `wait-duration-in-open-state=20s`, `minimum-number-of-calls=5`.
`clients/WarehouseClient.checkWarehouse()` gắn `@CircuitBreaker(name = "warehouseCB")`.

```
POST http://localhost:8084/api/v1/pharmacy/medicines
{ "code": "PARA500", "name": "Paracetamol 500mg", "price": 2000, "localStock": 35 }

GET http://localhost:8084/api/v1/pharmacy/medicines/PARA500/stock
→ { "medicineCode": "PARA500", "quantity": 1200, "source": "WAREHOUSE", ... }
```
**Stop warehouse-service** → gọi 5 lần → console:
```
>>> [CircuitBreaker] warehouseCB chuyển trạng thái: State transition from CLOSED to OPEN
```
Các lần sau trả về ngay (fail-fast), không chờ timeout. Xem trạng thái: http://localhost:8084/actuator/health hoặc `/actuator/circuitbreakers`.

## Bài 4 – Fallback dùng tồn kho cục bộ
`checkWarehouseFallback(String medicineCode, Exception e)` được đăng ký trong `fallbackMethod` của `@CircuitBreaker`. Khi kho tổng lỗi/mạch mở:
```json
{
  "medicineCode": "PARA500",
  "quantity": 35,
  "source": "LOCAL",
  "message": "Không thể kết nối kho tổng. Hệ thống sẽ sử dụng dữ liệu tồn kho cục bộ để tiếp tục giao dịch"
}
```
Trả về 200 (không phải lỗi 500), nhân viên vẫn tiếp tục bán hàng dựa trên tồn kho tại chỗ.
