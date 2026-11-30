# Bug và quan sát nghiệp vụ

### BUG-015: Lỗi 500 khi mở hoặc liệt kê hội thoại do thiếu cột hội thoại theo cặp người dùng
- Mức độ: High
- Endpoint/Chức năng: `GET /api/chat/conversations`, `POST /api/chat/listings/{listingId}`, WebSocket presence chat.
- Bước tái hiện:
  1. Nhấn “Nhắn tin với người bán” trên tin đăng đang hoạt động.
  2. Backend truy vấn entity `ChatConversation`, yêu cầu các cột `user_1_id` và `user_2_id`.
- Kết quả thực tế: PostgreSQL báo `42703: column cc1_0.user_1_id does not exist`, Spring trả HTTP 500 và luồng hội thoại không mở được.
- Kết quả mong đợi: Schema đã có hai cột chuẩn hóa cặp người dùng; mở/liệt kê hội thoại hoạt động bình thường.
- Nguyên nhân: Entity và repository đã đổi sang khóa hội thoại theo cặp người dùng, nhưng database đang dùng schema cũ và Flyway mặc định bị tắt.
- Khắc phục: Thêm migration `V26__ensure_chat_canonical_user_columns.sql` để bổ sung, đồng bộ và ràng buộc hai cột nếu thiếu.
- Test liên quan: `ChatServiceTest` bao phủ tìm/lưu hội thoại theo cặp người dùng; cần kiểm chứng PostgreSQL bằng test tích hợp trước khi đóng bug.

### BUG-002: ApiExceptionHandler không phủ các lỗi ngoài 3 loại đã xử lý
- Mức độ: Medium
- Endpoint/Chức năng: Các endpoint HTTP có thể phát sinh lỗi ngoài MethodArgumentNotValidException, BadCredentialsException và ResponseStatusException.
- Bước tái hiện và kết quả đọc code:

| Trường hợp | Cách xử lý hiện tại | HTTP và body thực tế | Có theo ApiError không? |
|---|---|---|---|
| JSON hỏng, ví dụ POST /api/auth/register với body { | Phát sinh HttpMessageNotReadableException; không có handler tương ứng. DefaultHandlerExceptionResolver chuyển lỗi 400 cho cơ chế lỗi mặc định của Spring Boot. | HTTP 400; body lỗi mặc định của Spring Boot gồm timestamp, status, error và path; không có message theo cấu hình mặc định. | Không. |
| ID path sai kiểu, ví dụ GET /api/listings/abc | ListingController nhận ID dạng String, tự parse và ném ResponseStatusException với mã 400; trường hợp này không phát sinh MethodArgumentTypeMismatchException. | HTTP 400; ApiError gồm timestamp, status=400, error=Bad Request, message=Mã tin đăng không hợp lệ. và path=/api/listings/abc. | Có. |
| Thiếu tham số bắt buộc (MissingServletRequestParameterException) | Các controller hiện có không khai báo @RequestParam bắt buộc; mọi query parameter đều không bắt buộc hoặc có giá trị mặc định, nên chưa có endpoint thật để phát sinh ngoại lệ này. Fixture chỉ có trong test dùng @RequestParam bắt buộc để kiểm tra cơ chế Spring. | Với fixture HTTP trong test: HTTP 400; body lỗi mặc định của Spring Boot gồm timestamp, status, error và path. | Không. |
| Vi phạm ràng buộc DB, ví dụ giá vượt numeric(15,2) khi ghi tin | DataIntegrityViolationException không được ApiExceptionHandler xử lý; chưa xác minh bằng PostgreSQL. | Dự kiến HTTP 500; body lỗi mặc định của Spring Boot gồm timestamp, status, error và path. | Không. |
| Lỗi không lường trước ném từ service mock | RuntimeException không được ApiExceptionHandler xử lý; HTTP thử nghiệm xác nhận lỗi được container chuyển tới trang lỗi mặc định của Spring Boot. | HTTP 500; body lỗi mặc định của Spring Boot gồm timestamp, status, error và path. | Không. |

- Kết quả mong đợi của hợp đồng API: các lỗi trên được ánh xạ về cấu trúc ApiError gồm timestamp, status, error, message và path; các kiểm chứng DB vẫn thuộc nhóm 8.
- Test liên quan: AuthHttpContractTest#malformedJsonUsesApiExceptionHandlerErrorFormat (@Disabled); ApiExceptionHandlerCoverageHttpTest#invalidPathIdUsesApiError; ApiExceptionHandlerCoverageHttpTest#missingRequiredRequestParameterUsesApiError (@Disabled); ApiExceptionHandlerCoverageHttpTest#unexpectedServiceExceptionUsesApiError (@Disabled).

### BUG-003: Tin bị từ chối bị xóa khỏi mục Tin của tôi — Đã khắc phục
- Mức độ: High
- Endpoint/Chức năng: Kiểm duyệt tin và xử lý báo cáo tin.
- Bước tái hiện: Admin duyệt/từ chối tin PENDING hoặc xử lý báo cáo bằng REMOVE_LISTING.
- Kết quả cũ: Tin chuyển `REJECTED` rồi bị xóa vĩnh viễn cùng dữ liệu liên quan, nên không xuất hiện trong mục `Bị từ chối`.
- Kết quả mới: Tin giữ nguyên bản ghi, trạng thái `REJECTED` và lý do từ chối; không xuất hiện công khai nhưng có trong mục Tin của tôi.
- Test liên quan: `ListingServiceTest`, `ListingReportServiceTest`, `AdminReportServiceTest`.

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

### OBS-007: Giá tin đăng không có giới hạn trên hoặc giới hạn số chữ số thập phân ở tầng ứng dụng
- Hành vi trong code: CreateListingRequest.price là BigDecimal, có @DecimalMin("0.00") nhưng không có @DecimalMax hoặc kiểm tra scale; Listing.price ánh xạ tới numeric(15,2), nhận giá trị tối đa 9,999,999,999,999.99. Test ListingServiceTest#serviceDoesNotApplyAnUpperPriceLimitBeyondTheDatabaseColumnPrecision dùng 10,000,000,000,000.00 (10^13), vượt giới hạn cột. Service vẫn chấp nhận vì repository được mock; test không xác nhận PostgreSQL có thể ghi giá trị này.
- POST /api/listings với các trường khác hợp lệ và giá vượt 9,999,999,999,999.99 (kể cả JSON 1e308) vượt qua các ràng buộc DTO đang có và dự kiến lỗi tràn số khi ghi PostgreSQL (SQLSTATE 22003), thường được Spring/Hibernate chuyển thành lỗi toàn vẹn dữ liệu như DataIntegrityViolationException. Test mock service không xác nhận được ngoại lệ persistence thực tế. Giá có hơn hai chữ số thập phân không bị từ chối ở tầng ứng dụng; cần kiểm chứng bằng DB cách numeric(15,2) làm tròn khi ghi và giá trị trả về.
- Giá JSON không chuyển được thành BigDecimal gây lỗi đọc request HttpMessageNotReadableException và thường trả HTTP 400 qua xử lý mặc định của Spring; giá bị thiếu/null không qua bean validation, MethodArgumentNotValidException, và ApiExceptionHandler#invalidRequest trả 400. ApiExceptionHandler không xử lý lỗi tràn khi ghi DB nên không ánh xạ thành ApiError; phản hồi không được xử lý dự kiến là HTTP 500.
- Kết luận: nghi vấn, cần xác minh ở nhóm 8. Căn cứ code: CreateListingRequest, Listing.price, ListingService#create, ApiExceptionHandler#invalidRequest, ApiExceptionHandler#responseStatus.
- Test liên quan: ListingServiceTest#serviceDoesNotApplyAnUpperPriceLimitBeyondTheDatabaseColumnPrecision (dùng giá vượt giới hạn numeric của cột; service chấp nhận vì repository được mock).

### OBS-008: Ký tự đại diện LIKE trong SQL không được thoát khỏi từ khóa tìm kiếm
- Hành vi trong code: ListingService#search chèn trực tiếp từ khóa đã chuẩn hóa vào giữa các ký tự % rồi gọi CriteriaBuilder.like; code không thoát % hoặc _. Từ khóa % tạo mẫu %%%, khớp mọi nội dung tìm kiếm khác null theo quy tắc LIKE của SQL. Ký tự _ vẫn đại diện cho một ký tự.
- Mức độ: Low. Cách này có thể làm phạm vi tìm kiếm rộng hơn người dùng mong đợi, nhưng code hiện tại không quy định rằng các ký tự đại diện phải được xem như ký tự thường.
- Test specification: ListingServiceTest#searchTreatsPercentAsUnescapedLikeWildcardInSpecification kiểm tra mẫu %%% bằng Criteria API giả lập, không chạy SQL.

### OBS-009: Bộ đếm lượt xem chi tiết công khai dùng cách đọc rồi ghi lại entity
- Hành vi trong code: ListingService#getActiveListing đọc Listing, gọi Listing#incrementViews và dựa vào JPA dirty checking khi transaction commit. Không có câu lệnh tăng nguyên tử, trường @Version hoặc cơ chế bỏ lượt xem trùng. Mỗi GET /api/listings/{id} công khai thành công đều tăng lượt xem, kể cả người đó gọi lặp lại hoặc người bán tự xem; endpoint không yêu cầu đăng nhập.
- Rủi ro: các request đồng thời có thể cùng đọc một giá trị bộ đếm rồi ghi đè nhau, làm mất lượt tăng. Đây là quan sát từ code; nếu cần, kiểm chứng persistence bằng request DB đồng thời ở nhóm 8.
- Căn cứ code: ListingService#getActiveListing, Listing#incrementViews, Listing (không có @Version).

### OBS-010: API quản trị người dùng trả email
- Hành vi hiện tại: `GET /api/admin/users` tuần tự hóa trường `email` trong `AdminUserResponse`; test HTTP với vai trò ADMIN nhận được email mẫu, không nhận phone hoặc password hash.
- Lý do hợp lý: email giúp quản trị viên nhận diện tài khoản; endpoint nằm dưới `/api/admin/**` và yêu cầu vai trò ADMIN.
- Test liên quan: `ContactDataExposureHttpTest#adminUsersJsonCurrentlyIncludesEmailButNotPhoneOrPasswordHash`.

### OBS-011: Log DEBUG của Spring MVC có thể in `toString()` của DTO
- Hành vi quan sát được: HTTP test ghi `PhoneResponse[phone=0900000001]` và request `CreateListingRequest` ở mức DEBUG qua `RequestResponseBodyMethodProcessor`. Record tự sinh `toString()` từ mọi component; các request nhạy cảm đã rà có email, password, OTP, phone hoặc credential Google.
- Cấu hình đã kiểm tra: các file `application*.properties`/`application*.yml` không đặt `logging.level`; không có `logback*.xml`. Mức console mặc định Spring Boot là `INFO`, nhưng lượt test có cấu hình DEBUG hiệu lực từ runtime. Runner có biến môi trường tên `DEBUG` và cấu hình ứng dụng nạp `.env` tùy chọn; chỉ kiểm tra tên biến, không đọc giá trị hoặc mở `.env`. Vì vậy chưa xác định chính xác nguồn runtime. Chế độ debug của Spring Boot có thể bật thêm một số logger framework mà không đổi mức root ([tài liệu chính thức Spring Boot](https://docs.spring.io/spring-boot/reference/features/logging.html)).
- Phân loại: log DEBUG thực tế chứa số điện thoại nên ghi `OBS`; lượt chạy này không thấy OTP, password, password hash hoặc token. Chỉ ghi `BUG High` nếu log thực tế được xác nhận làm lộ một trong các dữ liệu bí mật đó.
- Test liên quan: `ListingPhoneVerticalSliceTest#activeListingReturnsPhoneThroughSecurityControllerAndRealService`; `ContactDataExposureHttpTest#createListingResponseDoesNotReturnSubmittedPhoneSellerEmailOrPasswordHash`.

### OBS-012: Test tích hợp chưa phát hiện mutation allowlist cho tài khoản khóa
- Hành vi kiểm chứng: thêm tạm route `/api/listings/{id}/phone` vào allowlist trong `JwtAuthenticationFilter`; `ListingPhoneSecurityTest` vẫn xanh, không có test nào đỏ.
- Xử lý: bổ sung `JwtAuthenticationFilterTest#lockedUserCannotUsePhoneEndpoint` để kiểm tra trực tiếp hàm allowlist. Áp dụng lại mutation thì test mới đỏ vì route điện thoại bị cho phép. Mutation đã hoàn nguyên; đây là lỗ hổng độ nhạy của bộ test đã được khắc phục, không phải bug production đang tồn tại.
- Test liên quan: `ListingPhoneSecurityTest#lockedUserCannotRetrieveSellerPhone`; `JwtAuthenticationFilterTest#lockedUserCannotUsePhoneEndpoint`.

### OBS-013: Không thể khóa tài khoản ADMIN bằng API quản trị
- Hành vi hiện tại: PATCH /api/admin/users/{id}/status trả 409 khi tài khoản đích có vai trò ADMIN, bất kể đó là admin đang đăng nhập hay một admin khác.
- Rủi ro cần cân nhắc: nếu cần thu hồi khẩn cấp một tài khoản ADMIN bị chiếm quyền, endpoint này không thể khóa tài khoản đó. Chưa có yêu cầu sản phẩm quy định cách quản trị viên thu hồi quyền lẫn nhau nên chưa phân loại là bug.
- Test liên quan: AdminControllerHttpTest#adminCannotLockSelfOrAnotherAdminAccount.

### OBS-014: Chưa có nhật ký kiểm toán cho thao tác ghi của admin
- Kết quả đọc code: không tìm thấy audit service, bảng audit, sự kiện audit hoặc lệnh ghi log chứa người thực hiện và thời điểm cho việc khóa user, duyệt/từ chối tin, xử lý báo cáo hay tạo danh mục. Một số entity có thời điểm tạo/cập nhật dữ liệu, nhưng không lưu người admin thực hiện và không tạo bản ghi lịch sử thao tác.
- Phân loại: quan sát theo yêu cầu kiểm tra code; không sửa production và chưa gán bug nghiệp vụ.

### OBS-015: DTO bản nháp trả số điện thoại ngoài allowlist trong workbook
- Hành vi hiện tại: `GET /api/listings/draft` trả `ListingDraftRequest`, gồm trường `phone`; reflection allowlist hiện cho phép `ListingDraftRequest#phone`.
- Khác biệt: TC-CTC-008 chỉ liệt kê `PhoneResponse.phone`, `AuthResponse.accessToken/tokenType`, `UserSummary.email` và `AdminUserResponse.email`.
- Lý do hành vi có thể hợp lý: bản nháp chỉ dành cho người dùng đã xác thực và lưu thông tin liên hệ do chính họ nhập. Chưa có xác nhận rằng trường này phải bị loại khỏi response; không sửa production và không coi đây là lỗi bảo mật công khai.
- Test liên quan: `ContactDataExposureHttpTest#everySensitiveResponseDtoFieldHasAnExplicitAllowlistReason`; `ContactDataExposureHttpTest#draftResponseMayReturnTheCurrentOwnersContactPhone`.
