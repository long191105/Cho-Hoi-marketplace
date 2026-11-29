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

- Thêm **24 test**: service tests cho Listing, ListingDraft, Favorite, Chat, UserNotification, UserProfile; HTTP contract cho `GET /api/users/{id}/profile`, `PUT /api/users/{id}/avatar`, `PUT/DELETE /api/users/{id}/follow`.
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
.\mvnw.cmd "-Dtest=ChatServiceTest,ListingServiceTest,ListingDraftServiceTest,FavoriteServiceTest,UserNotificationServiceTest,UserProfileServiceTest,UserProfileIdorHttpTest" test
```

Chạy **3 lần liên tiếp**; mỗi lần **143 test, 0 failures, 0 errors, 0 skipped**. Các test HTTP dùng `test` profile và mock service theo quy ước dự án.

## Lỗi và giới hạn

- Không phát hiện lỗ hổng IDOR thực tế; không có test `@Disabled` mới và không thêm BUG mức High trở lên vào `BUGS.md`.
- Không có khác biệt 403/404 làm lộ ID giữa ID không tồn tại và tài nguyên của người khác trong các luồng đã kiểm tra: Listing, Chat và Notification đều che bằng 404; avatar trả 403 trước khi tra cứu đích, nên cũng không phân biệt ID tồn tại.
- HTTP test xác minh profile truyền principal vào service. Với avatar/follow, controller không nhận principal làm tham số service; service tự resolve caller qua security context. HTTP tests vì mock service nên chỉ chứng minh token được xác thực và ID path là đích thao tác; kiểm tra sở hữu của caller nằm trong service tests, không thể quan sát trực tiếp qua lời gọi mock hiện tại.
- Không chạy kiểm thử số điện thoại (nhóm 4) hoặc thay đổi code production.
