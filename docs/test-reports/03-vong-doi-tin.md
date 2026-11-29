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

The initial group 03 notes below predate step phụ 03b. This step confirms all eight mutations are caught and adds OBS-008/OBS-009. The earlier numeric bound recorded for OBS-007 was incorrect; the corrected column limit and code-reading conclusion appear below and in `BUGS.md`.

## Kết quả ban đầu của nhóm 03

Before step phụ 03b added one specification test, the full suite ran 3 times with 550 tests each (0 failures, 0 errors, 1 skipped). Current step phụ 03b results are recorded at the end of this report.

Không chạy kiểm tra dữ liệu liên hệ ngoài việc xác nhận JSON DTO công khai không có phone/email/hash; quyền truy cập số điện thoại thuộc nhóm 4. Không dùng DB/SQL thật.


## Kiểm chứng đột biến

Mutation checks ran on temporary branch `tmp/mutation-check`, one production mutation at a time. After each targeted class run, `git checkout -- .` restored the source before the next mutation. No mutation was committed; the temporary branch was deleted and work returned to `long`.

| Mutation | Targeted test result | Outcome |
|---|---|---|
| a. Remove ACTIVE predicate from public search | `ListingServiceTest#searchNormalizesKeywordCategoryLocationAndFallsBackForUnknownSort`; `#searchTreatsWhitespaceOnlyKeywordAsNoKeywordFilter` failed because expected ACTIVE predicate was absent. | Caught |
| b. Allow moderation of non-PENDING listing | `ListingServiceTest#moderationRejectsListingsThatAreNoLongerPending` failed for all six non-PENDING statuses. | Caught |
| c. Allow SOLD as PATCH status target | `ListingServiceTest#patchStatusUsesCurrentStatusAndAllowedTargets` failed for invalid target combinations; `#memberMustConfirmSaleInTheBuyerConversation` also failed because PATCH accepted SOLD and reached an unstubbed conversation lookup. | Caught |
| d. Allow HIDDEN to HIDDEN | `ListingServiceTest#patchStatusUsesCurrentStatusAndAllowedTargets` failed for the HIDDEN-to-HIDDEN case. | Caught |
| e. Allow deleting ACTIVE listing | `ListingServiceTest#memberCannotDeleteListingThatIsNotHidden` failed because no conflict was thrown. | Caught |
| f. Create listing as ACTIVE | `ListingServiceTest#newlyCreatedListingStartsPendingAndZeroPriceIsAllowedForRegularListing` failed on expected PENDING status. | Caught |
| g. Do not delete rejected listing | `ListingServiceTest#rejectingListingAlsoDeletesConversationNotificationsAndConversations` and `#rejectedPendingListingIsDeletedAndCannotBeViewedPublicly` failed on missing cleanup/deletion. | Caught |
| h. Add sellerEmail to public DTO | `ListingLifecycleHttpTest#publicListingJsonOmitsPhoneEmailAndPasswordHash` failed because response included sellerEmail. | Caught |

All eight mutations were caught; no mutation gap required a test. Existing tests were not edited. The additional wildcard specification test below was requested by the read-only code review, not by an uncaught mutation.

## Kết quả đọc code

- (i) `ListingService#search` builds a LIKE pattern by wrapping the normalized keyword in `%` and does not escape `%` or `_`. Therefore `%` becomes `%%%`, matching any non-null searchable text under SQL LIKE semantics. This is recorded as Low severity `OBS-008` in `BUGS.md`. Added `ListingServiceTest#searchTreatsPercentAsUnescapedLikeWildcardInSpecification`; it checks the pattern via mocked Criteria APIs and does not use SQL.
- (ii) `CreateListingRequest.price` is `BigDecimal` with `@DecimalMin("0.00")` and no upper bound or scale constraint; `Listing.price` is `numeric(15,2)`, whose maximum is `9,999,999,999,999.99`. For `POST /api/listings` with all other required fields valid, a larger price, including JSON `1e308`, passes visible validation and is expected to overflow on PostgreSQL write (SQLSTATE 22003, typically mapped to `DataIntegrityViolationException` by Spring/Hibernate); `ApiExceptionHandler` has no handler for that exception, so it does not produce its structured ApiError and the expected unhandled status is 500. More than two fractional digits are not rejected in Java; actual DB rounding/response behavior needs PostgreSQL verification. A non-coercible JSON value fails Jackson request binding and ordinarily returns 400 through default Spring handling (`HttpMessageNotReadableException`); missing/null price is bean-validation 400 through `ApiExceptionHandler#invalidRequest`. These persistence outcomes are code-based expectations, not DB-observed results. `OBS-007` is updated and marked **BUG nghi v?n, x?c minh ? nh?m 8**. Note: the existing precision test uses `1,000,000,000,000.00`, which is inside `numeric(15,2)` and its old interpretation was incorrect.
- (iii) `ListingService#getActiveListing` calls `Listing#incrementViews` on the loaded entity and relies on transactional JPA dirty checking; this is read-modify-write, not an atomic counter update. There is no repeated-view deduplication: every public detail request increments, including same-person repeats and seller views. Concurrent lost updates are possible; recorded as `OBS-009`.

## Kết quả từ chạy toàn bộ suite

Ran from `backend/demo` using `.\mvnw.cmd test` with JDK 21, three consecutive times. Each run: **551 tests, 0 failures, 0 errors, 1 skipped**. Total: **1,653 test executions, 0 failures, 3 skipped**. These totals include the new wildcard specification test. No database was used.
