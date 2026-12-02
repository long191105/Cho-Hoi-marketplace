# Chợ Hời PostgreSQL

Backend dùng PostgreSQL. Các migration Flyway nằm tại
`backend/demo/src/main/resources/db/migration`. Danh sách dưới đây tóm tắt các
bảng và quan hệ trong ERD tổng quan, đối chiếu với schema backend hiện tại.

## Nhóm người dùng và xác thực

| Bảng | Vai trò dữ liệu | Quan hệ tiêu biểu |
| --- | --- | --- |
| `user_accounts` | Tài khoản thành viên/quản trị, thông tin hồ sơ và trạng thái. | Một tài khoản có thể đăng nhiều tin, tạo tin nhắn, nhận thông báo, lưu tin yêu thích, theo dõi tài khoản khác, gửi/nhận đánh giá và tham gia báo cáo/hội thoại. |
| `pending_registrations` | Dữ liệu đăng ký chờ xác minh OTP, gồm thông tin đăng ký, mã OTP đã băm, thời hạn và số lần thử. | Chưa liên kết khóa ngoại với `user_accounts`; email được dùng để nhận diện đăng ký đang chờ. |
| `user_follows` | Quan hệ theo dõi giữa hai tài khoản. | `follower_id` và `followed_id` cùng tham chiếu `user_accounts`; mỗi cặp chỉ có một lần theo dõi và không được tự theo dõi. |
| `user_notifications` | Thông báo cá nhân và thời điểm đã đọc. | Nhiều thông báo thuộc một tài khoản nhận (`recipient_id`). |

## Nhóm tin đăng

| Bảng | Vai trò dữ liệu | Quan hệ tiêu biểu |
| --- | --- | --- |
| `categories` | Danh mục tin đăng. | Một danh mục có nhiều `listings`; tin liên kết qua `category_id`. |
| `listings` | Nội dung, giá, trạng thái, người bán và thông tin liên hệ của tin. | Thuộc một người bán (`seller_id`) và một danh mục; có thể có ảnh, yêu thích, báo cáo và hội thoại. |
| `listing_images` | URL và thứ tự hiển thị ảnh của tin. | Nhiều ảnh thuộc một `listing`; khóa chính gồm `listing_id` và `image_order`. Giới hạn tối đa 10 ảnh theo quy tắc ứng dụng/tài liệu DB. |
| `listing_drafts` | Nội dung biểu mẫu tin đăng đang lưu nháp. | `seller_id` tham chiếu `user_accounts` và là duy nhất, nên mỗi tài khoản có tối đa một bản nháp. |
| `favorites` | Liên kết tài khoản với tin được yêu thích. | Tham chiếu `user_accounts` và `listings`; cặp `user_id` + `listing_id` là duy nhất. |
| `listing_reports` | Báo cáo vi phạm gắn trực tiếp với một tin và trạng thái xử lý. | Tham chiếu tin (`listing_id`) và người báo cáo (`reporter_id`); mỗi người chỉ có một báo cáo cho cùng một tin. |

## Nhóm chat, giao dịch và đánh giá

| Bảng | Vai trò dữ liệu | Quan hệ tiêu biểu |
| --- | --- | --- |
| `chat_conversations` | Hội thoại giữa người mua và người bán về một tin; lưu trạng thái người bán đã xác nhận cho liên hệ hay chưa. | Tham chiếu `listings` và `user_accounts` qua `buyer_id`, `seller_id`; `user_1_id`/`user_2_id` lưu cặp tài khoản theo thứ tự chuẩn hóa. Mỗi cặp tin + người mua (`listing_id`, `buyer_id`) chỉ có một hội thoại. |
| `chat_messages` | Nội dung tin nhắn, thời điểm gửi/đọc và loại nội dung như văn bản, vị trí, ảnh/video hoặc cuộc gọi. | Thuộc một hội thoại, có người gửi; có thể tham chiếu tin đăng. |
| `chat_sales` | Ghi nhận thời điểm người bán xác nhận đã bán tin trong hội thoại. | Tham chiếu `chat_conversations` và `listings`; mỗi cặp hội thoại + tin chỉ có một ghi nhận bán. |
| `chat_reviews` | Đánh giá giữa hai tài khoản gắn với hội thoại và tin đăng. | Tham chiếu hội thoại, tin, người đánh giá và người được đánh giá; mỗi người đánh giá chỉ có một đánh giá cho cùng hội thoại + tin. |
| `chat_review_tags` | Các thẻ mô tả đánh giá. | Nhiều thẻ thuộc một `chat_review`; khóa chính gồm `review_id` + `tag`. |
| `chat_review_images` | Ảnh đính kèm đánh giá và thứ tự hiển thị. | Nhiều ảnh thuộc một `chat_review`; khóa chính gồm `review_id` + `image_order`. |

## Nhóm báo cáo người dùng

| Bảng | Vai trò dữ liệu | Quan hệ tiêu biểu |
| --- | --- | --- |
| `reports` | Báo cáo một tài khoản từ ngữ cảnh hồ sơ, tin đăng hoặc hội thoại; lưu mô tả, bằng chứng và quy trình xem xét/điều tra/kết thúc. | Tham chiếu người báo cáo và người bị báo cáo; `source_type` quyết định liên kết ngữ cảnh tới `listings` hoặc `chat_conversations`. |

`listing_reports` và `reports` là hai luồng báo cáo riêng: bảng đầu báo cáo một
tin đăng; bảng sau báo cáo một tài khoản theo hồ sơ, tin đăng hoặc hội thoại.

> **Lưu ý đối chiếu:** `pending_registrations` có entity JPA trong backend nhưng
> không thấy migration Flyway tạo bảng này trong danh sách hiện tại. Cần bảo đảm
> cách triển khai schema đang dùng cũng tạo bảng đó.

## Tạo database lần đầu

Mở PowerShell và tạo database rỗng (PostgreSQL phải đang chạy):

```powershell
psql -U postgres -c "CREATE DATABASE chohoi;"
```

Sau đó chỉnh `DB_USERNAME` và `DB_PASSWORD` trong file `.env` ở thư mục gốc.
Khi Flyway được bật, các migration trong
`backend/demo/src/main/resources/db/migration` sẽ được áp dụng theo thứ tự.
Số điện thoại liên hệ được lưu theo từng tin và chỉ xem được khi đăng nhập.

Không dùng `ddl-auto=update` trong production. Khi thay đổi cấu trúc, thêm migration Flyway mới với số phiên bản tăng dần.
