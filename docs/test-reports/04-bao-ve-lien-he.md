# Nhóm 4: Bảo vệ dữ liệu liên hệ

## Rà soát test hiện có

- `ListingPhoneApiTest` gọi `ListingService` thật qua `standaloneSetup`, kiểm tra tin `ACTIVE` trả số điện thoại; tin `PENDING`, `HIDDEN`, `SOLD`, `REJECTED` và ID không tồn tại không trả số.
- `ListingLifecycleHttpTest#publicListingJsonOmitsPhoneEmailAndPasswordHash` xác nhận JSON danh sách/chi tiết công khai không có phone, email người bán hoặc password hash.
- `SecurityRouteMatrixTest` đã xếp `GET /api/listings/{id}/phone` là route cần đăng nhập; ma trận kiểm tra status qua filter nhưng không xác nhận số trả về hoặc việc service bị chặn trước khi gọi.

## Case bổ sung

| Trường hợp | Kỳ vọng | Kết quả |
|---|---|---|
| Chưa đăng nhập gọi endpoint phone | HTTP 401; response không có số; không gọi `ListingService` | Đạt |
| MEMBER có JWT hợp lệ gọi endpoint phone | HTTP 200 và trả đúng số theo chính sách hiện tại | Đạt |
| ADMIN có JWT hợp lệ gọi endpoint phone | HTTP 200 và trả đúng số theo chính sách hiện tại | Đạt |
| Tài khoản bị khóa gọi endpoint phone | HTTP 423; response không có số; không gọi `ListingService` | Đạt |

Thêm `ListingPhoneSecurityTest` dùng `AbstractSecuredMvcTest`: security filter chain, JWT, controller và handler là thật; `ListingService` được mock. Bốn lượt test mới kiểm tra ranh giới truy cập qua HTTP. Không sửa code production. Chính sách hiện tại cho phép mọi tài khoản đã đăng nhập, gồm MEMBER và ADMIN, xem số của tin `ACTIVE`; service không giới hạn theo chủ tin hoặc quan hệ hội thoại.

## Kết quả

- Test lớp mới cùng test hành vi service hiện có: `.\mvnw.cmd '-Dtest=ListingPhoneSecurityTest,ListingPhoneApiTest' test` — 10 test, 0 fail, 0 error, 0 skipped.
- Toàn bộ suite (`.\mvnw.cmd test` với JDK 21): chạy ba lần liên tiếp; mỗi lần 560 test, 0 fail, 0 error, 3 skipped. Tổng 1.680 lượt test, 0 fail, 9 lượt skipped.
- Không phát hiện bug mới; không thêm mục vào `BUGS.md`.

## Giới hạn

- Test HTTP mới mock `ListingService`, nên không kiểm tra persistence/DB. Luật chỉ trả số khi tin `ACTIVE`, ID không tồn tại và số trống tiếp tục được kiểm tra trong `ListingPhoneApiTest`.
- Không kiểm tra thay đổi chính sách giới hạn số điện thoại theo người mua, chủ tin hoặc hội thoại; chính sách hiện tại cho phép mọi tài khoản đang đăng nhập truy cập số của tin `ACTIVE`.
