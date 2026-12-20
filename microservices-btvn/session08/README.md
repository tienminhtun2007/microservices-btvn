# Buổi 8 – Resilience4j (hệ thống y tế) – Bài 1 → 4

| Project | Port | Database |
|---|---|---|
| `discovery-server` | 8761 | – |
| `patient-service` | 8081 | `patient_db` |
| `doctor-service` | 8082 | `doctor_db` |
| `appointment-service` | 8083 | `appointment_db` |

Dùng lại 3 database của Buổi 6 (không cần tạo mới). Thư viện: `spring-cloud-starter-circuitbreaker-resilience4j` + `spring-boot-starter-aspectj` (bản dùng cho Spring Boot 4, giống code mẫu của thầy; `resilience4j-spring-boot2` trong đề chỉ chạy với Spring Boot 2).

Thứ tự chạy: `discovery-server` → `patient-service` → `doctor-service` → `appointment-service`. Tắt các project Buổi 6 trước (trùng port).

Dữ liệu mẫu:
```
POST http://localhost:8081/api/v1/patients
{ "fullName": "Nguyen Van A", "address": "Ha Noi", "medicalHistory": "Khong" }

POST http://localhost:8082/api/v1/doctors
{ "name": "BS. Tran Thi B", "specialization": "Noi khoa", "experienceYears": 10, "email": "b@hospital.vn", "status": true }
```

## Bài 1 – Circuit Breaker cơ bản
`appointment-service/application.yaml`:
```yaml
resilience4j.circuitbreaker.instances.doctorServiceCB:
  failure-rate-threshold: 50
  minimum-number-of-calls: 5
  wait-duration-in-open-state: 10s
  permitted-number-of-calls-in-half-open-state: 3
logging.level.io.github.resilience4j: DEBUG
```
`clients/DoctorClient.checkDoctorExists()` gắn `@CircuitBreaker(name = "doctorServiceCB")`. `configs/CircuitBreakerEventConfig` in log mỗi khi mạch đổi trạng thái.

Thực hành: **Stop doctor-service** → gọi 5 lần
```
POST http://localhost:8083/api/v1/appointments
{ "patientId": 1, "doctorId": 1, "appointmentDate": "2026-12-30T09:00:00", "reason": "Kham tong quat" }
```
Console appointment-service:
```
>>> [CircuitBreaker] doctorServiceCB chuyển trạng thái: State transition from CLOSED to OPEN
```
Từ lần thứ 6, request bị chặn ngay (`CallNotPermittedException`), trả lỗi tức thì không chờ timeout. Sau 10s mạch tự chuyển HALF_OPEN.

## Bài 2 – Fallback Method
`@CircuitBreaker(name = "doctorServiceCB", fallbackMethod = "getDoctorFallback")`. Hàm `getDoctorFallback(Long doctorId, Exception e)` (Resilience4j bắt buộc fallback có cùng tham số với hàm gốc + 1 tham số Exception) ném `ServiceUnavailableException` → `GlobalExceptionHandler` trả `ApiResponseError`:
```json
{
  "timestamp": "2026-12-20T10:00:00",
  "status": 503,
  "error": "Service Unavailable",
  "message": "Hiện tại không thể kiểm tra thông tin bác sĩ, vui lòng thử lại sau vài giây"
}
```
Bác sĩ không tồn tại (404) không bị tính là lỗi mạch (`ignore-exceptions`) và vẫn trả 404 bình thường.

## Bài 3 – Retry
```yaml
resilience4j.retry.instances.patientRetry:
  max-attempts: 3
  wait-duration: 2s
  retry-exceptions: org.springframework.web.client.ResourceAccessException
```
`clients/PatientClient.checkPatientExists()` gắn `@Retry(name = "patientRetry", fallbackMethod = "getPatientFallback")`.

Thử: **Stop patient-service** → gọi tạo lịch → console in 3 dòng `Gọi patient-service kiểm tra bệnh nhân id=1` cách nhau 2 giây, sau đó fallback trả 503 "Hiện tại không thể kiểm tra thông tin bệnh nhân…". Nếu bật lại patient-service trong lúc đang thử lại, lần thử tiếp theo thành công và người dùng nhận 201 bình thường.

## Bài 4 – Rate Limiter
`doctor-service/application.yaml`:
```yaml
resilience4j.ratelimiter.instances.searchDoctorLimit:
  limit-for-period: 5
  limit-refresh-period: 10s
  timeout-duration: 0
```
`DoctorController.searchDoctors()` gắn `@RateLimiter(name = "searchDoctorLimit")`:
```
GET http://localhost:8082/api/v1/doctors/search?keyword=noi
```
Bấm Send liên tục: 5 lần đầu 200, lần thứ 6 trong 10 giây → **429**:
```json
{ "timestamp": "...", "status": 429, "error": "Too Many Requests", "message": "Bạn đã gọi quá 5 lần trong 10 giây, vui lòng thử lại sau" }
```
