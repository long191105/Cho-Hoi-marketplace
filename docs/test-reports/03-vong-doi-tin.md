# Nhóm 3: Vòng đời tin đăng

## Case đã có

| Hành vi | Test đã có | Phần đã được kiểm tra |
|---|---|---|
| Tạo tin, ảnh bìa/thư viện, quà tặng | ListingServiceTest#createListingPersistsCoverFirstImage, createGiveawayListingPersistsFreePriceAndGiveawayFlag, giveawayListingCannotHaveACharge, createListingRejectsMoreThanTenImages | Thứ tự ảnh, quà tặng giá 0, từ chối quà tặng có giá và giới hạn 10 ảnh; chưa kiểm tra status PENDING và chưa có HTTP validation khi tạo tin |
| URL ảnh | ListingServiceTest#createRejectsImageValuesThatAreNotHttpsUrls | Đã có HTTP, data, javascript, FTP, thiếu scheme/host, blob và ảnh có khoảng trắng |
| Duyệt tin và dọn dữ liệu | moderationNotifiesSellerAboutApprovedListing, moderationNotifiesSellerAboutRejectedListing, rejectingListingAlsoDeletesConversationNotificationsAndConversations, rejectedListingCleanupCannotBeUsedForAnotherStatus | Đã kiểm tra thông báo, xóa tin khi từ chối và dọn report/notification/conversation; còn thiếu trạng thái sau duyệt, tin không ở PENDING và ID không tồn tại |
| Email duyệt tin | UserNotificationServiceTest#publishesEmailEventWhenListingIsApproved, savesWebsiteNotificationAndPublishesEmailAfterModerationOutcome; ListingModerationEmailListenerTest#doesNotPropagateEmailFailureAfterModerationCommit | Đã kiểm tra event ACTIVE/REJECTED và lỗi gửi email không truyền ngược |
| PATCH trạng thái và xóa tin | memberCannotApproveOwnPendingListing, memberMustConfirmSaleInTheBuyerConversation, memberCanRemoveOwnHiddenListingWithoutDeletingConversationData, memberCanRemoveOwnSoldListingWithoutDeletingConversationData, memberCannotDeleteListingThatIsNotHidden, memberCanPermanentlyDeleteOwnRejectedListing | Đã có một số chuyển trạng thái và xóa; còn thiếu ma trận đầy đủ cùng các trạng thái PENDING/EXPIRED/DELETED khi xóa |
| Bản nháp | ListingDraftServiceTest#savesAndRestoresAnIncompleteDraftForTheCurrentUser, deletesTheCurrentUsersDraft; ListingServiceTest#createListingPersistsCoverFirstImageGallery | Đã lưu bản nháp thiếu trường, xóa bản nháp và xóa bản nháp sau khi tạo tin; chưa kiểm tra ghi đè |
| /mine, tìm kiếm và chi tiết công khai | Các test trước đó kiểm tra page/size, condition và minPrice > maxPrice | Chưa có lọc status cho /mine, chuẩn hóa tìm kiếm hoặc kiểm tra hiển thị chi tiết theo status |

ListingServiceTest có 56 test trước nhóm này (51 test gốc và 5 test IDOR); các test cũ được giữ nguyên.

## Bổ sung

- Thêm 100 lượt test: ListingServiceTest tăng 56→140 lượt (ma trận PATCH tạo 49 trường hợp), ListingDraftServiceTest tăng 5→6; ListingLifecycleHttpTest có 15 trường hợp. Không sửa test cũ hoặc code production.
- Tạo tin: HTTP với security chain thật và service mock kiểm tra body thiếu/sai, title dưới 10/trên 150, description dưới 20/trên 2000, giá âm, hơn 10 ảnh; 401 khi thiếu token, 423 khi tài khoản khóa và 201 với body hợp lệ. Test service kiểm tra PENDING, giá thường bằng 0, category không tồn tại và giá vượt precision DB được service chấp nhận.
- URL ảnh: giữ các test service hiện có cho http:, javascript:, data:, URL thiếu scheme/host và nhiều dạng không hợp lệ.
- Chi tiết công khai: chỉ ACTIVE trả dữ liệu và tăng views; PENDING, HIDDEN, SOLD, REJECTED, EXPIRED, DELETED trả 404. Search specification kiểm tra điều kiện status = ACTIVE bằng Criteria mock, không chạy SQL.
- Duyệt tin: duyệt PENDING đổi thành ACTIVE; ACTIVE/HIDDEN/SOLD/REJECTED/EXPIRED/DELETED và ID không tồn tại bị từ chối đúng mã lỗi. Test từ chối xác nhận tin bị xóa và không còn xem công khai.
- PATCH status: ma trận 7 trạng thái hiện tại × 7 trạng thái đích. Chỉ ACTIVE→HIDDEN, HIDDEN→ACTIVE và ACTIVE→ACTIVE thành công; HIDDEN→HIDDEN cùng chuyển từ PENDING/SOLD/REJECTED/EXPIRED/DELETED trả 409; đích khác ACTIVE/HIDDEN trả 400. HTTP test kiểm tra status null và enum sai trả 400.
- Xóa: HIDDEN/SOLD được soft-remove; REJECTED bị hard-delete cùng report/notification/conversation liên quan theo các test đã có; ACTIVE/PENDING/EXPIRED/DELETED trả 409. Không lặp test về giữ hội thoại khi xóa tin SOLD.
- /mine: status hợp lệ lọc đúng; DELETED trả trang rỗng theo code; status sai và size 101 trả 400; size 100 được chấp nhận.
- Bản nháp: lưu lần hai ghi đè dữ liệu trước; test lưu bản nháp thiếu trường đã có. Tạo tin đã kiểm tra xóa bản nháp của seller.
- Tìm kiếm: ArgumentCaptor lấy specification và pageable; kiểm tra trim/lowercase keyword, trim category/location, keyword trắng không thành filter, keyword 4096 ký tự không bị cắt, giá âm được truyền nguyên vẹn, sort lạ dùng createdAt DESC, page/size và status ACTIVE. Test minPrice > maxPrice, page âm, size 0/>100 đã có từ trước.
- JSON công khai: HTTP xác nhận ListingResponse không chứa số điện thoại, email seller hoặc password hash.
- Đọc lại lỗi API và kiểm tra HTTP với service mock, security chain thật, không kết nối DB: ID path sai kiểu, tham số query bắt buộc qua fixture chỉ dành cho test, và ngoại lệ không lường trước từ ListingService. Có test mô tả body Spring hiện tại và test hợp đồng ApiError được đánh dấu @Disabled theo BUG-002. Không có controller production mới.
- Thêm ListingServiceTest#searchTreatsPercentAsUnescapedLikeWildcardInSpecification theo kết quả đọc code; kiểm tra pattern qua Criteria mock, không chạy SQL.

## Kiểm chứng đột biến

Các mutation được chạy trên nhánh tạm tmp/mutation-check, mỗi lần chỉ đổi một hành vi production. Sau mỗi lần chạy test mục tiêu, source được khôi phục trước mutation kế tiếp. Không mutation nào được commit; nhánh tạm đã xóa và công việc trở lại long.

| Mutation | Kết quả test mục tiêu | Kết luận |
|---|---|---|
| Bỏ điều kiện ACTIVE khỏi tìm kiếm công khai | ListingServiceTest#searchNormalizesKeywordCategoryLocationAndFallsBackForUnknownSort và #searchTreatsWhitespaceOnlyKeywordAsNoKeywordFilter thất bại do thiếu điều kiện ACTIVE | Đã bắt được |
| Cho phép duyệt tin không ở PENDING | ListingServiceTest#moderationRejectsListingsThatAreNoLongerPending thất bại với cả sáu status không hợp lệ | Đã bắt được |
| Cho SOLD làm status đích của PATCH | ListingServiceTest#patchStatusUsesCurrentStatusAndAllowedTargets và #memberMustConfirmSaleInTheBuyerConversation thất bại | Đã bắt được |
| Cho phép HIDDEN chuyển sang HIDDEN | ListingServiceTest#patchStatusUsesCurrentStatusAndAllowedTargets thất bại ở trường hợp đó | Đã bắt được |
| Cho phép xóa tin ACTIVE | ListingServiceTest#memberCannotDeleteListingThatIsNotHidden thất bại do không ném conflict | Đã bắt được |
| Tạo tin ở trạng thái ACTIVE | ListingServiceTest#newlyCreatedListingStartsPendingAndZeroPriceIsAllowedForRegularListing thất bại vì status không còn là PENDING | Đã bắt được |
| Không xóa tin bị từ chối | ListingServiceTest#rejectingListingAlsoDeletesConversationNotificationsAndConversations và #rejectedPendingListingIsDeletedAndCannotBeViewedPublicly thất bại do thiếu xóa/dọn dữ liệu | Đã bắt được |
| Thêm sellerEmail vào DTO công khai | ListingLifecycleHttpTest#publicListingJsonOmitsPhoneEmailAndPasswordHash thất bại vì response có sellerEmail | Đã bắt được |

Cả tám mutation đều bị test phát hiện; không thiếu test do mutation. Test wildcard bổ sung theo yêu cầu rà soát code, không phải để bù mutation lọt.

## Kết quả đọc code

- Giá tin: CreateListingRequest.price là BigDecimal, có @DecimalMin("0.00") nhưng không có @DecimalMax hoặc kiểm tra scale; Listing.price dùng numeric(15,2), tối đa 9,999,999,999,999.99. Giá cao hơn giới hạn, gồm JSON 1e308, qua được các ràng buộc DTO hiện có và dự kiến gây tràn số PostgreSQL (SQLSTATE 22003), thường được Spring/Hibernate chuyển thành DataIntegrityViolationException. ApiExceptionHandler không xử lý ngoại lệ này; dự kiến HTTP 500 và body lỗi mặc định Spring Boot, không phải ApiError. Chưa xác nhận bằng DB. Giá có hơn hai chữ số thập phân cũng không bị từ chối ở tầng ứng dụng; cần xác minh cách DB làm tròn.
- Test ListingServiceTest#serviceDoesNotApplyAnUpperPriceLimitBeyondTheDatabaseColumnPrecision dùng 1,000,000,000,000.00, vẫn thấp hơn giới hạn cột; tên test và kết luận cũ rằng giá trị này vượt precision là sai.
- JSON không chuyển được thành BigDecimal gây HttpMessageNotReadableException; handler không bắt ngoại lệ này. Spring trả HTTP 400 qua xử lý mặc định, body lỗi Spring Boot không theo ApiError. Giá thiếu/null gây MethodArgumentNotValidException và ApiExceptionHandler#invalidRequest trả 400 với ApiError.
- ID path: ListingController khai báo id là String và tự parse. GET /api/listings/abc ném ResponseStatusException 400, không phải MethodArgumentTypeMismatchException; ApiExceptionHandler trả ApiError với status 400, error Bad Request, message “Mã tin đăng không hợp lệ.” và path /api/listings/abc.
- Thiếu query parameter: các controller hiện có chỉ khai báo @RequestParam không bắt buộc hoặc có defaultValue; không có endpoint đang chạy để phát sinh MissingServletRequestParameterException. Test dùng một route fixture trong test để xác nhận phản hồi mặc định 400 của Spring; fixture này không thêm route production.
- DataIntegrityViolationException và RuntimeException không được ApiExceptionHandler xử lý. Server trả HTTP 500 qua trang lỗi mặc định Spring Boot với timestamp, status, error và path; không có cấu trúc ApiError. Trường hợp lỗi DB vẫn cần xác minh với PostgreSQL ở nhóm 8.
- ListingService#search bọc keyword chuẩn hóa bằng % rồi gọi CriteriaBuilder.like, không escape % hoặc _. Keyword % tạo mẫu %%%, khớp mọi text khác null theo quy tắc SQL LIKE; _ vẫn là ký tự đại diện một ký tự.
- ListingService#getActiveListing đọc Listing, gọi Listing#incrementViews và dựa vào JPA dirty checking khi transaction commit. Không có câu tăng nguyên tử, @Version hoặc chặn lượt xem trùng. Mọi GET /api/listings/{id} công khai thành công đều tăng lượt xem, gồm request lặp lại và người bán tự xem; request đồng thời có thể làm mất lượt tăng.

## Quan sát/bug liên quan

- BUG-002, mức Medium: ApiExceptionHandler chỉ xử lý ba loại ngoại lệ đã liệt kê; các trường hợp JSON hỏng, thiếu tham số bắt buộc, vi phạm DB và lỗi không lường trước không tạo ApiError. ID path sai kiểu là ngoại lệ: code tự chuyển thành ResponseStatusException và hiện trả ApiError đúng.
- OBS-007: chưa có giới hạn trên hoặc giới hạn scale của giá ở tầng ứng dụng; giá vượt cột numeric và cách DB làm tròn cần nhóm 8 xác minh. Giá fixture 1,000,000,000,000.00 không vượt giới hạn cột.
- OBS-008, mức Low: ký tự % và _ trong keyword đang được hiểu theo nghĩa ký tự đại diện SQL LIKE; chưa có đặc tả yêu cầu phải tìm theo ký tự nguyên văn.
- OBS-009: bộ đếm lượt xem dùng entity read-modify-write; nguy cơ mất lượt tăng khi request DB chạy đồng thời, có thể kiểm chứng ở nhóm 8.

## Kết quả chạy (suite: 556 test, 0 fail, 3 skipped, 3 lần)

- Chạy toàn bộ suite bằng mvnw.cmd test với JDK 21 ba lần liên tiếp; mỗi lần 556 test, 0 fail, 0 error, 3 skipped. Tổng 1.668 lượt test, 0 fail, 9 lượt skipped.
- Mỗi lượt gồm 1 test malformed JSON từ trước và 2 test kỳ vọng ApiError đang @Disabled theo BUG-002.

## Chưa bao phủ

- Không chạy DB/SQL thật trong nhóm này. Tràn giá numeric(15,2), DataIntegrityViolationException và cách PostgreSQL làm tròn giá cần kiểm chứng ở nhóm 8.
- Không kiểm tra việc lộ dữ liệu liên hệ ngoài xác nhận JSON DTO công khai không có phone/email/hash; quyền xem số điện thoại thuộc nhóm 4.
- Không kiểm tra tính đúng của bộ đếm khi có ghi DB đồng thời; việc này cần nhóm 8.
- Không có endpoint production khai báo query parameter bắt buộc; lỗi MissingServletRequestParameterException chỉ được tái hiện bằng fixture test-only.


## Hoàn tất nhóm workbook: Vòng đời tin (TC-LST-001–028)

- Xử lý 28 case được duyệt: 28 Pass, 0 Fail, 0 Không thể, 0 Skipped. Có 20 case khớp test hiện có và 8 case cần bổ sung test. Không có dòng Chính sách nào của nhóm bị bỏ qua do cột L trống. Hai case Chính sách đã duyệt ghi nhận hành vi hiện tại ở TC-LST-016 và TC-LST-026; OBS-003/OBS-004 đã có trong BUGS.md, không phân loại lại thành bug.
- Thêm 10 phương thức test mới; gắn tag cho 41 phương thức test, tổng cộng 53 thẻ `@Tag`. Đủ tag TC-LST-001 đến TC-LST-028. Lệnh rà tag: `rg -n 'TC-LST-' backend/demo/src/test/java`.
- Sáu lớp test mới/sửa đã chạy liên tiếp ba lượt: ListingLifecycleHttpTest (25/lượt), ListingPhoneVerticalSliceTest (18/lượt), ListingServiceTest (141/lượt), ListingDraftServiceTest (7/lượt), UserNotificationServiceTest (7/lượt), ListingModerationEmailListenerTest (1/lượt); tất cả 0 fail, 0 error.
- Toàn suite chạy đúng một lần: 632 test, 0 fail, 0 error, 4 skipped.
- Kết quả thực tế và tên test đã ghi ở cột M–Q trong workbook. Các test tìm kiếm dùng mock Criteria/repository; không chạy truy vấn PostgreSQL. TC-LST-002 xác nhận service tạo tiêu chí status ACTIVE và controller trả response search chứa ACTIVE; nội dung lọc SQL thực tế chưa được kiểm chứng bằng PostgreSQL.
- Chưa phát hiện khác biệt so với kỳ vọng đã duyệt; không thêm mục BUG/OBS mới. Báo cáo được ghi UTF-8.
