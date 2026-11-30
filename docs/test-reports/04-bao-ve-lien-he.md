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

### Kiểm tra allowlist DTO

Thêm `ContactDataExposureHttpTest#everySensitiveResponseDtoFieldHasAnExplicitAllowlistReason`. Test quét các class cấp cao nhất trong `com.example.demo.dto` từ classpath, gồm cả class và `record`. Quy ước phân loại: DTO có tên kết thúc bằng `Request` là request và bị loại khỏi tập response; các DTO cấp cao nhất còn lại trong package này được coi là response. Các class lồng nhau không thuộc phạm vi package trực tiếp.

Tên trường được so không phân biệt hoa thường với các cụm `phone`, `email`, `password`, `hash`, `token`, `secret`, `otp`. Khi có trường chưa duyệt, thông báo lỗi liệt kê `TênDTO.tênTrường`. Lần chạy chẩn đoán đầu phát hiện `AuthResponse.tokenType` còn thiếu lý do; đã thêm allowlist tường minh trước ba lượt xác nhận.

| DTO | Trường nhạy cảm | Lý do cho phép |
|---|---|---|
| `PhoneResponse` | `phone` | Số điện thoại là nội dung chủ đích của `GET /api/listings/{id}/phone`, route yêu cầu đăng nhập. |
| `AuthResponse` | `accessToken` | Token truy cập là dữ liệu cần có trong phản hồi xác thực. |
| `AuthResponse` | `tokenType` | Nhãn giao thức `Bearer`, không chứa giá trị token bí mật. |
| `UserSummary` | `email` | Email nhận diện tài khoản trong phản hồi xác thực của chính người dùng. |
| `AdminUserResponse` | `email` | Email phục vụ quản trị tài khoản; endpoint chỉ cho vai trò `ADMIN`. |

Không phát hiện trường nhạy cảm response nào ngoài allowlist. Request DTO được loại theo quy ước tên và được rà soát riêng ở mục `toString()` bên dưới.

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

Trong lúc chạy test, logger DEBUG của Spring MVC có in biểu diễn DTO qua `toString()`, đã thấy `PhoneResponse[phone=0900000001]` và request `CreateListingRequest`. Đây là logger của framework và phụ thuộc mức log môi trường; xem `OBS-011`. Không thấy log OTP, mật khẩu, password hash hoặc giá trị token trong các lệnh log của mã ứng dụng đã rà soát.

### `toString()` của entity và DTO

- `UserAccount`, `PendingRegistration`, `Listing` và các entity nhạy cảm khác là class Java thường; không có Lombok `@Data`/`@ToString` hoặc phương thức `toString()` tự viết. `toString()` mặc định không tuần tự hóa các trường email, phone, password hash hay OTP hash.
- DTO dạng `record` tự sinh `toString()` chứa các component. Các request có dữ liệu nhạy cảm gồm `RegisterRequest` (email, password, phone), `VerifyRegistrationRequest` (email, otp), `LoginRequest` (email, password), `EmailRequest` (email), `CreateListingRequest` (contactPhone), `ListingDraftRequest` (phone) và `GoogleLoginRequest` (credential Google). `credential` không khớp tên trường trong allowlist nhưng là giá trị thông tin xác thực.
- Response record có trường nhạy cảm là năm mục trong bảng allowlist (`PhoneResponse`, `AuthResponse`, `UserSummary`, `AdminUserResponse`). Không có password hash trong response DTO.
- Không tìm thấy lệnh log ứng dụng gọi `toString()` trên các DTO/entity này. Tuy nhiên log DEBUG của Spring MVC có thể in record khi mức log đó được bật; chưa xác minh mức log môi trường triển khai.

Không phát hiện log trực tiếp OTP, mật khẩu, password hash hoặc token nên không ghi BUG High mới. Số điện thoại xuất hiện trong log DEBUG framework được ghi nhận là quan sát phụ thuộc cấu hình.

## Quan sát/bug liên quan

- **OBS-010:** `GET /api/admin/users` hiện trả email trong `AdminUserResponse`; endpoint yêu cầu `ADMIN`. Không trả phone hoặc password hash. Hành vi được ghi nhận theo yêu cầu, không gán bug.
- **OBS-011:** DTO `record` có `toString()` chứa mọi component. Logger DEBUG của Spring MVC trong lượt test đã in số điện thoại từ `PhoneResponse`; request record có thể chứa email, phone, OTP, password hoặc credential Google. Chưa xác minh cấu hình log ngoài môi trường test. Nếu môi trường triển khai bật log DEBUG cho Spring MVC và log ra OTP/password/hash/token, cần phân loại lại là BUG High.
- Không có `BUG` mới từ các assertion JSON hoặc lát cắt `/phone`. Trạng thái không tồn tại và không `ACTIVE` dùng chung mã/message; header cache có `no-store`.

## Kết quả chạy

- `ListingPhoneVerticalSliceTest`: 11 lượt test mỗi lần; chạy 3 lần liên tiếp, mỗi lần 0 fail, 0 error, 0 skip.
- `ContactDataExposureHttpTest`: 12 lượt test mỗi lần; chạy 3 lần liên tiếp, mỗi lần 0 fail, 0 error, 0 skip.
- Toàn bộ backend suite: chạy đúng 1 lần bằng Maven offline với JDK 21 — 583 test, 0 fail, 0 error, 3 skipped.
- Sau lượt suite duy nhất, chỉ đổi ID trong test fixture từ giá trị cố định sang ID sinh bằng `TestDataFactory.assignIdIfMissing`; không chạy suite lần hai theo quy tắc. Hai lớp test mới đã chạy lại đủ 3 lượt mỗi lớp với fixture hiện tại.
- Không sửa mã production, không thêm dependency và không gọi dịch vụ mạng thật. Lượt chẩn đoán ban đầu của test allowlist thất bại vì thiếu lý do cho `AuthResponse.tokenType`; đã sửa allowlist, sau đó lớp mới đạt đủ ba lượt liên tiếp.

## Chưa bao phủ

- **Bỏ qua test mới cho `GET /api/listings/{id}`:** đã có `ListingLifecycleHttpTest#publicListingJsonOmitsPhoneEmailAndPasswordHash` với các assertion tương ứng.
- **Chưa kiểm chứng bằng DB/PostgreSQL:** `/phone` dùng repository giả lập; các endpoint JSON dùng service giả lập. Không xác nhận tuần tự hóa qua persistence thật.
- **Chưa kiểm tra log của môi trường triển khai:** phần rà soát log chỉ đọc source và ghi nhận log DEBUG quan sát được khi chạy test; không đọc cấu hình production hoặc `.env`.
- **Bỏ qua mutation check:** theo yêu cầu, dành cho nhóm 04b.
