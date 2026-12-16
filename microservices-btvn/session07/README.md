# Buổi 7 – Spring Cloud Config Server (hệ thống y tế)

| Project | Port | Vai trò |
|---|---|---|
| `config-server` | 8888 | Phát cấu hình từ thư mục Git `medical-config-repo` |
| `patient-service` | 8081 (dev 8081 / prod 8082) | Lấy port, database từ Config Server |

`application.yaml` của `patient-service` **chỉ** có tên ứng dụng và địa chỉ Config Server:

```yaml
spring:
  application:
    name: patient-service
  config:
    import: optional:configserver:http://localhost:8888
```

Toàn bộ port, database nằm trong thư mục **`session07/medical-config-repo`**:

```
medical-config-repo
├── patient-service.properties          (mặc định – PostgreSQL)
├── patient-service-dev.properties      (dev – MySQL, port 8081)
└── patient-service-prod.properties     (prod – PostgreSQL, port 8082)
```

## Config Server đọc cấu hình từ đâu?

Thay vì tạo riêng `C:/medical-config-repo`, Config Server đọc thẳng từ Git của chính project này:

```yaml
spring.cloud.config.server.git:
  uri: file:///C:/Users/tienm/IdeaProjects/microservices-btvn
  search-paths: microservices-btvn/session07/medical-config-repo
  default-label: master
```

Config Server đọc nội dung **đã commit**. Mỗi lần sửa file trong `medical-config-repo` phải **commit** (Ctrl+K → Commit, không cần push) thì Config Server mới thấy.

Nếu bạn để project ở thư mục khác, sửa lại `uri` cho đúng đường dẫn thư mục gốc chứa `.git`.

## Thứ tự chạy

`ConfigServerApplication` → `PatientServiceApplication`.

## Bài 1 – Config Server + Git
http://localhost:8888/patient-service/default → JSON có `propertySources` chứa nội dung `patient-service.properties`.

## Bài 2 – Patient-Service lấy cấu hình từ Config Server
`patient-service` có `spring-cloud-starter-config`, `application.yaml` không có thông tin DB nhưng vẫn kết nối `patient_db` thành công. Kiểm tra: http://localhost:8081/config-info.

## Bài 3 – Profiles dev / prod
- http://localhost:8888/patient-service/dev và http://localhost:8888/patient-service/prod
- Run Configuration của `PatientServiceApplication` → **Modify options → Program arguments**:
  - `--spring.profiles.active=dev` → port **8081**, kết nối **MySQL** (`root` / `123456`, sửa trong `patient-service-dev.properties` nếu MySQL của bạn khác; database tự tạo nhờ `createDatabaseIfNotExist=true`)
  - `--spring.profiles.active=prod` → port **8082**, kết nối **PostgreSQL**
- Kiểm tra: `GET /config-info` trả về `activeProfiles`, `port`, `datasourceUrl`.

## Bài 4 – @RefreshScope
- `WelcomeController` (`@RefreshScope`) → http://localhost:8081/welcome → `Chào mừng tới BV RikkeiAcademy`
- Sửa `app.welcome` trong `patient-service.properties` thành `Chào mừng tới BV RikkeiEducation` → **commit**
- Mở Command Prompt: `curl -X POST http://localhost:8081/actuator/refresh` → trả về `["app.welcome"]`
- F5 lại http://localhost:8081/welcome → lời chào đã đổi, patient-service không khởi động lại.

> Ghi chú: file `.properties` lưu tiếng Việt dạng `\u00e0…` (Unicode escape) để không bị lỗi font; IntelliJ vẫn hiển thị bình thường nếu bật *Settings → Editor → File Encodings → Transparent native-to-ascii conversion*.
