# Dữ liệu khảo sát repo phục vụ vẽ sơ đồ

> **Phạm vi và cách đọc:** khảo sát tĩnh từ source, build/deploy config và README; không chạy ứng dụng, test, migration hay lệnh thay đổi dữ liệu. Không đọc `.env`/`.env.example`, không ghi lại bất kỳ giá trị bí mật nào. Dẫn chứng dưới dạng đường dẫn tương đối từ `docs/` và dòng nguồn. Khi schema giữa migration/entity khác nhau, nêu cả hai thay vì tự chọn một trạng thái database triển khai.

## PHẦN A — TỔNG QUAN

### A.1. Tên, mục đích, công nghệ gốc

- Tên hiển thị: **Chợ Hời**; mục tiêu là nền tảng rao vặt mua bán đồ cũ/mới, kết nối người mua và người bán gần nhau. ([README.md:1](../README.md#L1), [README.md:4](../README.md#L4))
- README yêu cầu Java 21, Node.js 20.19+ hoặc 22.12+, PostgreSQL 15+. Backend Maven khai báo Spring Boot 4.1.1, Java 21; frontend React 19.2.8, Vite 8.3.0, TypeScript ~6.0.2. ([README.md:6](../README.md#L6), [pom.xml:8](../backend/demo/pom.xml#L8), [pom.xml:30](../backend/demo/pom.xml#L30), [package.json:15](../frontend/package.json#L15), [package.json:28](../frontend/package.json#L28), [package.json:30](../frontend/package.json#L30))
- Tên artifact Maven là `com.example:demo:0.0.1-SNAPSHOT`; tên/description Maven đang để trống. ([pom.xml:11](../backend/demo/pom.xml#L11), [pom.xml:13](../backend/demo/pom.xml#L13))

### A.2. Cấu trúc cấp 1–2 và loại repo

Đây là **một repo kiểu monorepo**: frontend và backend cùng root, kèm tài liệu/database scripts. README mô tả trực tiếp cấu trúc mã nguồn. ([README.md:110](../README.md#L110), [README.md:114](../README.md#L114))

| Thư mục | Vai trò quan sát được |
|---|---|
| `backend/demo/` | Ứng dụng Spring Boot/Maven; `src/main/java/...` có `controller`, `service`, `repository`, `model`, `dto`, `security`, `config`, `chat`; `src/main/resources/db/migration` chứa SQL migrations. ([README.md:112](../README.md#L112), [pom.xml:1](../backend/demo/pom.xml#L1)) |
| `frontend/` | Ứng dụng React/TypeScript/Vite; `src/pages`, `components`, `services`, `domain`, `data`, `utils`; `public/` chứa asset tĩnh. ([README.md:114](../README.md#L114), [package.json:1](../frontend/package.json#L1)) |
| `DB/` | Tài liệu database; migration thực thi nằm trong `backend/demo/src/main/resources/db/migration`, không phải thư mục này. ([DB/README.md:1](../DB/README.md#L1), [README.md:113](../README.md#L113)) |
| `docs/` | Tài liệu đồ án, test reports, sơ đồ; tài liệu này là đầu ra khảo sát. |
| `.github/` | Có hướng dẫn Copilot/modernize; không thấy workflow CI trong `.github/workflows` ở inventory repo. |
| `graphify-out/` | Có sẵn graphify output/index; khảo sát này không chạy cập nhật graph. |

Không thấy repo con độc lập hoặc cấu hình worker riêng; một ứng dụng backend, một frontend và một database chính được mô tả. Phân loại này dựa trên cấu trúc và file triển khai đã thấy, không phải xác nhận trạng thái hệ thống production.

## PHẦN B — DỮ LIỆU CHO SƠ ĐỒ KIẾN TRÚC

### B.1. Các tầng và công nghệ

| Tầng | Công nghệ/phiên bản ghi trong repo | Bằng chứng |
|---|---|---|
| UI | React 19.2.8, TypeScript ~6.0.2, Vite 8.3.0; `@react-oauth/google` 0.13.5 | [package.json:13](../frontend/package.json#L13), [package.json:15](../frontend/package.json#L15), [package.json:28](../frontend/package.json#L28), [package.json:30](../frontend/package.json#L30) |
| API | Java 21, Spring Boot 4.1.1, Spring Web MVC, Spring Security, Spring Data JPA, WebSocket | [pom.xml:8](../backend/demo/pom.xml#L8), [pom.xml:30](../backend/demo/pom.xml#L30), [pom.xml:35](../backend/demo/pom.xml#L35), [pom.xml:39](../backend/demo/pom.xml#L39), [pom.xml:74](../backend/demo/pom.xml#L74), [pom.xml:78](../backend/demo/pom.xml#L78) |
| DB chính | PostgreSQL; README yêu cầu 15+; JDBC PostgreSQL + Hibernate/JPA | [README.md:10](../README.md#L10), [pom.xml:82](../backend/demo/pom.xml#L82) |
| Cache / queue / search server | **Không xác định thấy thành phần Redis, broker hay search engine riêng** trong dependencies/config source; tìm kiếm listing đi qua API/DB và lọc ở frontend service. | [pom.xml:33](../backend/demo/pom.xml#L33), [MarketplaceService.ts:25](../frontend/src/services/MarketplaceService.ts#L25) |
| Lưu media | Cloudinary upload trực tiếp từ browser; DB lưu URL/metadata. | [CloudinaryUpload.ts:35](../frontend/src/services/CloudinaryUpload.ts#L35), [CloudinaryUpload.ts:91](../frontend/src/services/CloudinaryUpload.ts#L91), [Listing.java:55](../backend/demo/src/main/java/com/example/demo/model/Listing.java#L55) |
| Realtime / gọi | Raw WebSocket `/ws/chat` cho chat, presence, tín hiệu gọi; WebRTC peer-to-peer cho media call. Không thấy SSE. | [ChatWebSocketConfig.java:28](../backend/demo/src/main/java/com/example/demo/config/ChatWebSocketConfig.java#L28), [ChatWebSocketHandler.java:123](../backend/demo/src/main/java/com/example/demo/chat/ChatWebSocketHandler.java#L123), [README.md:100](../README.md#L100) |

### B.2. Thành phần chạy riêng và giao tiếp

| Thành phần | Công nghệ, cổng/đường dẫn | Vai trò và luồng giao tiếp |
|---|---|---|
| Frontend | React/Vite; dev được README hướng dẫn tại `localhost:5173`; triển khai Vercel. | Gọi REST JSON đến `${VITE_API_BASE_URL}` (mặc định source là `http://localhost:8080/api`); lấy Google credential ở browser; upload media trực tiếp Cloudinary; nối WebSocket ở `/ws/chat`. ([README.md:69](../README.md#L69), [MarketplaceApi.ts:5](../frontend/src/services/MarketplaceApi.ts#L5), [MarketplaceApi.ts:671](../frontend/src/services/MarketplaceApi.ts#L671), [MarketplaceApi.ts:599](../frontend/src/services/MarketplaceApi.ts#L599)) |
| Backend | Spring Boot fat JAR; Dockerfile `EXPOSE 10000`, `PORT` được đọc từ application config. README local nói API `localhost:8080`. | REST `/api/**`, WebSocket `/ws/chat`; truy cập PostgreSQL, gọi Brevo/Groq và tạo ICE/TURN config. ([Dockerfile:13](../backend/demo/Dockerfile#L13), [application.properties:5](../backend/demo/src/main/resources/application.properties#L5), [README.md:65](../README.md#L65)) |
| Admin | Không phải service riêng: `AdminPage` trong cùng frontend, route frontend `/admin`, API `/api/admin/**`. | Admin UI gọi cùng backend; controller và method security yêu cầu role `ADMIN`. ([App.tsx:925](../frontend/src/App.tsx#L925), [AdminController.java:49](../backend/demo/src/main/java/com/example/demo/controller/AdminController.java#L49), [AdminController.java:50](../backend/demo/src/main/java/com/example/demo/controller/AdminController.java#L50)) |
| Scheduler | Không phải worker riêng: `@EnableScheduling` trong Spring app. | `AuthService` dọn đăng ký OTP hết hạn theo fixed-delay; không thấy cron service độc lập. ([DemoApplication.java:10](../backend/demo/src/main/java/com/example/demo/DemoApplication.java#L10), [AuthService.java:156](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L156)) |
| PostgreSQL | Dịch vụ ngoài ứng dụng; default/deploy cấu hình qua biến môi trường. | JPA/SQL migration; không có Redis hay message queue trong mô hình được tìm thấy. ([pom.xml:82](../backend/demo/pom.xml#L82), [README.md:12](../README.md#L12)) |

REST là HTTP JSON (frontend dùng `fetch`); backend cũng có raw WebSocket, không thấy GraphQL/gRPC. Mạch chính: **Browser → REST API → Spring service/repository → PostgreSQL**; **Browser ↔ `/ws/chat` ↔ backend**; call media browser-to-browser qua WebRTC; Google login: browser gửi Google ID credential lên API; media browser gửi trực tiếp Cloudinary. ([MarketplaceApi.ts:494](../frontend/src/services/MarketplaceApi.ts#L494), [MarketplaceApi.ts:501](../frontend/src/services/MarketplaceApi.ts#L501), [MarketplaceApi.ts:599](../frontend/src/services/MarketplaceApi.ts#L599), [CloudinaryUpload.ts:35](../frontend/src/services/CloudinaryUpload.ts#L35))

### B.3. Dịch vụ bên thứ ba

| Dịch vụ | Tích hợp/chức năng |
|---|---|
| Google Identity / Google OAuth client | `GoogleLogin` phía UI trả `credential`; backend verify Google ID token, audience, issuer và `email_verified`; không thấy redirect/callback OAuth server. ([GoogleAuthButton.tsx:28](../frontend/src/components/GoogleAuthButton.tsx#L28), [GoogleIdentityTokenVerifier.java:28](../backend/demo/src/main/java/com/example/demo/security/GoogleIdentityTokenVerifier.java#L28), [GoogleIdentityTokenVerifier.java:51](../backend/demo/src/main/java/com/example/demo/security/GoogleIdentityTokenVerifier.java#L51)) |
| Brevo Transactional Email API | HTTPS POST `https://api.brevo.com/v3/smtp/email`, dùng cho OTP đăng ký và thông báo kiểm duyệt; OTP gửi đồng bộ trong request. ([BrevoEmailService.java:24](../backend/demo/src/main/java/com/example/demo/service/BrevoEmailService.java#L24), [BrevoEmailService.java:108](../backend/demo/src/main/java/com/example/demo/service/BrevoEmailService.java#L108), [AuthService.java:101](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L101)) |
| Groq API | Sinh mô tả listing qua OpenAI Chat Completions, model `openai/gpt-oss-20b`; backend gọi `https://api.groq.com/openai/v1/chat/completions`. |
| Cloudinary | Upload ảnh listing và ảnh/video chat trực tiếp từ browser qua unsigned preset; ứng dụng nhận URL HTTPS. ([CloudinaryUpload.ts:23](../frontend/src/services/CloudinaryUpload.ts#L23), [CloudinaryUpload.ts:35](../frontend/src/services/CloudinaryUpload.ts#L35), [CloudinaryUpload.ts:81](../frontend/src/services/CloudinaryUpload.ts#L81)) |
| STUN/TURN | Google STUN mặc định; TURN có thể cấu hình coturn/shared-secret hoặc credentials, và có nhánh relay Metered. ([CallIceServerService.java:22](../backend/demo/src/main/java/com/example/demo/service/CallIceServerService.java#L22), [CallIceServerService.java:40](../backend/demo/src/main/java/com/example/demo/service/CallIceServerService.java#L40), [README.md:106](../README.md#L106), [README.md:108](../README.md#L108)) |
| provinces.open-api.vn | Frontend tải danh mục tỉnh/phường cho lựa chọn khu vực. ([AdministrativeLocationApi.ts:9](../frontend/src/services/AdministrativeLocationApi.ts#L9), [AdministrativeLocationApi.ts:22](../frontend/src/services/AdministrativeLocationApi.ts#L22)) |

Không thấy tích hợp SMS, cổng thanh toán hoặc analytics trong source đã khảo sát. Cloudinary là dịch vụ lưu/upload media; CDN behavior phụ thuộc dịch vụ, không có CDN config riêng trong repo.

### B.4. Hạ tầng/triển khai

- Backend có Dockerfile multi-stage Maven/JRE 21; expose port 10000; README hướng dẫn Render Web Service từ `backend/demo`. ([Dockerfile:1](../backend/demo/Dockerfile#L1), [Dockerfile:11](../backend/demo/Dockerfile#L11), [Dockerfile:13](../backend/demo/Dockerfile#L13), [README.md:81](../README.md#L81))
- Frontend có `vercel.json` rewrite mọi path về `/`, phù hợp SPA; README hướng dẫn deploy Vercel. Không có docker-compose, Kubernetes manifests hay workflow CI/CD trong inventory. ([vercel.json:2](../frontend/vercel.json#L2), [README.md:94](../README.md#L94))
- README đề cập Neon PostgreSQL, Render backend, Vercel frontend; hostname production cụ thể ngoài thông tin ví dụ trong tài liệu không thể xác nhận từ code. ([README.md:12](../README.md#L12), [README.md:81](../README.md#L81))
- **Mâu thuẫn cổng cần xác nhận:** README local ghi 8080, frontend fallback cũng 8080; Docker expose 10000 và backend lấy `PORT`. Không giả định cổng thực tế production. ([README.md:65](../README.md#L65), [MarketplaceApi.ts:5](../frontend/src/services/MarketplaceApi.ts#L5), [Dockerfile:13](../backend/demo/Dockerfile#L13), [application.properties:5](../backend/demo/src/main/resources/application.properties#L5))

### B.5. Bảo mật tầng kiến trúc

- `SecurityConfig`: session stateless, CSRF disable, JWT filter trước username/password filter; CORS allow origins từ config, các methods GET/POST/PUT/PATCH/DELETE/OPTIONS, headers Authorization/Content-Type; không cho credentials. ([SecurityConfig.java:40](../backend/demo/src/main/java/com/example/demo/security/SecurityConfig.java#L40), [SecurityConfig.java:49](../backend/demo/src/main/java/com/example/demo/security/SecurityConfig.java#L49), [SecurityConfig.java:81](../backend/demo/src/main/java/com/example/demo/security/SecurityConfig.java#L81))
- PasswordEncoder là BCrypt; JWT Bearer, HS signing, có subject email và role, mặc định expiry cấu hình một giờ; không thấy refresh token hay endpoint revoke. ([SecurityConfig.java:70](../backend/demo/src/main/java/com/example/demo/security/SecurityConfig.java#L70), [JwtService.java:26](../backend/demo/src/main/java/com/example/demo/security/JwtService.java#L26), [JwtService.java:39](../backend/demo/src/main/java/com/example/demo/security/JwtService.java#L39))
- Frontend lưu access token và user trong `localStorage`, gửi `Authorization: Bearer`; đây không phải HttpOnly cookie. ([MarketplaceApi.ts:627](../frontend/src/services/MarketplaceApi.ts#L627), [MarketplaceApi.ts:663](../frontend/src/services/MarketplaceApi.ts#L663))
- OTP có hạn dùng, hash, giới hạn sai và cooldown; không thấy rate-limit tổng quát cho mọi API. ([AuthService.java:58](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L58), [AuthService.java:118](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L118), [AuthService.java:234](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L234))
- Source `application.properties` có fallback literal cho một số cấu hình nhạy cảm, gồm `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_PASSWORD`; **không trích dẫn giá trị**. Cần xác nhận production luôn override các biến này và loại bỏ fallback yếu khỏi artifact. ([application.properties:19](../backend/demo/src/main/resources/application.properties#L19), [application.properties:58](../backend/demo/src/main/resources/application.properties#L58), [application.properties:65](../backend/demo/src/main/resources/application.properties#L65))
- Không thấy cấu hình bắt buộc HTTPS/TLS tại Spring; README yêu cầu HTTPS cho một số tính năng browser khi deploy nhưng terminate TLS ở đâu là **CHƯA XÁC ĐỊNH**. ([README.md:100](../README.md#L100))

### B.6. Danh sách biến môi trường

Chỉ liệt kê tên và mục đích, không kèm giá trị. Căn cứ cấu hình Spring, các tham chiếu frontend và README. Không đọc nội dung `.env`/`.env.example`. ([application.properties:5](../backend/demo/src/main/resources/application.properties#L5), [application.properties:17](../backend/demo/src/main/resources/application.properties#L17), [application.properties:46](../backend/demo/src/main/resources/application.properties#L46), [application.properties:50](../backend/demo/src/main/resources/application.properties#L50), [application.properties:58](../backend/demo/src/main/resources/application.properties#L58), [application.properties:61](../backend/demo/src/main/resources/application.properties#L61), [application.properties:64](../backend/demo/src/main/resources/application.properties#L64), [application.properties:68](../backend/demo/src/main/resources/application.properties#L68), [application.properties:75](../backend/demo/src/main/resources/application.properties#L75), [main.tsx:11](../frontend/src/main.tsx#L11), [CloudinaryUpload.ts:23](../frontend/src/services/CloudinaryUpload.ts#L23))

| Nhóm | Tên biến | Mô tả |
|---|---|---|
| Runtime/DB | `PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Cổng backend; kết nối/xác thực PostgreSQL. |
| Hikari | `DB_POOL_SIZE`, `DB_MAX_LIFETIME_MS`, `DB_KEEPALIVE_TIME_MS` | Kích thước pool và vòng đời/keepalive connection. |
| Schema | `JPA_DDL_AUTO`, `FLYWAY_ENABLED` | Hibernate DDL và bật/tắt Flyway. |
| JWT | `JWT_SECRET`, `JWT_SECRET_BASE64`, `JWT_EXPIRATION_MS` | Khóa ký, encoding và thời hạn access token. |
| Google | `GOOGLE_CLIENT_ID`, `VITE_GOOGLE_CLIENT_ID` | Backend audience verification và frontend Google provider. |
| Admin seed | `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Khởi tạo/nâng quyền tài khoản admin. |
| CORS | `CORS_ALLOWED_ORIGINS` | Allowed origin cho REST/WebSocket. |
| OTP | `OTP_EXPIRATION_MINUTES`, `OTP_RESEND_COOLDOWN_SECONDS`, `OTP_MAX_ATTEMPTS`, `OTP_CLEANUP_INTERVAL_MS` | Tuổi mã, cooldown, giới hạn thử, chu kỳ dọn pending registration. |
| Email | `BREVO_API_KEY`, `BREVO_FROM_EMAIL`, `BREVO_FROM_NAME` | API Brevo và thông tin người gửi. |
| AI | `GROQ_API_KEY` | Backend truy cập Groq Chat Completions. |
| Frontend API | `VITE_API_BASE_URL` | URL gốc API được bundle lúc build. |
| Media | `VITE_CLOUDINARY_CLOUD_NAME`, `VITE_CLOUDINARY_UPLOAD_PRESET` | Upload ảnh/video từ browser. |
| TURN | `TURN_URLS`, `TURN_SHARED_SECRET`, `TURN_CREDENTIAL_TTL_SECONDS`, `TURN_USERNAME`, `TURN_CREDENTIAL` | TURN URL, shared secret hoặc credential tĩnh và TTL credential tạm. |
| Metered fallback | `METERED_DOMAIN`, `METERED_TURN_USERNAME`, `METERED_TURN_PASSWORD` | Cấu hình relay/credential Metered; username/password được tham chiếu làm fallback của TURN. |

## PHẦN C — DỮ LIỆU CHO ERD

### C.1. Bảng/model và cột

Quy ước: PK/FK/unique/default/not-null chỉ nêu khi được khai báo rõ bởi migration/JPA. Kiểu dưới đây là kiểu SQL migration nếu có; với bảng chỉ được JPA quản lý, ghi kiểu Java/JPA tương ứng. `Instant` thường được map timestamp, nhưng kiểu vật lý của database đang chạy không thể xác nhận khi chưa introspect database.

| Bảng (model) | Cột: kiểu; khóa/ràng buộc/default/index; ý nghĩa |
|---|---|
| `user_accounts` (`UserAccount`) | `id BIGSERIAL` PK; `full_name VARCHAR(120)` NN; `email VARCHAR(254)` NN UNIQUE; `password_hash VARCHAR(100)` (entity cho phép null); `google_id VARCHAR(255)` UNIQUE nullable; `phone VARCHAR(20)` nullable; `avatar_url VARCHAR(2048)` nullable; `auth_provider VARCHAR(20)` NN default `local`; `email_verified BOOLEAN` NN default true; `role VARCHAR(20)` NN default MEMBER; `status VARCHAR(20)` NN default ACTIVE; `is_flagged BOOLEAN` NN default false; `created_at TIMESTAMPTZ` NN; `last_active_at TIMESTAMPTZ` nullable. ([V1__create_marketplace_schema.sql:1](../backend/demo/src/main/resources/db/migration/V1__create_marketplace_schema.sql#L1), [UserAccount.java:22](../backend/demo/src/main/java/com/example/demo/model/UserAccount.java#L22), [V20__add_google_auth_to_user_accounts.sql:1](../backend/demo/src/main/resources/db/migration/V20__add_google_auth_to_user_accounts.sql#L1), [V19__add_user_avatar_url.sql:1](../backend/demo/src/main/resources/db/migration/V19__add_user_avatar_url.sql#L1), [V11__add_user_last_active_at.sql:1](../backend/demo/src/main/resources/db/migration/V11__add_user_last_active_at.sql#L1), [V22__create_user_reports.sql:1](../backend/demo/src/main/resources/db/migration/V22__create_user_reports.sql#L1)) |
| `categories` (`Category`) | `id BIGSERIAL` PK; `name VARCHAR(80)` NN; `slug VARCHAR(100)` NN UNIQUE; `active BOOLEAN` NN default true. ([V1__create_marketplace_schema.sql:13](../backend/demo/src/main/resources/db/migration/V1__create_marketplace_schema.sql#L13), [Category.java:11](../backend/demo/src/main/java/com/example/demo/model/Category.java#L11)) |
| `listings` (`Listing`) | `id BIGSERIAL` PK; `title VARCHAR(150)` NN; `category_id BIGINT` NN FK `categories.id`; `price NUMERIC(15,2)` NN CHECK >=0; `condition VARCHAR(10)` NN; `location VARCHAR(160)` NN; `contact_phone VARCHAR(20)` nullable; `image_url TEXT` NN; `seller_name VARCHAR(120)` NN; `seller_initials VARCHAR(4)` NN; `seller_rating NUMERIC(3,2)` NN default 5; `seller_reviews INTEGER` NN default 0; `description TEXT` NN; `status VARCHAR(12)` NN default PENDING; `review_reason TEXT` nullable; `views BIGINT` NN default 0; `negotiable BOOLEAN` NN default false; `giveaway BOOLEAN` NN default false; `seller_removed BOOLEAN` NN default false; `specs_text TEXT` NN default empty; `created_at TIMESTAMPTZ` NN; `seller_id BIGINT` FK `user_accounts.id`. Một migration ban đầu khai báo `seller_id NOT NULL`, JPA hiện không khai báo `nullable=false`. ([V1__create_marketplace_schema.sql:21](../backend/demo/src/main/resources/db/migration/V1__create_marketplace_schema.sql#L21), [Listing.java:23](../backend/demo/src/main/java/com/example/demo/model/Listing.java#L23), [V2__add_listing_contact_phone.sql:1](../backend/demo/src/main/resources/db/migration/V2__add_listing_contact_phone.sql#L1), [V5__add_listing_giveaway.sql:1](../backend/demo/src/main/resources/db/migration/V5__add_listing_giveaway.sql#L1), [V16__add_seller_removed_listing_flag.sql:1](../backend/demo/src/main/resources/db/migration/V16__add_seller_removed_listing_flag.sql#L1), [V28__relate_listings_to_categories.sql:1](../backend/demo/src/main/resources/db/migration/V28__relate_listings_to_categories.sql#L1)) |
| `listing_images` (JPA collection) | `listing_id BIGINT` FK `listings.id`; `image_order INTEGER`; `image_url TEXT`; PK ghép (`listing_id`,`image_order`); delete listing cascade. ([V3__add_listing_images.sql:1](../backend/demo/src/main/resources/db/migration/V3__add_listing_images.sql#L1), [Listing.java:55](../backend/demo/src/main/java/com/example/demo/model/Listing.java#L55)) |
| `favorites` (`Favorite`) | `id BIGSERIAL` PK; `user_id BIGINT` NN FK user cascade; `listing_id BIGINT` NN FK listing cascade; `created_at TIMESTAMPTZ` NN; UNIQUE (`user_id`,`listing_id`). ([V1__create_marketplace_schema.sql:44](../backend/demo/src/main/resources/db/migration/V1__create_marketplace_schema.sql#L44), [Favorite.java:16](../backend/demo/src/main/java/com/example/demo/model/Favorite.java#L16)) |
| `listing_drafts` (`ListingDraft`) | `id BIGSERIAL` PK; `seller_id BIGINT` NN UNIQUE FK user cascade; `content_json TEXT` NN; `updated_at TIMESTAMPTZ` NN. ([V4__create_listing_drafts.sql:1](../backend/demo/src/main/resources/db/migration/V4__create_listing_drafts.sql#L1), [ListingDraft.java:15](../backend/demo/src/main/java/com/example/demo/model/ListingDraft.java#L15)) |
| `chat_conversations` (`ChatConversation`) | `id BIGSERIAL` PK; `listing_id BIGINT` NN FK listing; `buyer_id`, `seller_id BIGINT` NN FK users; `user_1_id`, `user_2_id BIGINT` NN FK users (canonical pair; `user_1_id < user_2_id`); `created_at`, `updated_at TIMESTAMPTZ` NN; `seller_contact_approved BOOLEAN` NN default false; UNIQUE (`user_1_id`,`user_2_id`). ([V6__create_realtime_chat.sql:1](../backend/demo/src/main/resources/db/migration/V6__create_realtime_chat.sql#L1), [V25__merge_chat_threads_by_user_pair.sql:139](../backend/demo/src/main/resources/db/migration/V25__merge_chat_threads_by_user_pair.sql#L139), [V26__ensure_chat_canonical_user_columns.sql:1](../backend/demo/src/main/resources/db/migration/V26__ensure_chat_canonical_user_columns.sql#L1), [V27__add_seller_contact_approval.sql:1](../backend/demo/src/main/resources/db/migration/V27__add_seller_contact_approval.sql#L1), [ChatConversation.java:16](../backend/demo/src/main/java/com/example/demo/model/ChatConversation.java#L16)) |
| `chat_messages` (`ChatMessage`) | `id BIGSERIAL` PK; `conversation_id BIGINT` NN FK conversation cascade; `listing_id BIGINT` nullable FK listing (`ON DELETE SET NULL`); `sender_id BIGINT` NN FK user cascade; `content TEXT` NN; `message_type VARCHAR(12)` NN default TEXT; `latitude`,`longitude DOUBLE PRECISION` nullable; `map_url TEXT` nullable; `sent_at TIMESTAMPTZ` NN; `read_at TIMESTAMPTZ` nullable. ([V6__create_realtime_chat.sql:15](../backend/demo/src/main/resources/db/migration/V6__create_realtime_chat.sql#L15), [V7__add_chat_location_messages.sql:1](../backend/demo/src/main/resources/db/migration/V7__add_chat_location_messages.sql#L1), [V25__merge_chat_threads_by_user_pair.sql:13](../backend/demo/src/main/resources/db/migration/V25__merge_chat_threads_by_user_pair.sql#L13), [ChatMessage.java:17](../backend/demo/src/main/java/com/example/demo/model/ChatMessage.java#L17)) |
| `chat_reviews` (`ChatReview`) | `id BIGSERIAL` PK; `conversation_id`, `listing_id`, `reviewer_id`, `reviewee_id BIGINT` NN FK; `rating INTEGER` NN CHECK 1–5; `comment VARCHAR(500)` NN default empty; `created_at TIMESTAMPTZ` NN. UNIQUE (`conversation_id`,`listing_id`,`reviewer_id`). ([V12__add_chat_sale_reviews.sql:4](../backend/demo/src/main/resources/db/migration/V12__add_chat_sale_reviews.sql#L4), [V25__merge_chat_threads_by_user_pair.sql:146](../backend/demo/src/main/resources/db/migration/V25__merge_chat_threads_by_user_pair.sql#L146), [ChatReview.java:21](../backend/demo/src/main/java/com/example/demo/model/ChatReview.java#L21)) |
| `chat_review_tags` (JPA collection) | `review_id BIGINT` FK review cascade; `tag VARCHAR(80)` NN; PK ghép (`review_id`,`tag`). |
| `chat_review_images` (JPA collection) | `review_id BIGINT` FK review cascade; `image_order INTEGER`; `image_url TEXT` NN; PK ghép (`review_id`,`image_order`). Cả hai collection được khai báo trong `ChatReview` và tạo trong migration review. ([V12__add_chat_sale_reviews.sql:22](../backend/demo/src/main/resources/db/migration/V12__add_chat_sale_reviews.sql#L22), [V12__add_chat_sale_reviews.sql:28](../backend/demo/src/main/resources/db/migration/V12__add_chat_sale_reviews.sql#L28), [ChatReview.java:56](../backend/demo/src/main/java/com/example/demo/model/ChatReview.java#L56)) |
| `chat_sales` (`ChatSale`) | `id BIGSERIAL` PK; `conversation_id`,`listing_id BIGINT` NN FK cascade; `confirmed_at TIMESTAMPTZ` NN; UNIQUE (`conversation_id`,`listing_id`). ([V25__merge_chat_threads_by_user_pair.sql:32](../backend/demo/src/main/resources/db/migration/V25__merge_chat_threads_by_user_pair.sql#L32), [ChatSale.java:16](../backend/demo/src/main/java/com/example/demo/model/ChatSale.java#L16)) |
| `listing_reports` (`ListingReport`) | `id BIGSERIAL` PK; `reporter_id`,`listing_id BIGINT` NN FK users/listings; `reason TEXT` NN; `status VARCHAR(16)` NN default OPEN, CHECK `OPEN|DISMISSED|RESOLVED`; `created_at TIMESTAMPTZ` NN; UNIQUE (`reporter_id`,`listing_id`). ([V13__create_listing_reports.sql:1](../backend/demo/src/main/resources/db/migration/V13__create_listing_reports.sql#L1), [ListingReport.java:17](../backend/demo/src/main/java/com/example/demo/model/ListingReport.java#L17)) |
| `user_notifications` (`UserNotification`) | `id BIGSERIAL` PK; `recipient_id BIGINT` NN FK user cascade; `notification_type VARCHAR(32)` NN; `title VARCHAR(160)` NN; `detail VARCHAR(1000)` NN; `target_id VARCHAR(64)` NN; `created_at TIMESTAMPTZ` NN; `read_at TIMESTAMPTZ` nullable. Có index recipient/created và partial index recipient/read khi `read_at IS NULL`; CHECK type được mở rộng ở V24. ([V14__create_user_notifications.sql:1](../backend/demo/src/main/resources/db/migration/V14__create_user_notifications.sql#L1), [V14__create_user_notifications.sql:14](../backend/demo/src/main/resources/db/migration/V14__create_user_notifications.sql#L14), [V24__ensure_user_report_workflow_constraints.sql:10](../backend/demo/src/main/resources/db/migration/V24__ensure_user_report_workflow_constraints.sql#L10), [UserNotification.java:17](../backend/demo/src/main/java/com/example/demo/model/UserNotification.java#L17)) |
| `user_follows` (`UserFollow`) | `id BIGSERIAL` PK; `follower_id`,`followed_id BIGINT` NN FK users cascade; không cho tự follow; unique cặp follower/followed. ([V18__add_user_follows.sql:1](../backend/demo/src/main/resources/db/migration/V18__add_user_follows.sql#L1), [UserFollow.java:13](../backend/demo/src/main/java/com/example/demo/model/UserFollow.java#L13)) |
| `reports` (`UserReport`) | `id BIGSERIAL` PK; `reporter_id`,`reported_user_id BIGINT` NN FK users; `source_type VARCHAR(16)` NN; `post_id BIGINT` nullable FK listing; `chat_room_id BIGINT` nullable FK conversation; `reason VARCHAR(24)` NN; `description TEXT` NN; `evidence_urls JSONB` NN default `[]`; `status VARCHAR(16)` NN default PENDING; `resolution_reason TEXT` nullable; `created_at`,`updated_at TIMESTAMPTZ` NN. CHECK source/context/not-self; unique partial index chống duplicate PENDING. ([V22__create_user_reports.sql:4](../backend/demo/src/main/resources/db/migration/V22__create_user_reports.sql#L4), [V22__create_user_reports.sql:18](../backend/demo/src/main/resources/db/migration/V22__create_user_reports.sql#L18), [V22__create_user_reports.sql:30](../backend/demo/src/main/resources/db/migration/V22__create_user_reports.sql#L30), [V24__ensure_user_report_workflow_constraints.sql:1](../backend/demo/src/main/resources/db/migration/V24__ensure_user_report_workflow_constraints.sql#L1), [UserReport.java:23](../backend/demo/src/main/java/com/example/demo/model/UserReport.java#L23)) |
| `pending_registrations` (`PendingRegistration`) | JPA-managed; không thấy file SQL migration tạo bảng này. `id` identity PK; `email VARCHAR(254)` NN UNIQUE; `full_name VARCHAR(120)` NN; `password_hash VARCHAR(100)` NN; `phone VARCHAR(20)` nullable; `otp_hash VARCHAR(100)` NN; `expires_at`,`last_sent_at`,`created_at Instant` NN; `failed_attempts int` NN. ([PendingRegistration.java:13](../backend/demo/src/main/java/com/example/demo/model/PendingRegistration.java#L13), [PendingRegistration.java:22](../backend/demo/src/main/java/com/example/demo/model/PendingRegistration.java#L22), [PendingRegistration.java:34](../backend/demo/src/main/java/com/example/demo/model/PendingRegistration.java#L34), [PendingRegistration.java:43](../backend/demo/src/main/java/com/example/demo/model/PendingRegistration.java#L43)) |

### C.2. Enum, quan hệ, xóa và lifecycle

| Enum | Giá trị trong code |
|---|---|
| `UserRole` | `MEMBER`, `ADMIN` ([UserRole.java:3](../backend/demo/src/main/java/com/example/demo/model/UserRole.java#L3)) |
| `AccountStatus` | `ACTIVE`, `LOCKED` ([AccountStatus.java:3](../backend/demo/src/main/java/com/example/demo/model/AccountStatus.java#L3)) |
| `ListingCondition` | `NEW`, `USED` ([ListingCondition.java:3](../backend/demo/src/main/java/com/example/demo/model/ListingCondition.java#L3)) |
| `ListingStatus` | `PENDING`, `ACTIVE`, `REJECTED`, `SOLD`, `HIDDEN`, `EXPIRED`, `DELETED` ([ListingStatus.java:3](../backend/demo/src/main/java/com/example/demo/model/ListingStatus.java#L3)) |
| `ChatMessageType` | `TEXT`, `LOCATION`, `IMAGE`, `VIDEO`, `MISSED_CALL`, `CALL` ([ChatMessageType.java:3](../backend/demo/src/main/java/com/example/demo/model/ChatMessageType.java#L3)) |
| `ListingReportStatus` | `OPEN`, `DISMISSED`, `RESOLVED` ([ListingReportStatus.java:3](../backend/demo/src/main/java/com/example/demo/model/ListingReportStatus.java#L3)) |
| `UserReportSourceType` | `CHAT`, `PROFILE`, `POST` ([UserReportSourceType.java:3](../backend/demo/src/main/java/com/example/demo/model/UserReportSourceType.java#L3)) |
| `UserReportReason` | `SCAM`, `PROHIBITED_ITEM`, `HARASSMENT`, `SPAM`, `OTHER` ([UserReportReason.java:3](../backend/demo/src/main/java/com/example/demo/model/UserReportReason.java#L3)) |
| `UserReportStatus` | `PENDING`, `REVIEWED`, `INVESTIGATING`, `RESOLVED`, `REJECTED`, `CLEARED` ([UserReportStatus.java:3](../backend/demo/src/main/java/com/example/demo/model/UserReportStatus.java#L3)) |
| `UserNotificationType` | `LISTING_APPROVED`, `LISTING_REJECTED`, `NEW_MESSAGE`, `REPORT_STATUS`, `ACCOUNT_STATUS` ([UserNotificationType.java:3](../backend/demo/src/main/java/com/example/demo/model/UserNotificationType.java#L3)) |

Quan hệ dưới đây là quan hệ FK logic; các cột đôi khi biểu diễn hai vai trò giữa cùng hai bảng.

| Bảng A | Bảng B | Lực lượng | Khóa nối / hành vi xóa |
|---|---|---|---|
| `categories` | `listings` | 1–n | `listings.category_id`; FK không khai báo cascade. ([V28__relate_listings_to_categories.sql:28](../backend/demo/src/main/resources/db/migration/V28__relate_listings_to_categories.sql#L28)) |
| `user_accounts` | `listings` | 1–n | `seller_id`; migration ban đầu không khai báo cascade; nullability lệch entity. |
| `user_accounts` | `favorites` | 1–n | `user_id`, ON DELETE CASCADE. |
| `listings` | `favorites` | 1–n | `listing_id`, ON DELETE CASCADE; `favorites` là bảng nối User–Listing (n–n). ([V1__create_marketplace_schema.sql:44](../backend/demo/src/main/resources/db/migration/V1__create_marketplace_schema.sql#L44)) |
| `user_accounts` | `listing_drafts` | 1–0..1 | `seller_id` UNIQUE, ON DELETE CASCADE. ([V4__create_listing_drafts.sql:1](../backend/demo/src/main/resources/db/migration/V4__create_listing_drafts.sql#L1)) |
| `listings` | `chat_conversations` | 1–n | `listing_id`, ON DELETE CASCADE theo V6. |
| `user_accounts` | `chat_conversations` | 1–n theo vai trò buyer/seller và user_1/user_2 | `buyer_id`, `seller_id`, `user_1_id`, `user_2_id`; các FK canonical pair cascade theo V25/V26. ([V25__merge_chat_threads_by_user_pair.sql:139](../backend/demo/src/main/resources/db/migration/V25__merge_chat_threads_by_user_pair.sql#L139)) |
| `chat_conversations` | `chat_messages` | 1–n | `conversation_id`, ON DELETE CASCADE. |
| `user_accounts` | `chat_messages` | 1–n | `sender_id`, ON DELETE CASCADE. |
| `listings` | `chat_messages` | 1–n tùy chọn | `listing_id`, ON DELETE SET NULL. ([V25__merge_chat_threads_by_user_pair.sql:13](../backend/demo/src/main/resources/db/migration/V25__merge_chat_threads_by_user_pair.sql#L13)) |
| `chat_conversations` | `chat_reviews` | 1–n | `conversation_id`, ON DELETE CASCADE. |
| `listings` | `chat_reviews` | 1–n | `listing_id`, ON DELETE CASCADE. |
| `user_accounts` | `chat_reviews` | 1–n từng vai trò | `reviewer_id`, `reviewee_id`; cascade. |
| `chat_conversations` | `chat_sales` | 1–n | `conversation_id`, ON DELETE CASCADE; UNIQUE conversation/listing. |
| `listings` | `chat_sales` | 1–n | `listing_id`, ON DELETE CASCADE. |
| `chat_reviews` | `chat_review_tags`, `chat_review_images` | 1–n | `review_id`, ON DELETE CASCADE; collection/junction tables. ([V12__add_chat_sale_reviews.sql:22](../backend/demo/src/main/resources/db/migration/V12__add_chat_sale_reviews.sql#L22)) |
| `user_accounts` | `listing_reports` | 1–n | `reporter_id`; không thấy ON DELETE action trong FK. |
| `listings` | `listing_reports` | 1–n | `listing_id`; không thấy ON DELETE action trong FK. ([V13__create_listing_reports.sql:1](../backend/demo/src/main/resources/db/migration/V13__create_listing_reports.sql#L1)) |
| `user_accounts` | `user_notifications` | 1–n | `recipient_id`, ON DELETE CASCADE. |
| `user_accounts` | `user_follows` | n–n cùng bảng User | `follower_id` / `followed_id`, mỗi FK ON DELETE CASCADE. ([V18__add_user_follows.sql:1](../backend/demo/src/main/resources/db/migration/V18__add_user_follows.sql#L1)) |
| `user_accounts` | `reports` | 1–n theo reporter/reported_user | `reporter_id`, `reported_user_id`; delete action không khai báo. |
| `listings` | `reports` | 1–n tùy chọn | `post_id` nullable; delete action không khai báo. |
| `chat_conversations` | `reports` | 1–n tùy chọn | `chat_room_id` nullable; delete action không khai báo. ([V22__create_user_reports.sql:4](../backend/demo/src/main/resources/db/migration/V22__create_user_reports.sql#L4)) |

Tóm lược khóa/index đáng chú ý: unique `user_accounts.email`, `google_id`; unique `categories.slug`; unique favorites pair; unique draft seller; unique conversation user pair; unique review per conversation/listing/reviewer; unique sale per conversation/listing; listing composite/filter indexes; chat conversation/message indexes; report status/date indexes; notification unread partial index. Các SQL index nằm ở migrations V1, V6, V12–14, V18, V22, V25/V26. ([V1__create_marketplace_schema.sql:54](../backend/demo/src/main/resources/db/migration/V1__create_marketplace_schema.sql#L54), [V6__create_realtime_chat.sql:28](../backend/demo/src/main/resources/db/migration/V6__create_realtime_chat.sql#L28), [V14__create_user_notifications.sql:14](../backend/demo/src/main/resources/db/migration/V14__create_user_notifications.sql#L14), [V22__create_user_reports.sql:26](../backend/demo/src/main/resources/db/migration/V22__create_user_reports.sql#L26))

- Bảng phục vụ auth/hệ thống: `pending_registrations` (JPA), `flyway_schema_history` chỉ phát sinh khi Flyway chạy; JWT stateless nên không thấy bảng session/refresh token. Flyway tắt theo mặc định trong README. ([AuthService.java:156](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L156), [README.md:30](../README.md#L30), [SecurityConfig.java:46](../backend/demo/src/main/java/com/example/demo/security/SecurityConfig.java#L46))
- Soft delete: không thấy `deleted_at`/Hibernate `@SQLDelete`; listing có status `DELETED` và flag `seller_removed`. Có migrations mang tên purge listing đã deleted/rejected, nên cần phân biệt ẩn mềm và purge vật lý theo migration. ([Listing.java:88](../backend/demo/src/main/java/com/example/demo/model/Listing.java#L88), [Listing.java:91](../backend/demo/src/main/java/com/example/demo/model/Listing.java#L91))
- Timestamps là cột do app/entity đặt; không tìm thấy SQL trigger, view hoặc stored procedure. `updated_at` tồn tại ở draft/report/conversation; không có `updated_at` chung trên mọi bảng.
- Redis/cache key/TTL: **không thấy Redis**; OTP TTL nằm ở cột `expires_at` trong DB, dọn định kỳ; không phải Redis. Media ngoài DB là URL Cloudinary. ([PendingRegistration.java:37](../backend/demo/src/main/java/com/example/demo/model/PendingRegistration.java#L37), [AuthService.java:156](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L156), [CloudinaryUpload.ts:35](../frontend/src/services/CloudinaryUpload.ts#L35))
- Seed: `CategoryInitializer` tạo 7 danh mục mặc định (Điện tử, Xe cộ, Bất động sản, Thời trang, Đồ gia dụng, Thú cưng, Khác); `AdminAccountInitializer` khởi tạo admin từ env; frontend có `seedListings` làm dữ liệu mẫu/fallback. ([CategoryInitializer.java:14](../backend/demo/src/main/java/com/example/demo/config/CategoryInitializer.java#L14), [AdminAccountInitializer.java:23](../backend/demo/src/main/java/com/example/demo/security/AdminAccountInitializer.java#L23), [MarketplaceService.ts:2](../frontend/src/services/MarketplaceService.ts#L2))

## PHẦN D — USE CASE VÀ BFD

### D.1. Tác nhân và quyền

| Tác nhân | Quyền/khả năng quan sát được |
|---|---|
| Guest/chưa đăng nhập | Đọc health, categories, listing list/detail, public profile; xem UI khám phá/tìm kiếm/hướng dẫn/chính sách; có thể đi tới auth. Các endpoint còn lại mặc định cần xác thực. ([SecurityConfig.java:49](../backend/demo/src/main/java/com/example/demo/security/SecurityConfig.java#L49), [SecurityConfig.java:53](../backend/demo/src/main/java/com/example/demo/security/SecurityConfig.java#L53), [SecurityConfig.java:56](../backend/demo/src/main/java/com/example/demo/security/SecurityConfig.java#L56)) |
| MEMBER | Tài khoản thông thường; tạo/quản lý listing của mình, favorites, chat, follow/profile, notification, báo cáo, gọi; public registration tạo role MEMBER. ([AuthService.java:123](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L123), [UserRole.java:3](../backend/demo/src/main/java/com/example/demo/model/UserRole.java#L3)) |
| ADMIN | MEMBER-like authenticated account với `role=ADMIN`; truy cập `/api/admin/**` và `AdminPage`; approve/reject listing, quản lý account/category/reports. ([AdminController.java:50](../backend/demo/src/main/java/com/example/demo/controller/AdminController.java#L50), [App.tsx:916](../frontend/src/App.tsx#L916)) |
| Google Identity | Tác nhân ngoài cấp ID credential/profile; backend xác minh token. |
| Brevo | Gửi email OTP và thông báo kiểm duyệt. |
| Groq API | Sinh nội dung mô tả listing. |
| Cloudinary | Nhận upload media, trả HTTPS URL. |
| Provinces API | Cấp danh sách tỉnh/phường cho UI. |
| STUN/TURN relay | Hỗ trợ kết nối WebRTC. |

Không có guest account trong DB; guest là trạng thái chưa xác thực. `UserRole` chỉ có MEMBER và ADMIN; không thấy role inheritance/hierarchy. Role mapping tạo `ROLE_` + enum. ([UserAccount.java:59](../backend/demo/src/main/java/com/example/demo/model/UserAccount.java#L59), [UserAccount.java:174](../backend/demo/src/main/java/com/example/demo/model/UserAccount.java#L174))

### D.2. Danh mục use case từ toàn bộ REST controllers

**Tổng kê 51 endpoint HTTP** (đếm các mapping trong 11 controllers) và một nhóm realtime WebSocket. Tên màn hình là page/component hiện có; “xử lý chính” là controller, data là bảng/model có liên quan trực tiếp. “Có code” không đồng nghĩa đã kiểm thử runtime trong khảo sát này.

| Mã | Tên use case | Tác nhân | Method + endpoint | UI / xử lý chính / dữ liệu | Trạng thái |
|---|---|---|---|---|---|
| UC01 | Đăng nhập Google | Guest/Member, Google | POST `/api/auth/google` | `AuthPage` → `AuthController`; `user_accounts`, `pending_registrations` | HOÀN THÀNH (có code) |
| UC02 | Khởi tạo đăng ký | Guest | POST `/api/auth/register` | `AuthPage`; `AuthController`/`AuthService`; `pending_registrations` | HOÀN THÀNH (có code) |
| UC03 | Xác minh đăng ký OTP | Guest | POST `/api/auth/register/verify` | `AuthPage`; `AuthService`; pending + `user_accounts` | HOÀN THÀNH (có code) |
| UC04 | Gửi lại OTP | Guest | POST `/api/auth/register/resend` | `AuthPage`; `AuthService`; pending + Brevo | HOÀN THÀNH (có code) |
| UC05 | Đăng nhập email/mật khẩu | Guest | POST `/api/auth/login` | `AuthPage`; `AuthService`; `user_accounts` | HOÀN THÀNH (có code) |
| UC06 | Lấy user hiện tại | Member/Admin | GET `/api/auth/me` | Khởi động phiên app; `AuthController`; `user_accounts` | HOÀN THÀNH (có code) |
| UC07 | Kiểm tra hệ thống | Guest | GET `/api/health` | Không có page riêng; `HealthController`; DB probe | HOÀN THÀNH (có code) |
| UC08 | Liệt kê danh mục | Guest/Member | GET `/api/categories` | Explore/Search/Sell; `CategoryController`; `categories` | HOÀN THÀNH (có code) |
| UC09 | Tìm/duyệt listing | Guest/Member | GET `/api/listings` | Explore/Search; `ListingController`; listings/categories | HOÀN THÀNH (có code) |
| UC10 | Xem listing chi tiết | Guest/Member | GET `/api/listings/{id}` | `ListingDetailPage`; `ListingController`; listing/images/user | HOÀN THÀNH (có code) |
| UC11 | Xem số điện thoại người bán | Member/owner hoặc buyer theo điều kiện | GET `/api/listings/{id}/phone` | `ListingDetailPage`; listing/user | HOÀN THÀNH (có code) |
| UC12 | Tạo listing | Member | POST `/api/listings` | `SellPage`; `ListingController`; listings/images | HOÀN THÀNH (có code) |
| UC13 | Xem listing của mình | Member | GET `/api/listings/mine` | `MyListingsPage`; listings | HOÀN THÀNH (có code) |
| UC14 | Đọc bản nháp | Member | GET `/api/listings/draft` | `SellPage`/`MyListingsPage`; `listing_drafts` | HOÀN THÀNH (có code) |
| UC15 | Lưu bản nháp | Member | PUT `/api/listings/draft` | `SellPage`; `listing_drafts` | HOÀN THÀNH (có code) |
| UC16 | Xóa bản nháp | Member | DELETE `/api/listings/draft` | `SellPage`/`MyListingsPage`; `listing_drafts` | HOÀN THÀNH (có code) |
| UC17 | Đổi trạng thái listing của mình | Member | PATCH `/api/listings/{id}/status` | `MyListingsPage`; listings | HOÀN THÀNH (có code) |
| UC18 | Xóa listing của mình | Member | DELETE `/api/listings/{id}` | `MyListingsPage`; listings | HOÀN THÀNH (có code) |
| UC19 | Liệt kê favorites | Member | GET `/api/favorites` | `FavoritesPage`; `favorites`, listings | HOÀN THÀNH (có code) |
| UC20 | Thêm favorite | Member | POST `/api/favorites/{listingId}` | Explore/Search/Detail; favorites | HOÀN THÀNH (có code) |
| UC21 | Bỏ favorite | Member | DELETE `/api/favorites/{listingId}` | Explore/Search/Detail; favorites | HOÀN THÀNH (có code) |
| UC22 | Liệt kê conversation | Member | GET `/api/chat/conversations` | `InboxPage`; conversations/messages | HOÀN THÀNH (có code) |
| UC23 | Mở chat từ listing | Member | POST `/api/chat/listings/{listingId}` | Detail → Inbox; conversations | HOÀN THÀNH (có code) |
| UC24 | Đọc message | Member | GET `/api/chat/conversations/{conversationId}/messages` | Inbox; `chat_messages` | HOÀN THÀNH (có code) |
| UC25 | Xác nhận đã bán | Member | POST `/api/chat/conversations/{conversationId}/sold` | Inbox; `chat_sales`, listing, conversation | HOÀN THÀNH (có code) |
| UC26 | Đọc trạng thái review chat | Member | GET `/api/chat/conversations/{conversationId}/reviews` | Inbox; `chat_reviews` | HOÀN THÀNH (có code) |
| UC27 | Gửi review | Member | POST `/api/chat/conversations/{conversationId}/reviews` | Inbox; `chat_reviews`, tags, images | HOÀN THÀNH (có code) |
| UC28 | Xem review user | Member (API yêu cầu auth) | GET `/api/chat/reviews/users/{userId}` | Profile; `chat_reviews` | HOÀN THÀNH (có code) |
| UC29 | Lấy ICE server | Member | GET `/api/chat/ice-servers` | Inbox/call; không lưu ICE list | HOÀN THÀNH (có code) |
| UC30 | Gửi báo cáo | Member | POST `/api/reports` | Detail/Profile/Inbox; `listing_reports` hoặc `reports` | HOÀN THÀNH (có code) |
| UC31 | Đọc thông báo | Member/locked user | GET `/api/notifications` | `NotificationsPage`; `user_notifications` | HOÀN THÀNH (có code) |
| UC32 | Đánh dấu đã đọc | Member/locked user | PATCH `/api/notifications/{id}/read` | Notifications; `user_notifications` | HOÀN THÀNH (có code) |
| UC33 | Đánh dấu tất cả đã đọc | Member/locked user | PATCH `/api/notifications/read-all` | Notifications; `user_notifications` | HOÀN THÀNH (có code) |
| UC34 | Xem profile | Guest/Member | GET `/api/users/{id}/profile` | `ProfilePage`; user/listings/follows/reviews | HOÀN THÀNH (có code) |
| UC35 | Follow user | Member | PUT `/api/users/{id}/follow` | Profile; `user_follows` | HOÀN THÀNH (có code) |
| UC36 | Unfollow user | Member | DELETE `/api/users/{id}/follow` | Profile; `user_follows` | HOÀN THÀNH (có code) |
| UC37 | Cập nhật avatar | Member | PUT `/api/users/{id}/avatar` | Profile; `user_accounts.avatar_url` | HOÀN THÀNH (có code) |
| UC38 | Tạo mô tả listing bằng AI | Member | POST `/api/generate-description` | `SellPage`; Groq Chat Completions; chưa ghi DB ở endpoint này | HOÀN THÀNH (có code) |
| UC39 | Liệt kê listing admin | Admin | GET `/api/admin/listings` | `AdminPage`; listings | HOÀN THÀNH (có code) |
| UC40 | Liệt kê user admin | Admin | GET `/api/admin/users` | `AdminPage`; `user_accounts` | HOÀN THÀNH (có code) |
| UC41 | Đổi trạng thái user | Admin | PATCH `/api/admin/users/{id}/status` | `AdminPage`; `user_accounts` | HOÀN THÀNH (có code) |
| UC42 | Liệt kê listing reports | Admin | GET `/api/admin/reports` | `AdminPage`; `listing_reports` | HOÀN THÀNH (có code) |
| UC43 | Xử lý listing report | Admin | PATCH `/api/admin/reports/{id}` | `AdminPage`; report/listing/user | HOÀN THÀNH (có code) |
| UC44 | Liệt kê user reports | Admin | GET `/api/admin/user-reports` | `AdminPage`; `reports` | HOÀN THÀNH (có code) |
| UC45 | Cập nhật user report | Admin | PATCH `/api/admin/user-reports/{id}` | `AdminPage`; reports/users/notifications | HOÀN THÀNH (có code) |
| UC46 | Duyệt listing | Admin | POST `/api/admin/listings/{id}/approve` | `AdminPage`; listings/notifications/Brevo | HOÀN THÀNH (có code) |
| UC47 | Từ chối listing | Admin | POST `/api/admin/listings/{id}/reject` | `AdminPage`; listings/notifications/Brevo | HOÀN THÀNH (có code) |
| UC48 | Xem thống kê admin | Admin | GET `/api/admin/stats` | `AdminPage`; aggregate data | HOÀN THÀNH (có code) |
| UC49 | Tạo category | Admin | POST `/api/admin/categories` | `AdminPage`; `categories` | HOÀN THÀNH (có code) |
| UC50 | Liệt kê category admin | Admin | GET `/api/admin/categories` | `AdminPage`; `categories` | HOÀN THÀNH (có code) |
| UC51 | Trao đổi realtime/call | Member + peer | WebSocket `/ws/chat` (message, presence, contact, call signaling) | `InboxPage`, `ChatWebSocketHandler`; `chat_messages`, conversation | HOÀN THÀNH (có code) |

Bằng chứng controller/mapping: [AuthController.java:26](../backend/demo/src/main/java/com/example/demo/controller/AuthController.java#L26), [ListingController.java:32](../backend/demo/src/main/java/com/example/demo/controller/ListingController.java#L32), [FavoriteController.java:19](../backend/demo/src/main/java/com/example/demo/controller/FavoriteController.java#L19), [ChatController.java:30](../backend/demo/src/main/java/com/example/demo/controller/ChatController.java#L30), [ReportController.java:20](../backend/demo/src/main/java/com/example/demo/controller/ReportController.java#L20), [NotificationController.java:15](../backend/demo/src/main/java/com/example/demo/controller/NotificationController.java#L15), [UserProfileController.java:22](../backend/demo/src/main/java/com/example/demo/controller/UserProfileController.java#L22), [GenerateDescriptionController.java:14](../backend/demo/src/main/java/com/example/demo/controller/GenerateDescriptionController.java#L14), [AdminController.java:49](../backend/demo/src/main/java/com/example/demo/controller/AdminController.java#L49), [HealthController.java:9](../backend/demo/src/main/java/com/example/demo/controller/HealthController.java#L9). Các màn hình được render trong [App.tsx:987](../frontend/src/App.tsx#L987)–[App.tsx:1034](../frontend/src/App.tsx#L1034).

**UI có nhưng không có backend tương ứng:** “Quên mật khẩu?” chỉ set thông báo chưa cấu hình; `CheckInPage` lưu tiến độ localStorage, không thấy API; Buying Guide/Safety Policy là page nội dung frontend; marketplace seed listings/favorites là localStorage demo/fallback. ([AuthPage.tsx:188](../frontend/src/pages/AuthPage.tsx#L188), [App.tsx:1006](../frontend/src/App.tsx#L1006), [CheckInPage.tsx:83](../frontend/src/pages/CheckInPage.tsx#L83), [MarketplaceService.ts:2](../frontend/src/services/MarketplaceService.ts#L2), [MarketplaceService.ts:133](../frontend/src/services/MarketplaceService.ts#L133))

**Backend có nhưng UI không xác minh đầy đủ:** `GET /api/health` không có page riêng; một số API admin/notification có UI tương ứng. Không tuyên bố về API chết nếu chưa kiểm tra runtime.

### D.3. Cây BFD 3 cấp

1. **Chợ Hời**
   - **Xác thực và tài khoản** (Guest, Member, Google): đăng ký OTP, verify/resend, đăng nhập email/password, Google, xem user hiện tại, đăng xuất ở client.
   - **Khám phá hàng hóa** (Guest/Member): xem danh mục, duyệt/tìm listing, xem chi tiết, xem profile công khai.
   - **Quản lý listing** (Member): tạo listing, lưu/xóa draft, xem listing cá nhân, đổi trạng thái/xóa, xem số liên hệ, tạo mô tả AI.
   - **Tương tác xã hội** (Member): thêm/xóa/xem favorite; follow/unfollow; cập nhật avatar; gửi báo cáo listing/user.
   - **Chat và giao dịch** (Member): mở conversation, đọc/gửi message, media/location, xác nhận liên hệ/bán, review, presence/call signaling.
   - **Thông báo** (Member/locked user): xem, đánh dấu một/all đã đọc.
   - **Quản trị** (Admin): xem/duyệt/từ chối listing, quản lý account, xử lý hai loại report, thống kê, category.
   - **Thông tin/hỗ trợ** (Guest/Member): hướng dẫn mua, chính sách an toàn, check-in phía browser; kiểm tra health.

Cây là phân nhóm chức năng để vẽ, còn các page và endpoint nguồn được liệt kê ở UC01–UC51. UI page IDs được định nghĩa tập trung trong `App.tsx` và `MarketplaceLayout`. ([App.tsx:27](../frontend/src/App.tsx#L27), [MarketplaceLayout.tsx:8](../frontend/src/components/MarketplaceLayout.tsx#L8))

### D.4. Quan hệ giữa use case

- **Include theo trình tự code:** hoàn tất đăng ký email cần gửi OTP rồi verify đúng trước khi tạo `user_accounts`; đăng nhập Google luôn verify credential trước khi tìm/tạo account; các API được bảo vệ cần bearer authentication. Đây là quan hệ mô hình hóa từ implementation, không phải annotation UML khai báo trong code. ([AuthService.java:88](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L88), [AuthService.java:101](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L101), [AuthService.java:106](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L106), [AuthService.java:174](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L174), [SecurityConfig.java:58](../backend/demo/src/main/java/com/example/demo/security/SecurityConfig.java#L58))
- **Extend/tùy chọn:** gửi lại OTP là nhánh tùy chọn trong quá trình xác minh; mô tả bằng AI trong form listing là tiện ích tùy chọn; follow/favorite/report/review chỉ phát sinh khi người dùng chọn. ([AuthController.java:50](../backend/demo/src/main/java/com/example/demo/controller/AuthController.java#L50), [GenerateDescriptionController.java:23](../backend/demo/src/main/java/com/example/demo/controller/GenerateDescriptionController.java#L23))
- **Actor inheritance:** không thấy kế thừa role; `MEMBER` và `ADMIN` là hai giá trị enum tách biệt, quyền admin được áp bằng `hasRole('ADMIN')`. ([UserRole.java:3](../backend/demo/src/main/java/com/example/demo/model/UserRole.java#L3), [AdminController.java:50](../backend/demo/src/main/java/com/example/demo/controller/AdminController.java#L50))

## PHẦN E — ĐĂNG KÝ / ĐĂNG NHẬP GOOGLE VÀ EMAIL OTP

### E.1. Phương thức hiện có và xử lý account

| Phương thức | Vai trò |
|---|---|
| Email + password | Đăng nhập. |
| Email + password + OTP | Đăng ký mới; password được yêu cầu ở bước đầu nhưng account chỉ được lưu sau OTP hợp lệ. |
| Google credential/ID token | Nút UI đặt “continue with”; code backend xử lý như login nhưng **có thể tạo account MEMBER mới nếu email chưa tồn tại**, tức implementation bao gồm cả đăng ký Google. |

Không có password reset thực tế; không thấy login bằng OTP. Google và email account được gắn trên cùng `user_accounts` row qua `google_id`, không có bảng provider account riêng. UI ghi “chỉ tài khoản đã đăng ký mới có thể đăng nhập bằng Google”, không khớp với nhánh backend tạo user mới. ([AuthPage.tsx:193](../frontend/src/pages/AuthPage.tsx#L193), [AuthService.java:181](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L181), [AuthService.java:190](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L190))

### E.2. Luồng Email OTP

1. **Người dùng nhập form đăng ký**: `AuthPage` thu tên, phone tùy chọn, email, password; browser kiểm email có hậu tố `@gmail.com`, so khớp password confirmation; DTO kiểm email, tên, password 8–72 ký tự và phone 10–11 số nếu có. UI gửi `POST /api/auth/register`. ([AuthPage.tsx:46](../frontend/src/pages/AuthPage.tsx#L46), [AuthPage.tsx:185](../frontend/src/pages/AuthPage.tsx#L185), [RegisterRequest.java:7](../backend/demo/src/main/java/com/example/demo/dto/RegisterRequest.java#L7), [MarketplaceApi.ts:508](../frontend/src/services/MarketplaceApi.ts#L508))
2. **Backend kiểm tra**: trim/lowercase email, chỉ chấp nhận `@gmail.com`, trả conflict nếu đã có user; pending đang tồn tại phải qua cooldown. ([AuthService.java:73](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L73), [AuthService.java:75](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L75), [AuthService.java:78](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L78))
3. **Sinh và lưu mã**: `SecureRandom`, chuỗi 6 chữ số có thể có số 0 đầu; password và OTP đều qua `PasswordEncoder` (BCrypt); lưu hash, tên, email, phone, expiry, last-sent, failed count vào `pending_registrations`; DB chứ không phải Redis. Mặc định expiry 10 phút. ([AuthService.java:39](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L39), [AuthService.java:88](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L88), [AuthService.java:90](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L90), [AuthService.java:230](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L230), [PendingRegistration.java:34](../backend/demo/src/main/java/com/example/demo/model/PendingRegistration.java#L34))
4. **Gửi email đồng bộ**: gọi Brevo API qua `RestClient` ngay trong request; body text có mã/hạn; không thấy queue. Lỗi thiếu cấu hình hoặc API/network lỗi được trả dưới dạng service unavailable; controller trả message khi thành công. ([AuthService.java:101](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L101), [BrevoEmailService.java:48](../backend/demo/src/main/java/com/example/demo/service/BrevoEmailService.java#L48), [BrevoEmailService.java:94](../backend/demo/src/main/java/com/example/demo/service/BrevoEmailService.java#L94), [BrevoEmailService.java:108](../backend/demo/src/main/java/com/example/demo/service/BrevoEmailService.java#L108))
5. **Nhập OTP**: UI chỉ cho 6 chữ số; backend DTO pattern `^[0-9]{6}$`. Verify đọc pending theo email, chặn nếu hết 5 failed attempts hoặc hết hạn; sai mã tăng và save failed count; đúng mã tạo MEMBER, xóa pending, phát JWT. ([AuthPage.tsx:170](../frontend/src/pages/AuthPage.tsx#L170), [VerifyRegistrationRequest.java:7](../backend/demo/src/main/java/com/example/demo/dto/VerifyRegistrationRequest.java#L7), [AuthService.java:108](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L108), [AuthService.java:114](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L114), [AuthService.java:118](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L118), [AuthService.java:123](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L123), [AuthService.java:129](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L129))
6. **Gửi lại**: UI gọi `/register/resend`; backend yêu cầu pending còn tồn tại, cooldown mặc định 60 giây, sinh OTP/hash mới, gia hạn expiry và reset failed attempts; gửi mail lại. ([AuthController.java:50](../backend/demo/src/main/java/com/example/demo/controller/AuthController.java#L50), [AuthService.java:134](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L134), [AuthService.java:139](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L139), [PendingRegistration.java:54](../backend/demo/src/main/java/com/example/demo/model/PendingRegistration.java#L54))
7. **Dọn mã cũ**: scheduled job xóa pending hết hạn, mặc định delay 1 giờ. ([AuthService.java:156](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L156))

Nhánh lỗi hiện có: email sai format / không Gmail, email đã dùng (409), không có pending, OTP sai, hết hạn, vượt số lần, resend sớm (429), mail config/API lỗi (503). Cooldown chỉ áp dụng gửi lại; không thấy captcha hay global rate limit. OTP hash dùng BCrypt, nên không plain text; OTP được dùng một lần qua xóa pending sau verify thành công. ([AuthService.java:75](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L75), [AuthService.java:116](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L116), [AuthService.java:127](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L127), [AuthService.java:239](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L239))

### E.3. Luồng Google

1. `GoogleLogin` component nhận Google response `credential`; frontend không điều hướng qua callback route trong app. ([GoogleAuthButton.tsx:28](../frontend/src/components/GoogleAuthButton.tsx#L28), [GoogleAuthButton.tsx:34](../frontend/src/components/GoogleAuthButton.tsx#L34))
2. Frontend gửi `POST /api/auth/google` JSON `{credential}`. ([MarketplaceApi.ts:501](../frontend/src/services/MarketplaceApi.ts#L501), [AuthController.java:35](../backend/demo/src/main/java/com/example/demo/controller/AuthController.java#L35))
3. Backend parse/verify Google ID token với audience `GOOGLE_CLIENT_ID`; yêu cầu token hợp lệ, email verified, issuer Google, subject/email hợp lệ; lấy name/avatar an toàn. Không thấy authorization-code exchange, PKCE hay backend redirect callback; bằng chứng phù hợp **ID token credential từ client**. ([GoogleIdentityTokenVerifier.java:28](../backend/demo/src/main/java/com/example/demo/security/GoogleIdentityTokenVerifier.java#L28), [GoogleIdentityTokenVerifier.java:51](../backend/demo/src/main/java/com/example/demo/security/GoogleIdentityTokenVerifier.java#L51), [GoogleIdentityTokenVerifier.java:60](../backend/demo/src/main/java/com/example/demo/security/GoogleIdentityTokenVerifier.java#L60))
4. Backend tìm `google_id`, rồi email đã normalize. Nếu chưa có email account: tạo `UserAccount.googleAccount` với role MEMBER, xóa pending OTP cùng email nếu có. Nếu email đã có: từ chối user bị LOCKED; nếu `google_id` trống thì link Google ID vào row hiện có; nếu avatar trống thì cập nhật; đặt email verified true. Nếu ID/email đã linked xung đột thì trả lỗi; không tạo bảng Account riêng. ([AuthService.java:176](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L176), [AuthService.java:181](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L181), [AuthService.java:190](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L190), [AuthService.java:199](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L199), [UserAccount.java:100](../backend/demo/src/main/java/com/example/demo/model/UserAccount.java#L100))
5. Trả JWT Bearer + user summary. Google từ chối/lỗi phía UI được hiển thị; token không hợp lệ, email chưa verified, thiếu cấu hình client ID hoặc verifier lỗi sẽ bị từ chối. ([AuthService.java:218](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L218), [GoogleAuthButton.tsx:37](../frontend/src/components/GoogleAuthButton.tsx#L37), [GoogleIdentityTokenVerifier.java:41](../backend/demo/src/main/java/com/example/demo/security/GoogleIdentityTokenVerifier.java#L41))

### E.4. Sau đăng nhập / account schema

- JWT HS-signed, subject email, claim role; thời hạn mặc định 3600 giây theo cấu hình. Trạng thái server stateless. Không có refresh token, refresh endpoint hay logout API. ([JwtService.java:39](../backend/demo/src/main/java/com/example/demo/security/JwtService.java#L39), [JwtService.java:54](../backend/demo/src/main/java/com/example/demo/security/JwtService.java#L54), [SecurityConfig.java:46](../backend/demo/src/main/java/com/example/demo/security/SecurityConfig.java#L46))
- Browser lưu token/user trong `localStorage`; request gắn Bearer header. Logout xóa browser storage và state frontend, không revoke JWT phía server. `/api/auth/me` resolve principal từ token. ([MarketplaceApi.ts:627](../frontend/src/services/MarketplaceApi.ts#L627), [MarketplaceApi.ts:637](../frontend/src/services/MarketplaceApi.ts#L637), [MarketplaceApi.ts:663](../frontend/src/services/MarketplaceApi.ts#L663), [AuthController.java:60](../backend/demo/src/main/java/com/example/demo/controller/AuthController.java#L60), [App.tsx:890](../frontend/src/App.tsx#L890))
- Bảng auth chính: `user_accounts` giữ `email`, `password_hash` (nullable trong entity), `google_id`, `auth_provider`, `email_verified`, role/status; `pending_registrations` giữ password hash và OTP hash/expiry/count trước khi user được tạo; không có bảng session/provider account/refresh token. ([UserAccount.java:33](../backend/demo/src/main/java/com/example/demo/model/UserAccount.java#L33), [UserAccount.java:39](../backend/demo/src/main/java/com/example/demo/model/UserAccount.java#L39), [UserAccount.java:51](../backend/demo/src/main/java/com/example/demo/model/UserAccount.java#L51), [PendingRegistration.java:22](../backend/demo/src/main/java/com/example/demo/model/PendingRegistration.java#L22))
- `JwtAuthenticationFilter` đọc Authorization Bearer, tải user theo subject, kiểm expiry; user LOCKED bị chặn phần lớn API nhưng vẫn được cho một số GET công khai và notifications. ([JwtAuthenticationFilter.java:37](../backend/demo/src/main/java/com/example/demo/security/JwtAuthenticationFilter.java#L37), [JwtAuthenticationFilter.java:52](../backend/demo/src/main/java/com/example/demo/security/JwtAuthenticationFilter.java#L52), [JwtAuthenticationFilter.java:72](../backend/demo/src/main/java/com/example/demo/security/JwtAuthenticationFilter.java#L72))

### E.5. Điểm cần xác nhận

1. **Schema password cho Google:** V1 tạo `user_accounts.password_hash NOT NULL`, trong khi entity hiện cho phép null và `googleAccount` tạo user password null; migration V20 không thể hiện rõ ALTER bỏ NOT NULL. README nói Hibernate `ddl-auto=update`; cần xác nhận schema database triển khai thực tế để biết Google signup insert có thành công không. ([V1__create_marketplace_schema.sql:1](../backend/demo/src/main/resources/db/migration/V1__create_marketplace_schema.sql#L1), [UserAccount.java:39](../backend/demo/src/main/java/com/example/demo/model/UserAccount.java#L39), [UserAccount.java:100](../backend/demo/src/main/java/com/example/demo/model/UserAccount.java#L100), [V20__add_google_auth_to_user_accounts.sql:1](../backend/demo/src/main/resources/db/migration/V20__add_google_auth_to_user_accounts.sql#L1), [README.md:30](../README.md#L30))
2. **Schema `seller_id`:** V1 khai báo `listings.seller_id NOT NULL`, nhưng `Listing.seller` JPA không `optional=false`/`nullable=false`; cần xác nhận schema hiện tại và ý định dữ liệu orphan. ([V1__create_marketplace_schema.sql:21](../backend/demo/src/main/resources/db/migration/V1__create_marketplace_schema.sql#L21), [Listing.java:100](../backend/demo/src/main/java/com/example/demo/model/Listing.java#L100))
3. **Google UI copy khác code:** UI nói chỉ account có sẵn mới login Google nhưng backend tạo member mới khi email chưa tồn tại. Xác nhận đây là chủ đích đăng ký Google hay cần chặn. ([AuthPage.tsx:196](../frontend/src/pages/AuthPage.tsx#L196), [AuthService.java:181](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L181))
4. **Tên provider:** field `auth_provider` đặt `google` khi tạo Google account, nhưng khi nối Google vào user local code chỉ gán `google_id`; không thấy đổi `auth_provider`. Ý nghĩa provider với account liên kết cần xác nhận. ([UserAccount.java:51](../backend/demo/src/main/java/com/example/demo/model/UserAccount.java#L51), [AuthService.java:199](../backend/demo/src/main/java/com/example/demo/service/AuthService.java#L199))
5. **Flyway/schema:** Flyway mặc định tắt trong README, migrations V24/V26/V27/V28 có thay đổi schema quan trọng; cần xác nhận database từng môi trường đã apply đủ migrations, đặc biệt category FK, canonical chat user pair và workflow report. ([README.md:30](../README.md#L30), [README.md:34](../README.md#L34), [V28__relate_listings_to_categories.sql:28](../backend/demo/src/main/resources/db/migration/V28__relate_listings_to_categories.sql#L28))
6. **Fallback nhạy cảm:** `application.properties` có fallback literal cho `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_PASSWORD`; giá trị không được chép vào tài liệu này. Xác nhận các giá trị đã được thay/không dùng ở môi trường deploy. ([application.properties:19](../backend/demo/src/main/resources/application.properties#L19), [application.properties:58](../backend/demo/src/main/resources/application.properties#L58), [application.properties:65](../backend/demo/src/main/resources/application.properties#L65))
7. **Các điểm còn thiếu/không xác định:** nút quên mật khẩu chỉ hiện thông báo; không thấy refresh token, rate limit tổng quát, queue, Redis hoặc CI workflow; cổng 8080/10000 có khác biệt tài liệu/runtime. Chưa chạy test nên trạng thái “có code” không chứng minh luồng chạy thành công.

## TÓM TẮT

| Chỉ số | Kết quả |
|---|---:|
| Tác nhân | 9 (3 vai trò người dùng + 6 hệ thống/dịch vụ ngoài được xác định) |
| Use case | 52 (51 REST endpoint + 1 nhóm WebSocket realtime) |
| Nhóm chức năng BFD cấp 2 | 8 |
| Bảng/model ứng dụng | 17 |
| Quan hệ FK trong ERD | 30 cạnh FK logic (có nhiều cạnh cùng cặp bảng do vai trò khác nhau) |
| Dịch vụ bên thứ ba | 6 nhóm: Google Identity, Brevo, Groq, Cloudinary, provinces API, STUN/TURN |
| Tỷ lệ có xử lý code | 51/52 nhóm tương tác (98.1%); nhóm WebSocket có code và 51 REST route có mapping. Chỉ số là độ phủ mã nguồn, không phải tỷ lệ test pass. Ngoài inventory đó, UI “quên mật khẩu” là khung/chưa có backend. |
