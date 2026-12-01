# Nhóm 07: Chat và đánh giá giao dịch

## Các ca kiểm thử

| Ca kiểm thử | Kỳ vọng |
|---|---|
| Đánh giá của hai bên trước hạn | Không bên nào thấy đánh giá đã gửi trước khi hết một phút |
| Hồ sơ trước hạn | Đánh giá chưa được tính vào hồ sơ |
| Hết hạn đánh giá | Đánh giá đã gửi được công khai; người chưa gửi không còn quyền đánh giá |
| Gửi đánh giá sau hạn | Máy chủ từ chối và không lưu đánh giá |
| Xác nhận đã bán | Hai người tham gia cuộc trò chuyện nhận sự kiện để tải lại trạng thái |

## Kết quả

- Thêm 5 ca kiểm thử tự động; cập nhật 1 ca kiểm thử hiện có cho thời hạn một phút.
- Kiểm thử máy khách và WebSocket phía máy chủ chưa chạy được: môi trường không có JDK hợp lệ. `JAVA_HOME` đang trỏ tới `C:\Program Files\Java\jdk-22\bin`, đường dẫn không tồn tại; Maven yêu cầu JDK 21.
- Xây dựng frontend thành công.
- ESLint không có lỗi; còn 1 cảnh báo có sẵn về dependency `refreshCallHistory` trong `InboxPage.tsx`.
- Chưa xác nhận được kết quả toàn bộ kiểm thử backend hoặc độ ổn định qua ba lần chạy do thiếu JDK.

## Lỗi và phần chưa bao phủ

- Chưa có lỗi nghiệp vụ được xác nhận; các ca backend đang chờ chạy.
- Chưa kiểm thử tích hợp với WebSocket đang hoạt động hoặc xác nhận thay đổi điểm hồ sơ bằng cơ sở dữ liệu. Không gọi dịch vụ ngoài.
