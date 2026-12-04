# Phân tích repo: Chợ Hời

> Phạm vi: đọc README, cấu hình, mã nguồn frontend/backend và toàn bộ migration Flyway hiện có. Bỏ qua `node_modules`, `target`, `dist` và dữ liệu build. Nội dung dưới đây dựa vào code; tài liệu dự án chỉ được dùng để bổ sung bối cảnh và được ghi chú khi khác với code. Không ghi giá trị biến môi trường hay secret.

## 1. Tổng quan hệ thống

- **Tên:** Chợ Hời (`cho-hoi-api`, repo `student-parttime-marketplace`).
- **Mục đích:** nền tảng rao vặt trực tuyến cho người mua và người bán đăng/tìm tin, nhắn tin và đánh giá giao dịch. Mô tả được thể hiện trong `README.md:1-4`; các luồng hiện thực trong `backend/demo/src/main/java/com/example/demo`.
- **Ngôn ngữ/framework:** Java 21, Spring Boot 4.1.1, Spring MVC, Spring Security, Spring Data JPA/Hibernate, Spring WebSocket, Flyway; frontend TypeScript/React 19, Vite 8. `backend/demo/pom.xml`, `frontend/package.json`.
- **Database:** PostgreSQL (PostgreSQL JDBC, cấu hình Spring datasource); Neon được nhắc trong `application.properties`/README. Hibernate `ddl-auto` mặc định `update`; Flyway mặc định `false` theo `backend/demo/src/main/resources/application.properties`.
- **Message broker/cache:** không thấy Kafka, RabbitMQ, Redis hay queue broker. Moderation dùng Spring `ApplicationEventPublisher` trong cùng tiến trình; OTP cleanup là `@Scheduled`; chat dùng WebSocket. Có state trong bộ nhớ của WebSocket handler và cache Promise cho danh sách địa giới ở browser, không phải cache dùng chung.
- **Dịch vụ ngoài có bằng chứng:**
  - Brevo Transactional Email API (OTP và email moderation), `BrevoEmailService.java`.
  - Google ID token/OAuth identity verification, `GoogleIdentityTokenVerifier.java`; frontend có `@react-oauth/google`.
  - Groq Chat Completions, `GroqDescriptionService.java`.
  - Cloudinary upload trực tiếp từ frontend cho ảnh, ảnh/video chat, `frontend/src/services/CloudinaryUpload.ts`.
  - Open API địa giới Việt Nam `provinces.open-api.vn`, `AdministrativeLocationApi.ts`.
  - Google STUN, tùy chọn TURN/Metered cho WebRTC, `CallIceServerService.java`.
- **Kiến trúc:** monorepo ứng dụng web, backend là modular monolith Spring Boot + frontend SPA React; chưa thấy các service backend triển khai riêng hoặc giao tiếp nội bộ qua network.
  - Backend có Dockerfile multi-stage chạy JRE 21; frontend có Vercel rewrite về SPA (`backend/demo/Dockerfile`, `frontend/vercel.json`). README mô tả triển khai backend Render/frontend Vercel.
  - `backend/demo/src/main/java/com/example/demo/controller`: REST controllers.
  - `.../service`: nghiệp vụ, tích hợp email/AI/ICE; có 14 class `@Service`.
  - `.../model`, `.../repository`, `.../dto`, `.../security`, `.../config`, `.../chat`.
  - `backend/demo/src/main/resources/db/migration`: migrations SQL V1–V30.
  - `frontend/src/{pages,components,services,domain,data,utils}`.
  - `docs/`, `DB/`: tài liệu và sơ đồ (không phải runtime modules).

## 2. Tác nhân bên ngoài (External entities)

| Tên | Loại | Tương tác | Bằng chứng |
|---|---|---|---|
| Người dùng chưa đăng nhập | Người dùng/browser | Xem/tìm tin công khai, gửi thông tin đăng ký/đăng nhập | `ListingController.java`, `AuthController.java`, `SecurityConfig.java` |
| Thành viên/người mua/người bán | Người dùng/browser | REST với JWT, upload media, chat qua WebSocket, signaling cuộc gọi WebRTC | `MarketplaceApi.ts`, `ChatWebSocketHandler.java`, `CloudinaryUpload.ts` |
| Quản trị viên | Người dùng/browser | Duyệt tin, xử lý báo cáo, quản lý tài khoản/danh mục; role ADMIN | `AdminController.java:49-50` |
| PostgreSQL/Neon | Database ngoài tiến trình | JPA/JDBC đọc ghi dữ liệu; health endpoint thực thi `select 1` | `application.properties`, `HealthController.java:18-22` |
| Brevo | Dịch vụ email | Backend gửi OTP và email kết quả kiểm duyệt qua HTTPS | `BrevoEmailService.java` |
| Google Identity | Hệ thống định danh ngoài | Frontend nhận credential; backend kiểm tra Google ID token và audience/claims | `GoogleIdentityTokenVerifier.java`, `AuthController.java` |
| Groq | Dịch vụ AI | Backend gửi nội dung tin dạng prompt, nhận mô tả sản phẩm | `GroqDescriptionService.java` |
| Cloudinary | Lưu trữ media ngoài | Browser upload trực tiếp, nhận `secure_url`; backend lưu URL, không thấy backend chuyển file | `CloudinaryUpload.ts`, `ListingService.java` |
| Open API địa giới Việt Nam | API ngoài | Browser lấy danh sách tỉnh/thành và phường/xã | `AdministrativeLocationApi.ts` |
| STUN/TURN (Google/Metered hoặc cấu hình riêng) | Dịch vụ WebRTC | Backend cấp cấu hình ICE; browser dùng cho kết nối peer-to-peer | `CallIceServerService.java`, `ChatController.java` |
| Bộ lập lịch ứng dụng | Cron-like nội bộ | Xóa đăng ký OTP đã hết hạn theo fixed delay | `AuthService.java` (`deleteExpiredRegistrations`) |

## 3. Điểm vào dữ liệu (Entry points)

REST dưới đây là tổng hợp mapping controller; `@RequestMapping` của class là prefix. Có **50 handler REST**. Kiểu body là DTO/record theo chữ ký; response ghi theo kiểu trả về. Hầu hết route nghiệp vụ yêu cầu JWT theo security config; endpoint health và một số đọc công khai có thể anonymous.

| Loại | Method + Route | Handler | Dữ liệu đầu vào | Trả về |
|---|---|---|---|---|
| REST | POST `/api/auth/google` | `AuthController.loginWithGoogle` | `GoogleLoginRequest.credential` | `AuthResponse` (JWT + user) |
| REST | POST `/api/auth/register` | `AuthController.register` | `RegisterRequest` | `MessageResponse` |
| REST | POST `/api/auth/register/verify` | `AuthController.verifyRegistration` | `VerifyRegistrationRequest` | `AuthResponse` |
| REST | POST `/api/auth/register/resend` | `AuthController.resendRegistrationCode` | `EmailRequest` | `MessageResponse` |
| REST | POST `/api/auth/login` | `AuthController.login` | `LoginRequest` | `AuthResponse` |
| REST | GET `/api/auth/me` | `AuthController.currentUser` | Principal JWT | `UserSummary` |
| REST | GET `/api/health` | `HealthController.health` | Không | `HealthResponse`; kiểm tra DB `select 1` |
| REST | GET `/api/categories` | `CategoryController.list` | Không | `List<CategoryResponse>` |
| REST | GET `/api/listings` | `ListingController.search` | Query: keyword, category, location, condition, minPrice, maxPrice, sort, page, size | `Page<ListingResponse>` |
| REST | GET `/api/listings/mine` | `ListingController.myListings` | Query status/page/size | `Page<ListingResponse>` |
| REST | GET `/api/listings/draft` | `ListingController.getDraft` | JWT | `ListingDraftRequest` hoặc 204 |
| REST | PUT `/api/listings/draft` | `ListingController.saveDraft` | `ListingDraftRequest` | 204 |
| REST | DELETE `/api/listings/draft` | `ListingController.deleteDraft` | JWT | 204 |
| REST | GET `/api/listings/{id}` | `ListingController.detail` | Path `id` | `ListingResponse` |
| REST | GET `/api/listings/{id}/phone` | `ListingController.sellerPhone` | Path `id`, JWT; kiểm tra người bán đã duyệt liên hệ | `PhoneResponse` |
| REST | POST `/api/listings` | `ListingController.create` | `CreateListingRequest` (title/category/price/condition/location/contactPhone/image/images/description/negotiable/giveaway/specs) | 201 + `ListingResponse` |
| REST | PATCH `/api/listings/{id}/status` | `ListingController.updateStatus` | Path `id`, `StatusRequest` | `ListingResponse` |
| REST | DELETE `/api/listings/{id}` | `ListingController.deleteOwnListing` | Path `id` | 204 |
| REST | POST `/api/generate-description` | `GenerateDescriptionController.generate` | `GenerateDescriptionRequest` | `{description}` |
| REST | GET `/api/favorites` | `FavoriteController.list` | JWT | `List<ListingResponse>` |
| REST | POST `/api/favorites/{listingId}` | `FavoriteController.add` | Path `listingId` | 201, body rỗng |
| REST | DELETE `/api/favorites/{listingId}` | `FavoriteController.remove` | Path `listingId` | 204 |
| REST | GET `/api/chat/ice-servers` | `ChatController.iceServers` | Principal user | `List<Map>` ICE servers |
| REST | GET `/api/chat/conversations` | `ChatController.conversations` | JWT | `List<ChatConversationResponse>` |
| REST | POST `/api/chat/listings/{listingId}` | `ChatController.openForListing` | Path `listingId` | `ChatConversationResponse` |
| REST | GET `/api/chat/conversations/{conversationId}/messages` | `ChatController.messages` | Path `conversationId` | `List<ChatMessageResponse>` |
| REST | POST `/api/chat/conversations/{conversationId}/sold` | `ChatController.confirmSale` | Path `conversationId` | `ChatConversationResponse` |
| REST | GET `/api/chat/conversations/{conversationId}/reviews` | `ChatController.reviewStatus` | Path `conversationId` | `ChatReviewStatusResponse` |
| REST | POST `/api/chat/conversations/{conversationId}/reviews` | `ChatController.submitReview` | Path + `ChatReviewRequest` | `ChatReviewStatusResponse` |
| REST | GET `/api/chat/reviews/users/{userId}` | `ChatController.publicUserReviews` | Path `userId` | `List<ChatReviewResponse>` |
| REST | POST `/api/reports` | `ReportController.create` | `CreateReportRequest`; route dispatches listing report hoặc user report theo fields | `ListingReportSubmittedResponse` hoặc `UserReportSubmittedResponse` |
| REST | GET `/api/notifications` | `NotificationController.list` | JWT | `NotificationFeedResponse` |
| REST | PATCH `/api/notifications/{id}/read` | `NotificationController.markRead` | Path `id` | 204 |
| REST | PATCH `/api/notifications/read-all` | `NotificationController.markAllRead` | JWT | 204 |
| REST | GET `/api/users/{id}/profile` | `UserProfileController.profile` | Path `id`, optional current principal | `UserProfileResponse` |
| REST | PUT `/api/users/{id}/follow` | `UserProfileController.follow` | Path `id` | `UserProfileResponse` |
| REST | DELETE `/api/users/{id}/follow` | `UserProfileController.unfollow` | Path `id` | `UserProfileResponse` |
| REST | PUT `/api/users/{id}/avatar` | `UserProfileController.updateAvatar` | Path + `UpdateAvatarRequest` | `UserProfileResponse` |
| REST, admin | GET `/api/admin/listings` | `AdminController.listings` | Query status/page/size | `Page<ListingResponse>` |
| REST, admin | GET `/api/admin/users` | `AdminController.users` | Query keyword/page/size | `Page<AdminUserResponse>` |
| REST, admin | PATCH `/api/admin/users/{id}/status` | `AdminController.updateUserStatus` | Path + `UpdateUserStatusRequest` | `AdminUserResponse` |
| REST, admin | GET `/api/admin/reports` | `AdminController.reports` | Query status/page/size | `Page<AdminReportResponse>` |
| REST, admin | PATCH `/api/admin/reports/{id}` | `AdminController.processReport` | Path + `ProcessReportRequest` | `AdminReportResponse` |
| REST, admin | GET `/api/admin/user-reports` | `AdminController.userReports` | Query status/page/size | `Page<AdminUserReportResponse>` |
| REST, admin | PATCH `/api/admin/user-reports/{id}` | `AdminController.updateUserReport` | Path + `UpdateUserReportStatusRequest` | `AdminUserReportResponse` |
| REST, admin | POST `/api/admin/listings/{id}/approve` | `AdminController.approve` | Path `id` | `ListingResponse` |
| REST, admin | POST `/api/admin/listings/{id}/reject` | `AdminController.reject` | Path + `RejectListingRequest` | `ListingResponse` |
| REST, admin | GET `/api/admin/stats` | `AdminController.stats` | Query date `from`/`to` | `AdminStatsResponse` |
| REST, admin | POST `/api/admin/categories` | `AdminController.createCategory` | `CreateCategoryRequest` | `CategoryResponse` |
| REST, admin | GET `/api/admin/categories` | `AdminController.categories` | Không | `List<CategoryResponse>` |
| WebSocket | `/ws/chat` | `ChatWebSocketHandler` | JSON đầu tiên xác thực JWT; sau đó message/contact/call signal payload, tối đa 65,536 ký tự | Broadcast JSON cho các participant; loại message lỗi được gửi trong socket |
| Cron | `AuthService.deleteExpiredRegistrations` | `@Scheduled(fixedDelayString=OTP_CLEANUP_INTERVAL_MS)` | Không có request; thời gian lấy từ config | Xóa pending registration hết hạn; không có response bên ngoài |

**WebSocket payload/event đã thấy trong handler:** `message` (TEXT/LOCATION/IMAGE/VIDEO), `contact-approve`; signaling `call-invite`, `call-accept`, `call-decline`, `call-offer`, `call-answer`, `call-ice`, `call-end`, `call-busy`; server gửi `sale-confirmed`, `contact-approved` và broadcast message. Signaling cuộc gọi không tương đương queue/broker.

## 4. Tiến trình xử lý (Processes)

### Đăng ký OTP / đăng nhập

1. `AuthController.register` → `AuthService.register` kiểm tra Gmail, chuẩn hóa email/phone, giới hạn resend; tạo/cập nhật `PendingRegistration` (password và OTP đã hash), ghi DB. Input `RegisterRequest`, output `MessageResponse`.
2. `BrevoEmailService.sendVerificationCode` gọi Brevo HTTPS với email nhận và mã OTP. Không thấy OTP thô được ghi vào bảng; chỉ OTP hash trong pending registration.
3. `AuthController.verifyRegistration` → `AuthService.verifyRegistration` đọc pending row, kiểm tra hết hạn/số lần sai/OTP; ghi `UserAccount`, xóa pending row, phát JWT. Input `VerifyRegistrationRequest`, output `AuthResponse`.
4. `AuthService.login` đọc `user_accounts`, so khớp password hash và kiểm tra account enabled; output JWT.
5. Google login nhận credential từ frontend; `GoogleIdentityTokenVerifier.verify` xác minh token/claims; `AuthService.loginWithGoogle` đọc hoặc tạo/cập nhật `user_accounts`, có thể xóa pending registration cùng email; output JWT.
6. Cron `deleteExpiredRegistrations` xóa các pending có `expires_at` trước hiện tại; tham số `OTP_CLEANUP_INTERVAL_MS`.

### Đăng tin, lưu nháp, tìm kiếm và moderation

1. Browser upload file trực tiếp Cloudinary; nhận URL HTTPS (`secure_url`). Hệ thống DB chỉ ghi URL, không có bằng chứng lưu file binary trong PostgreSQL.
2. `POST /api/listings` → `ListingController.create` → `ListingService.create`: xác thực user/category active, kiểm tra giveaway/ảnh (tối đa 10), ghi `listings` và collection `listing_images`, xóa `listing_drafts` của seller. Trạng thái model khởi tạo PENDING. Input `CreateListingRequest`; output `ListingResponse`.
3. `GET /api/listings` → `ListingService.search`: đọc `listings` + `categories`, lọc status ACTIVE, keyword/location/category/condition/price, phân trang. `GET /{id}` tăng `views` và trả tin ACTIVE.
4. Nháp: `ListingDraftService` đọc/ghi/xóa `listing_drafts` của user hiện hành; `content_json` là TEXT chứa JSON.
5. Admin duyệt/từ chối → `ListingService.moderate`: cập nhật `listings.status`/`review_reason`; gọi `UserNotificationService.notifyListingStatus` ghi `user_notifications`; phát `ListingModerationEmailEvent`.
6. Sau commit DB, `ListingModerationEmailListener` xử lý event trong tiến trình và gọi Brevo để gửi email moderation. Không có topic/queue broker.
7. Chủ tin xóa tin: `deleteOwnListing` đổi cờ `seller_removed` hoặc xóa tin rejected cùng một số dữ liệu phụ; không phải mọi thao tác delete đều hard-delete. Chi tiết phụ thuộc status trong `ListingService.deleteOwnListing`.

### Chat, liên hệ và cuộc gọi

1. Buyer mở chat từ tin ACTIVE → `ChatService.openForListing`: đọc `listings`, tạo/đọc `chat_conversations` theo `(listing_id,buyer_id)`.
2. WebSocket handler xác thực JWT. Tin nhắn gọi `ChatService.sendMessage`/`sendLocationMessage`/`sendMediaMessage`; kiểm tra participant, approval và giới hạn tối đa 3 tin nhắn phía buyer trước seller approval; ghi `chat_messages`, cập nhật `chat_conversations.updated_at`, ghi `user_notifications` cho người nhận, broadcast qua WebSocket.
3. GET messages đánh dấu tin chưa đọc đã đọc trong `chat_messages.read_at`, rồi đọc và trả lịch sử.
4. Seller `contact-approve` → `ChatService.approveSellerContact` cập nhật `chat_conversations.seller_contact_approved`; broadcast event. Trạng thái này cho phép buyer tiếp tục contact; `GET /listings/{id}/phone` cũng kiểm tra trạng thái trước khi trả `listings.contact_phone`.
5. Call signaling chuyển tiếp giữa hai participant qua WebSocket. `GET /api/chat/ice-servers` cấp STUN/TURN config. Audio/video thực hiện qua WebRTC/browser peers; signaling không lưu offer/ICE payload vào DB theo code đã khảo sát.
6. Call status (nhỡ/từ chối/hủy/kết thúc) được ghi dưới dạng `chat_messages` loại MISSED_CALL/CALL; nội dung chứa kết quả và duration format, không lưu audio/video.
7. Seller xác nhận đã bán → `ChatService.confirmSale`: cập nhật listing thành SOLD, thêm `chat_sales`; sau đó route broadcast `sale-confirmed`. Review đọc/ghi `chat_reviews`, `chat_review_tags`, `chat_review_images`, gắn với conversation+listing+reviewer.

### Yêu thích, theo dõi, báo cáo, thông báo

- Favorite endpoints → `FavoriteService` ghi/đọc `favorites` và join `listings`/`user_accounts`.
- Profile follow/unfollow → `UserProfileService` ghi/xóa `user_follows`; profile lấy user và thống kê liên quan.
- Báo tin vi phạm → `/api/reports` phân luồng `ListingReportService` ghi `listing_reports`, hoặc `UserReportService` ghi `reports` (user target; source có thể PROFILE/POST/CHAT, context được lưu vào `post_id`/`chat_room_id`).
- Admin xử lý user report: `UserReportService` đổi status, có thể cập nhật account status/flag và ghi `user_notifications` cho reporter/reportee. Đây là quan hệ workflow, không phải event broker.
- Notification endpoints đọc `user_notifications`; mark one/all read cập nhật `read_at`.

### Sinh mô tả AI

`POST /api/generate-description` → `GroqDescriptionService.generate`: gửi title/category/price/location/attributes đến URL Groq Chat Completions với model cấu hình; response `choices[0].message.content`; không thấy nội dung này tự động được lưu vào `listings` (client nhận kết quả và xử lý tiếp).

## 5. Kho dữ liệu (Data stores)

| Tên | Loại | Module đọc | Module ghi | File định nghĩa |
|---|---|---|---|---|
| PostgreSQL | SQL | Các `service`/`repository`, health controller | Auth, Listing, Chat, Favorite, Profile, Report, Notification, Category, Admin | `application.properties`; Flyway `db/migration`; JPA `model` |
| `pending_registrations` | SQL entity (table không có migration V1–V30) | AuthService | AuthService và cron cleanup | `PendingRegistration.java`; Flyway không có `CREATE TABLE` |
| Cloudinary assets | Object/media storage ngoài | Frontend render URL trả từ API/DB | Frontend browser upload ảnh/media | `frontend/src/services/CloudinaryUpload.ts` |
| Bộ nhớ runtime WebSocket | In-memory concurrent maps | `ChatWebSocketHandler` | `ChatWebSocketHandler` | `backend/.../chat/ChatWebSocketHandler.java` |
| Cache danh mục tỉnh | In-memory Promise phía frontend | `AdministrativeLocationApi` | Lần tải API đầu của browser | `frontend/src/services/AdministrativeLocationApi.ts` |
| Queue/broker | Không tìm thấy | — | — | Dependencies `backend/demo/pom.xml`; tìm producer/consumer không thấy broker |
| Cache server (Redis, v.v.) | Không tìm thấy | — | — | `pom.xml`, `package.json`, cấu hình |

## 6. Mô hình dữ liệu chi tiết (cho ERD)

**Quy ước:** kiểu SQL dưới đây là kiểu trong migration; nếu cột chỉ được suy ra từ entity thì nêu kiểu Java/JPA. `NOT NULL`/`NULL` theo entity/migration; DB default phân biệt với giá trị khởi tạo trong Java. `IDENTITY` là generated primary key. Các index/unique được liệt kê riêng cho từng bảng. Nguồn cấu trúc: `backend/demo/src/main/resources/db/migration/V1__create_marketplace_schema.sql` đến `V30__scope_chat_conversations_to_listing.sql`, và các class trong `backend/demo/src/main/java/com/example/demo/model`.

### `user_accounts` — `UserAccount.java`; V1, V11, V19, V20, V22

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | BIGSERIAL | NO | identity | yes | — | — | PK |
| full_name | VARCHAR(120) | NO | — | — | — | — | — |
| email | VARCHAR(254) | NO | — | — | — | yes | unique |
| password_hash | VARCHAR(100) | YES* | — | — | — | — | — |
| google_id | VARCHAR(255) | YES | — | — | — | yes (nullable unique) | unique |
| phone | VARCHAR(20) | YES | — | — | — | — | — |
| avatar_url | VARCHAR(2048) | YES | — | — | — | — | — |
| auth_provider | VARCHAR(20) | NO | DB `'local'`; Java `local` | — | — | — | — |
| email_verified | BOOLEAN | NO | DB TRUE; Java TRUE | — | — | — | — |
| role | VARCHAR(20) | NO | Java MEMBER; migration không đặt default | — | — | — | — |
| status | VARCHAR(20) | NO | Java ACTIVE; migration không đặt default | — | — | — | — |
| is_flagged | BOOLEAN | NO | FALSE | — | — | — | — |
| created_at | TIMESTAMPTZ | NO | Java `Instant.now()` | — | — | — | — |
| last_active_at | TIMESTAMPTZ | YES | — | — | — | — | — |

Unique: `uk_user_accounts_email`, `uk_user_accounts_google_id`. `password_hash` nullable sau V20 cho Google accounts; V1 ban đầu NOT NULL, V20 loại bỏ NOT NULL.

### `categories` — `Category.java`; V1

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | BIGSERIAL | NO | identity | yes | — | — | PK |
| name | VARCHAR(80) | NO | — | — | — | — | — |
| slug | VARCHAR(100) | NO | — | — | — | yes | unique |
| active | BOOLEAN | NO | TRUE | — | — | — | — |

### `listings` — `Listing.java`; V1, V2, V5, V16, V28

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | BIGSERIAL | NO | identity | yes | — | — | PK |
| title | VARCHAR(150) | NO | — | — | — | — | — |
| category_id | BIGINT | NO | — | — | `categories.id` | — | `idx_listings_category` |
| price | NUMERIC(15,2) | NO | — | — | — | — | — |
| condition | VARCHAR(10) | NO | enum string | — | — | — | — |
| location | VARCHAR(160) | NO | — | — | — | — | — |
| contact_phone | VARCHAR(20) | YES | — | — | — | — | — |
| image_url | TEXT | NO | — | — | — | — | — |
| seller_name | VARCHAR(120) | NO | — | — | — | — | — |
| seller_initials | VARCHAR(4) | NO | — | — | — | — | — |
| seller_rating | NUMERIC(3,2) | NO | DB 5.00; Java 5 | — | — | — | — |
| seller_reviews | INTEGER | NO | DB 0 | — | — | — | — |
| description | TEXT | NO | — | — | — | — | — |
| status | VARCHAR(12) | NO | Java PENDING | — | — | — | `idx_listings_status_created_at` |
| review_reason | TEXT | YES | — | — | — | — | — |
| views | BIGINT | NO | DB 0 | — | — | — | — |
| negotiable | BOOLEAN | NO | DB FALSE | — | — | — | — |
| giveaway | BOOLEAN | NO | DB FALSE | — | — | — | — |
| seller_removed | BOOLEAN | NO | DB FALSE | — | — | — | — |
| specs_text | TEXT | NO | DB empty string; Java empty | — | — | — | — |
| created_at | TIMESTAMPTZ | NO | Java `Instant.now()` | — | — | — | `idx_listings_status_created_at`, `idx_listings_seller_created_at` |
| seller_id | BIGINT | NO in migration; entity join not explicitly `nullable=false` | — | — | `user_accounts.id` | — | `idx_listings_seller_created_at` |

Constraints: `price >= 0`; `giveaway` thì `price=0` (V5). Index `(status,created_at DESC)`, `(seller_id,created_at DESC)`, `(category_id)`. V28 thay `category VARCHAR` bằng FK `category_id`.

### `listing_images` — `Listing.images` (`@ElementCollection`); V3

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| listing_id | BIGINT | NO | — | thành phần | `listings.id ON DELETE CASCADE` | — | PK tổng hợp |
| image_order | INTEGER | NO | — | thành phần | — | — | PK tổng hợp |
| image_url | TEXT | NO | — | — | — | — | — |

PK `(listing_id,image_order)`; giới hạn tối đa 10 ảnh được kiểm tra trong `ListingService`, không thấy CHECK DB cho giới hạn này.

### `favorites` — `Favorite.java`; V1

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | BIGSERIAL | NO | identity | yes | — | — | PK |
| user_id | BIGINT | NO | — | — | `user_accounts.id ON DELETE CASCADE` | — | unique |
| listing_id | BIGINT | NO | — | — | `listings.id ON DELETE CASCADE` | — | unique |
| created_at | TIMESTAMPTZ | NO | Java `Instant.now()` | — | — | — | — |

Unique `(user_id,listing_id)`.

### `listing_drafts` — `ListingDraft.java`; V4

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | BIGSERIAL | NO | identity | yes | — | — | PK |
| seller_id | BIGINT | NO | — | — | `user_accounts.id ON DELETE CASCADE` | yes | unique |
| content_json | TEXT | NO | — | — | — | — | — |
| updated_at | TIMESTAMPTZ | NO | Java assigned | — | — | — | — |

### `chat_conversations` — `ChatConversation.java`; V6, V25, V26, V27, V30

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | BIGSERIAL | NO | identity | yes | — | — | PK |
| listing_id | BIGINT | NO | — | — | `listings.id ON DELETE CASCADE` | thành phần UQ | UQ final |
| buyer_id | BIGINT | NO | — | — | `user_accounts.id ON DELETE CASCADE` | thành phần UQ | UQ final; buyer index |
| seller_id | BIGINT | NO | — | — | `user_accounts.id ON DELETE CASCADE` | — | seller index |
| user_1_id | BIGINT | NO sau V26 | — | — | `user_accounts.id ON DELETE CASCADE` | — | unique cặp canonical |
| user_2_id | BIGINT | NO sau V26 | — | — | `user_accounts.id ON DELETE CASCADE` | — | unique cặp canonical |
| created_at | TIMESTAMPTZ | NO | Java `Instant.now()` | — | — | — | — |
| updated_at | TIMESTAMPTZ | NO | Java `Instant.now()` | — | — | — | buyer/seller index |
| seller_contact_approved | BOOLEAN | NO | FALSE | — | — | — | — |

Unique cuối cùng `(listing_id,buyer_id)` sau V30. V26 từng đặt unique `(user_1_id,user_2_id)` nhưng V30 bỏ unique đó; hai cột vẫn có FK và CHECK `user_1_id < user_2_id`. Index `(buyer_id,updated_at DESC)` và `(seller_id,updated_at DESC)`. `sale_confirmed_at` thêm V12 đã bị V25 drop; không thuộc schema cuối.

### `chat_messages` — `ChatMessage.java`; V6–V10, V21, V26

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | BIGSERIAL | NO | identity | yes | — | — | PK |
| conversation_id | BIGINT | NO | — | — | `chat_conversations.id ON DELETE CASCADE` | — | `(conversation_id,sent_at)` |
| listing_id | BIGINT | YES | — | — | `listings.id ON DELETE SET NULL` | — | — |
| sender_id | BIGINT | NO | — | — | `user_accounts.id ON DELETE CASCADE` | — | — |
| content | TEXT | NO | — | — | — | — | — |
| message_type | VARCHAR(12) | NO | TEXT | — | — | — | — |
| latitude | DOUBLE PRECISION | YES | — | — | — | — | — |
| longitude | DOUBLE PRECISION | YES | — | — | — | — | — |
| map_url | TEXT | YES | — | — | — | — | — |
| sent_at | TIMESTAMPTZ | NO | Java `Instant.now()` | — | — | — | `(conversation_id,sent_at)` |
| read_at | TIMESTAMPTZ | YES | — | — | — | — | — |

CHECK nội dung trim không rỗng; CHECK loại message và dữ liệu tọa độ/vị trí nằm trong V7–V21 migrations. Giá trị enum hiện tại `TEXT, LOCATION, IMAGE, VIDEO, MISSED_CALL, CALL`.

### `chat_sales` — `ChatSale.java`; V25/V26

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | BIGSERIAL | NO | identity | yes | — | — | PK |
| conversation_id | BIGINT | NO | — | — | `chat_conversations.id ON DELETE CASCADE` | thành phần UQ | unique |
| listing_id | BIGINT | NO | — | — | `listings.id ON DELETE CASCADE` | thành phần UQ | unique |
| confirmed_at | TIMESTAMPTZ | NO | Java `Instant.now()` | — | — | — | — |

Unique `(conversation_id,listing_id)`.

### `chat_reviews` — `ChatReview.java`; V12, V25, V26

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | BIGSERIAL | NO | identity | yes | — | — | PK |
| conversation_id | BIGINT | NO | — | — | `chat_conversations.id ON DELETE CASCADE` | thành phần UQ | UQ final; index |
| listing_id | BIGINT | NO sau V26 | — | — | `listings.id ON DELETE CASCADE` | thành phần UQ | UQ final |
| reviewer_id | BIGINT | NO | — | — | `user_accounts.id ON DELETE CASCADE` | thành phần UQ | UQ final |
| reviewee_id | BIGINT | NO | — | — | `user_accounts.id ON DELETE CASCADE` | — | — |
| rating | INTEGER | NO | — | — | — | — | — |
| comment | VARCHAR(500) | NO | DB empty string | — | — | — | — |
| created_at | TIMESTAMPTZ | NO | Java assigned | — | — | — | index conversation |

CHECK rating 1–5; unique `(conversation_id,listing_id,reviewer_id)`. Index `(conversation_id)`.

### `chat_review_tags` — `ChatReview.tags` (`@ElementCollection`); V12

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| review_id | BIGINT | NO | — | thành phần | `chat_reviews.id ON DELETE CASCADE` | — | PK |
| tag | VARCHAR(80) | NO | — | thành phần | — | — | PK tổng hợp |

PK `(review_id,tag)`.

### `chat_review_images` — `ChatReview.images` (`@ElementCollection`); V12

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| review_id | BIGINT | NO | — | thành phần | `chat_reviews.id ON DELETE CASCADE` | — | PK |
| image_order | INTEGER | NO | — | thành phần | — | — | PK tổng hợp |
| image_url | TEXT | NO | — | — | — | — | — |

PK `(review_id,image_order)`.

### `listing_reports` — `ListingReport.java`; V13

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | BIGSERIAL | NO | identity | yes | — | — | PK |
| reporter_id | BIGINT | NO | — | — | `user_accounts.id` (default NO ACTION) | thành phần UQ | UQ |
| listing_id | BIGINT | NO | — | — | `listings.id` (default NO ACTION) | thành phần UQ | UQ |
| reason | TEXT | NO | — | — | — | — | — |
| status | VARCHAR(16) | NO | OPEN | — | — | — | status/created index |
| created_at | TIMESTAMPTZ | NO | Java assigned | — | — | — | status/created index |

Unique `(reporter_id,listing_id)`; CHECK status `OPEN|DISMISSED|RESOLVED`; index `(status,created_at DESC)`.

### `user_notifications` — `UserNotification.java`; V14, V23

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | BIGSERIAL | NO | identity | yes | — | — | PK |
| recipient_id | BIGINT | NO | — | — | `user_accounts.id ON DELETE CASCADE` | — | recipient indexes |
| notification_type | VARCHAR(32) | NO | Java enum | — | — | — | — |
| title | VARCHAR(160) | NO | — | — | — | — | — |
| detail | VARCHAR(1000) | NO | — | — | — | — | — |
| target_id | VARCHAR(64) | NO | — | — | Không có FK; tham chiếu ngầm theo type | — | — |
| created_at | TIMESTAMPTZ | NO | Java `Instant.now()` | — | — | — | `(recipient_id,created_at DESC)` |
| read_at | TIMESTAMPTZ | YES | — | — | — | — | partial `(recipient_id,read_at)` với read_at NULL |

CHECK type được mở rộng ở V23. Enum hiện hành có `LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE, REPORT_STATUS, ACCOUNT_STATUS`.

### `user_follows` — `UserFollow.java`; V18

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | BIGSERIAL | NO | identity | yes | — | — | PK |
| follower_id | BIGINT | NO | — | — | `user_accounts.id ON DELETE CASCADE` | thành phần UQ | UQ |
| followed_id | BIGINT | NO | — | — | `user_accounts.id ON DELETE CASCADE` | thành phần UQ | UQ; `idx_user_follows_followed` |

Unique `(follower_id,followed_id)`; CHECK không tự follow.

### `reports` — `UserReport.java`; V22–V24, V26

| Cột | Kiểu | Nullable | Default | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | BIGSERIAL | NO | identity | yes | — | — | PK |
| reporter_id | BIGINT | NO | — | — | `user_accounts.id` (default NO ACTION) | thành phần partial unique | `(reporter_id,created_at DESC)` |
| reported_user_id | BIGINT | NO | — | — | `user_accounts.id` (default NO ACTION) | thành phần partial unique | `(reported_user_id,status,created_at DESC)` |
| source_type | VARCHAR(16) | NO | — | — | — | thành phần partial unique | — |
| post_id | BIGINT | YES | — | — | `listings.id` (default NO ACTION) | biểu thức COALESCE | — |
| chat_room_id | BIGINT | YES | — | — | `chat_conversations.id` (default NO ACTION) | biểu thức COALESCE | — |
| reason | VARCHAR(24) | NO | — | — | — | — | — |
| description | TEXT | NO | — | — | — | — | — |
| evidence_urls | JSONB | NO | `[]` | — | — | — | — |
| status | VARCHAR(16) | NO | PENDING | — | — | — | hai index target/reporter |
| resolution_reason | TEXT | YES | — | — | — | — | — |
| created_at | TIMESTAMPTZ | NO | CURRENT_TIMESTAMP | — | — | — | hai index target/reporter |
| updated_at | TIMESTAMPTZ | NO | CURRENT_TIMESTAMP | — | — | — | — |

CHECK context: CHAT cần `chat_room_id`, POST cần `post_id`, PROFILE không có hai FK context; CHECK không tự báo cáo. `source_type` là quan hệ ngữ cảnh kiểu polymorphic được giới hạn bằng CHECK, nhưng cột FK cho post/chat vẫn là FK thật. Partial unique index cho report status PENDING theo reporter/target/source/context. Không thấy `ON DELETE` cascade chỉ định cho các FK.

### `pending_registrations` — `PendingRegistration.java`; không có migration trong V1–V30

Entity khai báo bảng và unique email; **[CHƯA CHẮC]** kiểu/default/index/FK DB thực tế tùy schema do Hibernate tạo hoặc deployment thủ công. Các thông tin bên dưới theo JPA model:

| Cột | Kiểu model | Nullable JPA | Default model | PK | FK | Unique | Index |
|---|---|---:|---|---|---|---|---|
| id | Long | NO | identity | yes | — | — | PK |
| email | String(254) | NO | — | — | — | yes | unique |
| full_name | String(120) | NO | — | — | — | — | — |
| password_hash | String(100) | NO | — | — | — | — | — |
| phone | String(20) | YES | — | — | — | — | — |
| otp_hash | String(100) | NO | — | — | — | — | — |
| expires_at | Instant | NO | assigned by AuthService | — | — | — | — |
| last_sent_at | Instant | NO | assigned by AuthService | — | — | — | — |
| failed_attempts | int | NO | assigned by entity/service | — | — | — | — |
| created_at | Instant | NO | assigned by AuthService | — | — | — | — |

### Quan hệ và cardinality

| Nguồn.cột → đích.cột | Cardinality | onDelete/onUpdate | Ghi chú |
|---|---|---|---|
| `listings.seller_id → user_accounts.id` | user 1-N listings | Không khai báo cascade trong V1; default DB | Seller trong model nullable mặc định JPA, nhưng migration đặt NOT NULL |
| `listings.category_id → categories.id` | category 1-N listings | Default DB | Thêm tại V28 |
| `listing_images.listing_id → listings.id` | listing 1-N images | CASCADE | Collection ảnh sắp thứ tự |
| `favorites.user_id → user_accounts.id` | user 1-N favorites | CASCADE | Cặp user/listing unique |
| `favorites.listing_id → listings.id` | listing 1-N favorites | CASCADE | Hai FK tạo quan hệ N-N user/listing qua favorites |
| `listing_drafts.seller_id → user_accounts.id` | user 1-0..1 draft | CASCADE | `seller_id` unique |
| `chat_conversations.listing_id → listings.id` | listing 1-N conversations | CASCADE | |
| `chat_conversations.buyer_id → user_accounts.id` | user 1-N conversations (buyer) | CASCADE | |
| `chat_conversations.seller_id → user_accounts.id` | user 1-N conversations (seller) | CASCADE | |
| `chat_conversations.user_1_id/user_2_id → user_accounts.id` | user 1-N canonical pair entries | CASCADE | FK được tạo V26; hai field chỉ là scalar trong entity |
| `chat_messages.conversation_id → chat_conversations.id` | conversation 1-N messages | CASCADE | |
| `chat_messages.sender_id → user_accounts.id` | user 1-N messages | CASCADE | |
| `chat_messages.listing_id → listings.id` | listing 1-N messages (nullable) | SET NULL | Có từ V26 |
| `chat_sales.conversation_id → chat_conversations.id` | conversation 1-N sale rows | CASCADE | |
| `chat_sales.listing_id → listings.id` | listing 1-N sale rows | CASCADE | Unique conversation/listing |
| `chat_reviews.conversation_id → chat_conversations.id` | conversation 1-N reviews | CASCADE | |
| `chat_reviews.listing_id → listings.id` | listing 1-N reviews | CASCADE | |
| `chat_reviews.reviewer_id/reviewee_id → user_accounts.id` | user 1-N reviews | CASCADE | Hai role user riêng |
| `chat_review_tags.review_id → chat_reviews.id` | review 1-N tags | CASCADE | Tag value có unique trong review |
| `chat_review_images.review_id → chat_reviews.id` | review 1-N images | CASCADE | Ảnh có thứ tự |
| `listing_reports.reporter_id → user_accounts.id` | user 1-N listing reports | Default DB (NO ACTION) | |
| `listing_reports.listing_id → listings.id` | listing 1-N listing reports | Default DB (NO ACTION) | |
| `user_notifications.recipient_id → user_accounts.id` | user 1-N notifications | CASCADE | |
| `user_follows.follower_id/followed_id → user_accounts.id` | user N-N user qua `user_follows` | CASCADE | Self-follow bị CHECK cấm |
| `reports.reporter_id/reported_user_id → user_accounts.id` | user 1-N reports (mỗi vai trò) | Default DB (NO ACTION) | |
| `reports.post_id → listings.id` | listing 1-N reports | Default DB (NO ACTION) | Nullable, chỉ dùng cho source POST |
| `reports.chat_room_id → chat_conversations.id` | conversation 1-N reports | Default DB (NO ACTION) | Nullable, chỉ dùng cho source CHAT |
| `user_notifications.target_id → listing/chat_conversation/report.id` | `[NGẦM]` theo notification type | Không có FK | `target_id` là VARCHAR, type xác định ngữ nghĩa |
| `pending_registrations.email → user_accounts.email` | `[NGẦM]` theo email | Không có FK | Email dùng để xác minh/đối chiếu trước tạo account |

**Enum:** `UserRole` (MEMBER, ADMIN), `AccountStatus` (ACTIVE, LOCKED), `ListingCondition` (NEW, USED), `ListingStatus` (PENDING, ACTIVE, REJECTED, SOLD, HIDDEN, EXPIRED, DELETED), `ChatMessageType` (TEXT, LOCATION, IMAGE, VIDEO, MISSED_CALL, CALL), `ListingReportStatus` (OPEN, DISMISSED, RESOLVED), `UserNotificationType` (LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE, REPORT_STATUS, ACCOUNT_STATUS), `UserReportSourceType` (CHAT, PROFILE, POST), `UserReportReason` (SCAM, PROHIBITED_ITEM, HARASSMENT, SPAM, OTHER), `UserReportStatus` (PENDING, REVIEWED, INVESTIGATING, RESOLVED, REJECTED, CLEARED). `AdminReportAction` là enum xử lý admin, không phải cột persistence trực tiếp.

**Soft delete:** không thấy `@SQLDelete`/soft-delete chung. Listing có cờ `seller_removed` và trạng thái `DELETED`; một số trạng thái xóa hard-delete theo service. Các thông tin này không chứng minh việc xóa user bị soft-delete.

## 7. Liên kết dữ liệu giữa các thành phần (Data linkage)

| Nguồn | Đích | Cơ chế | Dữ liệu truyền | Đồng bộ/Bất đồng bộ | Bằng chứng |
|---|---|---|---|---|---|
| Browser React | Spring REST API | HTTP/JSON, Bearer JWT | DTO/request, response entity/page | Đồng bộ request/response | `frontend/src/services/MarketplaceApi.ts` |
| Browser | Spring chat handler | WebSocket `/ws/chat` | Auth JWT, chat payload, contact/call signaling | Hai chiều realtime | `ChatWebSocketConfig.java`, `ChatWebSocketHandler.java` |
| Spring services/repositories | PostgreSQL | JDBC/JPA | entity/query | Đồng bộ trong transaction | `pom.xml`, `application.properties`, `repository/`, `model/` |
| Browser upload component | Cloudinary | HTTPS multipart POST | file + upload preset; nhận secure URL | Đồng bộ request/response | `CloudinaryUpload.ts` |
| Frontend địa chỉ | Provinces Open API | HTTPS GET | code tỉnh/depth; nhận province/wards JSON | Đồng bộ; cache Promise trong page runtime | `AdministrativeLocationApi.ts` |
| AuthService | Brevo | HTTPS REST | recipient, OTP/message; cấu hình sender | Đồng bộ REST call | `BrevoEmailService.java` |
| Moderation workflow | `ListingModerationEmailEvent` → listener | Spring in-process event, AFTER_COMMIT | listing id, recipient info, status, reason | Sau commit; listener gọi email | `UserNotificationService.java`, `ListingModerationEmailListener.java` |
| GroqDescriptionService | Groq Chat Completions | HTTPS REST | model, prompt, title/category/price/location/attributes | Đồng bộ | `GroqDescriptionService.java` |
| Frontend Google OAuth | AuthController/Google verifier | HTTP credential JSON; backend verify ID token | Google credential → identity claims | Request/response | `AuthController.java`, `GoogleIdentityTokenVerifier.java` |
| Backend CallIceServerService | Browser WebRTC | REST ICE config (STUN/TURN URLs, credentials) | ICE server config | REST đồng bộ; browser peer signaling/media realtime | `ChatController.java`, `CallIceServerService.java` |
| Browser peers | Browser peers via STUN/TURN/WebRTC | WebRTC peer connection | audio/video media trực tiếp; signaling qua backend WebSocket | Signaling realtime; media peer-to-peer/relay | `frontend/src/pages/InboxPage.tsx`, `ChatWebSocketHandler.java` |

### Topic/queue/event

| Tên | Producer | Consumer | Payload |
|---|---|---|---|
| `ListingModerationEmailEvent` | `UserNotificationService.notifyListingStatus` | `ListingModerationEmailListener.sendModerationEmail` | `listingId, recipientEmail, recipientName, listingTitle, status, reason` |
| WebSocket `message` | client gửi qua handler; server broadcast response đã lưu | WebSocket clients thuộc conversation | `conversationId`, sender/body/type/location/media; server response `ChatMessageResponse` |
| WebSocket call events | Browser gửi call signaling | `ChatWebSocketHandler` xác thực participant rồi forward đến peer | `call-invite/accept/decline/offer/answer/ice/end/busy`, conversation/sender/call fields |
| WebSocket `contact-approve` | seller browser | Handler/ChatService; server broadcast `contact-approved` | `conversationId` |
| WebSocket `sale-confirmed` | ChatController sau confirm sale | Hai participant | `conversationId` |
| Queue broker/topic bên ngoài | Không thấy | Không thấy | Không áp dụng |

### Phụ thuộc import giữa module

- `controller` phụ thuộc `service`, DTO và đôi chỗ repository/model (ví dụ AdminController).
- `service` phụ thuộc `repository`, `model`, DTO và service lân cận: `ListingService` → `CategoryRepository`, `ChatConversationRepository`, `ListingDraftService`, `UserNotificationService`; `ChatService` → conversation/message/review/sale/listing/user repositories và `UserNotificationService`.
- `AuthService` → `PendingRegistrationRepository`, `UserAccountRepository`, `JwtService`, `GoogleIdentityTokenVerifier`, `BrevoEmailService`.
- `ChatWebSocketHandler` → `JwtService`, `UserDetailsService`, `ChatService`.
- `frontend/src/App.tsx`/pages gọi `MarketplaceApi`; components/pages gọi Cloudinary upload hoặc AdministrativeLocationApi trực tiếp.
- Các liên kết module trên là import/call trực tiếp, không phải microservice transport.

### Tên biến môi trường/config kết nối

Chỉ liệt kê tên, không ghi giá trị: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `DB_POOL_SIZE`, `DB_MAX_LIFETIME_MS`, `DB_KEEPALIVE_TIME_MS`, `JPA_DDL_AUTO`, `FLYWAY_ENABLED`, `BREVO_API_KEY`, `BREVO_FROM_EMAIL`, `BREVO_FROM_NAME`, `GROQ_API_KEY`, `JWT_SECRET`, `JWT_SECRET_BASE64`, `JWT_EXPIRATION_MS`, `GOOGLE_CLIENT_ID`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `CORS_ALLOWED_ORIGINS`, `OTP_EXPIRATION_MINUTES`, `OTP_RESEND_COOLDOWN_SECONDS`, `OTP_MAX_ATTEMPTS`, `OTP_CLEANUP_INTERVAL_MS`, `TURN_URLS`, `TURN_SHARED_SECRET`, `TURN_CREDENTIAL_TTL_SECONDS`, `TURN_USERNAME`, `TURN_CREDENTIAL`, `METERED_TURN_USERNAME`, `METERED_TURN_PASSWORD`, `METERED_DOMAIN`, `VITE_API_BASE_URL`, `VITE_GOOGLE_CLIENT_ID`, `VITE_CLOUDINARY_CLOUD_NAME`, `VITE_CLOUDINARY_UPLOAD_PRESET`.

Bằng chứng: `.env.example`, `frontend/.env.example`, `backend/demo/src/main/resources/application.properties`, các `@Value` trong services. Một số tên là property/config name được map sang env theo Spring relaxed binding.

## 8. Mermaid nháp

### DFD mức 0 và mức 1

```mermaid
flowchart LR
  Browser[Người dùng / Browser]
  Admin[Quản trị viên]
  App[Chợ Hời: React SPA + Spring API]
  DB[(PostgreSQL)]
  Brevo[Brevo Email]
  Google[Google Identity]
  Groq[Groq AI]
  Cloudinary[Cloudinary Media]
  Provinces[Provinces Open API]
  RTC[STUN/TURN + WebRTC peers]
  Browser <-->|Level 0: REST / WebSocket| App
  Admin <-->|REST admin| App
  App <--> DB
  App -->|OTP / moderation mail| Brevo
  App <-->|verify token| Google
  App <-->|prompt / description| Groq
  Browser <-->|upload / secure URL| Cloudinary
  Browser <-->|province JSON| Provinces
  Browser <-->|ICE config / WebRTC| RTC
  subgraph L1[DFD mức 1 - tiến trình trong ứng dụng]
    P1[1. Auth & OTP]
    P2[2. Listing / search / moderation]
    P3[3. Chat / call signaling / reviews]
    P4[4. Favorites / profiles / follows]
    P5[5. Reports / notifications / admin]
    P6[6. AI description]
    D1[(user_accounts, pending_registrations)]
    D2[(listings, categories, listing_drafts, listing_images, favorites)]
    D3[(chat_conversations, chat_messages, chat_sales, chat_reviews)]
    D4[(reports, listing_reports, user_notifications, user_follows)]
    P1 --> D1
    P2 --> D2
    P3 --> D3
    P4 --> D1
    P4 --> D4
    P5 --> D2
    P5 --> D4
    P1 -->|OTP| Brevo
    P2 -->|moderation email event| Brevo
    P6 --> Groq
  end
```

### Liên kết giữa module/service

```mermaid
flowchart LR
  UI[React pages/components] --> API[MarketplaceApi]
  UI --> Upload[CloudinaryUpload]
  UI --> Location[AdministrativeLocationApi]
  API --> C[Spring Controllers]
  C --> S[Services]
  C --> WS[ChatWebSocketHandler]
  WS --> Chat[ChatService]
  S --> R[Spring Data Repositories]
  R --> DB[(PostgreSQL)]
  S -->|ApplicationEventPublisher| E[ListingModerationEmailEvent]
  E --> L[TransactionalEventListener AFTER_COMMIT]
  L --> Brevo[Brevo]
  S --> Groq[Groq API]
  S --> Google[Google ID token verifier]
  C --> ICE[CallIceServerService]
  ICE --> Peer[Browser WebRTC / STUN-TURN]
  Upload --> Cloudinary[Cloudinary]
  Location --> Provinces[Provinces Open API]
```

### ERD

```mermaid
erDiagram
  USER_ACCOUNTS ||--o{ LISTINGS : sells
  CATEGORIES ||--o{ LISTINGS : classifies
  LISTINGS ||--o{ LISTING_IMAGES : has
  USER_ACCOUNTS ||--o{ LISTING_DRAFTS : drafts
  USER_ACCOUNTS ||--o{ FAVORITES : saves
  LISTINGS ||--o{ FAVORITES : saved_in
  LISTINGS ||--o{ CHAT_CONVERSATIONS : discusses
  USER_ACCOUNTS ||--o{ CHAT_CONVERSATIONS : buyer
  USER_ACCOUNTS ||--o{ CHAT_CONVERSATIONS : seller
  USER_ACCOUNTS ||--o{ CHAT_CONVERSATIONS : canonical_user_1
  USER_ACCOUNTS ||--o{ CHAT_CONVERSATIONS : canonical_user_2
  CHAT_CONVERSATIONS ||--o{ CHAT_MESSAGES : contains
  USER_ACCOUNTS ||--o{ CHAT_MESSAGES : sends
  LISTINGS o|--o{ CHAT_MESSAGES : context
  CHAT_CONVERSATIONS ||--o{ CHAT_SALES : sale
  LISTINGS ||--o{ CHAT_SALES : sold_item
  CHAT_CONVERSATIONS ||--o{ CHAT_REVIEWS : reviews
  LISTINGS ||--o{ CHAT_REVIEWS : about
  USER_ACCOUNTS ||--o{ CHAT_REVIEWS : reviewer
  USER_ACCOUNTS ||--o{ CHAT_REVIEWS : reviewee
  CHAT_REVIEWS ||--o{ CHAT_REVIEW_TAGS : tags
  CHAT_REVIEWS ||--o{ CHAT_REVIEW_IMAGES : images
  USER_ACCOUNTS ||--o{ LISTING_REPORTS : reports_listing
  LISTINGS ||--o{ LISTING_REPORTS : reported_listing
  USER_ACCOUNTS ||--o{ USER_NOTIFICATIONS : receives
  USER_ACCOUNTS ||--o{ USER_FOLLOWS : follower
  USER_ACCOUNTS ||--o{ USER_FOLLOWS : followed
  USER_ACCOUNTS ||--o{ REPORTS : reporter
  USER_ACCOUNTS ||--o{ REPORTS : reported_user
  LISTINGS o|--o{ REPORTS : post_context
  CHAT_CONVERSATIONS o|--o{ REPORTS : chat_context
  USER_ACCOUNTS {
    bigint id PK
    varchar email UK
    varchar role
    varchar status
  }
  CATEGORIES {
    bigint id PK
    varchar slug UK
  }
  LISTINGS {
    bigint id PK
    bigint seller_id FK
    bigint category_id FK
    varchar status
  }
  LISTING_IMAGES {
    bigint listing_id PK, FK
    int image_order PK
  }
  LISTING_DRAFTS {
    bigint id PK
    bigint seller_id FK, UK
  }
  FAVORITES {
    bigint id PK
    bigint user_id FK
    bigint listing_id FK
  }
  CHAT_CONVERSATIONS {
    bigint id PK
    bigint listing_id FK
    bigint buyer_id FK
    bigint seller_id FK
  }
  CHAT_MESSAGES {
    bigint id PK
    bigint conversation_id FK
    bigint sender_id FK
    bigint listing_id FK
  }
  CHAT_SALES {
    bigint id PK
    bigint conversation_id FK
    bigint listing_id FK
  }
  CHAT_REVIEWS {
    bigint id PK
    bigint conversation_id FK
    bigint listing_id FK
    bigint reviewer_id FK
    bigint reviewee_id FK
  }
  CHAT_REVIEW_TAGS {
    bigint review_id PK, FK
    varchar tag PK
  }
  CHAT_REVIEW_IMAGES {
    bigint review_id PK, FK
    int image_order PK
  }
  LISTING_REPORTS {
    bigint id PK
    bigint reporter_id FK
    bigint listing_id FK
  }
  USER_NOTIFICATIONS {
    bigint id PK
    bigint recipient_id FK
    varchar target_id
  }
  USER_FOLLOWS {
    bigint id PK
    bigint follower_id FK
    bigint followed_id FK
  }
  REPORTS {
    bigint id PK
    bigint reporter_id FK
    bigint reported_user_id FK
    bigint post_id FK
    bigint chat_room_id FK
    varchar source_type
  }
  PENDING_REGISTRATIONS {
    bigint id PK
    varchar email UK
  }
```

## 9. Điểm chưa rõ & giả định

1. **[CHƯA CHẮC] Schema thực tế của `pending_registrations`:** entity `PendingRegistration.java:13-15` tồn tại, nhưng không có `CREATE TABLE pending_registrations` trong các migration V1–V30. `DB/README.md:47-48` cũng ghi nhận thiếu migration. Vì `JPA_DDL_AUTO` mặc định `update`, bảng có thể do Hibernate tạo ở một số môi trường; nếu Flyway-only/schema do DBA quản lý thì chưa đảm bảo tồn tại.
2. **[CHƯA CHẮC] Schema runtime đã chạy tới migration nào:** `application.properties:31,41` đặt Hibernate DDL auto mặc định `update` và Flyway mặc định tắt; README `README.md:30-42` yêu cầu áp dụng thủ công một số migration. Chưa kết nối database triển khai nên trạng thái cột/constraint thực tế chưa xác minh.
3. **Schema migrations theo thời gian có thay đổi:** V28 bỏ `listings.category` và thay bằng `category_id`; V25/V26 thay cấu trúc chat; V30 bỏ unique cặp canonical user và đặt unique `(listing_id,buyer_id)`. Báo cáo dùng schema cuối sau V30; DB chưa migrate có thể khác.
4. **`chat_conversations.user_1_id/user_2_id`:** migration V26 tạo FK/unique canonical pair; entity chỉ biểu diễn hai cột Long, không có association JPA. Đây là liên kết thực trong DB nhưng không phải object relation trong entity.
5. **Quan hệ notification target không ràng buộc:** `user_notifications.target_id` là string không FK; ngữ nghĩa phụ thuộc notification type, nên lineage tới listing/chat/report là `[NGẦM]`.
6. **Reports dạng context đa hình:** `reports.source_type` quyết định `post_id` hay `chat_room_id`; DB có hai FK nullable và CHECK logic, nhưng không có một FK polymorphic duy nhất. Giá trị PROFILE không tham chiếu record ngữ cảnh.
7. **Email event:** moderation event chạy trong process sau commit, không có persistence/retry broker. Nếu gửi mail lỗi listener log lỗi; DB moderation đã commit.
8. **[CHƯA CHẮC] Vòng đời media Cloudinary:** `CloudinaryUpload.ts:20-56,68-110` upload và nhận URL; `ListingService.java:257-286` xử lý xóa listing nhưng không thấy gọi xóa media. Không xác định được chính sách retention hoặc dọn media của provider.
9. **[CHƯA CHẮC] Kết nối call/WebRTC thực tế:** signaling và cấp ICE config có trong `ChatWebSocketHandler.java` và `CallIceServerService.java:22-108`; khả năng kết nối peer-to-peer/relay phụ thuộc browser, ICE server và network nên không thể kết luận chỉ từ source.
10. **[CHƯA CHẮC] Dữ liệu/vận hành runtime:** không kết nối DB hoặc gọi API ngoài trong khảo sát; không thể xác nhận trạng thái dữ liệu, endpoint đang deploy hay dịch vụ bên thứ ba có hoạt động. Config evidence: `application.properties:17-19,46-50,77-82`.
11. **No soft delete chung:** chỉ xác nhận cờ/status listing trong code; không suy rộng sang các bảng/account.

## Tóm tắt khảo sát

- **Bảng:** 16 bảng có `CREATE TABLE` trong Flyway + 1 entity-only `pending_registrations` = **17 bảng dự kiến**.
- **Quan hệ FK:** **31 cột/constraint FK** trong schema migrations cuối; thêm 2 quan hệ ngầm chủ yếu qua `user_notifications.target_id` và email đăng ký.
- **REST endpoint:** **50 handler**; thêm WebSocket `/ws/chat` và một scheduled cleanup job.
- **Service:** **14 class Spring `@Service`**; ngoài ra có controller, listener/component và scheduled method.
- **[CHƯA CHẮC]:** schema runtime chưa xác minh do Flyway mặc định tắt; `pending_registrations` không có migration; migration state trên môi trường triển khai; vận hành thực tế Cloudinary/Google/Groq/Brevo/TURN.
