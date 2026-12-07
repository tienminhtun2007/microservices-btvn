# Bài 1 – Thiết kế kiến trúc phân rã (Decomposition)

## 1. Sơ đồ tổng thể

```mermaid
flowchart LR
    Client[Client / Postman]
    Client -->|HTTP :8081| CS[customer-service]
    Client -->|HTTP :8082| PS[product-service]
    Client -->|HTTP :8083| OS[order-service]
    OS -->|REST: GET /api/v1/products/id| PS
    CS --- CDB[(customer_db)]
    PS --- PDB[(product_db)]
    OS --- ODB[(order_db)]
```

Mỗi service là một project Spring Boot riêng, chạy process riêng, có database riêng. Không service nào đọc database hay import code của service khác; muốn lấy dữ liệu phải gọi qua API.

## 2. Thực thể và ranh giới (Bounded Context)

```mermaid
erDiagram
    CUSTOMER {
        Long id PK
        String fullName
        String email UK
        String password
        String address
    }
    PRODUCT {
        Long id PK
        String name
        Double price
        Integer stockQuantity
        String description
    }
    ORDER {
        Long id PK
        Long customerId "tham chiếu logic"
        LocalDateTime orderDate
        Double totalAmount
        String status
    }
```

| Service | Thực thể | Trách nhiệm (ranh giới) |
|---|---|---|
| Customer Service | `Customer(id, fullName, email, password, address)` | Quản lý danh tính khách hàng: đăng ký, đăng nhập, hồ sơ, địa chỉ. Là nơi duy nhất giữ password. |
| Product Service | `Product(id, name, price, stockQuantity, description)` | Quản lý danh mục sản phẩm, giá bán và tồn kho. Là nguồn sự thật duy nhất về giá. |
| Order Service | `Order(id, customerId, orderDate, totalAmount, status)` | Quản lý vòng đời đơn hàng: tạo đơn, tính tổng tiền, trạng thái PENDING → CONFIRMED → DELIVERED / CANCELLED. |

Ba ô trong sơ đồ ER **không có đường nối khóa ngoại** vì chúng nằm ở 3 database khác nhau; `customerId` trong `Order` chỉ là một con số tham chiếu logic.

Ranh giới được chia theo nghiệp vụ (DDD – Bounded Context): mỗi service sở hữu trọn vẹn dữ liệu và quy tắc nghiệp vụ của mình, các service khác chỉ được hỏi qua API.

## 3. Vì sao Order chỉ lưu `customerId` mà không lưu cả đối tượng `Customer`?

1. **Database per Service:** bảng `customers` nằm ở `customer_db`, bảng `orders` nằm ở `order_db`. Không thể tạo khóa ngoại hay `@ManyToOne` / `@JoinColumn` xuyên qua hai database (hai service khác nhau) – JPA chỉ làm việc trong một datasource.
2. **Loose coupling:** nếu Order chứa class `Customer`, order-service phải phụ thuộc vào model của customer-service. Khi Customer thêm/đổi cột, order-service phải sửa và deploy lại → mất tính độc lập.
3. **Một nguồn sự thật duy nhất:** thông tin khách hàng (tên, email, địa chỉ) chỉ được quản lý ở customer-service. Nếu copy cả đối tượng vào order sẽ bị trùng lặp và lệch dữ liệu khi khách cập nhật hồ sơ.
4. **Bảo mật:** đối tượng Customer có `password`; Order không cần và không được phép giữ dữ liệu này.
5. **Khi cần hiển thị chi tiết:** order-service (hoặc API Gateway / BFF) dùng `customerId` gọi `GET /api/v1/customers/{id}` để lấy thông tin rồi ghép vào DTO trả về client (API Composition).

Ngoại lệ hợp lý: những dữ liệu cần "chụp lại" tại thời điểm đặt hàng (ví dụ địa chỉ giao hàng, giá sản phẩm) có thể được lưu bản sao vào đơn hàng, vì chúng là một phần của nghiệp vụ đơn hàng chứ không phải tham chiếu tới Customer.

## 4. Triển khai

Code của 3 service nằm ở `session03/customer-service`, `session03/product-service`, `session03/order-service`.
