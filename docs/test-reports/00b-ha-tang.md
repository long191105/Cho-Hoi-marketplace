# Hạ tầng test HTTP bảo vệ

Ngày: 29/11/2026
Phạm vi: thiết lập profile test cô lập và kiểm tra filter chain HTTP; chưa viết test nghiệp vụ.

## Lựa chọn

Chọn hướng (a): `@WebMvcTest` + `MockMvc`, import `SecurityConfig`, `JwtAuthenticationFilter`, `JwtService` và `ApiExceptionHandler`; mock service/repository của các controller. Spring Boot 4.1.1 dùng `spring-boot-starter-webmvc-test` và package `org.springframework.boot.webmvc.test.autoconfigure`. Slice tạo MockMvc cùng Spring Security mà không khởi tạo DB. Tài liệu: [Spring Boot 4.1 testing](https://docs.spring.io/spring-boot/4.1/reference/testing/spring-boot-applications.html).

`/api/health` thực hiện `select 1`, nên chỉ `JdbcTemplate` được mock trong slice. Thêm một `@SpringBootTest` nhỏ riêng để khởi chạy full context và kiểm tra URL datasource, dùng H2 đã được người dùng chấp thuận.

## Cấu hình và tiện ích

- `application-test.properties` ghi đè datasource thành H2 in-memory, Hibernate `create-drop`, Flyway tắt và bỏ qua file cấu hình import mặc định. JWT, admin và các tích hợp Brevo, Cloudinary, Google, ICE dùng placeholder giả. Các ngưỡng OTP dùng mặc định production; chỉ chu kỳ cleanup được kéo dài trong test.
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

## Gia cố

- Đã so khớp toàn bộ key trong `application.properties` với `application-test.properties`. Không có key nào chứa URL/host, credential, API key hoặc URL dịch vụ ngoài còn giá trị thật mà profile test chưa ghi đè. Các key liên quan trong profile test trỏ tới H2 hoặc dùng giá trị giả/host `.invalid`. Những key production không ghi đè còn lại chỉ là tên ứng dụng, cổng HTTP, giới hạn kích thước request, kích thước pool và định dạng/múi giờ SQL; chúng không chứa endpoint hay credential.
- Đã bỏ `app.otp.expiration-minutes`, `app.otp.resend-cooldown-seconds` và `app.otp.max-attempts` khỏi profile test để dùng mặc định production: 10 phút, 60 giây, 5 lần. `app.otp.cleanup-interval-ms` vẫn giữ giá trị dài trong test để job không chạy trong suite.
- Rà soát test cũ: chỉ `AuthServiceTest` khởi tạo `AuthService`; `setUp()` truyền trực tiếp 10, 60, 5 vào constructor. Test này không phụ thuộc các giá trị OTP của profile. Không sửa test cũ.
- Cấu hình `maven-surefire-plugin` trong `pom.xml` đặt system property `spring.profiles.active=test` cho mỗi lần chạy Maven test. Đây là thay đổi bổ sung trong `pom.xml`; dependency H2 ở scope `test` được thêm ở bước 00b.
- Thêm `SurefireTestProfileSafetyTest` với `@SpringBootTest` nhưng không có `@ActiveProfiles`. Test kiểm tra datasource là H2. Context initializer xác nhận profile test trước khi tạo bean; nếu thiếu profile, context dừng trước khi datasource có thể kết nối tới cấu hình mặc định.
- Kết quả suite sau gia cố: 177 test, 0 failure, 0 error, 0 skipped trong cả 3 lần chạy liên tiếp.
