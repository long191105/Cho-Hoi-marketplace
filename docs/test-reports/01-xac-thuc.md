# Nhóm 1: Xác thực và phân quyền

Ngày: 30/11/2026
Phạm vi: 49 REST route, JWT/security filter qua MockMvc, Auth HTTP, AdminAccountInitializer.

## Rà soát test cũ trước khi viết

`AuthServiceTest` có 14 test; giữ nguyên file và không lặp lại các hành vi đã được kiểm tra:

| Case đã có | Test cũ | Kỳ vọng đã được xác nhận |
|---|---|---|
| Google nối email hiện có, giữ tên/ảnh/password; tạo account mới | `googleLoginLinksAnExistingAccountAndPreservesItsProfileAndPassword`, `googleLoginCreatesAVerifiedGoogleAccountWhenEmailIsNew` | Dùng identity đã xác minh; cập nhật hoặc tạo MEMBER và trả JWT |
| Từ chối account khóa, Google ID xung đột, password login account Google-only | `googleLoginRejectsALockedExistingAccount`, `googleLoginRejectsLinkingAnEmailAlreadyBoundToAnotherGoogleAccount`, `passwordLoginRejectsGoogleOnlyAccountWithoutCallingPasswordEncoder` | Không phát hành JWT; không ghi đè liên kết Google khác |
| Email đăng ký không phải Gmail, email đã có account, đăng ký lại trong cooldown | `registrationRejectsNonGmailAddresses`, `registrationRejectsAnEmailThatAlreadyHasAnAccount`, `registrationCannotResendOtpDuringCooldown` | 400, 409, 429; không gửi mail khi bị từ chối |
| Lưu pending và gửi OTP; OTP đúng tạo account và xóa pending | `registrationStoresPendingAccountAndEmailsOtpWithoutCreatingUser`, `validOtpCreatesUserAndRemovesPendingRegistration` | Lưu hash, gửi code 6 chữ số tới email đã chuẩn hóa; tạo account sau verify |
| OTP hết hạn, account đã ở ngưỡng sai, resend sau cooldown reset attempts, OTP sai tăng attempts | `expiredOtpCannotCreateAnAccount`, `otpVerificationIsBlockedAfterMaximumFailedAttempts`, `resendAfterCooldownRenewsOtpAndResetsFailedAttempts`, `invalidOtpIncrementsAttemptCounter` | 400/429, đổi OTP khi resend, reset bộ đếm và không tạo user khi sai |

`AuthControllerTest` trước đó chỉ kiểm tra controller với principal null; chưa có kiểm tra HTTP.

## Bảng case mới và kết quả kỳ vọng

| Case | Đã có ở test nào | Kỳ vọng |
|---|---|---|
| Ma trận 49 route × anonymous/MEMBER/ADMIN/locked | Chưa có; thêm `SecurityRouteMatrixTest` | 196 tình huống qua filter chain thật; route public không bị 401, route cần login là 401 khi anonymous, `/api/admin/**` là 403 cho MEMBER; người được phép không nhận 401/403; locked nhận 423 nếu filter hạn chế |
| Bảo hiểm mapping mới | Chưa có | Lấy route từ `RequestMappingHandlerMapping`; tập method/path phải bằng bảng quyền tường minh và đúng 49 route |
| Header thiếu/sai scheme/rỗng, JWT rác/sai chữ ký/hết hạn, subject không còn trong DB | Chưa có ở HTTP; thêm `JwtHttpAuthenticationTest` | Xem như anonymous: route bảo vệ 401; token lỗi không làm hỏng GET public (200) |
| Claim role khác role account hiện tại | Chưa có ở HTTP | Claim ADMIN + DB MEMBER vẫn 403; claim MEMBER + DB ADMIN vào admin route được phép |
| JWT thiếu claim `role` | Chưa có; thêm test kỳ vọng, `@Disabled` BUG-001 | 401 theo yêu cầu; hiện filter chấp nhận token và lấy authority theo DB |
| Register thiếu/sai trường, email sai/ngoài Gmail/Gmail giả, password yếu, phone sai | Chưa có ở HTTP | 400 từ validation hoặc `AuthService`, theo định dạng ApiError; không gọi email khi đăng ký bị từ chối |
| Register Gmail chữ hoa | Chưa có; test kỳ vọng `@Disabled` BUG-003 | Theo yêu cầu phải 400; hiện AuthService lowercase email trước khi kiểm tra nên chấp nhận |
| JSON hỏng | Chưa có; test định dạng ApiError `@Disabled` BUG-002 | 400 với cấu trúc ApiError; hiện được Spring resolver mặc định xử lý ngoài ApiExceptionHandler |
| OTP 5/7 chữ số, chữ cái; OTP `012345`; 5 lần sai và verify tiếp sau khóa | Chưa có ở HTTP; thêm `AuthHttpContractTest` và `AuthServiceAdditionalTest` | OTP sai định dạng bị 400 trước service; 6 chữ số có 0 đầu đi qua validation; sau lần sai thứ 5 cả OTP sai lẫn đúng đều 429 |
| Resend trước/sau 60 giây, reset attempts và gửi OTP | Service cũ có resend sau 61 giây; HTTP chưa có | Trước 60 giây là 429 và không gửi mail; sau 61 giây thành công, bộ đếm reset và code được gửi |
| Login đúng/sai/không tồn tại/locked | Chưa có HTTP đầy đủ | Đăng nhập đúng trả Bearer summary không có hash; sai, không tồn tại, locked hiện đều 401 với cùng thông báo không tiết lộ email |
| Google token hợp lệ/không hợp lệ, email khác Gmail, account password đã có | Service cũ đã có nối account/password; thêm HTTP mới | Verifier được mock, token lỗi 401; identity đã xác minh tạo/nối account theo code; response không lộ hash |
| GET `/api/auth/me` | Controller unit cũ chỉ principal null | Không token 401; token hợp lệ trả summary của user hiện tại, không chứa password/hash |
| AdminAccountInitializer | Chưa có | Email được cấu hình tạo admin riêng nếu chưa tồn tại; account cùng email được đặt ADMIN/ACTIVE; password được đồng bộ nếu hash không khớp và không rehash nếu đã khớp |
| Email OTP đúng người, code trong nội dung, không gửi khi từ chối | Service cũ có kiểm tra recipient/code; `BrevoEmailServiceTest` kiểm tra payload gửi gồm recipient và code | HTTP đăng ký hợp lệ gửi tới email chuẩn hóa; đăng ký bị từ chối không gửi |

## Hành vi filter cho tài khoản bị khóa

`JwtAuthenticationFilter.isAllowedForLockedUser` cho phép: `OPTIONS`; `GET /api/auth/me`, `/api/health`, `/api/categories`, `/api/listings`, `/api/listings/{id}` (trừ `/mine`, `/draft`), `/api/users/{id}/profile`; `GET /api/notifications`; `PATCH /api/notifications/read-all`; và `PATCH /api/notifications/{id}/read`. Các route REST khác trả 423 trước khi vào controller. Ma trận HTTP kiểm tra hành vi thực tế qua filter, không gọi `standaloneSetup`.

## Thời gian OTP và initializer

`AuthService` không nhận `Clock` và dùng `Instant.now()` trực tiếp. Không sửa production và không dùng `sleep`: test truyền `lastSentAt` giả vào pending entity qua repository mock để kiểm tra trường hợp trước cooldown và sau 61 giây.

`AdminAccountInitializer` đọc email đã trim/lowercase, tìm đúng email cấu hình, đặt account đó thành ADMIN và ACTIVE; nếu password hiện có null hoặc không khớp thì thay hash bằng password cấu hình. Nếu password đã khớp thì giữ hash. Nếu không tìm thấy email cấu hình, initializer tạo một account ADMIN riêng. Test unit xác nhận các nhánh đồng bộ; hành vi promote/activate account cùng email là hành vi hiện tại, không ghi nhận là bug.

## Thực thi

- Test mới: 243 lượt (bao gồm route matrix); 0 fail, 0 error, 3 skipped do 3 test được gắn `@Disabled` kèm BUG ID.
- Tổng suite: 420 lượt = 177 test cũ + 243 lượt mới; cả 3 lần liên tiếp đều 0 fail, 0 error, 3 skipped.
- Không sửa test cũ và không sửa production. Dùng profile `test`, MockMvc với security filter chain thật và service/repository mock. Không dùng `standaloneSetup`.

## Chưa bao phủ

- Google verifier không gọi Google thật; test HTTP dùng verifier mock và service test xác nhận account behavior.
- Không kiểm tra lưu trữ/database thật; scope nhóm này là filter chain HTTP và service mock.
- Ba kỳ vọng đang `@Disabled` được mô tả trong `BUGS.md`; không sửa production theo quy tắc của AGENTS.md.
