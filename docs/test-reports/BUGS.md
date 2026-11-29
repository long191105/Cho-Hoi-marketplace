# Bug được phát hiện qua kiểm thử

### BUG-001: JWT không có claim `role` vẫn được xác thực
- Mức độ: Medium
- Endpoint/Chức năng: JWT authentication filter và `GET /api/auth/me`
- Bước tái hiện: ký token hợp lệ với `sub` là email của MEMBER trong DB, có `iat`/`exp` nhưng bỏ claim `role`; gửi token tới `GET /api/auth/me`.
- Kết quả thực tế: `JwtService.isValid` chỉ kiểm tra subject và expiration; filter nạp MEMBER từ DB và request được xác thực.
- Kết quả mong đợi: token thiếu claim `role` bị coi là anonymous, endpoint trả 401.
- Test liên quan: `JwtHttpAuthenticationTest#signedTokenWithoutRoleClaimShouldBeAnonymousOnProtectedRoute` (`@Disabled`)

### BUG-002: JSON hỏng không dùng cấu trúc ApiError
- Mức độ: Low
- Endpoint/Chức năng: Các endpoint Auth nhận JSON (`POST /api/auth/register`, `/login`, ...)
- Bước tái hiện: gửi `Content-Type: application/json` cùng body JSON không hợp lệ, ví dụ `{`, tới `POST /api/auth/register`.
- Kết quả thực tế: trả 400 qua `DefaultHandlerExceptionResolver`; `ApiExceptionHandler` hiện chỉ xử lý `MethodArgumentNotValidException`, `BadCredentialsException` và `ResponseStatusException`, nên không tạo payload ApiError chuẩn của API.
- Kết quả mong đợi: HTTP 400 với cấu trúc ApiError gồm status, error, message và path.
- Test liên quan: `AuthHttpContractTest#malformedJsonUsesApiExceptionHandlerErrorFormat` (`@Disabled`)

### BUG-003: Domain Gmail viết hoa vẫn được chấp nhận khi đăng ký
- Mức độ: Low
- Endpoint/Chức năng: `POST /api/auth/register`
- Bước tái hiện: đăng ký với email `person@GMAIL.COM`, tên và password hợp lệ.
- Kết quả thực tế: `AuthService.normalizeEmail` lowercase toàn bộ email trước khi kiểm tra hậu tố, vì vậy email được chấp nhận và chuẩn hóa thành `person@gmail.com`.
- Kết quả mong đợi: theo yêu cầu nhóm test, chỉ địa chỉ kết thúc chính xác bằng `@gmail.com` được chấp nhận; domain viết hoa cần trả 400.
- Test liên quan: `AuthHttpContractTest#uppercaseGmailDomainIsRejectedByRegistrationPolicy` (`@Disabled`)
