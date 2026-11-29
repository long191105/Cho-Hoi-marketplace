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

### OBS-003: PATCH ACTIVE sang ACTIVE được chấp nhận
- Hành vi hiện tại: `PATCH /api/listings/{id}/status` với tin `ACTIVE` và đích `ACTIVE` trả thành công; `HIDDEN` sang `HIDDEN` lại trả 409.
- Lý do có thể hợp lý: cập nhật trạng thái lặp lại ở `ACTIVE` có thể được xem là idempotent. Tuy nhiên hai trạng thái không đối xứng, cần xác nhận chính sách trước khi coi là lỗi.
- Test liên quan: `ListingServiceTest#patchStatusUsesCurrentStatusAndAllowedTargets`.

### OBS-004: Sort tìm kiếm không hợp lệ dùng thứ tự mới nhất
- Hành vi hiện tại: `GET /api/listings?sort=surprise` không trả 400; service dùng `createdAt DESC` như sort mặc định.
- Lý do có thể hợp lý: fallback giữ cho tìm kiếm tiếp tục hoạt động khi client gửi một sort không được hỗ trợ. Chưa có yêu cầu sản phẩm quy định phải báo lỗi.
- Test liên quan: `ListingServiceTest#searchNormalizesKeywordCategoryLocationAndFallsBackForUnknownSort`.

### OBS-005: Giá tìm kiếm âm được chuyển xuống điều kiện truy vấn
- Hành vi hiện tại: `minPrice` và `maxPrice` âm không bị từ chối nếu min không lớn hơn max; giá trị được giữ nguyên trong specification.
- Lý do có thể hợp lý: truy vấn tin có giá không âm với `maxPrice < 0` sẽ không khớp; `minPrice < 0` tương đương không thu hẹp tập giá hợp lệ. Chưa có chính sách bắt buộc 400.
- Test liên quan: `ListingServiceTest#searchAllowsNegativePriceBoundsAndPassesThemToRepositorySpecification`.

### OBS-006: Search keyword không có giới hạn độ dài ở service
- Hành vi hiện tại: keyword dài 4096 ký tự được trim/lowercase và chuyển vào pattern tìm kiếm, không bị cắt hoặc từ chối.
- Lý do cần xác nhận: chưa có độ dài tối đa trong controller/service hoặc đặc tả; giới hạn phù hợp có thể phụ thuộc UX và hạ tầng tìm kiếm.
- Test liên quan: `ListingServiceTest#searchPassesVeryLongKeywordIntoSpecificationWithoutTruncation`.

### OBS-007: Giá tạo tin không có DecimalMax ở tầng ứng dụng
- Hành vi hiện tại: DTO/service chấp nhận giá lớn hơn `999999999999.99`; trường DB khai báo precision 15, scale 2, nhưng nhóm này không chạy SQL nên chưa xác nhận lỗi thực khi ghi DB.
- Lý do cần xác nhận: code không khai báo ngưỡng nghiệp vụ ứng dụng; giới hạn hiện thấy đến từ kiểu cột. Cần quyết định có thêm validation HTTP/service hay chỉ xử lý trong tầng persistence.
- Test liên quan: `ListingServiceTest#serviceDoesNotApplyAnUpperPriceLimitBeyondTheDatabaseColumnPrecision`.
