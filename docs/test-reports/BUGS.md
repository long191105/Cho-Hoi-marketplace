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

### OBS-007: Listing price has no application-side upper bound or scale constraint
- Code behavior: `CreateListingRequest.price` is `BigDecimal` with `@DecimalMin("0.00")`, but has no `@DecimalMax` or scale validation; `Listing.price` maps to `numeric(15,2)`. That column represents values through `9,999,999,999,999.99`. The existing test `ListingServiceTest#serviceDoesNotApplyAnUpperPriceLimitBeyondTheDatabaseColumnPrecision` uses `1,000,000,000,000.00`, which is within that range, so its name and prior report claim that this value exceeds the column precision are inaccurate.
- A `POST /api/listings` request with all other required fields valid and a price above `9,999,999,999,999.99` (including JSON `1e308`) passes the visible DTO constraints and is expected to fail during PostgreSQL persistence with numeric overflow (SQLSTATE 22003), surfaced by Spring/Hibernate as a data-integrity exception such as `DataIntegrityViolationException`. The service mock test cannot confirm the actual persistence exception. A value with more than two fractional digits has no application-side rejection; PostgreSQL `numeric(15,2)` behavior on actual insert and response rounding still needs DB verification.
- JSON nonnumeric values that cannot coerce to `BigDecimal` fail request deserialization (`HttpMessageNotReadableException`) and normally produce HTTP 400 through Spring's default handling; missing/null price fails bean validation (`MethodArgumentNotValidException`) and `ApiExceptionHandler#invalidRequest` returns 400. `ApiExceptionHandler` has no handler for a persistence overflow, so it does not map that exception to an API error/status; expected unhandled response is HTTP 500.
- Conclusion: BUG nghi v?n, x?c minh ? nh?m 8. Code evidence: `CreateListingRequest`, `Listing.price`, `ListingService#create`, `ApiExceptionHandler#invalidRequest`, `ApiExceptionHandler#responseStatus`.
- Related test: `ListingServiceTest#serviceDoesNotApplyAnUpperPriceLimitBeyondTheDatabaseColumnPrecision` (its fixture is not above the numeric column limit).

### OBS-008: SQL LIKE wildcard characters are not escaped in search keywords
- Code behavior: `ListingService#search` inserts the normalized keyword directly between `%` characters and calls `CriteriaBuilder.like`; it does not escape `%` or `_`. A keyword `%` produces pattern `%%%`, which matches any non-null searchable text under SQL LIKE semantics. `_` remains a one-character wildcard.
- Severity: Low. This may make searches broader than a user expects, but the current code does not establish that wildcard characters should be treated literally.
- Specification test: `ListingServiceTest#searchTreatsPercentAsUnescapedLikeWildcardInSpecification` verifies pattern `%%%` using mocked Criteria APIs, without SQL.

### OBS-009: Public detail view counter uses entity read-modify-write
- Code behavior: `ListingService#getActiveListing` reads the `Listing`, calls `Listing#incrementViews`, and relies on JPA dirty checking when the transaction commits. There is no atomic increment query, `@Version` field, or duplicate-view guard. Every successful public `GET /api/listings/{id}` increments views, including repeated requests by the same person and views by the seller; the endpoint does not require identity.
- Risk: concurrent requests can read the same counter value and overwrite one another, losing increments. This is an observation; confirm the persistence behavior under concurrent DB requests in group 8 if required.
- Code evidence: `ListingService#getActiveListing`, `Listing#incrementViews`, `Listing` (no `@Version`).
