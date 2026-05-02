# Medical Appointment Booking System

Hệ thống đặt lịch khám bệnh bằng Spring Boot, cung cấp API REST cho người dùng **Patient**, **Doctor** và **Admin**.
Ứng dụng hỗ trợ đăng ký/đăng nhập bằng JWT, đặt lịch khám, quản lý bác sĩ, quản lý hồ sơ bệnh án, xuất PDF và gửi email kết quả khám.

---

## 1. Tổng quan

`medical-appointment` là backend service cho một nền tảng đặt lịch khám y tế:

- **Patient**: đăng ký tài khoản, cập nhật hồ sơ, đặt/hủy lịch khám, xem hồ sơ bệnh án và tải PDF.
- **Doctor**: xem lịch khám được gán, xác nhận lịch, tạo hồ sơ bệnh án, gửi kết quả qua email, xem bệnh nhân của mình.
- **Admin**: tạo tài khoản bác sĩ, khóa/mở khóa tài khoản, xem danh sách người dùng và lịch khám theo bác sĩ/bệnh nhân.
- **Public browsing**: tra cứu bác sĩ, chuyên khoa và cơ sở y tế.

Ứng dụng trả dữ liệu theo format thống nhất `ApiResponse<T>` và bảo vệ bằng JWT + Spring Security.

---

## 2. Tính năng chính

- Đăng ký, đăng nhập, đăng xuất bằng JWT.
- Quên mật khẩu / đặt lại mật khẩu.
- Tra cứu bác sĩ theo:
  - chuyên khoa
  - từ khóa
  - cơ sở y tế
  - khu vực
  - khoảng giá khám
- Xem khung giờ trống của bác sĩ theo ngày.
- Đặt lịch khám, xác nhận lịch khám, hủy lịch khám.
- Quản lý hồ sơ bệnh án.
- Xuất hồ sơ bệnh án ra PDF.
- Gửi kết quả khám qua email kèm PDF.
- Quản trị tài khoản người dùng và tài khoản bác sĩ.
- Swagger/OpenAPI để test API nhanh.

---

## 3. Công nghệ sử dụng

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Web**
- **Spring Data JPA**
- **Spring Security**
- **JWT** (`jjwt`)
- **PostgreSQL**
- **Spring Validation**
- **Spring Mail**
- **MailTrap** cho môi trường dev
- **OpenPDF** để sinh file PDF
- **springdoc-openapi** cho Swagger UI
- **Lombok**

---

## 4. Kiến trúc hệ thống

Cấu trúc dự án theo module nghiệp vụ:

- `auth` – xác thực, đăng ký, quên mật khẩu, logout
- `appointment` – đặt lịch, xác nhận, hủy lịch, xem chi tiết lịch khám
- `doctor` – bác sĩ, chuyên khoa, lịch hẹn, bệnh nhân
- `patient` – hồ sơ bệnh nhân và lịch khám cá nhân
- `medical` – hồ sơ bệnh án, PDF, email kết quả khám
- `facility` – cơ sở y tế
- `admin` – quản trị người dùng và bác sĩ
- `security` – JWT, UserDetails, blacklist token
- `config` – security, CORS, OpenAPI
- `common` – response envelope dùng chung
- `exception` – xử lý lỗi tập trung

---

## 5. Yêu cầu hệ thống

### Bắt buộc

- JDK **17**
- Maven **3.9+** hoặc dùng Maven Wrapper (`mvnw.cmd`)
- PostgreSQL **14+**
- SMTP server cho tính năng gửi email



---

## 6. Cấu hình ứng dụng

### File cấu hình chính

- `src/main/resources/application.yaml`
- `src/main/resources/application-dev.yml`

### Các biến môi trường hỗ trợ

| Biến | Ý nghĩa | Giá trị mặc định |
|------|---------|------------------|
| `DB_HOST` | Host PostgreSQL | `localhost` |
| `DB_PORT` | Port PostgreSQL | `5432` |
| `DB_NAME` | Tên database | `medical_db` |
| `DB_USERNAME` | Username DB | `postgres` |
| `DB_PASSWORD` | Password DB | `postgres` |
| `JWT_SECRET` | Secret ký JWT | có giá trị mặc định trong config |
| `TOKEN_BLACKLIST_CLEANUP_CRON` | Cron dọn blacklist token | `0 0 * * * *` |
| `PDF_STORAGE_DIR` | Thư mục lưu file PDF | `./generated-pdfs` |
| `MAIL_FROM` | Email gửi đi mặc định | `noreply@medical-appointment.vn` |

### Ghi chú về profile

- `application.yaml`: cấu hình chính cho môi trường mặc định.
- `application-dev.yml`: cấu hình dev, dùng database `medical_dev` và `ddl-auto: create-drop`.

---

## 7. Chạy PostgreSQL bằng Docker Compose


```cmd
docker compose up -d postgres
```

Container sẽ chạy với cấu hình mặc định:

- Database: `medical_db`
- Username: `postgres`
- Password: `postgres`
- Port: `5432`

---

## 8. Chạy ứng dụng local

### 8.1. Chạy bằng profile mặc định

```cmd
set DB_HOST=localhost
set DB_PORT=5432
set DB_NAME=medical_db
set DB_USERNAME=postgres
set DB_PASSWORD=postgres
set JWT_SECRET=your-production-like-secret
mvnw.cmd clean spring-boot:run
```


### 8.2. Build file JAR

```cmd
mvnw.cmd clean package
```

Sau khi build xong, chạy:

```cmd
java -jar target\medical-appointment-0.0.1-SNAPSHOT.jar
```

### 8.4. URL mặc định

- **Base URL**: `http://localhost:8080`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

---

## 9. Bảo mật và xác thực

Hệ thống dùng **JWT Bearer Token**.

### Luồng chuẩn

1. `POST /api/auth/login`
2. Nhận `access token`
3. Gửi token qua header:

```http
Authorization: Bearer <token>
```

### Quy tắc truy cập

- Public:
  - `/api/auth/**`
  - `GET /api/specialties/**`
  - `GET /api/facilities/**`
  - `GET /api/doctors`
  - `GET /api/doctors/{id}`
  - `GET /api/doctors/{id}/available-slots`
  - Swagger/OpenAPI endpoints
- Các endpoint còn lại yêu cầu đăng nhập.
- Một số API còn yêu cầu role cụ thể bằng `@PreAuthorize`.

### Logout

Logout sẽ đưa token hiện tại vào blacklist để vô hiệu hóa ngay lập tức.

---

## 10. API chính theo nhóm chức năng

> Tất cả response đều được bao trong `ApiResponse`.

### 10.1. Auth

- `POST /api/auth/register` – đăng ký patient mới
- `POST /api/auth/login` – đăng nhập
- `POST /api/auth/forgot-password` – gửi token đặt lại mật khẩu
- `POST /api/auth/reset-password` – đặt lại mật khẩu
- `POST /api/auth/logout` – đăng xuất

### 10.2. Public directory

- `GET /api/specialties` – danh sách chuyên khoa
- `GET /api/specialties/featured` – chuyên khoa nổi bật
- `GET /api/facilities` – danh sách cơ sở y tế
- `GET /api/facilities/featured` – cơ sở y tế nổi bật
- `GET /api/doctors` – tìm kiếm / phân trang bác sĩ
- `GET /api/doctors/{id}` – chi tiết bác sĩ
- `GET /api/doctors/{id}/available-slots` – khung giờ trống của bác sĩ theo ngày

### 10.3. Patient

- `GET /api/patients/me` – xem hồ sơ cá nhân
- `PUT /api/patients/me` – cập nhật hồ sơ cá nhân
- `GET /api/patients/me/appointments` – lịch khám của tôi
- `GET /api/patients/me/medical-records` – hồ sơ bệnh án của tôi
- `GET /api/patients/me/medical-records/{id}/pdf` – tải PDF bệnh án

### 10.4. Doctor

- `GET /api/doctors/me/profile` – hồ sơ bác sĩ hiện tại
- `GET /api/doctors/me/appointments` – lịch khám của bác sĩ
- `GET /api/doctors/me/patients` – danh sách bệnh nhân của bác sĩ
- `POST /api/doctors/me/medical-records` – tạo hồ sơ bệnh án
- `POST /api/doctors/me/medical-records/{id}/send-email` – gửi bệnh án qua email
- `GET /api/doctors/me/medical-records/{id}/pdf` – tải PDF bệnh án

### 10.5. Appointment

- `POST /api/appointments` – đặt lịch khám
- `GET /api/appointments/{id}` – xem chi tiết lịch khám
- `PUT /api/appointments/{id}/cancel` – hủy lịch khám
- `PUT /api/appointments/{id}/confirm` – xác nhận lịch khám (doctor-only)

### 10.6. Admin

- `POST /api/admin/doctors` – tạo tài khoản bác sĩ
- `GET /api/admin/users` – danh sách users
- `PUT /api/admin/users/{id}/lock` – khóa tài khoản
- `PUT /api/admin/users/{id}/unlock` – mở khóa tài khoản
- `GET /api/admin/patients/{patientId}/appointments` – lịch khám theo patient
- `GET /api/admin/doctors/{doctorId}/appointments` – lịch khám theo doctor

---

## 11. Format response

Ví dụ response thành công:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "Lấy danh sách bác sĩ thành công",
  "data": [],
  "timestamp": "2026-04-28T10:00:00"
}
```

Ví dụ response lỗi validation:

```json
{
  "success": false,
  "code": "VALIDATION_FAILED",
  "message": "Dữ liệu không hợp lệ",
  "errors": {
    "email": "Email không hợp lệ"
  },
  "timestamp": "2026-04-28T10:00:00"
}
```

---

## 12. Mã lỗi và xử lý lỗi

Hệ thống có `GlobalExceptionHandler` để chuẩn hóa lỗi:

- `400 Bad Request` – dữ liệu không hợp lệ
- `401 Unauthorized` – sai thông tin đăng nhập / token không hợp lệ
- `403 Forbidden` – không đủ quyền
- `404 Not Found` – không tìm thấy tài nguyên
- `409 Conflict` – trùng dữ liệu / trạng thái không hợp lệ
- `500 Internal Server Error` – lỗi hệ thống

---

## 13. Swagger UI

### Swagger UI

Mở:

```text
http://localhost:8080/swagger-ui.html
```

## 14. Postman JSON test

File Postman collection dùng để test API nằm tại:

- `postman/Medical_Appointment_API.postman_collection.json`

### Cách sử dụng

1. Mở Postman.
2. Chọn **Import**.
3. Nạp file `postman/Medical_Appointment_API.postman_collection.json`.
4. Gọi API theo thứ tự:
   - `POST /api/auth/login`
   - copy `access token`
   - gắn header `Authorization: Bearer <token>` cho các API cần xác thực

---

## 15. Cấu trúc thư mục rút gọn

```text
src/main/java/org/example/medicalappointment/
├── admin
├── appointment
├── auth
├── common
├── config
├── doctor
├── exception
├── facility
├── medical
├── patient
├── security
└── user
```

---

## 16. Checklist triển khai nhanh

- [ ] Cài Java 17
- [ ] Cài PostgreSQL
- [ ] Set biến môi trường production
- [ ] Build `mvnw.cmd clean package`
- [ ] Chạy ứng dụng và kiểm tra Swagger

---


