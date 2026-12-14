# Buổi 6 – Hệ thống y tế (Eureka + Gateway + RestTemplate)

| Bài | Project | Port | Database |
|---|---|---|---|
| 1 | `medical-discovery-server` | 8761 | – |
| 2 | `patient-service` | 8081 | `patient_db` |
| 3 | `doctor-service` | 8082 | `doctor_db` |
| 4 | `appointment-service` | 8083 | `appointment_db` |
| 5 | `medical-gateway` | 8080 | – |
| 6 | xử lý lỗi trong `appointment-service` | | |

Tạo database: chạy từng dòng trong `sql/create-databases-session06.sql`.

Lưu ý: tắt các project của Buổi 4, 5 trước khi chạy (trùng port 8080, 8761).

## Thứ tự chạy

`medical-discovery-server` → `patient-service` → `doctor-service` → `appointment-service` → `medical-gateway`. Mở http://localhost:8761 phải thấy 4 service UP.

## Bài 1 – Eureka Server
`@EnableEurekaServer`, port 8761, `register-with-eureka: false`, `fetch-registry: false`.

## Bài 2 – Patient-Service
Entity `Patient(id, fullName, dateOfBirth, gender, phoneNumber, address, medicalHistory)`.

```
POST http://localhost:8080/api/v1/patients
{
  "fullName": "Nguyen Van A",
  "dateOfBirth": "1990-05-20",
  "gender": "Nam",
  "phoneNumber": "0912345678",
  "address": "Ha Noi",
  "medicalHistory": "Dị ứng penicillin"
}
→ 201 { "id": 1, "fullName": "Nguyen Van A", "address": "Ha Noi", "medicalHistory": "Dị ứng penicillin" }
```
Thêm `GET /api/v1/patients/{id}` (để appointment-service kiểm tra tồn tại) và `GET /api/v1/patients`.

## Bài 3 – Doctor-Service
Entity `Doctor(id, name, specialization, experienceYears, email, status)`.

```
POST http://localhost:8080/api/v1/doctors
{ "name": "BS. Tran Thi B", "specialization": "Nội khoa", "experienceYears": 10, "email": "b@hospital.vn", "status": true }

GET http://localhost:8080/api/v1/doctors
→ 200 [ { "id": 1, "name": "BS. Tran Thi B", "specialization": "Nội khoa" } ]
```

## Bài 4 – Appointment-Service
Entity `Appointment(id, patientId, doctorId, appointmentDate, reason, status)`; chỉ lưu `patientId`, `doctorId` (không `@ManyToOne` vì dữ liệu nằm ở service/DB khác).

Khi tạo lịch, `RestTemplate` có `@LoadBalanced` gọi `http://patient-service/api/v1/patients/{id}` và `http://doctor-service/api/v1/doctors/{id}` qua tên service trên Eureka để kiểm tra tồn tại; hợp lệ mới lưu với status `PENDING`.

```
POST http://localhost:8080/api/v1/appointments
{ "patientId": 1, "doctorId": 1, "appointmentDate": "2026-12-20T09:00:00", "reason": "Khám tổng quát" }
→ 201 { "id": 1, "patientId": 1, "doctorId": 1, "appointmentDate": "2026-12-20T09:00:00", "reason": "Khám tổng quát", "status": "PENDING" }
```
`patientId`/`doctorId` không tồn tại → 404 `ApiResponseError`.

## Bài 5 – Medical Gateway
Route `lb://` cho 3 service: `/api/v1/patients/**`, `/api/v1/doctors/**`, `/api/v1/appointments/**`. `filters/LoggingFilter` (GlobalFilter) log mỗi request:

```
>>> [Medical Gateway Log] Client IP: 0:0:0:0:0:0:0:1 | Method: POST | Path: /api/v1/appointments
```

## Bài 6 – Xử lý "lỗi dây chuyền"
Trong `AppointmentServiceImpl` (tầng Service), lời gọi sang patient-service và doctor-service được bọc `try-catch`:
- 404 từ service kia → `ResourceNotFoundException` → 404.
- Mọi lỗi khác (service sập, timeout 2–3 giây, không có instance trên Eureka) → `ServiceUnavailableException` → `GlobalExceptionHandler` trả:

```json
{
  "timestamp": "2026-12-14T10:00:00",
  "status": 503,
  "error": "Service Unavailable",
  "message": "Hệ thống quản lý bác sĩ hiện không khả dụng. Vui lòng đặt lịch sau!"
}
```

Kiểm chứng: Stop `doctor-service` → Postman `POST http://localhost:8080/api/v1/appointments` → nhận JSON 503 như trên thay vì lỗi 500.
