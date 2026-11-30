# Nhóm 5: Quản trị

## Case đã có

| Ca | Đã có ở test nào | Kỳ vọng / cách xử lý |
|---|---|---|
| Duyệt tin PENDING, thông báo chủ tin, từ chối và xóa dữ liệu liên quan, tin thiếu hoặc không còn PENDING | `ListingServiceTest#moderationApprovesPendingListingAndChangesItsStatus`, `#moderationNotifiesSellerAboutApprovedListing`, `#moderationNotifiesSellerAboutRejectedListing`, `#rejectingListingAlsoDeletesConversationNotificationsAndConversations`, `#moderationReturnsNotFoundForMissingListing`, `#moderationRejectsListingsThatAreNoLongerPending` | Đã phủ ở nhóm 3; không viết lặp. |
| Email lỗi không làm hỏng kết quả kiểm duyệt | `ListingModerationEmailListenerTest#doesNotPropagateEmailFailureAfterModerationCommit` | Đã phủ; không viết lặp. |
| Phân quyền theo vai trò của các route admin | `SecurityRouteMatrixTest#explicitPolicyTableCoversEveryLiveRestHandlerMapping`, `#enforcesRoutePolicyWithRealSecurityFilters` | Chỉ xác nhận bảng có đủ 12 route admin; không lặp 401/403. |
| Đăng nhập bằng mật khẩu khi user bị khóa | `AuthServiceAdditionalTest#passwordLoginUsesSameFailureForUnknownWrongPasswordAndLockedAccounts` | Đã phủ ở nhóm 1; chỉ liên kết, không lặp. |
| Token cũ của user bị khóa tại route hạn chế | `SecurityRouteMatrixTest#enforcesRoutePolicyWithRealSecurityFilters` | Ma trận kiểm tra user khóa và mã 423 theo route; chỉ liên kết, không lặp. |
| Báo cáo tin: REMOVE_LISTING và LOCK_USER | `ListingReportServiceTest#removeListingResolvesReportAndRejectsListing`, `#lockUserResolvesReportAndLocksListingOwner` | Đã có trạng thái báo cáo và thao tác chính; bổ sung DISMISS, lỗi thiếu/lặp và kiểm tra giữ tin bị gỡ theo yêu cầu. |
| Chuyển trạng thái báo cáo user và thông báo | `UserReportServiceTest#acceptingReportMovesItIntoProcessingWithoutLockingTheReportedUser`, `#confirmingViolationLocksAccountAndStartsInvestigation`, `#rejectingReviewedReportRequiresReasonAndNotifiesReporter`, `#finalClearUnlocksAccountAndNotifiesBothParties`, `#updateAdminStatusResolvesReportAndRecalculatesFlag`; `UserNotificationServiceTest` | Các chuyển trạng thái hợp lệ và thông báo đã có; bổ sung tìm kiếm admin, báo cáo không tồn tại, chuyển lặp và trạng thái đích không hợp lệ. |
| Danh mục công khai và dữ liệu email trong trang admin | `JwtHttpAuthenticationTest#invalidBearerDoesNotBreakPublicCategories`; `ContactDataExposureHttpTest#adminUsersJsonCurrentlyIncludesEmailButNotPhoneOrPasswordHash` | Route công khai đã được kiểm tra; email admin đã ghi ở OBS-010 trong báo cáo nhóm 4, không lặp test hoặc nội dung OBS. |

`SecurityRouteMatrixTest` có đủ 12 route admin: `GET /api/admin/listings`, `POST /api/admin/listings/{id}/approve`, `POST /api/admin/listings/{id}/reject`, `GET /api/admin/users`, `PATCH /api/admin/users/{id}/status`, `GET /api/admin/reports`, `PATCH /api/admin/reports/{id}`, `GET /api/admin/user-reports`, `PATCH /api/admin/user-reports/{id}`, `GET /api/admin/stats`, `GET /api/admin/categories`, `POST /api/admin/categories`. Test còn so sánh toàn bộ bảng với 49 handler REST đang chạy.

## Bổ sung

Thêm 27 ca trong năm lớp test; 26 chạy, một ca hồi quy bị vô hiệu hóa theo BUG-003:

| Lớp test | Ca được bổ sung |
|---|---|
| `ListingAdminSearchTest` | Lọc danh sách admin theo trạng thái và phân trang; bộ đếm tin ACTIVE/PENDING đọc đúng trạng thái từ repository. |
| `AdminControllerHttpTest` | Chuyển tiếp lọc/phân trang danh sách tin; lọc user theo từ khóa và trả trang; khóa/mở khóa member; chặn khóa chính admin và admin khác; trạng thái user sai trả 400; kiểm tra từng nguồn số liệu thống kê; lý do từ chối tin bắt buộc; action báo cáo và trạng thái báo cáo user không hợp lệ trả 400; tạo danh mục và đọc danh mục mới qua API công khai; tên danh mục rỗng/quá dài trả 400. |
| `AdminReportServiceTest` | Tìm kiếm báo cáo tin/user theo trạng thái và trang; bộ đếm báo cáo mở gồm báo cáo tin OPEN cùng báo cáo user PENDING, REVIEWED, INVESTIGATING; DISMISS; báo cáo thiếu 404; xử lý lại báo cáo đã đóng 409; trạng thái đích PENDING của báo cáo user trả 400; ca hồi quy giữ tin REMOVE_LISTING ở REJECTED đang bị vô hiệu hóa do BUG-003. |
| `CategoryServiceTest` | Chuẩn hóa tên, tạo slug, danh mục mới xuất hiện trong controller công khai, tên trùng trả 409 và tên không tạo được slug trả 400. |
| `CategoryInitializerTest` | Bảng trống tạo đúng bảy danh mục mặc định; chạy lại không lưu trùng. |

Không sửa mã production hoặc `pom.xml`.

## Kết quả đọc code

- Bảng quyền trong `SecurityRouteMatrixTest` đã có đủ 12 route admin như liệt kê ở trên; không thêm test 401/403 theo vai trò.
- `RejectListingRequest.reason` có `@NotBlank` và giới hạn 500 ký tự; lý do từ chối tin là bắt buộc. HTTP test xác nhận lý do trắng trả 400.
- `AdminController#updateUserStatus` chặn mọi yêu cầu khóa tài khoản có role ADMIN bằng 409. Code không phân biệt admin đang gọi với admin đích; vì vậy cả tự khóa và khóa admin khác đều bị chặn.
- Tài khoản bị khóa đăng nhập bằng mật khẩu bị từ chối theo test nhóm 1; JWT filter nạp lại trạng thái hiện thời từ DB và ma trận route kiểm tra 423 cho thao tác hạn chế. Nhóm này chỉ liên kết các test đó.
- `ListingReportService#process` chỉ nhận báo cáo tin OPEN. DISMISS đổi sang DISMISSED; LOCK_USER khóa chủ tin không phải ADMIN; REMOVE_LISTING đổi tin sang REJECTED cùng lý do nhưng sau đó gọi hàm xóa vĩnh viễn tin và dữ liệu liên quan. Dịch vụ này không phụ thuộc `UserNotificationService` và không phát thông báo cho người báo cáo hoặc chủ tin.
- `UserReportService#updateAdminStatus` phát thông báo theo các bước chuyển trạng thái; các test hiện có kiểm tra thông báo cho người báo cáo và người bị báo cáo.
- Entity `Category` chỉ có tên, slug và trạng thái active; không có quan hệ danh mục cha nên không có trường hợp danh mục cha không tồn tại.
- Không tìm thấy cơ chế audit ghi ai thực hiện và thời điểm cho các thao tác ghi của admin. Một số entity có thời gian tạo/cập nhật, nhưng không lưu người thực hiện hoặc lịch sử hành động.
- Dữ liệu email admin chỉ tham chiếu OBS-010 ở báo cáo nhóm 4; không lặp mô tả hay test.

## Kiểm chứng đột biến

Chạy từng đột biến riêng trong worktree nhánh `tmp/mutation-check`; chỉ chạy lớp liên quan, không commit nhánh tạm. Cả ba đều bị test bắt:

| Đột biến | Lớp test và kết quả |
|---|---|
| a. Bỏ quyền ADMIN trên `PATCH /api/admin/users/{id}/status` | `SecurityRouteMatrixTest`: 197 ca, 2 lỗi. Ca anonymous và MEMBER nhận 400 thay vì lần lượt 401 và 403. |
| b. Cho phép admin tự khóa | `AdminControllerHttpTest`: `adminCannotLockSelfOrAnotherAdminAccount` đỏ; tự khóa trả 200 thay vì 409. |
| c. Bỏ chặn xử lý lại báo cáo đã xử lý | `AdminReportServiceTest`: `alreadyProcessedListingReportCannotBeProcessedAgain` đỏ; không còn ném `ResponseStatusException`. |

Đã khôi phục nội dung mutation trước khi thử mutation kế tiếp; worktree và nhánh tạm đã xóa, không có commit trên nhánh tạm.

## Quan sát/bug liên quan

- **BUG-003:** `REMOVE_LISTING` đánh dấu tin REJECTED và lưu lý do rồi xóa vĩnh viễn bản ghi cùng thông báo, hội thoại và báo cáo liên quan. Yêu cầu là giữ tin REJECTED cùng lý do. Ca hồi quy được giữ với `@Disabled("BUG-003: ...")`, không sửa production.
- **OBS-013:** API không thể khóa bất kỳ tài khoản ADMIN nào. Điều này ngăn tự khóa ngoài ý muốn, nhưng cũng không cho phép một admin thu hồi khẩn cấp tài khoản admin khác; chưa có yêu cầu sản phẩm để phân loại thành bug.
- **OBS-014:** Không có nhật ký kiểm toán cho thao tác ghi của admin; ghi nhận theo yêu cầu đọc code, không sửa production.
- OBS-010 về email trong phản hồi quản trị đã có ở báo cáo nhóm 4; không lặp lại.
- Không có bug mới khác được phân loại từ các ca chạy.

## Kết quả chạy

- Năm lớp test mới đã chạy ba lần liên tiếp trên phiên bản cuối; mỗi lượt có 26 ca chạy thành công và một ca BUG-003 bị bỏ qua. Không có lỗi hoặc test chập chờn.
- Toàn bộ suite chạy đúng một lần: **612 test, 0 lỗi, 0 lỗi thực thi, 4 bỏ qua**. Ba ca bỏ qua còn lại đã có từ trước; một ca là hồi quy BUG-003. Tổng số 612 đạt mức tối thiểu `583 + 27 ca mới`.
- Maven chạy offline. Lần thử đầu không khởi chạy do `JAVA_HOME` môi trường trỏ tới thư mục JDK không hợp lệ; dùng JDK 21.0.12.1 đã có sẵn trong lần chạy sau, không đổi cấu hình hệ thống.
- Đã chạy `graphify update .` theo `AGENTS.md` sau khi cập nhật test.

## Chưa bao phủ

- Không thêm 401/403 theo vai trò cho 12 route admin vì `SecurityRouteMatrixTest` đã bao phủ; lý do và danh sách đủ route nêu ở trên.
- Không lặp các ca duyệt/từ chối tin, email lỗi, xóa dữ liệu liên quan hoặc lỗi tin không tồn tại/không PENDING vì `ListingServiceTest` và `ListingModerationEmailListenerTest` đã có.
- Không lặp đăng nhập khi user khóa hoặc mã 423 của token cũ vì các test nhóm 1 và ma trận quyền đã liên kết.
- Không lặp kiểm tra email admin trong JSON vì đã có OBS-010 và test ở nhóm 4.
- Không kiểm tra danh mục cha không tồn tại vì entity và API hiện không hỗ trợ danh mục cha.
- Không kiểm tra `GET /api/admin/categories` bằng HTTP riêng; danh sách dùng cùng `CategoryService#listActive` đã được kiểm tra qua service/controller danh mục công khai, còn quyền route admin thuộc ma trận.
- Không kiểm tra nhánh thống kê có `from`/`to`; lớp mới xác nhận các bộ đếm mặc định và nguồn dữ liệu của từng bộ đếm.
- Không kiểm tra biên phân trang sai hoặc trạng thái lọc không hợp lệ trên mọi endpoint GET admin; ca mới tập trung vào lọc/phân trang hợp lệ.
- Không kiểm tra độ dài lý do từ chối tin trên 500 ký tự; code có `@Size(max = 500)`, còn ca HTTP mới xác nhận lý do trắng bị từ chối.
- Không có assertion riêng cho việc không phát thông báo khi xử lý báo cáo tin; kết luận này dựa trên code `ListingReportService` không có phụ thuộc hay lời gọi dịch vụ thông báo.
- Không chạy test audit vì yêu cầu là đọc code và ghi quan sát.
