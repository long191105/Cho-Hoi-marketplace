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
| JWT thiếu claim `role` | Chưa có; thêm test HTTP | Token vẫn xác thực, role hiện tại lấy từ DB; admin/member quyền theo account trong DB |
| Register thiếu/sai trường, email sai/ngoài Gmail/Gmail giả, password yếu, phone sai | Chưa có ở HTTP | 400 từ validation hoặc `AuthService`; không gọi email khi đăng ký bị từ chối |
| Register Gmail chữ hoa | Chưa có; thêm test HTTP | 200; normalize thành `person@gmail.com`, lưu pending theo email chuẩn hóa và gửi OTP tới email đó |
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

## Rà soát các kỳ vọng còn lại

- JSON hỏng: yêu cầu định dạng ApiError được giữ thành BUG-002 theo chỉ dẫn. Hiện handler không bắt `HttpMessageNotReadableException`, còn Spring resolver mặc định xử lý 400; cần xác nhận đây là hợp đồng lỗi bắt buộc của API.
- Google không dùng Gmail: test xác nhận code hiện chấp nhận identity Google đã verified với email ngoài Gmail. Prompt yêu cầu kiểm tra hành vi nhưng không nói phải từ chối; hạn chế Gmail đang áp dụng ở đăng ký bằng password, nên không đổi thành lỗi.
- Login tài khoản khóa: test kỳ vọng 401 vì `AuthService.login` lọc `isEnabled()` rồi ném `BadCredentialsException`; đây là status thấy trực tiếp trong code, không giả định 423.
- Quyền route và ngoại lệ tài khoản khóa: lấy từ `SecurityConfig` và `JwtAuthenticationFilter`; ma trận chỉ khẳng định status phân quyền, không khẳng định 200 cho handler/service mock.
- OTP, resend, nội dung email và không gửi khi từ chối: ngưỡng 5 lần/60 giây lấy từ service; `AuthServiceTest`/test bổ sung dùng thời điểm pending giả, còn `BrevoEmailServiceTest` kiểm tra recipient và nội dung có OTP.
- Initializer: hành vi đặt ADMIN/ACTIVE và đồng bộ password cho đúng email cấu hình được xác nhận trong code; không coi việc promote account cùng email cấu hình là lỗi.

## Thực thi

- Test mới: 243 lượt (bao gồm route matrix); 0 fail, 0 error, 1 skipped do BUG-002.
- Tổng suite: 420 lượt = 177 test cũ + 243 lượt mới; cả 3 lần liên tiếp đều 0 fail, 0 error, 1 skipped.
- Không sửa test cũ và không sửa production. Dùng profile `test`, MockMvc với security filter chain thật và service/repository mock. Không dùng `standaloneSetup`.

## Chưa bao phủ

- Google verifier không gọi Google thật; test HTTP dùng verifier mock và service test xác nhận account behavior.
- Không kiểm tra lưu trữ/database thật; scope nhóm này là filter chain HTTP và service mock.
- Kỳ vọng JSON malformed được đánh dấu `@Disabled` và ghi ở `BUGS.md`; hai hành vi trước đây bị phân loại nhầm thành bug nay có test đang chạy và được ghi vào mục quan sát.


## Bổ sung: xử lý workbook cho nhóm Xác thực

Ngày xử lý: 30/11/2026

### Đối chiếu và kết quả

- Đã xử lý 32 case có cột L = “Đồng ý”: 30 đã có test phù hợp; viết mới 2 test trong lớp `AuthHttpContractTest` cho TC-AUTH-006 và TC-AUTH-019.
- Gắn `@Tag("TC-AUTH-xxx")` cho các test hiện có tương ứng; không sửa nội dung thân test cũ.
- Kết quả workbook: 32 Pass, 0 Fail, 0 Skipped, 0 case không thể thực hiện. Kết quả thực tế và tên test được ghi ở cột P và N.
- TC-AUTH-018 và TC-AUTH-021 là các kỳ vọng chính sách đã được duyệt; kiểm tra khớp code hiện tại. TC-AUTH-003, TC-AUTH-028 và TC-AUTH-029 tham chiếu các quan sát OBS-002/OBS-001 đã có trong `BUGS.md`; không phát sinh mã BUG/OBS mới.

### Thực thi

- Các lớp test được gắn tag hoặc bổ sung test chạy ba lần liên tiếp, đều 0 fail. Mỗi lượt: `AuthServiceTest` 14, `AuthServiceAdditionalTest` 6, `AuthHttpContractTest` 28 (1 skip có sẵn), `JwtHttpAuthenticationTest` 11, `JwtAuthenticationFilterTest` 2, `SecurityRouteMatrixTest` 197.
- Chạy toàn bộ suite đúng một lần: 614 lượt, 0 fail, 0 error, 4 skip.
- `JAVA_HOME` được đặt tạm cho tiến trình chạy test tới JDK 21. Các test HTTP dùng profile test, MockMvc và mock dịch vụ ngoài; không gọi mạng thật.

### Chưa bao phủ

- Nhóm này không có case cần PostgreSQL thật hoặc frontend.
- Đăng nhập Google được kiểm tra với verifier giả lập; không kiểm tra kết nối Google thật. Không kiểm tra lưu trữ DB thật trong phạm vi lớp test HTTP/service hiện có.

### Lỗi phát hiện

Không có lỗi mới so với kỳ vọng đã duyệt; không thay đổi code production hoặc `BUGS.md`.
