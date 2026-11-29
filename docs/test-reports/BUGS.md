# Bug và quan sát nghiệp vụ

### BUG-002: JSON hỏng không dùng cấu trúc ApiError
- Mức độ: Low
- Endpoint/Chức năng: Các endpoint Auth nhận JSON (`POST /api/auth/register`, `/login`, ...)
- Bước tái hiện: gửi `Content-Type: application/json` cùng body JSON không hợp lệ, ví dụ `{`, tới `POST /api/auth/register`.
- Kết quả thực tế: trả 400 qua `DefaultHandlerExceptionResolver`; `ApiExceptionHandler` hiện chỉ xử lý `MethodArgumentNotValidException`, `BadCredentialsException` và `ResponseStatusException`, nên không tạo payload ApiError chuẩn của API.
- Kết quả mong đợi: HTTP 400 với cấu trúc ApiError gồm status, error, message và path.
- Test liên quan: `AuthHttpContractTest#malformedJsonUsesApiExceptionHandlerErrorFormat` (`@Disabled`)

## Quan sát/Câu hỏi nghiệp vụ

### OBS-001: Claim `role` trong JWT không quyết định quyền truy cập
- Hành vi hiện tại: claim `role` trong JWT không có tác dụng cấp quyền; `JwtAuthenticationFilter` nạp account theo subject và sử dụng authority/role từ DB. Token thiếu claim `role` vẫn xác thực theo quyền hiện tại trong DB.
- Lý do hợp lý: quyền lấy từ account hiện thời nên thay đổi role hoặc khóa account có hiệu lực ngay, không cần đợi token cũ hết hạn; claim role không thể tự cấp thêm quyền.
- Test liên quan: `JwtHttpAuthenticationTest#signedTokenWithoutRoleClaimAuthenticatesWithCurrentDatabaseRole`.

### OBS-002: Email domain được chuẩn hóa chữ thường trước khi kiểm tra
- Hành vi hiện tại: AuthService chuyển email sang chữ thường trước khi kiểm tra hậu tố Gmail; `person@GMAIL.COM` được chấp nhận, lưu và gửi OTP tới `person@gmail.com`.
- Lý do hợp lý: domain email không phân biệt hoa thường; chuẩn hóa nhất quán cũng giúp lookup account và gửi mail dùng cùng địa chỉ.
- Test liên quan: `AuthHttpContractTest#uppercaseGmailDomainIsNormalizedAndOtpIsSentToLowercaseAddress`.
