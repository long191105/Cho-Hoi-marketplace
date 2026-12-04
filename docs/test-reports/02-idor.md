# Nhóm 2: Phân quyền theo chủ sở hữu (IDOR)

## Case đã có trước khi viết

| Case | Test hiện có | Kết luận |
|---|---|---|
| Không duyệt tin bằng thao tác thành viên; chỉ xóa tin của mình theo trạng thái cho phép | `ListingServiceTest#memberCannotApproveOwnPendingListing`, `memberCanRemoveOwnHiddenListingWithoutDeletingConversationData`, `memberCanRemoveOwnSoldListingWithoutDeletingConversationData`, `memberCanPermanentlyDeleteOwnRejectedListing` | Đã có kiểm tra luật thao tác, chưa có chủ sở hữu A/B truy cập chéo |
| Chat chặn người ngoài đọc/gửi message; giới hạn participant IDs | `ChatServiceTest#doesNotAllowUsersOutsideTheConversationToReadOrSendMessages`, `doesNotRevealParticipantIdsToUsersOutsideTheConversation` | Đã có một phần, bổ sung riêng kiểm tra đọc và tác dụng phụ |
| Chỉ seller xác nhận bán; review chỉ sau khi sale và ẩn tới khi công bố | `ChatServiceTest#onlySellerCanConfirmSaleForTheCurrentConversation`, `buyerCanReviewOnlyAfterSaleAndReviewStaysHiddenUntilSecondReview` | Đã có, bổ sung khẳng định buyer bị từ chối trước khi đổi trạng thái và chặn review trùng |
| Draft hiện tại được tạo/đọc/xóa; avatar người khác bị cấm; không tự follow | `ListingDraftServiceTest#savesAndRestoresAnIncompleteDraftForTheCurrentUser`, `deletesTheCurrentUsersDraft`, `UserProfileServiceTest#updatingAnotherUsersAvatarIsForbidden`, `followingOwnProfileIsRejected` | Chưa so sánh dữ liệu hai user; không lặp lại case đã có |
| Notification | `UserNotificationServiceTest` chỉ kiểm tra phát sinh notification | Chưa có case đọc/đánh dấu theo recipient |
| Favorite, `/mine`, follow trùng và HTTP principal của route hồ sơ | Không có case IDOR tương ứng trong test đã rà soát | Còn thiếu |

## Bổ sung

- Nhóm 2 ban đầu thêm **24 test**: service tests cho Listing, ListingDraft, Favorite, Chat, UserNotification, UserProfile; HTTP contract cho `GET /api/users/{id}/profile`, `PUT /api/users/{id}/avatar`, `PUT/DELETE /api/users/{id}/follow`.
- Tin của user khác: `PATCH status` và `DELETE` trả **404** (cùng loại và cùng message với ID tin không tồn tại), không lưu/xóa, không thay đổi đối tượng tin; `/mine` query theo ID người đang đăng nhập.
- Draft: B chỉ đọc/ghi/xóa theo seller ID B; draft A không đổi.
- Favorite: list/remove dùng user ID hiện tại; tin không ACTIVE bị từ chối **404**, không tạo favorite.
- Chat: người ngoài không đọc message/review, không bị đánh dấu đã đọc và không ghi review (**404**); buyer không xác nhận bán (**403**); chủ tin không mở hội thoại với tin của mình (**400**, ngăn luồng tự đánh giá); review lần hai bị từ chối (**409**); danh sách conversation lọc theo caller.
- Notification: feed, mark-read và read-all chỉ dùng recipient ID hiện tại; mark-read ID của người khác trả **404**, cùng cách xử lý với notification không tìm thấy.
- Hồ sơ: avatar người khác trả **403**, không lưu; follow trùng không ghi thêm; profile HTTP nhận đúng `UserAccount` từ JWT bên cạnh ID profile trên path. Bốn HTTP case xác nhận token được xác thực qua principal lookup; các route avatar/follow chỉ truyền ID đích vào service theo chữ ký hiện hữu, còn caller được service thật lấy từ security context.
- Không kiểm tra số điện thoại theo phạm vi yêu cầu.

## Kết quả

Lệnh chạy từ `backend/demo`:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.12.1'
.\mvnw.cmd test
```

Trước khi thêm lát cắt dọc, toàn bộ suite chạy **3 lần**: mỗi lần 444 test, 0 failures, 0 errors, 1 skipped; tổng **1.332 lượt test, 0 fail, 3 skipped**. Sau khi thêm sáu test lát cắt dọc, toàn bộ suite chạy **3 lần liên tiếp**: mỗi lần **450 test, 0 failures, 0 errors, 1 skipped**; tổng **1.350 lượt test, 0 fail, 3 skipped**. Cả hai mốc đều đạt yêu cầu tối thiểu 420 + 24 test.

## Kiểm chứng đột biến

Mỗi mutation được thực hiện tạm trên nhánh `tmp/mutation-check`, test class tương ứng được chạy, sau đó `git checkout -- .` khôi phục code trước mutation tiếp theo. Không có commit trên nhánh tạm; cuối bước đã quay lại `long` và xóa nhánh tạm.

| Mutation | Test bắt được | Kết luận |
|---|---|---|
| a. Bỏ lọc seller trong `ListingService.updateStatus` | `ListingServiceTest#memberCannotApproveOwnPendingListing` làm lớp test đỏ do lookup không còn khớp stub; lát cắt mới `OwnershipVerticalSliceTest#statusChangeRejectsOtherOwnerAndAllowsOwner` kiểm tra token B với bản ghi A và có đối chứng A | Bị bắt; lát cắt kiểm tra tác động thực |
| b. Bỏ lọc seller trong `ListingService.deleteOwnListing` | `ListingServiceTest#memberCannotDeleteListingThatIsNotHidden` làm lớp test đỏ do lookup đổi; lát cắt mới `OwnershipVerticalSliceTest#deleteRejectsOtherOwnerAndAllowsOwner` kiểm tra 404/không save-delete và đối chứng chủ sở hữu | Bị bắt; lát cắt kiểm tra tác động thực |
| c. Bỏ participant check trong `ChatService.requireParticipant` khi đọc messages | `ChatServiceTest#outsiderCannotReadMessagesOrMarkThemRead`, `doesNotAllowUsersOutsideTheConversationToReadOrSendMessages`, `doesNotRevealParticipantIdsToUsersOutsideTheConversation`; lát cắt `OwnershipVerticalSliceTest#messagesHideNonParticipantConversationAndAllowParticipant` | Bị bắt; response B không chứa nội dung A |
| d. Bỏ seller check trong `ChatService.confirmSale` | `ChatServiceTest#onlySellerCanConfirmSaleForTheCurrentConversation`, `buyerCannotConfirmSaleForSellerListing`; lát cắt `OwnershipVerticalSliceTest#buyerCannotConfirmSaleButSellerCan` | Bị bắt; buyer 403, seller thành công |
| e. Đổi `findByIdAndRecipientId` thành lookup không lọc recipient ở mark-read | `UserNotificationServiceTest#recipientCannotReadAnotherUsersNotification` làm test đỏ do strict-stubbing báo stub cũ không được dùng; lát cắt mới `OwnershipVerticalSliceTest#notificationReadRejectsOtherRecipientAndAllowsOwner` có sẵn stub trả notification A cho lookup không lọc | Bị bắt; lát cắt mới nhắm trực tiếp vào khả năng lộ notification |
| f. Bỏ lọc user hiện tại trong Favorite list | `FavoriteServiceTest#listReturnsOnlyFavoritesOwnedByCurrentUser` | Bị bắt qua kiểm tra repository query theo user hiện tại |
| f. Bỏ lọc user hiện tại khi xóa Favorite | `FavoriteServiceTest#removingListingFavoriteOnlyDeletesCurrentUsersFavorite` | Bị bắt qua kiểm tra lookup và tác động xóa |
| g. Bỏ lọc seller khi đọc Draft | `ListingDraftServiceTest#savesAndRestoresAnIncompleteDraftForTheCurrentUser`, `secondSellerCannotReadFirstSellersDraft` | Bị bắt |
| g. Bỏ lọc seller khi xóa Draft | `ListingDraftServiceTest#deletesTheCurrentUsersDraft`, `secondSellerWritesAndDeletesOnlyTheirOwnDraft` | Bị bắt |
| h. Bỏ kiểm tra avatar thuộc caller | `UserProfileServiceTest#updatingAnotherUsersAvatarIsForbidden`; lát cắt `OwnershipVerticalSliceTest#avatarRejectsOwnerMismatchAndAllowsAuthenticatedUser` | Bị bắt; có đối chứng cập nhật avatar của chính caller |
| i. Bỏ kiểm tra review trùng | `ChatServiceTest#reviewerCannotSubmitSecondReviewForSameTransaction` | Bị bắt |

Các mutation a, b và e cũng làm lớp service test đỏ, nhưng một phần tín hiệu của chúng đến từ mock/stub mismatch hoặc strict-stubbing. Vì vậy các lát cắt dọc thêm stubs không lọc trả về đúng dữ liệu A và kiểm tra kết quả HTTP cùng tác dụng phụ để chứng minh hành vi quyền trực tiếp.

## Lát cắt dọc

Thêm **6 test** trong `OwnershipVerticalSliceTest`, dùng security filter chain JWT thật, controller thật, service thật và repository mock. Mỗi test ghép request trái quyền với đối chứng thành công của chủ sở hữu/người đúng vai trò:

| Lát cắt | Bị từ chối | Đối chứng thành công |
|---|---|---|
| PATCH `/api/listings/{id}/status` | Token B sửa tin A: 404, trạng thái không đổi, không save/delete, response không chứa tin | Token A đổi trạng thái: 200 |
| DELETE `/api/listings/{id}` | Token B xóa tin A: 404, không đổi, không save/delete | Token A xóa tin ẩn của mình: 204 |
| GET `/api/chat/conversations/{id}/messages` | B ngoài hội thoại: 404, không đọc/đánh dấu đã đọc, response không có message A | Participant A đọc được message |
| POST `/api/chat/conversations/{id}/sold` | Buyer B: 403, tin vẫn ACTIVE và không tạo sale | Seller A xác nhận: 200, tin chuyển SOLD |
| PATCH `/api/notifications/{id}/read` | B đánh dấu thông báo A: 404, thông báo chưa đọc, response không có nội dung A | A đánh dấu: 204 và notification được đọc |
| PUT `/api/users/{id}/avatar` | B cập nhật avatar A: 403, không save | B cập nhật avatar của B: 200 và save |

## Lỗi và giới hạn

- Không phát hiện lỗ hổng IDOR thực tế; không có test `@Disabled` mới và không thêm BUG mức High trở lên vào `BUGS.md`.
- Không có khác biệt 403/404 làm lộ ID giữa ID không tồn tại và tài nguyên của người khác trong các luồng đã kiểm tra: Listing, Chat và Notification đều che bằng 404; avatar trả 403 trước khi tra cứu đích, nên cũng không phân biệt ID tồn tại.
- HTTP contract cũ xác minh profile truyền principal vào service. Các lát cắt dọc mới vượt qua controller tới service thật để kiểm tra caller JWT được resolve từ security context và repository chỉ truy cập đúng chủ sở hữu.
- Không chạy kiểm thử số điện thoại (nhóm 4) hoặc thay đổi code production.


## Bổ sung: xử lý workbook cho nhóm Phân quyền chủ sở hữu

Ngày xử lý: 30/11/2026

### Đối chiếu và kết quả

- Xử lý 12 case có cột L = “Đồng ý”; cả 12 đã có test phù hợp, không viết thêm test mới.
- Gắn tag cho 23 phương thức test dùng làm bằng chứng. Không có case “Chính sách” nào trong nhóm này có cột L để trống.
- Cột P trong workbook ghi giá trị được test khẳng định: mã HTTP, trạng thái sau thao tác, nội dung response hoặc lời gọi repository. Với case chỉ có test service, cột P ghi rõ “Kiểm chứng ở tầng service” và status của `ResponseStatusException`.
- Kết quả: 12 Pass, 0 Fail, 0 Skipped, 0 case không thể thực hiện. Không có lỗi mới; không cập nhật `BUGS.md`.

### Thực thi

- Sáu lớp đã gắn tag chạy ba lần liên tiếp, không fail. Mỗi lượt: `OwnershipVerticalSliceTest` 6, `ListingDraftServiceTest` 6, `FavoriteServiceTest` 3, `ChatServiceTest` 60, `UserNotificationServiceTest` 7, `UserProfileServiceTest` 8.
- Toàn bộ suite chạy đúng một lần: 614 lượt, 0 fail, 0 error, 4 skip.
- Câu lệnh kiểm tra tag IDOR: `rg -n '@Tag("TC-IDOR-' backend/demo/src/test/java`.
- Rà soát tag Xác thực: `rg -n '@Tag("TC-AUTH-' backend/demo/src/test/java`; đủ cả 32 mã TC-AUTH, không cần bổ sung.

### Chưa bao phủ

- Các test service dùng repository mock, không kiểm tra PostgreSQL thật. Những case này được đánh dấu rõ ở cột P.
- Không có case nào cần frontend hoặc PostgreSQL thật trong nhóm này.

### Case chính sách chưa duyệt

Không có case “Chính sách” nào của nhóm Phân quyền chủ sở hữu có cột L để trống.
