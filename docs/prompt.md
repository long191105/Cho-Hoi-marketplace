Tôi đính kèm file `repo-analysis.md`, là kết quả phân tích repo của dự án "Chợ Hời" (Spring Boot + React, PostgreSQL). Hãy dùng file này làm nguồn dữ liệu duy nhất để tạo MỘT file `.drawio` gồm 4 trang (tab). Hãy đọc toàn bộ file trước khi vẽ, kể cả các phần dài (mục 4, 6, 7, 8, 9).

## Nguyên tắc
- Chỉ dùng thông tin có trong file. Không bịa bảng, cột, endpoint, luồng hay dịch vụ.
- Mọi mục đánh dấu `[CHƯA CHẮC]` hoặc `[NGẦM]` phải thể hiện khác biệt trên sơ đồ (nét đứt, màu khác hoặc ghi chú) và có chú giải (legend) trên trang đó.
- Nhãn bằng tiếng Việt. Tên bảng, cột, class, endpoint giữ nguyên tiếng Anh.
- Mục 8 trong file (mermaid) chỉ là bản nháp. Nếu mâu thuẫn với mục 2-7 thì ưu tiên mục 2-7, và báo cho tôi chỗ mâu thuẫn.

## Trang 1: DFD mức 0 (sơ đồ ngữ cảnh)
- Ký hiệu Gane-Sarson.
- Một tiến trình duy nhất "Hệ thống Chợ Hời" ở giữa.
- Tác nhân ngoài lấy từ mục 2: người dùng chưa đăng nhập, thành viên, quản trị viên, Brevo, Google Identity, Groq, Cloudinary, Provinces Open API, STUN/TURN. PostgreSQL là kho dữ liệu nội bộ nên không vẽ như tác nhân ngoài ở mức 0.
- Mỗi mũi tên luồng dữ liệu có nhãn tên dữ liệu cụ thể (ví dụ "OTP + email nhận", "Google ID token", "prompt mô tả sản phẩm", "secure_url ảnh"), không ghi nhãn chung chung kiểu "dữ liệu".
- Chú ý: Cloudinary và Provinces Open API được gọi trực tiếp từ browser, không qua backend. Hãy thể hiện đúng điều này.

## Trang 2: DFD mức 1
- Gane-Sarson, gồm 6 tiến trình: Auth & OTP, Listing/tìm kiếm/kiểm duyệt, Chat/signaling cuộc gọi/đánh giá, Yêu thích/hồ sơ/theo dõi, Báo cáo/thông báo/quản trị, Sinh mô tả AI.
- Các kho dữ liệu D1-D4 gom theo nhóm bảng như mục 8 của file. Ngoài ra thêm kho "Cloudinary assets" và "Bộ nhớ runtime WebSocket".
- Mỗi luồng ghi rõ đọc hay ghi, và tên dữ liệu.
- Thể hiện luồng sự kiện kiểm duyệt trong tiến trình (`ListingModerationEmailEvent`, sau commit) từ Listing → Brevo.
- Thể hiện cron `deleteExpiredRegistrations` như một tác nhân/trigger nội bộ.
- Đánh số tiến trình 1-6 và kho D1-Dn. Thêm một bảng chú giải ngắn ở góc trang.

## Trang 3: Sơ đồ liên kết dữ liệu
- Vẽ theo lớp, từ trái sang phải hoặc từ trên xuống dưới: Frontend (pages/components, MarketplaceApi, CloudinaryUpload, AdministrativeLocationApi) → Controller/WebSocket handler → Service → Repository → PostgreSQL.
- Các dịch vụ ngoài ở một cột riêng: Brevo, Google, Groq, Cloudinary, Provinces API, STUN/TURN.
- Mỗi kết nối ghi cơ chế (HTTP/JSON, WebSocket, JDBC/JPA, HTTPS REST, in-process event, WebRTC) và đồng bộ hay bất đồng bộ, theo mục 7.
- Dùng màu hoặc kiểu nét khác nhau cho từng cơ chế và có chú giải.
- Thể hiện rõ đây là modular monolith, không có message broker.
- Thêm một khung nhỏ liệt kê event/WebSocket (mục "Topic/queue/event").

## Trang 4: ERD
- Ký hiệu crow's foot, mỗi bảng là một khối liệt kê đầy đủ cột theo mục 6: tên cột, kiểu, và PK/FK/UK. Bảng có cột nullable thì đánh dấu.
- 17 bảng: user_accounts, categories, listings, listing_images, listing_drafts, favorites, chat_conversations, chat_messages, chat_sales, chat_reviews, chat_review_tags, chat_review_images, listing_reports, user_notifications, user_follows, reports, pending_registrations.
- Quan hệ lấy từ bảng "Quan hệ và cardinality" trong mục 6. Ghi `ON DELETE` (CASCADE / SET NULL / NO ACTION) trên đường nối hoặc nhãn.
- `user_notifications.target_id` và `pending_registrations.email` là quan hệ ngầm: vẽ nét đứt và ghi `[NGẦM]`.
- `pending_registrations` không có migration: tô màu hoặc viền khác và ghi chú "[CHƯA CHẮC] không có migration V1-V30, cấu trúc suy ra từ entity".
- `chat_conversations` có cả `buyer_id/seller_id` và `user_1_id/user_2_id` cùng trỏ về `user_accounts`: nối đủ nhưng bố trí để đường nối không chồng chéo, ghi chú ngắn lý do.
- `reports.post_id` và `chat_room_id` là ngữ cảnh đa hình theo `source_type`: ghi chú trên bảng.
- Chia nhóm bảng bằng màu nền: Tài khoản, Tin đăng, Chat, Báo cáo & thông báo.
- Bảng trung gian/phụ (`listing_images`, `chat_review_tags`, `chat_review_images`) đặt gần bảng cha.

## Yêu cầu kỹ thuật cho file .drawio
- Định dạng `<mxfile>` có 4 `<diagram>` với tên trang tương ứng; XML hợp lệ, id cell không trùng.
- Dùng style draw.io chuẩn (có thể dùng `shape=table` hoặc `swimlane` cho bảng ERD; dùng `edgeStyle=orthogonalEdgeStyle`, `endArrow=ERmany`/`ERone` cho crow's foot).
- Bố trí có lưới, khoảng cách đều, không chồng đè hình, hạn chế đường nối cắt nhau. Mỗi trang có tiêu đề.
- Dùng bảng màu nhất quán, chữ đủ lớn để đọc khi in khổ A3.
- Sau khi tạo file, hãy kiểm tra: parse XML thành công; số bảng ERD = 17; số quan hệ trên ERD khớp bảng quan hệ trong file (tự đếm lại, vì con số "31 FK" trong phần tóm tắt chưa được kiểm chứng); mọi tác nhân và tiến trình đã nêu đều có mặt. Nếu có công cụ render/chuyển đổi thì render thử để kiểm tra bố cục.
- Lưu file với tên `cho-hoi-diagrams.drawio` và đưa cho tôi tải về.

## Báo cáo sau khi xong
Viết ngắn gọn: (1) những gì đã vẽ ở mỗi trang; (2) các chỗ đã phải đơn giản hóa hoặc tự quyết định; (3) mâu thuẫn hay thiếu sót phát hiện trong file nguồn; (4) kết quả kiểm tra ở bước trên.

Nếu có điểm nào chưa rõ, hãy tự chọn phương án hợp lý nhất, ghi lại trong báo cáo thay vì dừng lại hỏi tôi.