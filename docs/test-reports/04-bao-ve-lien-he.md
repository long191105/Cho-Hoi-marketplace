# Nhóm 4A-2: Bổ sung bảo vệ dữ liệu liên hệ

## Case đã có

| Phạm vi | Đã có | Phạm vi còn thiếu |
|---|---|---|
| `GET /api/listings/{id}/phone` | `ListingPhoneApiTest` gọi `ListingService` thật với repository giả lập; kiểm tra `ACTIVE`, `PENDING`, `HIDDEN`, `SOLD`, `REJECTED` và ID không tồn tại. | Dùng `standaloneSetup`, chưa đi qua security filter chain; chưa phủ `EXPIRED`, `DELETED`, ID sai định dạng hoặc header bộ nhớ đệm. |
| Quyền gọi `/phone` | `ListingPhoneSecurityTest` dùng security chain và JWT thật; kiểm tra anonymous, MEMBER, ADMIN và tài khoản bị khóa. | `ListingService` bị giả lập nên chưa kết hợp được quyền, controller, service thật và repository giả lập trong cùng lát cắt. |
| JSON chi tiết tin | `ListingLifecycleHttpTest#publicListingJsonOmitsPhoneEmailAndPasswordHash` kiểm tra JSON `GET /api/listings/{id}` không có số điện thoại, email hoặc password hash. | Case này đã tương đương yêu cầu nên **bỏ qua việc thêm test mới** cho endpoint chi tiết, tránh lặp assertion. |
| Ma trận route | `SecurityRouteMatrixTest` xác nhận `/phone` cần đăng nhập. | Ma trận chỉ xác nhận phân quyền, không kiểm tra số trả về hoặc nội dung lỗi từ service. |

## Bổ sung

### Lát cắt dọc `/phone`

Thêm `ListingPhoneVerticalSliceTest`: security filter chain, JWT, `ListingController`, `ListingService` và `ApiExceptionHandler` là thật; `ListingRepository` cùng các repository phụ thuộc được giả lập.

| Trường hợp | Kết quả HTTP thực tế | Số điện thoại |
|---|---|---|
| Tin `ACTIVE` | `200`; JSON `phone` đúng bằng `0900000001`. | Có, đúng theo chính sách hiện tại. |
| Tin `PENDING` | `404`; `message` = `Không tìm thấy tin đăng.` | Không lộ. |
| Tin `HIDDEN` | `404`; `message` = `Không tìm thấy tin đăng.` | Không lộ. |
| Tin `SOLD` | `404`; `message` = `Không tìm thấy tin đăng.` | Không lộ. |
| Tin `REJECTED` | `404`; `message` = `Không tìm thấy tin đăng.` | Không lộ. |
| Tin `EXPIRED` | `404`; `message` = `Không tìm thấy tin đăng.` | Không lộ. |
| Tin `DELETED` | `404`; `message` = `Không tìm thấy tin đăng.` | Không lộ. |
| ID không tồn tại | `404`; `message` = `Không tìm thấy tin đăng.` | Không lộ. |
| ID chữ `abc` | `400`; `message` = `Mã tin đăng không hợp lệ.` | Không lộ; không trả `500`. |
| ID âm `-1` | `400`; `message` = `Mã tin đăng không hợp lệ.` | Không lộ; không trả `500`. |
| ID quá lớn `9223372036854775808` | `400`; `message` = `Mã tin đăng không hợp lệ.` | Không lộ; không trả `500`. |

Không phân biệt được trường hợp tin không tồn tại với tin không `ACTIVE` qua mã HTTP hoặc `message`: cả hai đều `404` và cùng một nội dung. Vì vậy không ghi `OBS Low` cho khả năng dò trạng thái tin.

Header `Cache-Control` thực tế của phản hồi `/phone`: `no-cache, no-store, max-age=0, must-revalidate`. Có `no-store`, không phát sinh quan sát thiếu header này.

### Mở rộng quét DTO

Mở rộng `ContactDataExposureHttpTest#everySensitiveResponseDtoFieldHasAnExplicitAllowlistReason`. Test lấy các handler từ `RequestMappingHandlerMapping`, đọc kiểu trả về từng method bằng `ResolvableType.forMethodReturnType(handler.getMethod(), handler.getBeanType())`, rồi tháo wrapper `HttpEntity`, `Iterable`, `Map`, `Optional` và mảng để thu kiểu payload. Package được quét được suy ra từ chính các kiểu payload này, không khai báo cứng là `dto`. Handler mapping hiện có 18 kiểu payload:

- `com.example.demo.controller`: `HealthController$HealthResponse`.
- `com.example.demo.dto`: `AdminReportResponse`, `AdminStatsResponse`, `AdminUserReportResponse`, `AdminUserResponse`, `AuthResponse`, `CategoryResponse`, `ChatConversationResponse`, `ChatMessageResponse`, `ChatReviewResponse`, `ChatReviewStatusResponse`, `ListingDraftRequest`, `ListingResponse`, `MessageResponse`, `NotificationFeedResponse`, `PhoneResponse`, `UserProfileResponse`, `UserSummary`.

Do đó các package thực tế được quét là `com.example.demo.controller` và `com.example.demo.dto`. Test duyệt class file trong từng package, gồm cả class lồng có tên file `$`; chỉ nhận lớp thuộc `target/classes`, không nhận lớp test. Quy ước phân loại là hậu tố `Request` biểu thị request và bị bỏ qua, trừ kiểu được handler mapping trả về thật. Kiểu trả về được quét toàn bộ kể cả khi tên kết thúc bằng `Request`. Mỗi class/record khác trong package response được quét các trường khai báo trực tiếp; khi thiếu allowlist, assertion in tên đầy đủ DTO và trường.

Tên trường không phân biệt hoa thường được dò theo `phone`, `email`, `password`, `hash`, `token`, `secret`, `otp`, `credential`, `contact`, `mobile`, `zalo`.

`GET /api/listings/draft` trong `ListingController#getDraft()` trả `ResponseEntity<ListingDraftRequest>`. Trường `phone` là component của record `ListingDraftRequest` tại `backend/demo/src/main/java/com/example/demo/dto/ListingDraftRequest.java`; kiểu này nằm trong phạm vi quét vì là kiểu trả về thật dù tên có hậu tố `Request`. Đây là dữ liệu bản nháp riêng của người dùng đã xác thực, nên có ngoại lệ allowlist rõ ràng. Record lồng `ListingDraftRequest.DraftPhoto` cũng được quét.

| DTO | Trường nhạy cảm | Lý do cho phép |
|---|---|---|
| `PhoneResponse` | `phone` | Số điện thoại là nội dung chủ đích của `GET /api/listings/{id}/phone`, route yêu cầu đăng nhập. |
| `AuthResponse` | `accessToken` | Token truy cập là dữ liệu cần có trong phản hồi xác thực. |
| `AuthResponse` | `tokenType` | Nhãn giao thức `Bearer`, không chứa giá trị token bí mật. |
| `UserSummary` | `email` | Email nhận diện tài khoản trong phản hồi xác thực của chính người dùng. |
| `AdminUserResponse` | `email` | Email phục vụ quản trị tài khoản; endpoint chỉ cho vai trò `ADMIN`. |
| `ListingDraftRequest` | `phone` | Số điện thoại nằm trong bản nháp riêng của người dùng đã xác thực; endpoint `/draft` yêu cầu đăng nhập. |

Không phát hiện trường có tên nhạy cảm nào khác ngoài allowlist. Các request DTO không được trả bởi controller vẫn bị loại theo hậu tố `Request`; ngoại lệ duy nhất hiện tại là `ListingDraftRequest` do controller thật trả về.

### Kiểm tra JSON qua HTTP

Thêm test cho các endpoint chưa có assertion tương tự. Dữ liệu mẫu có số `0900000001`, email `contact-leak-check@example.test` và password hash `private-password-hash-for-test`. Các response được gọi qua MockMvc với controller và security chain thật; các service của lớp này được giả lập, không dùng DB. DTO tin được tạo từ đối tượng `Listing` mẫu.

| Endpoint | Kết quả |
|---|---|
| `GET /api/listings` | Đã thêm test; body không có số, email hoặc password hash mẫu. |
| `GET /api/listings/{id}` | **Bỏ qua test mới** vì `ListingLifecycleHttpTest#publicListingJsonOmitsPhoneEmailAndPasswordHash` đã kiểm tra đúng nội dung nhạy cảm này. |
| `GET /api/favorites` | Đã thêm test; body không có số, email hoặc password hash mẫu. |
| `GET /api/users/{id}/profile` | Đã thêm test; body không có số, email hoặc password hash mẫu. |
| `GET /api/chat/conversations` | Đã thêm test; body không có số, email hoặc password hash mẫu. |
| `GET /api/chat/conversations/{id}/messages` | Đã thêm test; body không có số, email hoặc password hash mẫu. |
| `GET /api/notifications` | Đã thêm test; body không có số, email hoặc password hash mẫu. |
| `GET /api/chat/reviews/users/{id}` | Đã thêm test; body không có số, email hoặc password hash mẫu. |
| `POST /api/listings` | Đã thêm test; body phản hồi không có số đã gửi, email người bán hoặc password hash. |

Đã thêm các kiểm tra ghi nhận hành vi hiện tại, không coi email quản trị là bug:

| Endpoint | Hành vi hiện tại |
|---|---|
| `GET /api/listings/mine` | JSON không có số điện thoại hoặc email mẫu. |
| `GET /api/admin/listings` | JSON không có số điện thoại hoặc email mẫu. |
| `GET /api/admin/users` | JSON có email `contact-leak-check@example.test`, không có số điện thoại hoặc password hash. Đây là dữ liệu của màn hình quản trị có yêu cầu vai trò `ADMIN`. Ghi `OBS`, không coi là bug theo phạm vi yêu cầu. |

### Kiểm chứng đột biến

Tạo nhánh tạm `tmp/mutation-check` từ commit Phần 1 `940480e`. Mỗi lượt chỉ đưa một thay đổi production tạm vào, chạy đúng lớp liên quan, rồi dùng `git checkout -- .` trước lượt kế tiếp. Không commit trên nhánh tạm; sau lượt cuối quay lại `long` và xóa nhánh. Tất cả thay đổi production tạm đã được hoàn nguyên; ở lần đầu chạy mutation e không test nào đỏ, nên thêm test riêng trên nhánh chính và chạy lại đúng mutation đó để xác nhận.

| Mục | Lớp test chạy | Kết quả mutation |
|---|---|---|
| a. Bỏ lọc `ACTIVE` trong `ListingService#getSellerPhone` | `ListingPhoneVerticalSliceTest` (11 test) | Bị bắt: 7 fail. `nonActiveListingReturnsActualNotFoundMessageWithoutPhone(ListingStatus)` fail cho cả 6 trạng thái; `missingListingReturnsSameNotFoundCodeAndMessageAsNonActiveListing` cũng fail do nhận 200 thay vì 404. |
| b. Cho anonymous gọi `GET /api/listings/{id}/phone` trong `SecurityConfig` | `ListingPhoneSecurityTest` (4 test) | Bị bắt: `anonymousCannotRetrieveSellerPhone` fail, thực tế 200 thay vì 401. |
| c. Thêm component `phone` vào `ListingResponse` và ánh xạ số điện thoại của tin | `ContactDataExposureHttpTest` (13 test) | Bị bắt: 6 fail, gồm allowlist và JSON của tìm kiếm, yêu thích, tin của tôi, quản trị tin và tạo tin. Thông báo allowlist ghi `ListingResponse.phone`. |
| d. Thêm `email` vào `UserProfileResponse` và ánh xạ email | `ContactDataExposureHttpTest` (13 test) | Bị bắt bởi `everySensitiveResponseDtoFieldHasAnExplicitAllowlistReason`, trường `UserProfileResponse.email`. Test JSON hồ sơ không đỏ vì test đang giả lập service và tạo response qua constructor cũ không có email; kết quả reflection vẫn bắt được mutation. |
| e. Cho tài khoản khóa qua `/phone` trong allowlist `JwtAuthenticationFilter` | Lần đầu: `ListingPhoneSecurityTest` (4 test); kiểm tra lại sau bổ sung: `JwtAuthenticationFilterTest` (2 test) | Lần đầu **không test nào đỏ**. Bổ sung `lockedUserCannotUsePhoneEndpoint`; áp dụng lại cùng mutation thì test mới fail (`isAllowedForLockedUser` trả `true`). Đây là lỗ hổng của test tích hợp hiện có đã được bù bằng kiểm tra trực tiếp allowlist. |
| f. Thêm `passwordHash` vào `ListingResponse` | `ContactDataExposureHttpTest` (13 test) | Bị bắt bởi `everySensitiveResponseDtoFieldHasAnExplicitAllowlistReason`, trường `ListingResponse.passwordHash`. |
| g. Thêm `contactPhone` vào record lồng `ListingDraftRequest.DraftPhoto` | `ContactDataExposureHttpTest` (13 test) | Record lồng tồn tại nên đã chạy, không bỏ qua. Bị bắt bởi `everySensitiveResponseDtoFieldHasAnExplicitAllowlistReason`, trường `ListingDraftRequest.DraftPhoto.contactPhone`. |
| h. Thêm email người bán vào `ListingResponse` dùng trong favorites | `ContactDataExposureHttpTest` (13 test) | Bị bắt: 6 fail, gồm allowlist và JSON của tìm kiếm, yêu thích, tin của tôi, quản trị tin và tạo tin. JSON favorites chứa email mẫu; assertion `favoritesJsonDoesNotContainSellerPhoneEmailOrPasswordHash` fail. |

Không bỏ qua mục mutation nào. Mutation e đã được chạy lại sau khi bổ sung test và test trực tiếp đã đỏ đúng như kỳ vọng.

## Kết quả đọc code

### Log

| File/phương thức | Dữ liệu được ghi | Đánh giá |
|---|---|---|
| `JwtAuthenticationFilter#doFilterInternal` | Ghi URI và exception khi JWT không hợp lệ; không truyền header `Authorization` hoặc biến token vào mẫu log. `MarketplaceUserDetailsService` dùng thông báo không tìm thấy tài khoản chung, không chứa email. | Không thấy token hoặc email thô được ghi trực tiếp. Exception của parser chỉ là thông tin chẩn đoán. |
| `BrevoEmailService#sendEmail` | Hai lệnh `LOGGER.error` ghi mã HTTP cùng response body hoặc thông báo exception từ Brevo. `redact` thay API key, email người gửi và người nhận bằng `[redacted]`, đồng thời bỏ CR/LF. Không ghi payload gửi đi. | Có che email người nhận và credential đã biết; không thấy OTP, mật khẩu, hash hoặc token được truyền vào log. Nội dung response của dịch vụ ngoài vẫn là dữ liệu động. |
| `ListingModerationEmailListener#sendModerationEmail` | Ghi ID tin, trạng thái và `exception.getMessage()` khi gửi email lỗi; không truyền người nhận, số điện thoại hoặc nội dung email. | Không thấy dữ liệu liên hệ được ghi trực tiếp; lỗi gửi email được chuyển thành thông báo chung trong `BrevoEmailService`. |
| `ChatWebSocketHandler#handleTransportError`, `#broadcast`, `#removeSession`, `#closeQuietly` | Bốn lệnh log chỉ ghi thông điệp lỗi chung và exception truyền tải/lưu trạng thái. Không truyền payload chat, token, email hoặc số điện thoại. | Không thấy dữ liệu nhạy cảm được ghi trực tiếp. |
| `System.out` trong mã backend | Không tìm thấy lời gọi trong `src/main/java`. | Không có vị trí ứng dụng cần liệt kê. |
| `ListingPhoneVerticalSliceTest#activeListingReturnsPhoneThroughSecurityControllerAndRealService` | `System.out` trong test chỉ in header `Cache-Control` để ghi nhận giá trị thực tế. | Không in body, số điện thoại hoặc thông tin xác thực. |

Trong lượt test hiện tại, logger DEBUG của Spring MVC in biểu diễn DTO qua `toString()`, gồm `PhoneResponse[phone=0900000001]` và request `CreateListingRequest`; đây là dữ liệu liên hệ nên ghi `OBS`, chưa thấy OTP, mật khẩu, password hash hoặc giá trị token trong log thực tế của lượt này. Đã rà tên tất cả `application*.properties`, `application*.yml` và `logback*.xml`: dự án có `application.properties` và `application-test.properties`, không có `logback*.xml`, không có chỉ thị `logging.level` trong cấu hình đã kiểm tra. Trong mã test không có chỗ đọc biến môi trường/hệ thống; ngoại lệ cấu hình test tìm thấy là `ApiExceptionHandlerCoverageHttpTest` đặt `debug=false` và `logging.level.root=ERROR` riêng cho lớp đó. Mức console mặc định của Spring Boot là `INFO`; chế độ debug hoặc cấu hình logger ở runtime có thể bật thêm một số logger framework mà không đổi mức root. Runner hiện có biến tên `DEBUG` (chỉ kiểm tra tên, không đọc giá trị); cấu hình ứng dụng cũng nạp `.env` tùy chọn, nhưng không mở hay đọc file này. Vì vậy DEBUG xuất hiện do cấu hình runtime ngoài cấu hình mặc định đã rà soát; chưa thể quy chính xác nguồn cho biến môi trường hay `.env` khi nội dung/giá trị đó bị loại khỏi phạm vi kiểm tra. Xem `OBS-011`.

### `toString()` của entity và DTO

- `UserAccount`, `PendingRegistration`, `Listing` và các entity nhạy cảm khác là class Java thường; không có Lombok `@Data`/`@ToString` hoặc phương thức `toString()` tự viết. `toString()` mặc định không tuần tự hóa các trường email, phone, password hash hay OTP hash.
- DTO dạng `record` tự sinh `toString()` chứa các component. Các request có dữ liệu nhạy cảm gồm `RegisterRequest` (email, password, phone), `VerifyRegistrationRequest` (email, otp), `LoginRequest` (email, password), `EmailRequest` (email), `CreateListingRequest` (contactPhone), `ListingDraftRequest` (phone) và `GoogleLoginRequest` (credential Google). `credential` không khớp tên trường trong allowlist nhưng là giá trị thông tin xác thực.
- Response record có trường nhạy cảm là năm mục trong bảng allowlist (`PhoneResponse`, `AuthResponse`, `UserSummary`, `AdminUserResponse`). Không có password hash trong response DTO.
- Không tìm thấy lệnh log ứng dụng gọi `toString()` trên các DTO/entity này. Tuy nhiên log DEBUG của Spring MVC có thể in record khi mức log đó được bật; chưa xác minh mức log môi trường triển khai.

Không phát hiện log trực tiếp OTP, mật khẩu, password hash hoặc token nên không ghi BUG High mới. Số điện thoại xuất hiện trong log DEBUG framework được ghi nhận là quan sát phụ thuộc cấu hình.

## Quan sát/bug liên quan

- **OBS-010:** `GET /api/admin/users` hiện trả email trong `AdminUserResponse`; endpoint yêu cầu `ADMIN`. Không trả phone hoặc password hash. Hành vi được ghi nhận theo yêu cầu, không gán bug.
- **OBS-011:** DTO `record` có `toString()` chứa mọi component. HTTP test ghi `PhoneResponse[phone=0900000001]` và request `CreateListingRequest` ở mức DEBUG qua `RequestResponseBodyMethodProcessor`. Các file cấu hình đã rà không đặt `logging.level`, không có `logback*.xml`, mức mặc định Spring Boot là `INFO`; lượt test có cấu hình DEBUG hiệu lực từ môi trường ngoài cấu hình mặc định. Runner có biến tên `DEBUG` và cấu hình ứng dụng import `.env` tùy chọn, nhưng không đọc giá trị biến hoặc nội dung `.env` nên chưa xác định chính xác nguồn. Spring Boot có thể bật thêm một số logger framework ở chế độ debug mà không đổi mức root ([tài liệu chính thức Spring Boot](https://docs.spring.io/spring-boot/reference/features/logging.html)). Log DEBUG thực tế có số điện thoại nên ghi `OBS`; lượt chạy này không thấy OTP, password, password hash hoặc token. Chỉ phân loại `BUG High` nếu log thực tế được xác nhận làm lộ dữ liệu bí mật đó.
- Không có `BUG` mới từ các assertion JSON hoặc lát cắt `/phone`. Trạng thái không tồn tại và không `ACTIVE` dùng chung mã/message; header cache có `no-store`.

## Kết quả chạy

### Lượt 4A-2 trước mở rộng

- `ListingPhoneVerticalSliceTest`: 11 lượt test mỗi lần; chạy 3 lần liên tiếp, mỗi lần 0 fail, 0 error, 0 skip.
- Trước mở rộng 4B, `ContactDataExposureHttpTest`: 12 lượt test mỗi lần; chạy 3 lần liên tiếp, mỗi lần 0 fail, 0 error, 0 skip.
- Suite của lượt 4A-2 chạy một lần: 583 test, 0 fail, 0 error, 3 skipped.
- Sau lượt suite duy nhất, chỉ đổi ID trong test fixture từ giá trị cố định sang ID sinh bằng `TestDataFactory.assignIdIfMissing`; không chạy suite lần hai theo quy tắc. Hai lớp test mới đã chạy lại đủ 3 lượt mỗi lớp với fixture hiện tại.

### Nhóm 4B trên code cuối

- `ContactDataExposureHttpTest`: 13 test mỗi lượt; chạy 3 lượt liên tiếp, mỗi lượt 0 fail, 0 error, 0 skip.
- `JwtAuthenticationFilterTest`: 2 test mỗi lượt; chạy 3 lượt liên tiếp, mỗi lượt 0 fail, 0 error, 0 skip.
- Toàn bộ backend suite chạy đúng 1 lần bằng Maven offline/JDK 21: **585 test, 0 fail, 0 error, 3 skipped**.
- Các lượt test chạy với `DEBUG=false` đặt riêng cho tiến trình để tránh log framework thừa; không đổi cấu hình dự án. Dịch vụ ngoài không được gọi.
- Mutation chỉ sửa production tạm thời trên `tmp/mutation-check`; sau mỗi lượt đã chạy `git checkout -- .`. Nhánh tạm bị xóa sau khi quay về `long`. Code cuối không có thay đổi production; không thêm dependency.

## Chưa bao phủ

- **Bỏ qua test mới cho `GET /api/listings/{id}`:** đã có `ListingLifecycleHttpTest#publicListingJsonOmitsPhoneEmailAndPasswordHash` với các assertion tương ứng.
- **Chưa kiểm chứng bằng DB/PostgreSQL:** `/phone` dùng repository giả lập; các endpoint JSON dùng service giả lập. Không xác nhận tuần tự hóa qua persistence thật.
- **Chưa kiểm tra log của môi trường triển khai:** phần rà soát log chỉ đọc source và ghi nhận log DEBUG quan sát được khi chạy test; không đọc cấu hình production hoặc `.env`.
- Mục mutation a–h đều đã chạy; không bỏ qua mục nào. Lần đầu e không bị bắt bởi test tích hợp hiện có, đã thêm test trực tiếp và xác nhận test mới bắt mutation.
