# Hạ tầng test HTTP bảo vệ

Ngày: 29/11/2026
Phạm vi: thiết lập profile test cô lập và kiểm tra filter chain HTTP; chưa viết test nghiệp vụ.

## Lựa chọn

Chọn hướng (a): `@WebMvcTest` + `MockMvc`, import `SecurityConfig`, `JwtAuthenticationFilter`, `JwtService` và `ApiExceptionHandler`; mock service/repository của các controller. Spring Boot 4.1.1 dùng `spring-boot-starter-webmvc-test` và package `org.springframework.boot.webmvc.test.autoconfigure`. Slice tạo MockMvc cùng Spring Security mà không khởi tạo DB. Tài liệu: [Spring Boot 4.1 testing](https://docs.spring.io/spring-boot/4.1/reference/testing/spring-boot-applications.html).

`/api/health` thực hiện `select 1`, nên chỉ `JdbcTemplate` được mock trong slice. Thêm một `@SpringBootTest` nhỏ riêng để khởi chạy full context và kiểm tra URL datasource, dùng H2 đã được người dùng chấp thuận.

## Cấu hình và tiện ích

- `application-test.properties` ghi đè datasource thành H2 in-memory, Hibernate `create-drop`, Flyway tắt và bỏ qua file cấu hình import mặc định. Các giá trị JWT, OTP, admin, Brevo, Cloudinary, Google và ICE đều là placeholder giả.
- Khoảng dọn OTP được đặt dài để job không chạy trong thời lượng suite test.
- `AbstractSecuredMvcTest` dùng security filter chain thật; service, repository và `JdbcTemplate` là mock.
- `JwtTestTokens` tạo token MEMBER/ADMIN/tài khoản khóa, token hết hạn, sai chữ ký và thiếu claim không cần sleep. `JwtService` trong filter là bean thật với secret profile test.
- `TestDataFactory` cung cấp fixture chung cho `UserAccount`, `Listing`, `Category` và `ChatConversation`. Test cũ không bị sửa.
- Thêm H2 ở dependency scope `test`; không thêm Testcontainers.

## Test hạ tầng

| Test | Kỳ vọng |
|---|---|
| `shouldAllowHealthAndPublicCategoriesWithoutToken` | `GET /api/health` và `GET /api/categories` trả 200 khi không có token |
| `shouldRejectProtectedRouteWithoutToken` | `GET /api/listings/mine` trả 401 khi không có token |
| `shouldForbidMemberAndAllowAdminOnAdminRoute` | `/api/admin/listings` trả 403 cho MEMBER và 200 cho ADMIN |
| `shouldUseOnlyTheIsolatedInMemoryTestDatabase` | Full context khởi động được và datasource URL bắt đầu bằng `jdbc:h2:mem:chohoi-test` |

## Kết quả

Lệnh: `mvnw.cmd test`, JDK 21. Chạy toàn bộ suite 3 lần liên tiếp; cả ba lần đều báo 176 test, 0 failure, 0 error, 0 skipped. Tổng gồm 172 test baseline, 3 test hạ tầng HTTP và 1 test an toàn datasource.

Không thêm test nghiệp vụ và không sửa test cũ. Các helper token lỗi/khóa đã được chuẩn bị để tái sử dụng; ba test HTTP hiện tại chỉ chứng minh public, unauthenticated và role admin. Kiểm tra route cho token hết hạn, sai chữ ký, thiếu claim và tài khoản khóa thuộc các nhóm tiếp theo.
