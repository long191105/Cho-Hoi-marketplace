# Nhóm 3: Vòng đời tin đăng

## Coverage đã có trước nhóm 3

| Hành vi | Test đã có | Phần đã được kiểm tra |
|---|---|---|
| Tạo tin, ảnh bìa/thư viện, quà tặng | `ListingServiceTest#createListingPersistsCoverFirstImageGallery`, `createGiveawayListingPersistsFreePriceAndGiveawayFlag`, `giveawayListingCannotHaveACharge`, `createListingRejectsMoreThanTenImages` | Lưu ảnh thứ tự đúng, free giveaway, giveaway có giá bị từ chối, giới hạn 10 ảnh; chưa assert status PENDING và chưa có HTTP validation create |
| URL ảnh | `ListingServiceTest#createRejectsImageValuesThatAreNotHttpsUrls` | Đã có HTTP, data, javascript, FTP, thiếu scheme/host, blob và ảnh có khoảng trắng |
| Moderation và dọn dữ liệu | `moderationNotifiesSellerAboutApprovedListing`, `moderationNotifiesSellerAboutRejectedListing`, `rejectingListingAlsoDeletesConversationNotificationsAndConversations`, `rejectedListingCleanupCannotBeUsedForAnotherStatus` | Đã có notify, hard delete khi reject, dọn report/notification/conversation; còn thiếu trạng thái sau approve, non-PENDING và ID không tồn tại |
| Email moderation | `UserNotificationServiceTest#publishesEmailEventWhenListingIsApproved`, `savesWebsiteNotificationAndPublishesEmailAfterModerationOutcome`, `ListingModerationEmailListenerTest#doesNotPropagateEmailFailureAfterModerationCommit` | Đã kiểm tra event ACTIVE/REJECTED và lỗi gửi email không truyền ngược |
| Status PATCH và xóa | `memberCannotApproveOwnPendingListing`, `memberMustConfirmSaleInTheBuyerConversation`, `memberCanRemoveOwnHiddenListingWithoutDeletingConversationData`, `memberCanRemoveOwnSoldListingWithoutDeletingConversationData`, `memberCannotDeleteListingThatIsNotHidden`, `memberCanPermanentlyDeleteOwnRejectedListing` | Đã có một số chuyển/xóa; thiếu ma trận trạng thái đầy đủ và các trạng thái PENDING/EXPIRED/DELETED khi xóa |
| Draft | `ListingDraftServiceTest#savesAndRestoresAnIncompleteDraftForTheCurrentUser`, `deletesTheCurrentUsersDraft`, `ListingServiceTest#createListingPersistsCoverFirstImageGallery` | Đã lưu draft chưa đủ trường, xóa draft và xóa draft sau khi tạo tin; chưa kiểm tra ghi đè |
| `/mine`, search và public detail | Các test trước đó có validate page/size, condition, `minPrice > maxPrice`; chưa có status filter mine, search chuẩn hóa hoặc public visibility theo status | Bổ sung các nhánh còn thiếu |

Ghi chú: `ListingServiceTest` có 56 test trước nhóm này (51 test gốc cộng 5 test IDOR). Các test đã có được giữ nguyên.

## Bổ sung

- Thêm **100 lượt test**: `ListingServiceTest` tăng 56→140 lượt (ma trận PATCH sinh 49 trường hợp), `ListingDraftServiceTest` tăng 5→6; thêm `ListingLifecycleHttpTest` với 15 trường hợp. Không sửa test cũ hoặc code production.
- Tạo tin: HTTP với security chain thật và service mock kiểm tra body thiếu/sai, title dưới 10/trên 150, description dưới 20/trên 2000, giá âm, hơn 10 ảnh; 401 khi thiếu token, 423 khi account khóa, và 201 cho body hợp lệ. Service kiểm tra PENDING, giá thường bằng 0, category không tồn tại và ghi nhận giá vượt precision DB được service chấp nhận.
- URL ảnh: giữ các test service hiện có; chúng đã bao gồm `http:`, `javascript:`, `data:`, thiếu scheme/host và nhiều dạng URL không hợp lệ.
- Public detail: chỉ ACTIVE trả dữ liệu và tăng views; PENDING, HIDDEN, SOLD, REJECTED, EXPIRED, DELETED trả 404. Search specification được chạy với Criteria mock để kiểm tra điều kiện bắt buộc `status = ACTIVE` mà không chạy SQL.
- Moderation: approve PENDING đổi thành ACTIVE; ACTIVE/HIDDEN/SOLD/REJECTED/EXPIRED/DELETED và ID không tồn tại bị từ chối đúng mã lỗi. Reject PENDING đã có test delete/dọn liên quan; test mới xác nhận public lookup sau đó là 404.
- PATCH status: ma trận 7 trạng thái hiện tại × 7 trạng thái đích. Chỉ ACTIVE→HIDDEN, HIDDEN→ACTIVE và ACTIVE→ACTIVE thành công; HIDDEN→HIDDEN và chuyển từ PENDING/SOLD/REJECTED/EXPIRED/DELETED trả 409; đích khác ACTIVE/HIDDEN trả 400. HTTP test kiểm tra status `null` và enum không hợp lệ trả 400.
- DELETE: HIDDEN/SOLD được soft-remove; REJECTED bị hard-delete kèm dọn report/notification/conversation theo các test đã có; ACTIVE/PENDING/EXPIRED/DELETED trả 409. Không lặp test đã có về giữ hội thoại khi xóa tin SOLD.
- `/mine`: status hợp lệ lọc theo đúng status; DELETED trả trang rỗng theo code; status sai và size 101 trả 400; size 100 được chấp nhận.
- Draft: lưu lần hai ghi đè dữ liệu trước; test lưu draft thiếu trường đã có. Create listing đã có verify xóa draft của seller.
- Search: ArgumentCaptor lấy specification và pageable; kiểm tra trim/lowercase keyword, trim category/location, keyword trắng không thành filter, keyword 4096 ký tự không bị cắt, giá âm truyền nguyên vẹn, sort lạ dùng `createdAt DESC`, page/size và filter status ACTIVE. Test `minPrice > maxPrice`, page âm, size 0/>100 đã có từ trước.
- Public JSON: HTTP kiểm tra ListingResponse không chứa số điện thoại, email seller hay password hash.

## Hành vi cần xác nhận

Không phát hiện bug bảo mật hay lỗi nghiệp vụ đã được xác định chắc chắn. `BUGS.md` được bổ sung OBS-003 đến OBS-007, không thêm BUG hoặc test Disabled:

- Code nhận ACTIVE→ACTIVE (idempotent) với 200, dù prompt mô tả mọi chuyển trùng là 409; HIDDEN→HIDDEN là 409. Test giữ hành vi code và ghi nhận đây là khác biệt chính sách cần xác nhận.
- Sort không hỗ trợ fallback về newest thay vì 400; giá search âm được chuyển vào specification; keyword không có giới hạn độ dài. Test ghi nhận hành vi và không áp đặt chính sách chưa có.
- DTO/service không có DecimalMax. Cột listing khai báo `numeric(15,2)` nên biên biểu diễn là 999,999,999,999.99; service test với 1,000,000,000,000.00 vẫn chấp nhận do repository được mock. Không kết luận lỗi khi ghi DB hoặc kiểm tra SQL trong nhóm này; cần xác minh ở nhóm 8.

## Kết quả

Chạy từ `backend/demo` bằng `.\mvnw.cmd test` với JDK 21. Toàn bộ suite chạy **3 lần liên tiếp**, mỗi lần **550 test, 0 failures, 0 errors, 1 skipped**; tổng **1.650 lượt test, 0 fail, 3 skipped**. Số lượng vượt baseline 450 thêm đúng 100 test lượt của nhóm này.

Không chạy kiểm tra dữ liệu liên hệ ngoài việc xác nhận JSON DTO công khai không có phone/email/hash; quyền truy cập số điện thoại thuộc nhóm 4. Không dùng DB/SQL thật.
