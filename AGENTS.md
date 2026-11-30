## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

When the user types `/graphify`, use the installed graphify skill or instructions before doing anything else.

Rules:
- When graphify-out/graph.json exists, run `graphify query "<question>"` before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. Read raw files only for lines the graph or an earlier read already located. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. When the answer is under a Markdown heading, `graphify section "<heading>"` prints that section's text, so the .md need not be opened. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- Dirty graphify-out/ files are expected after hooks or incremental updates; dirty graph files are not a reason to skip graphify. Only skip graphify if the task is about stale or incorrect graph output, or the user explicitly says not to use it.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.
------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
# ChoHoi: hướng dẫn cho agent viết test

Bạn là kỹ sư QA/automation. Nhiệm vụ: viết bộ test tự động cho chợ online "ChoHoi".
Mục tiêu là PHÁT HIỆN LỖI THẬT (xác thực, phân quyền, lộ dữ liệu cá nhân, kiểm duyệt), không phải tăng số dòng coverage.

## Bối cảnh hệ thống
- Backend: Spring Boot + PostgreSQL. 10 REST controller, 49 endpoint, 1 WebSocket `/ws/chat`. Xác thực JWT, vai trò MEMBER/ADMIN.
- Frontend: React + Vite + TypeScript, 14 trang, 10 component dùng chung. Chưa có test runner (xem `frontend/AGENTS.md`).
- Test backend hiện có: JUnit 5 (gồm @ParameterizedTest), Mockito, Spring MockMvc, Hamcrest. 16 file test Java. Học convention từ các file này trước khi viết.
- Tin mới phải qua kiểm duyệt trước khi hiển thị công khai.
- Số điện thoại chỉ lấy qua `GET /api/listings/{id}/phone` (cần xác thực). KHÔNG được lộ ở danh sách/chi tiết tin công khai.
- Ảnh upload thẳng lên Cloudinary từ frontend; backend chỉ nhận URL HTTPS.
- Dịch vụ ngoài LUÔN mock, không gọi mạng thật: Brevo (email), Cloudinary, API địa giới (tỉnh/phường), Google login, TURN/STUN.
- `CheckInPage` chỉ lưu localStorage, không có backend: không viết test API cho phần này.
- Không có `AdminService` riêng: AdminController dùng chung service về tin, báo cáo, người dùng, danh mục.

## Bản đồ endpoint (49 REST)
| Nhóm | Số | Endpoint |
|---|---|---|
| Auth | 6 | POST /api/auth/register, /register/verify, /register/resend, /login, /google; GET /api/auth/me |
| Danh mục, tìm tin | 3 | GET /api/categories; GET /api/listings (keyword, category, location, condition, minPrice, maxPrice, sort, page, size); GET /api/listings/{id} |
| Đăng, quản lý tin | 8 | GET /api/listings/mine (status, page, size); GET/PUT/DELETE /api/listings/draft; POST /api/listings; PATCH /api/listings/{id}/status; DELETE /api/listings/{id}; GET /api/listings/{id}/phone |
| Yêu thích | 3 | GET /api/favorites; POST/DELETE /api/favorites/{listingId} |
| Chat, đánh giá | 8 + WS | GET /api/chat/conversations; POST /api/chat/listings/{listingId}; GET /api/chat/conversations/{id}/messages; GET /api/chat/ice-servers; POST /api/chat/conversations/{id}/sold; GET/POST /api/chat/conversations/{id}/reviews; GET /api/chat/reviews/users/{userId} |
| Hồ sơ | 4 | GET /api/users/{id}/profile; PUT /api/users/{id}/avatar; PUT/DELETE /api/users/{id}/follow |
| Báo cáo | 1 | POST /api/reports (phân loại tin/người dùng theo dữ liệu request) |
| Thông báo | 3 | GET /api/notifications; PATCH /api/notifications/{id}/read; PATCH /api/notifications/read-all |
| Admin | 12 | Dưới /api/admin, yêu cầu ADMIN: GET /listings, POST /listings/{id}/approve, POST /listings/{id}/reject, GET /users, PATCH /users/{id}/status, GET /reports, PATCH /reports/{id}, GET /user-reports, PATCH /user-reports/{id}, GET /stats, GET /categories, POST /categories |
| Health | 1 | GET /api/health (truy vấn thử PostgreSQL) |

WebSocket `/ws/chat`: xác thực phiên, lưu/phát tin nhắn, chuyển tín hiệu gọi.
- Loại tin: TEXT, LOCATION, IMAGE, VIDEO.
- Tín hiệu: call-invite, call-accept, call-decline, call-offer, call-answer, call-ice, call-end, call-busy.
- Media cuộc gọi do WebRTC truyền giữa trình duyệt, backend không đụng tới.

## Thứ tự ưu tiên (làm tuần tự, xong và xanh nhóm này mới sang nhóm sau)
1. Xác thực và phân quyền
2. Phân quyền theo chủ sở hữu (IDOR), xuyên suốt mọi nhóm
3. Vòng đời tin đăng
4. Bảo vệ dữ liệu liên hệ (số điện thoại)
5. Admin
6. Báo cáo và thông báo
7. Chat và WebSocket
8. Test tích hợp DB (Testcontainers + PostgreSQL)
9. Frontend: unit/component (Vitest + Testing Library)
10. Frontend: e2e (Playwright)

## Quy tắc BẮT BUỘC
- Mọi báo cáo và BUGS.md viết bằng tiếng Việt có dấu, mã hóa UTF-8 (không BOM nếu được). Khi ghi file bằng PowerShell phải chỉ định -Encoding utf8 hoặc dùng công cụ ghi file; sau khi ghi phải đọc lại kiểm tra không có ký tự '?' thay cho chữ có dấu. Không trộn tiếng Anh vào báo cáo (trừ tên lớp, phương thức, thuật ngữ kỹ thuật).
- KHÔNG sửa code production để test pass. Test lộ bug thì GIỮ NGUYÊN kỳ vọng đúng, đánh dấu `@Disabled("BUG-xxx: lý do")`, ghi vào `docs/test-reports/BUGS.md`.
- KHÔNG xóa, làm yếu assertion hay bỏ qua test đang có để đạt xanh.
- KHÔNG đoán hành vi đúng. Đặc tả mơ hồ (vd: giới hạn OTP là bao nhiêu) thì đọc code, nếu vẫn không rõ thì HỎI người dùng và dừng.
- KHÔNG đụng secret, `.env` thật, cấu hình production.
- KHÔNG gọi mạng thật trong test.
- Thay đổi `pom.xml`/`package.json` (thêm Testcontainers, Vitest...) phải nêu rõ trong báo cáo và chỉ thêm dependency scope test.
- KHÔNG chỉnh test để khớp với hành vi sai của code. Test phản ánh hành vi ĐÚNG theo nghiệp vụ.
- Chỉ ghi BUG khi code vi phạm yêu cầu nghiệp vụ hoặc bảo mật rõ ràng. Nếu kỳ vọng do prompt suy đoán mà hành vi hiện tại có vẻ hợp lý, KHÔNG `@Disabled`: viết test mô tả hành vi hiện tại và ghi vào mục “Quan sát/Câu hỏi nghiệp vụ” của `BUGS.md`, kèm lý do bạn nghĩ hành vi đó hợp lý. Nếu thấy kỳ vọng trong prompt có vẻ sai, hãy nói rõ trong báo cáo thay vì làm theo máy móc.

## Quy tắc viết test
- Mỗi test kiểm tra MỘT hành vi. Tên mô tả hành vi: `shouldReturn403_whenMemberCallsAdminEndpoint`.
- Mỗi endpoint tối thiểu: happy path, thiếu xác thực (401), sai quyền (403), dữ liệu không hợp lệ (400), không tìm thấy (404), truy cập dữ liệu của người khác.
- Kiểm tra status code, NỘI DUNG response và TÁC DỤNG PHỤ (dữ liệu đã lưu, email/thông báo đã gửi, trạng thái đã đổi).
- Với response công khai: kiểm tra field nhạy cảm (phone, email, password hash) KHÔNG xuất hiện.
- Test độc lập, không phụ thuộc thứ tự chạy, không `Thread.sleep` cố định (dùng Awaitility hoặc cơ chế chờ có điều kiện).
- Dữ liệu test tạo qua builder/factory dùng chung. Không hardcode ID.
- Dùng `@ParameterizedTest` cho ma trận quyền (vai trò x endpoint) và dữ liệu biên.
- Tái sử dụng helper/factory/convention của test hiện có, không viết lại từ đầu.
- Đặt test cùng package với lớp được test, theo cấu trúc `src/test/java` hiện có.
- Không dùng H2 cho query đặc thù PostgreSQL; dùng Testcontainers.

## Quy trình mỗi nhóm
1. Liệt kê ngắn các case định viết (bảng: case, kỳ vọng) TRƯỚC khi code.
2. Viết test, chạy, sửa đến khi ổn định. Chạy lại 3 lần liên tiếp để loại test flaky.
3. Ghi báo cáo vào `docs/test-reports/NN-ten-nhom.md` gồm: số test thêm, kết quả, bug phát hiện (kèm bước tái hiện), phần chưa bao phủ và lý do.
4. Commit riêng cho nhóm: `test(<nhom>): <mô tả>`.
5. DỪNG và chờ người dùng xác nhận trước khi sang nhóm tiếp theo.


## Quy tắc chạy test để tiết kiệm thời gian
- Trong lúc viết: chỉ chạy lớp test đang làm (`-Dtest=TênLớp`), dùng Maven offline `-o` khi dependency đã đủ.
- Chống flaky: chạy các lớp test MỚI hoặc được sửa 3 lần liên tiếp. KHÔNG chạy 3 lần toàn bộ suite.
- Cuối nhóm: chạy TOÀN BỘ suite đúng 1 lần để xác nhận tổng số và 0 fail.
- Mutation check: chỉ làm khi prompt yêu cầu rõ. Mỗi mutation chỉ chạy lớp test liên quan, không chạy toàn bộ suite.
- Không chạy lại những gì không đổi. Không build frontend trong các nhóm backend.
- Nếu một lệnh chạy quá 10 phút, dừng lại và báo cáo đang kẹt ở đâu thay vì chạy tiếp.
- Quy tắc này ghi đè mọi chỗ trong prompt ghi "chạy toàn bộ suite 3 lần".

## Định dạng báo cáo bug (BUGS.md)
```
### BUG-001: <tiêu đề ngắn>
- Mức độ: Critical | High | Medium | Low
- Endpoint/Chức năng:
- Bước tái hiện:
- Kết quả thực tế:
- Kết quả mong đợi:
- Test liên quan: <tên lớp>#<tên test> (@Disabled)
```
Mức Critical/High: lộ dữ liệu cá nhân, vượt quyền (IDOR, MEMBER gọi được admin), bỏ qua kiểm duyệt, bypass xác thực.

## Lệnh chạy test
- Backend toàn bộ (PowerShell, thư mục làm việc `backend/demo`): `.\mvnw.cmd test` (cần JDK 21; nếu `JAVA_HOME` không hợp lệ, đặt biến này tới thư mục JDK trước khi chạy).
- Backend một lớp: `.\mvnw.cmd -Dtest=ListingDraftServiceTest test` (đổi tên lớp trong `-Dtest` khi cần).
- Frontend unit: Chưa cấu hình; `package.json` chưa có test script hoặc test runner.
- Frontend e2e: Chưa cấu hình; chưa có Playwright/Cypress hoặc test script.

## Định nghĩa hoàn thành
- Toàn bộ test mới chạy xanh bằng một lệnh, ổn định qua nhiều lần chạy.
- Mọi bug phát hiện được liệt kê trong BUGS.md, không bị che giấu.
- Có `TESTING.md` mô tả cách chạy test, cấu trúc thư mục test, cách thêm test mới.


## Sự thật đã xác minh từ khảo sát (docs/test-reports/00-khao-sat.md)
- Backend ở `backend/demo`. Java 21, Spring Boot 4.1.1, Maven wrapper. Môi trường dev là Windows/PowerShell.
- Baseline: 172 test, 0 fail, 0 skip. Mọi thay đổi không được làm số này giảm hoặc làm test cũ fail.
- Test hiện có toàn bộ là unit/mock; dùng `standaloneSetup` nên KHÔNG có security filter chain. Chưa có @SpringBootTest, profile test, `src/test/resources`.
- NGUY HIỂM: `application.properties` mặc định trỏ tới PostgreSQL cloud và chứa credential. Mọi test khởi động Spring context PHẢI dùng profile `test` ghi đè datasource (Testcontainers hoặc DB local). Cấm tuyệt đối chạy test với cấu hình mặc định. Không in giá trị credential ra log/báo cáo.
- Flyway mặc định TẮT dù có migration V1-V25; Hibernate `ddl-auto=update`.
- OTP: 6 chữ số (có thể bắt đầu bằng 0), hết hạn 10 phút, resend cách nhau 60 giây, tối đa 5 lần sai; lần sai thứ 5 ghi nhận và các lần xác minh sau trả HTTP 429; resend reset bộ đếm sai. Email phải kết thúc bằng `@gmail.com`.
- JWT: hết hạn 1 giờ, subject = email, claim vai trò tên `role`, HMAC. Filter nạp lại tài khoản theo email để lấy quyền hiện thời. Token xấu => request coi như chưa đăng nhập (route bảo vệ bị chặn bởi Spring Security). WebSocket token xấu => gửi lỗi rồi đóng phiên.
- Tài khoản bị khóa: HTTP 423 cho thao tác bị hạn chế (một số nội dung công khai và luồng thông báo vẫn cho phép).
- ListingStatus: PENDING, ACTIVE, REJECTED, SOLD, HIDDEN, EXPIRED, DELETED.
  - Tạo tin => PENDING. Admin duyệt: PENDING->ACTIVE. Admin từ chối: PENDING->REJECTED rồi XÓA bản ghi cùng dữ liệu liên quan (không còn tin để xem).
  - PATCH /{id}/status chỉ nhận ACTIVE hoặc HIDDEN; chuyển sai trạng thái hiện tại => 409. Chủ tin: ACTIVE<->HIDDEN.
  - Xác nhận bán qua hội thoại: ACTIVE->SOLD, chỉ seller của tin và là participant.
  - Báo cáo tin, admin REMOVE_LISTING: tin đang hiển thị => REJECTED + lưu lý do.
  - EXPIRED chưa có luồng tạo; DELETED chủ yếu là giá trị lọc. `Listing.changeStatus` chỉ là setter, luật nằm trong các service.
- Tìm kiếm công khai, chi tiết, yêu thích chỉ lấy tin ACTIVE.
- GET /api/listings/{id}/phone: cần đăng nhập + tin ACTIVE. Mọi tài khoản đăng nhập đều lấy được; không kiểm tra quan hệ seller/hội thoại; không ghi log. (Đây là chính sách hiện tại, xem mục quyết định trong báo cáo của người dùng.)
- Báo cáo: POST /api/reports (tin). Admin xử lý: DISMISS / REMOVE_LISTING / LOCK_USER. Báo cáo người dùng có quy tắc nguồn (hồ sơ/tin/chat), chống trùng, giới hạn theo ngày.
- WebSocket: client gửi `{type:"auth", token}` trước khi chat; `type=message` hỗ trợ TEXT/LOCATION/IMAGE/VIDEO; giới hạn payload 65.536 ký tự; có presence online/offline và tín hiệu gọi.
- Dữ liệu nền: CategoryInitializer tạo 7 danh mục (Điện tử, Xe cộ, Bất động sản, Thời trang, Đồ gia dụng, Thú cưng, Khác). AdminAccountInitializer tạo/đồng bộ tài khoản ADMIN theo cấu hình mỗi lần khởi động.
- Spring Boot 4.x đã tách module/starter test. Trước khi viết test slice (@WebMvcTest, @AutoConfigureMockMvc...) hãy kiểm tra đúng package/dependency của phiên bản này, không dùng import theo trí nhớ của Boot 3.
