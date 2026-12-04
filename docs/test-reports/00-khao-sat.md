# Khảo sát dự án và hiện trạng kiểm thử

Ngày khảo sát: 29/11/2026
Phạm vi: đọc cấu trúc backend/frontend, cấu hình, endpoint, nghiệp vụ liên quan và toàn bộ 16 file test Java hiện có. Không viết hoặc sửa test, không sửa code production.

## 1. Cấu trúc và công nghệ

### Backend

- Thư mục ứng dụng: `backend/demo` (Maven wrapper 3.9.16).
- Java: 21; môi trường khảo sát dùng Java 21.0.12.1.
- Spring Boot: 4.1.1.
- Các package chính: `controller` (10 REST controller và `ApiExceptionHandler`), `service` (15 file gồm service/event/listener), `repository` (14 repository), `model` (25 entity/enum), `dto` (30 file), `security`, `config`, `chat`.
- Các lớp dịch vụ tập trung vào auth, listing/draft, chat, báo cáo, notification, profile, favorite, category, email Brevo và cấu hình ICE/WebRTC.
- Dữ liệu dùng PostgreSQL; có các migration Flyway từ V1 đến V25.

### Frontend

- React 19, TypeScript 6, Vite 8.
- Các thư mục chính: `pages`, `components`, `services`, `data`, `domain`, `hooks`, `types`, `utils`, `assets`.
- 14 trang: `AdminPage`, `AuthPage`, `BuyingGuidePage`, `CheckInPage`, `ExplorePage`, `FavoritesPage`, `InboxPage`, `ListingDetailPage`, `MyListingsPage`, `NotificationsPage`, `ProfilePage`, `SafetyPolicyPage`, `SearchPage`, `SellPage`.
- Component dùng chung: `MarketplaceLayout`, `AppDialogProvider`, `ChoHoiWordmark`, `GoogleAuthButton`, `ListingCard`, `ListingDetailPreview`, `SellDropdown`, `ReportButton`, `ScrollToTopButton`; context `AppDialogContext` đi cùng provider.
- Lớp/dịch vụ phía frontend: `MarketplaceApi`, `MarketplaceService`, `CloudinaryUpload`, `AdministrativeLocationApi`, `ImageUrl`. Dữ liệu mẫu và điểm danh được lưu bằng `localStorage` ở một số luồng.

## 2. Module / nhóm chức năng và luồng chính

Hệ thống có 49 REST endpoint ở 10 controller, cùng WebSocket `/ws/chat`.

| Nhóm | Endpoint/luồng chính | Trách nhiệm |
|---|---|---|
| Xác thực | `POST /api/auth/register`, `/register/verify`, `/register/resend`, `/login`, `/google`; `GET /api/auth/me` | Đăng ký bằng OTP email, gửi lại OTP, đăng nhập mật khẩu/Google, lấy tài khoản hiện tại và JWT. |
| Danh mục và tìm tin | `GET /api/categories`; `GET /api/listings` (keyword, category, location, condition, khoảng giá, sort, page, size); `GET /api/listings/{id}` | Lấy danh mục, tìm kiếm và xem chi tiết tin công khai. |
| Đăng và quản lý tin | `GET /api/listings/mine`; `GET/PUT/DELETE /api/listings/draft`; `POST /api/listings`; `PATCH /api/listings/{id}/status`; `DELETE /api/listings/{id}` | Lưu bản nháp, tạo tin, xem tin của mình, ẩn/hiện tin và gỡ tin. Tin mới được tạo ở `PENDING`. Ảnh được upload lên Cloudinary từ frontend; backend kiểm tra URL HTTPS. |
| Số điện thoại tin | `GET /api/listings/{id}/phone` | Trả số điện thoại của tin đang `ACTIVE`; cần đăng nhập. |
| Yêu thích | `GET /api/favorites`; `POST/DELETE /api/favorites/{listingId}` | Xem, thêm và bỏ tin yêu thích. |
| Chat, giao dịch, đánh giá | `GET /api/chat/ice-servers`, `/conversations`; `POST /api/chat/listings/{listingId}`; `GET /api/chat/conversations/{conversationId}/messages`; `POST /api/chat/conversations/{conversationId}/sold`; `GET/POST /api/chat/conversations/{conversationId}/reviews`; `GET /api/chat/reviews/users/{userId}` | Mở/xem hội thoại, đọc lịch sử, xác nhận bán và đánh giá sau giao dịch; cấp cấu hình ICE/TURN cho cuộc gọi. Các thao tác hội thoại kiểm tra thành viên. |
| Chat realtime và hiện diện | WebSocket `/ws/chat` | Client gửi gói JSON `type=auth` cùng token trước khi chat. `type=message` hỗ trợ `TEXT`, `LOCATION`, `IMAGE`, `VIDEO`; WebSocket phát thông điệp, hiện diện online/offline và tín hiệu cuộc gọi audio/video. Có giới hạn payload 65.536 ký tự. |
| Hồ sơ và theo dõi | `GET /api/users/{id}/profile`; `PUT/DELETE /api/users/{id}/follow`; `PUT /api/users/{id}/avatar` | Xem hồ sơ công khai, theo dõi/bỏ theo dõi, cập nhật URL ảnh đại diện. |
| Báo cáo tin | `POST /api/reports`; `GET /api/admin/reports`; `PATCH /api/admin/reports/{id}` | Thành viên báo cáo tin. Admin bác bỏ báo cáo, gỡ tin (đưa khỏi hiển thị) hoặc khóa chủ tin theo hành động. |
| Báo cáo người dùng | `GET /api/admin/user-reports`; `PATCH /api/admin/user-reports/{id}` | Tiếp nhận/xử lý báo cáo hồ sơ, tin hoặc chat; có quy tắc nguồn báo cáo, trùng lặp và giới hạn theo ngày trong service. |
| Thông báo | `GET /api/notifications`; `PATCH /api/notifications/{id}/read`; `PATCH /api/notifications/read-all` | Xem, đánh dấu đã đọc một hoặc tất cả thông báo. |
| Quản trị | `GET /api/admin/listings`, `/users`, `/stats`, `/categories`; `PATCH /api/admin/users/{id}/status`; `POST /api/admin/listings/{id}/approve`, `/reject`; `POST /api/admin/categories` | Duyệt/từ chối tin, khóa/mở tài khoản, xử lý báo cáo, xem số liệu và quản lý danh mục. Nhóm `/api/admin/**` yêu cầu quyền ADMIN. |
| Health | `GET /api/health` | Kiểm tra trạng thái dịch vụ. |

Các tích hợp ngoài được gọi từ frontend/backend: Google login, email Brevo, upload Cloudinary, API địa giới `provinces.open-api.vn`, STUN/TURN cho WebRTC.

### Ánh xạ controller/service/repository

| Module | Controller / xử lý | Service chính | Repository chính |
|---|---|---|---|
| Auth/security | `AuthController`; `JwtAuthenticationFilter`, `JwtService`, `SecurityConfig` | `AuthService`, `CurrentUserService`, `GoogleIdentityTokenVerifier` | `UserAccountRepository`, `PendingRegistrationRepository` |
| Danh mục | `CategoryController` | `CategoryService`, `CategoryInitializer` | `CategoryRepository` |
| Tin và bản nháp | `ListingController` | `ListingService`, `ListingDraftService` | `ListingRepository`, `ListingDraftRepository` |
| Favorites | `FavoriteController` | `FavoriteService` | `FavoriteRepository`, `ListingRepository` |
| Chat/call/review | `ChatController`, `ChatWebSocketHandler` | `ChatService`, `CallIceServerService` | `ChatConversationRepository`, `ChatMessageRepository`, `ChatSaleRepository`, `ChatReviewRepository` |
| Hồ sơ/follow | `UserProfileController` | `UserProfileService` | `UserAccountRepository`, `UserFollowRepository` |
| Reports | `ReportController`, `AdminController` | `ListingReportService`, `UserReportService` | `ListingReportRepository`, `UserReportRepository` |
| Notifications | `NotificationController` | `UserNotificationService` | `UserNotificationRepository` |
| Quản trị | `AdminController` | Dùng lại `ListingService`, `UserProfileService`/repository người dùng, `CategoryService`, report services và notification | Các repository tương ứng với tin, tài khoản, danh mục, báo cáo |
| Health/lỗi API | `HealthController`, `ApiExceptionHandler` | Không có service riêng | Không có repository riêng |

Danh sách đủ 14 repository: `CategoryRepository`, `ChatConversationRepository`, `ChatMessageRepository`, `ChatReviewRepository`, `ChatSaleRepository`, `FavoriteRepository`, `ListingDraftRepository`, `ListingReportRepository`, `ListingRepository`, `PendingRegistrationRepository`, `UserAccountRepository`, `UserFollowRepository`, `UserNotificationRepository`, `UserReportRepository`.

## 3. Quy tắc nghiệp vụ xác minh trong mã nguồn

### OTP đăng ký

- OTP gồm 6 chữ số, có thể bắt đầu bằng số 0.
- Thời hạn mặc định 10 phút; giới hạn gửi lại mặc định 60 giây; tối đa 5 lần nhập sai. Cả ba cấu hình có thể đổi bằng biến môi trường.
- Lần sai thứ năm được ghi nhận; các lần xác minh tiếp theo bị từ chối với HTTP 429. Đây là khóa tạm thời trên yêu cầu đăng ký đang chờ, không phải khóa tài khoản đã tạo. Sau thời gian cooldown có thể gửi mã mới; gửi lại đặt bộ đếm sai về 0. Yêu cầu hết hạn được job định kỳ dọn khỏi bảng pending registration.
- Đăng ký hiện kiểm tra email kết thúc bằng `@gmail.com`.

### JWT và quyền truy cập

- JWT mặc định hết hạn sau 3.600.000 ms (1 giờ). Subject là email; claim vai trò có tên `role`. Token ký HMAC, secret tối thiểu 32 byte.
- Filter xác minh chữ ký/thời hạn, sau đó nạp lại tài khoản theo email để lấy quyền hiện thời. Token hết hạn, sai chữ ký hoặc sai định dạng không được xác thực; request tiếp tục dưới trạng thái chưa đăng nhập và các route cần đăng nhập bị Spring Security chặn. Với WebSocket, token lỗi dẫn đến thông báo lỗi rồi đóng phiên.
- Tài khoản bị khóa nhận HTTP 423 cho các thao tác bị hạn chế; filter cho phép một số nội dung công khai và luồng thông báo.

### Trạng thái và chuyển trạng thái tin

Enum `ListingStatus`: `PENDING`, `ACTIVE`, `REJECTED`, `SOLD`, `HIDDEN`, `EXPIRED`, `DELETED`.

- Tạo tin: `PENDING`.
- Admin duyệt: `PENDING → ACTIVE`; admin từ chối: `PENDING → REJECTED`, sau đó bản ghi tin bị xóa cùng dữ liệu liên quan.
- Chủ tin có thể chuyển `ACTIVE → HIDDEN` và `HIDDEN → ACTIVE`. Request cập nhật trạng thái chỉ nhận `ACTIVE` hoặc `HIDDEN`; trạng thái sai với trạng thái hiện tại bị trả conflict.
- Chủ tin xác nhận đã bán qua hội thoại của tin: `ACTIVE → SOLD`. Chỉ seller của tin, đồng thời là participant hội thoại, được xác nhận.
- Admin xử lý báo cáo có hành động gỡ tin, đặt tin đang hiển thị thành `REJECTED` và lưu lý do.
- `Listing.changeStatus` chỉ là setter; luật chuyển trạng thái nằm trong nhiều service. Trong mã nguồn khảo sát không thấy luồng nào chủ động đặt `EXPIRED`; `DELETED` chủ yếu dùng trong truy vấn/lọc, còn thao tác xóa tin bị từ chối là xóa bản ghi.

### Số điện thoại và tin công khai

- `GET /api/listings/{id}/phone` yêu cầu tài khoản đăng nhập và tin phải ở trạng thái `ACTIVE`. Service không giới hạn theo vai trò, quan hệ hội thoại hay việc người gọi có phải seller; do đó mọi tài khoản đang được xác thực đều có thể lấy số của tin đang hoạt động. Không tìm thấy lệnh ghi log truy cập số điện thoại trong controller/service.
- Tìm kiếm công khai, chi tiết và danh sách yêu thích chỉ lấy tin `ACTIVE`. Phone được trả qua endpoint riêng.

### Dữ liệu nền

- `CategoryInitializer` tạo bảy danh mục nếu chưa tồn tại: Điện tử, Xe cộ, Bất động sản, Thời trang, Đồ gia dụng, Thú cưng, Khác.
- `AdminAccountInitializer` tạo hoặc cập nhật tài khoản ADMIN theo cấu hình email/mật khẩu; nếu cùng email đã tồn tại, mỗi lần khởi động sẽ bảo đảm role/trạng thái ACTIVE và đồng bộ mật khẩu cấu hình. Cấu hình hiện có giá trị credential đặt trực tiếp trong `application.properties`; báo cáo không ghi lại các giá trị này.

## 4. Test framework và hiện trạng test

### Công cụ đã có

- Backend: JUnit Jupiter/Platform qua Spring Boot Test, Mockito, Spring Test/MockMvc (`standaloneSetup`), `MockRestServiceServer` cho client email; có dependency Spring Security Test và các test starter cho JPA/Validation/Web MVC.
- Chưa có Testcontainers, test repository/database integration hoặc test khởi động toàn bộ Spring context.
- Frontend: `package.json` chỉ có `dev`, `build`, `lint`, `preview`; không khai báo Jest, Vitest, Testing Library, Cypress, Playwright hay script test. Không có file test/spec frontend của ứng dụng.
- Không có `src/test/resources`, cấu hình `application-test.*` hay profile test. Các test backend hiện tại dùng mock, không cần khởi tạo DB.

### Convention trong 16 file Java test

- Dùng `@Test`, `@BeforeEach`, `@ParameterizedTest`, `@ValueSource`, `@CsvSource`, `@EnumSource`; Mockito qua `@ExtendWith(MockitoExtension.class)`, `@Mock`, `when`, `verify`, `verifyNoInteractions`, `ArgumentCaptor`. Một số fixture setup dùng `lenient()`.
- Service được dựng trực tiếp với repository/service dependency mock. Dữ liệu tạo bằng constructor entity/DTO; ID thường gán bằng `ReflectionTestUtils.setField`. Helper/factory chủ yếu là private helper trong từng test class, chưa có factory chia sẻ toàn bộ suite.
- `ListingPhoneApiTest` dựng `MockMvc` bằng `MockMvcBuilders.standaloneSetup`; không dựng security filter chain. `AuthControllerTest` là unit test trực tiếp, không chạy MVC context.
- JWT/filter test gọi service/filter helper trực tiếp; `SecurityConfigTest` kiểm tra CORS, chưa kiểm tra toàn bộ ma trận route/quyền qua HTTP.
- `BrevoEmailServiceTest` dùng `MockRestServiceServer`, không gửi email qua mạng thật.
- Không có `@SpringBootTest`, repository integration test, Testcontainers, frontend test hoặc test WebSocket end-to-end.

### Các test class đã đọc và số lượt chạy

| Test class | Lượt test | Phạm vi chính |
|---|---:|---|
| `AuthControllerTest` | 1 | Controller xác thực và phản hồi lỗi. |
| `ListingPhoneApiTest` | 6 | MockMvc cho endpoint lấy phone: tin ACTIVE, trạng thái không hiển thị và không tìm thấy. |
| `JwtAuthenticationFilterTest` | 1 | Quy tắc route được cho phép với tài khoản khóa. |
| `JwtServiceTest` | 3 | Phát hành/kiểm tra JWT và token không hợp lệ. |
| `SecurityConfigTest` | 1 | Cấu hình CORS. |
| `AuthServiceTest` | 14 | Đăng ký OTP, hết hạn, thử sai, gửi lại, login và Google login. |
| `BrevoEmailServiceTest` | 4 | Request email, header và lỗi từ client email được mock. |
| `CallIceServerServiceTest` | 6 | Cấu hình ICE/TURN và thông tin credential. |
| `ChatServiceTest` | 54 | Hội thoại, phân quyền participant, message/location, bán, lịch sử call và review. |
| `ListingDraftServiceTest` | 3 | Lưu, đọc, xóa draft và ownership. |
| `ListingModerationEmailListenerTest` | 1 | Xử lý lỗi khi gửi email sau kiểm duyệt. |
| `ListingReportServiceTest` | 4 | Báo cáo tin, hành động admin và trạng thái báo cáo. |
| `ListingServiceTest` | 51 | Tạo/tìm tin, kiểm tra ảnh/danh mục, trạng thái, xóa, phone và truy vấn. |
| `UserNotificationServiceTest` | 4 | Danh sách và cập nhật trạng thái đọc. |
| `UserProfileServiceTest` | 7 | Hồ sơ, theo dõi và avatar. |
| `UserReportServiceTest` | 12 | Báo cáo người dùng, giới hạn, xử lý và khóa/mở tài khoản. |

## 5. Kết quả chạy backend test

Lệnh chạy trong PowerShell, thư mục `backend/demo`:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.12.1'
.\mvnw.cmd test
```

Kết quả ngày 29/11/2026: `Tests run: 172, Failures: 0, Errors: 0, Skipped: 0`; `BUILD SUCCESS`, thời gian test Maven khoảng 8,56 giây. Biến `JAVA_HOME` ban đầu trỏ sai thư mục nên wrapper không chạy; lệnh trên chỉ đặt biến trong tiến trình PowerShell hiện tại.

Một số test cố ý log lỗi mô phỏng (Brevo HTTP 401 và email listener HTTP 503); các test đó vẫn pass. Mockito cũng in cảnh báo dynamic agent attach trên JDK 21; không làm test fail.

## 6. Thứ tự ưu tiên đề xuất viết test

| Ưu tiên | Critical path | Lý do/phạm vi nên phủ |
|---|---|---|
| P0 | Xác thực, OTP, JWT và phân quyền | Đăng ký → nhận/xác minh OTP → login; giới hạn resend/thử sai; token hết hạn/sai chữ ký; MEMBER/ADMIN; tài khoản bị khóa; các route admin và dữ liệu của người khác. Bổ sung test HTTP với security filter thực, vì hiện chủ yếu là unit test. |
| P0 | Luồng đăng và công khai tin | Seller tạo tin → `PENDING` → admin duyệt → `ACTIVE` → xuất hiện trên search/detail; kiểm tra reject, dữ liệu nhạy cảm trong response, ownership khi sửa/xóa và các chuyển trạng thái. |
| P0 | Bảo vệ thông tin liên hệ | Ma trận chưa đăng nhập/đã đăng nhập/tài khoản khóa cho phone endpoint; xác nhận chủ trương hiện tại là mọi user đăng nhập được xem phone tin ACTIVE. Kiểm tra phone không lộ trong danh sách/chi tiết công khai. |
| P0 | Chat và dữ liệu hội thoại | Chỉ participant được đọc/gửi; REST và WebSocket; token WebSocket; các loại TEXT/LOCATION/IMAGE/VIDEO; payload lỗi/quá lớn; presence và gửi tới đúng hai bên. |
| P1 | Bán, đánh giá và cuộc gọi | Seller xác nhận bán đúng hội thoại; không bán hai lần; đánh giá đúng điều kiện; call signaling, participant, trạng thái call và cấp ICE/TURN. |
| P1 | Kiểm duyệt báo cáo và khóa tài khoản | Báo cáo tin/người dùng, chống trùng/giới hạn, quyền admin, xử lý DISMISS/REMOVE_LISTING/LOCK_USER, mở khóa và quyền của tài khoản bị khóa. |
| P1 | Draft, tìm kiếm, favorites | Chủ sở hữu draft, lọc/phân trang/sort, chỉ ACTIVE được công khai/yêu thích; trạng thái rỗng và lỗi API. |
| P2 | Hồ sơ, follow, notifications, danh mục | Quyền cập nhật avatar/follow, đọc thông báo của đúng user, seed/category admin và số liệu thống kê. |
| P3 | Trang tĩnh và tiện ích frontend | BuyingGuide, SafetyPolicy, CheckIn dùng localStorage, layout/wordmark/scroll control; chỉ bắt đầu sau khi có Vitest/Playwright được cài và cấu hình. |

## 7. Rủi ro và điểm cần chú ý khi đọc code

1. Các test hiện có thiên về unit service với mock; chưa có kiểm tra end-to-end cho security filter chain, database/migration hoặc WebSocket. Do đó số lượt test pass chưa chứng minh được tích hợp thật giữa các lớp.
2. `application.properties` đặt một số credential trực tiếp trong cấu hình và có URL PostgreSQL mặc định trỏ tới database cloud; không có profile test tách riêng. Test hiện tại không khởi động Spring context nên không cần DB, nhưng chạy app/integration test cần đặc biệt tránh sử dụng cấu hình mặc định này.
3. Hibernate mặc định `ddl-auto=update`, Flyway mặc định tắt dù có migration V1–V25; cách quản lý schema runtime vì vậy có thể khác với lịch sử migration.
4. `AdminAccountInitializer` đồng bộ mật khẩu/role của tài khoản theo cấu hình mỗi lần khởi động; cấu hình credential yếu hoặc dùng chung có thể ảnh hưởng tài khoản admin đang tồn tại.
5. Endpoint phone chỉ yêu cầu đã đăng nhập và tin ACTIVE, không kiểm tra quan hệ với người bán/hội thoại và không ghi log truy cập. Đây là ranh giới riêng tư cần xác nhận theo chính sách sản phẩm.
6. Quy tắc chuyển trạng thái không nằm trong enum/domain method mà phân tán trong nhiều service; `Listing.changeStatus` tự nó không kiểm tra chuyển trạng thái hợp lệ. `EXPIRED` hiện chưa thấy luồng tạo trạng thái; `DELETED` chủ yếu là giá trị lọc, trong khi một số xóa là hard delete hoặc cờ `sellerRemoved`.
7. Cấu hình bảo mật route/CORS hiện mới có test CORS và một số helper; chưa có bộ test ma trận unauthenticated/MEMBER/ADMIN cho tất cả endpoint.

## 8. Thay đổi trong khảo sát

- Cập nhật mục `Lệnh chạy test` trong `AGENTS.md` bằng lệnh backend, lệnh chạy một lớp và ghi rõ frontend chưa cấu hình unit/e2e runner.
- Tạo báo cáo này tại `docs/test-reports/00-khao-sat.md`.
- Không viết/sửa test, không sửa production code và không thêm dependency.
