# Session 13 - Tạo hệ thống xác thực với JWT

| Bài | Nội dung | Nơi làm |
|---|---|---|
| 1 | Identity Service, entity `User` (UUID), BCrypt, `POST /api/auth/register` | `identity-service` (8080) |
| 2 | `JwtUtil.generateToken(User)`: `sub` = username, claim `role`; `GET /api/auth/test-token?username=...` | `identity-service` |
| 3 | Stateless login `POST /api/auth/login`, `matches()`, lỗi chung `Bad credentials` (401) | `identity-service` |
| 4 | Gateway cổng 8888, `Path=/identity/**` + `StripPrefix=1` → 8080, `Path=/product/**` → 8081 | `gateway-service` (8888), `product-service` (8081) |

## Chuẩn bị

1. Chạy `sql/create-databases-session13.sql` trong pgAdmin.
2. Chạy `identity-service`, `product-service`, `gateway-service`.

## Bài 1 - Đăng ký

`POST http://localhost:8080/api/auth/register`

```json
{ "username": "minh", "password": "123456", "role": "ADMIN" }
```

Kết quả (không có password):

```json
{ "id": "6f1c...", "username": "minh", "role": "ADMIN" }
```

Kiểm tra DB: `SELECT username, password FROM users;` → cột password dạng `$2a$10$...`.

## Bài 2 - Cấp JWT

`GET http://localhost:8080/api/auth/test-token?username=minh`

Dán `accessToken` vào https://jwt.io → Payload có `"sub": "minh"`, `"role": "ADMIN"`.

## Bài 3 - Đăng nhập

`POST http://localhost:8080/api/auth/login`

```json
{ "username": "minh", "password": "123456" }
```

- Đúng → `200 OK` + `accessToken`.
- Sai username hoặc password → `401` với message `Bad credentials`.
- Response không có header `Set-Cookie: JSESSIONID` (stateless).

## Bài 4 - Routing qua Gateway

- `POST http://localhost:8888/identity/api/auth/login` → Gateway bỏ `/identity`, chuyển tới `http://localhost:8080/api/auth/login`, nhận JWT.
- `GET http://localhost:8888/product/api/products` → danh sách sản phẩm từ `product-service`.
- `GET http://localhost:8888/wrong-path/api/products` → `404 Not Found`.
