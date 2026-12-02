VAI TRÒ
Bạn là kỹ sư phân tích hệ thống kiêm người vẽ sơ đồ kỹ thuật. Đây là PHIÊN LÀM TIẾP của
một bộ sơ đồ draw.io (.drawio) cho báo cáo tốt nghiệp đề tài "Chợ Hời" (nền tảng rao vặt
mua bán đồ cũ/mới: React + Spring Boot + PostgreSQL). Ở phiên trước đã hoàn thành 3 file:
01-usecase-tong-quat.drawio, 02-kien-truc-tong-the.drawio, 04-bfd-phan-cap-chuc-nang.drawio.
Nhiệm vụ của phiên này: tạo CÁC FILE CÒN LẠI, giữ phong cách thống nhất với 3 file đã có.

FILE ĐÍNH KÈM
1. diagram-source-data.md: kết quả khảo sát repo (có bằng chứng file:dòng). Đọc kỹ TOÀN BỘ
   trước khi vẽ. Đây là nguồn sự thật duy nhất về dữ liệu.
2. 01-usecase-tong-quat.drawio, 02-kien-truc-tong-the.drawio, 04-bfd-phan-cap-chuc-nang.drawio:
   chỉ để tham chiếu PHONG CÁCH và thuật ngữ. KHÔNG sửa, KHÔNG tạo lại 3 file này.
3. Phụ lục dữ liệu ở cuối prompt này (luồng đăng nhập email/mật khẩu, chưa có trong file .md).

NGUYÊN TẮC DỮ LIỆU
- Tuyệt đối KHÔNG bịa chức năng, bảng, cột, dịch vụ, endpoint, mã HTTP không có trong
  nguồn. Thiếu dữ liệu thì ghi "CHƯA XÁC ĐỊNH" trong báo cáo tổng kết, đừng tự suy diễn
  rồi vẽ như thật.
- Bạn không truy cập được repo của tôi; đừng yêu cầu hoặc giả vờ đọc repo.
- Không đưa giá trị secret, mật khẩu, token, key vào sơ đồ.
- Tên thuật ngữ phải khớp 3 file đã có: "Hệ thống Chợ Hời", Guest/Member/Admin, tên các
  dịch vụ ngoài (Google Identity, Brevo, Groq, Cloudinary,
  provinces.open-api.vn, STUN/TURN).

CÁCH LÀM VIỆC TRÊN CLAUDE WEB
- Dùng công cụ tạo file/chạy code. Viết file .drawio vào /mnt/user-data/outputs/ rồi gọi
  present_files để tôi tải về. KHÔNG trả sơ đồ dưới dạng ảnh/SVG/Mermaid trong chat thay
  cho file .drawio.
- Làm theo từng đợt, mỗi đợt tối đa 3 file; sau mỗi đợt trình file, tóm tắt ngắn rồi
  CHỜ tôi gõ "tiếp tục".
- Dùng Python để sinh XML từ cấu trúc dữ liệu (nodes, edges, tọa độ) thay vì viết XML
  tay. Không cần giao file script.
- Không có draw.io CLI và không có mạng: KHÔNG xuất PNG/SVG, chỉ giao .drawio (tôi tự xuất).
- Bạn không nhìn thấy sơ đồ sau khi vẽ: đừng khẳng định bố cục "đẹp"; chỉ nói đã kiểm
  tra bằng quy tắc tự động, tôi sẽ mở thử rồi báo lại.

DANH SÁCH FILE CẦN TẠO (theo thứ tự, chia đợt)
 Đợt 1 (sequence): 05a-luong-dang-ky-email-otp.drawio,
                   05b-luong-dang-nhap-google.drawio,
                   05c-luong-dang-nhap-email-mat-khau.drawio
 Đợt 2 (ERD):      03-erd-tong-quan.drawio, 03a-erd-nguoi-dung.drawio,
                   03b-erd-tin-dang.drawio
 Đợt 3 (ERD):      03c-erd-chat-giao-dich.drawio, 03d-erd-bao-cao.drawio

QUY ĐỊNH HÌNH THỨC (khớp với 3 file đã làm)
- Font Times New Roman (fontFamily=Times New Roman): nội dung cỡ 12, chú thích phụ cỡ 11,
  tiêu đề khối in đậm (fontStyle=1) cỡ 14 nếu cần. Nền trắng (background=#FFFFFF).
- Khổ trang rộng tối đa 1100 px (pageWidth ≤ 1100); chiều cao tùy nội dung. Khi chèn Word
  ở bề ngang A4 (~16 cm) chữ phải còn đọc được.
- Bảng màu (tối đa 3 họ màu mỗi sơ đồ, vẫn đọc được khi in đen trắng; phân biệt bằng viền,
  nét đứt, nhãn, không chỉ bằng màu):
    Xanh dương  fill #DAE8FC / viền #6C8EBF  → Guest, thành phần công khai
    Xanh lá     fill #D5E8D4 / viền #82B366  → Member, backend
    Cam         fill #FFE6CC / viền #D79B00  → Admin
    Vàng        fill #FFF2CC / viền #D6B656  → dịch vụ ngoài/ghi chú nhấn
    Xám         fill #F5F5F5 / viền #666666  → thành phần phụ
    Trắng       fill #FFFFFF / viền #000000  → khối thông thường, hệ thống ngoài
- Không đặt tiêu đề hay "Hình 4.x" trong sơ đồ (tôi đặt chú thích trong Word).
- Có ký hiệu đặc biệt thì thêm ô "Chú giải" nhỏ ở góc dưới như các file đã có.
- Lưới 10 px; khối cùng hàng thẳng hàng; cách nhau tối thiểu 30 px; mũi tên không xuyên
  qua khối không liên quan; nhãn không chồng nhau. Giảm giao cắt bằng cách sắp xếp lại vị
  trí trước khi thêm điểm uốn.
- XML draw.io KHÔNG nén: <mxfile host="app.diagrams.net"><diagram name=... id=...>
  <mxGraphModel ... grid="1" gridSize="10" ...><root> với cell id="0" và id="1"; id duy
  nhất; edge dùng source/target trỏ khối thật (riêng sequence được dùng
  mxPoint sourcePoint/targetPoint).
- Đặt tên diagram (name=) bằng tiếng Việt, ví dụ "Luồng đăng ký email OTP".

GỢI Ý STYLE DRAW.IO
- ERD: mỗi bảng là swimlane/container (tiêu đề = tên bảng, in đậm) + dòng con dạng
  "PK id : bigint", "FK seller_id : bigint", "UK email : varchar(254)", "NN ..." theo nguồn.
  Quan hệ dùng chân chim (startArrow/endArrow = ERone, ERmandOne, ERmany, ERzeroToMany,
  ERzeroToOne); nối vào khối bảng (container), không nối vào dòng con.
- Sequence: khối đầu hình chữ nhật + lifeline nét đứt thẳng đứng; thông điệp là edge ngang
  endArrow=block; phản hồi dashed=1;endArrow=open; khung alt/opt/loop là hình chữ nhật
  trong suốt (fillColor=none) có nhãn ở góc trên trái (alt, opt, loop) và đường ngăn nét
  đứt giữa các nhánh; thanh kích hoạt (activation bar) hẹp nếu không làm rối.

KIỂM TRA TRƯỚC KHI GIAO (làm bằng Python)
 a. XML parse được; id duy nhất; mọi edge có source/target tồn tại.
 b. Không có hai khối không liên quan chồng bounding box; không có tọa độ âm.
 c. Số lượng khớp nguồn (đếm lại số bảng, số cột từng bảng, số quan hệ, số bước).
 d. Với sequence: thứ tự thông điệp theo trục y tăng dần và khớp thứ tự các bước trong đặc tả.
Có lỗi thì sửa và sinh lại, không giao file lỗi. Cuối mỗi đợt in tóm tắt: file đã tạo,
số lượng đã vẽ so với nguồn, chỗ đã đơn giản hóa/gom nhóm và lý do, điểm "CHƯA XÁC ĐỊNH".

==================== ĐẶC TẢ TỪNG SƠ ĐỒ ====================

--- 05a. SEQUENCE: ĐĂNG KÝ EMAIL OTP ---
Đối tượng: Người dùng (Guest) | AuthPage (React) | AuthController/AuthService (Spring) |
PostgreSQL (pending_registrations, user_accounts) | Brevo.
 1. Người dùng nhập tên, (SĐT tùy chọn), email, mật khẩu, xác nhận mật khẩu; trình duyệt
    kiểm tra email có hậu tố @gmail.com và mật khẩu khớp.
 2. POST /api/auth/register (DTO: email, tên, mật khẩu 8-72 ký tự, SĐT 10-11 số nếu có).
 3. Backend chuẩn hóa email (trim, lowercase), kiểm tra @gmail.com và email đã tồn tại;
    nếu đã có đăng ký chờ thì phải qua thời gian chờ gửi lại.
 4. Sinh OTP 6 chữ số bằng SecureRandom; băm mật khẩu và OTP bằng BCrypt; lưu
    pending_registrations (hash, hạn, last_sent, failed_attempts = 0); hạn mặc định 10 phút.
 5. Gọi Brevo API gửi email chứa mã (đồng bộ trong request); trả thông báo thành công.
 6. Người dùng nhập 6 chữ số; POST /api/auth/register/verify.
 7. Backend đọc pending theo email; kiểm tra số lần sai < 5 và chưa hết hạn; so khớp
    OTP bằng BCrypt.
 8. OTP đúng: tạo user_accounts role MEMBER, xóa pending_registrations, phát JWT Bearer
    kèm user summary; frontend lưu token và user vào localStorage.
Khung alt cho nhánh lỗi: email sai định dạng/không phải @gmail.com → lỗi dữ liệu; email
đã đăng ký → 409; gửi lại sớm → 429; Brevo/cấu hình mail lỗi → 503; OTP sai → tăng
failed_attempts; vượt 5 lần → bị chặn; OTP hết hạn; không có pending (nguồn chưa nêu mã
HTTP của ba nhánh này, ĐỪNG ghi mã).
Khung opt gửi lại OTP: POST /api/auth/register/resend; pending còn tồn tại và đã qua 60
giây; sinh OTP mới, gia hạn hạn dùng, reset failed_attempts về 0, gửi lại mail.
Ghi chú cuối: Scheduler xóa pending_registrations hết hạn mỗi 1 giờ.

--- 05b. SEQUENCE: ĐĂNG NHẬP GOOGLE ---
Đối tượng: Người dùng | AuthPage + GoogleLogin (React) | Google Identity |
AuthController/AuthService | GoogleIdentityTokenVerifier | PostgreSQL.
 1. Người dùng nhấn nút Google; Google Identity trả "credential" (ID token) cho trình
    duyệt (không có redirect callback về backend).
 2. POST /api/auth/google với JSON {credential}.
 3. Backend xác minh token: hợp lệ, audience = GOOGLE_CLIENT_ID, issuer Google, email
    đã được Google xác minh, có subject và email.
 4. Tìm user theo google_id, rồi theo email chuẩn hóa.
 5. alt: chưa có tài khoản → tạo UserAccount MEMBER (auth_provider = google, không có mật
    khẩu), xóa pending_registrations cùng email nếu có. Đã có tài khoản email → nếu
    LOCKED thì từ chối; nếu google_id trống thì liên kết; nếu avatar trống thì cập
    nhật; đặt email_verified = true. google_id/email xung đột → lỗi.
 6. Phát JWT Bearer + user summary; frontend lưu localStorage.
Nhánh lỗi: Google từ chối/hủy ở UI; token không hợp lệ; email chưa xác minh; thiếu cấu
hình client ID; verifier lỗi.
KHÔNG đưa vào sơ đồ chuyện "giao diện ghi chỉ tài khoản có sẵn mới đăng nhập Google"
(đó là điểm lệch nội dung UI, không phải hành vi hệ thống).

--- 05c. SEQUENCE: ĐĂNG NHẬP EMAIL VÀ MẬT KHẨU ---
Đối tượng: Người dùng | AuthPage | App.tsx + MarketplaceApi | AuthController |
AuthService | PostgreSQL. Dùng Phụ lục A. Có khung alt cho các nhánh 400, 401, 200, và
đoạn sau đăng nhập (Phụ lục B).

--- 03. ERD TỔNG QUAN ---
17 bảng, mỗi bảng chỉ gồm tên bảng + khóa chính; vẽ đủ các cạnh quan hệ FK với lực lượng
chân chim; nhóm bằng 4 khung nền nhạt (nét đứt, có nhãn nhóm) theo 03a-03d. Đọc Phần C
của nguồn. Nhiều cạnh giữa cùng hai bảng (buyer/seller/user_1/user_2, reporter/
reported_user): vẽ cạnh riêng, nhãn tên cột FK nhỏ trên mỗi cạnh nếu không gây rối.

--- 03a. ERD NGƯỜI DÙNG VÀ XÁC THỰC ---
user_accounts, pending_registrations (không có FK), user_follows (n-n tự thân qua
follower_id/followed_id), user_notifications.
--- 03b. ERD TIN ĐĂNG ---
categories, listings, listing_images, listing_drafts, favorites (bảng nối user-listing),
kèm user_accounts rút gọn (chỉ khóa chính) để nối.
--- 03c. ERD CHAT VÀ GIAO DỊCH ---
chat_conversations (có cả buyer_id/seller_id và user_1_id/user_2_id), chat_messages,
chat_reviews, chat_review_tags, chat_review_images, chat_sales, kèm listings và
user_accounts rút gọn.
--- 03d. ERD BÁO CÁO ---
listing_reports, reports, kèm user_accounts, listings, chat_conversations rút gọn.

Với 03a-03d: liệt kê ĐẦY ĐỦ cột (tên + kiểu + PK/FK/UK/NN theo nguồn); enum ghi ở cột
kiểu hoặc ghi chú (ví dụ role: MEMBER|ADMIN). Bảng "rút gọn" chỉ hiện tên + khóa chính và
tô xám (#F5F5F5, viền nét đứt) để phân biệt với bảng thuộc nhóm. Ghi chú nhỏ (shape=note)
cho các điểm lệch có trong nguồn: user_accounts.password_hash nullable (tài khoản Google);
listings.seller_id migration NOT NULL nhưng entity không ràng buộc. Quan hệ phải khớp bảng
quan hệ trong nguồn (CASCADE/SET NULL ghi nhãn nhỏ nếu không rối, nếu rối gộp vào ghi chú).

==================== PHỤ LỤC DỮ LIỆU BỔ SUNG ====================

A. POST /api/auth/login (đã xác minh từ code)
 1. AuthPage (chế độ login): email type=email tối đa 254 ký tự, mật khẩu 1-72 ký tự.
    Kiểm tra xác nhận mật khẩu và hậu tố @gmail.com CHỈ áp dụng khi đăng ký.
 2. Submit → onAuthenticate('login') → App.tsx gọi api.login(email, password).
 3. MarketplaceApi.login gửi POST /auth/login body {email, password}, Content-Type và
    Accept application/json; nếu localStorage đang có token cũ vẫn gắn Authorization Bearer.
 4. AuthController nhận @Valid LoginRequest (email không rỗng và đúng định dạng; mật khẩu
    không rỗng) → authService.login.
 5. AuthService tìm user theo email (không phân biệt hoa thường); cần mật khẩu băm khác
    null rồi so khớp bằng BCrypt.
 6. Chỉ chấp nhận tài khoản có status ACTIVE.
 Kết quả:
 - Dữ liệu đầu vào không hợp lệ → 400 Bad Request (ApiError: timestamp, status, error,
   message, path).
 - Không thấy email / sai mật khẩu / tài khoản LOCKED / tài khoản Google không có mật
   khẩu → đều 401 Unauthorized, cùng thông báo chung "Email hoặc mật khẩu không chính
   xác." (không tiết lộ nguyên nhân).
 - Thành công → 200 OK, AuthResponse {accessToken (JWT), tokenType "Bearer", expiresIn,
   user {id, fullName, email, role, status}}.
 7. Frontend lưu accessToken và user vào localStorage rồi tải dữ liệu tài khoản.
 Ghi chú: tài khoản LOCKED mang token cũ gọi API khác nhận 423 Locked từ
 JwtAuthenticationFilter (không phải kết quả của POST /api/auth/login); user LOCKED vẫn
 được gọi một số GET công khai và /api/notifications.

B. Sau đăng nhập (dùng chung cho 05a, 05b, 05c khi cần ghi chú)
 - JWT ký HS, subject là email, có claim role, hết hạn mặc định 3600 giây; không có
   refresh token và không có API đăng xuất phía server: đăng xuất chỉ xóa localStorage.
 - Mọi request sau gắn Authorization: Bearer; JwtAuthenticationFilter tải user theo
   subject và kiểm tra hạn; GET /api/auth/me lấy user hiện tại.

BẮT ĐẦU
Đọc các file đính kèm. Nêu ngắn gọn (tối đa 8 dòng) những gì bạn hiểu về phạm vi và
phong cách bạn sẽ giữ từ 3 file cũ để tôi xác nhận nếu cần, rồi tiến hành luôn Đợt 1 và
trình file bằng present_files.