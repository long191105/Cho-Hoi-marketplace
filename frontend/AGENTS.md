# Frontend ChoHoi: hướng dẫn viết test

Bổ sung cho `AGENTS.md` ở gốc repo. Các quy tắc bắt buộc ở file gốc vẫn áp dụng (không sửa code production để test pass, không đoán, không gọi mạng thật).

## Hiện trạng
- React + Vite + TypeScript. Có lệnh build TypeScript/Vite và lint ESLint, nhưng chưa có Jest/Vitest/Cypress/Playwright/Testing Library và chưa có file `*.test`/`*.spec`.
- 14 trang: AuthPage, ExplorePage, SearchPage, ListingDetailPage, SellPage, MyListingsPage, FavoritesPage, InboxPage, ProfilePage, NotificationsPage, AdminPage, BuyingGuidePage, SafetyPolicyPage, CheckInPage.
- Component dùng chung: MarketplaceLayout, AppDialogProvider/AppDialogContext, ChoHoiWordmark, ScrollToTopButton, GoogleAuthButton, ListingCard, ListingDetailPreview, SellDropdown, ReportButton.
- Lớp gọi API: `MarketplaceApi`. Dịch vụ ngoài: `CloudinaryUpload`, `AdministrativeLocationApi`, Google login.
- `MarketplaceService` và `seedListings` lưu dữ liệu mẫu cục bộ (localStorage). `CheckInPage` lưu điểm danh vào localStorage.

## Công cụ sẽ dùng
- Unit/component: Vitest + @testing-library/react + @testing-library/user-event + @testing-library/jest-dom + jsdom.
- Mock HTTP: MSW (Mock Service Worker). Không mock bằng cách sửa code production.
- E2E: Playwright (Chromium là đủ lúc đầu).
- Chỉ thêm vào `devDependencies`. Nêu rõ trong báo cáo mọi package thêm.

## Quy tắc
- Truy vấn theo vai trò/nhãn người dùng thấy (`getByRole`, `getByLabelText`, `getByText`). Chỉ dùng `data-testid` khi không còn cách khác, và báo cáo nếu phải thêm `data-testid` vào code production (đây là ngoại lệ DUY NHẤT được sửa code production, cần nêu rõ từng chỗ).
- Test hành vi người dùng, không test chi tiết cài đặt (state nội bộ, tên hook).
- Mock: MarketplaceApi qua MSW, Cloudinary, API địa giới, Google login, WebSocket, WebRTC (`RTCPeerConnection`, `getUserMedia`), `localStorage` dùng của jsdom và reset sau mỗi test.
- Không dùng `setTimeout`/sleep cố định; dùng `findBy*`, `waitFor`, fake timers.
- Snapshot test chỉ dùng cho component rất ổn định, tránh snapshot cả trang.
- Mỗi test render độc lập, bọc trong provider cần thiết (Router, AppDialogProvider) qua một helper `renderWithProviders` dùng chung.

## Thứ tự ưu tiên frontend
1. AuthPage: đăng ký, nhập OTP, gửi lại OTP, lỗi sai OTP, đăng nhập, lỗi đăng nhập, nút Google (mock), lưu/xóa phiên.
2. Route/quyền: người chưa đăng nhập bị chuyển hướng khỏi trang cần đăng nhập; MEMBER không thấy/không vào được AdminPage.
3. SearchPage/ExplorePage: bộ lọc (keyword, category, location, condition, giá, sort), phân trang, trạng thái rỗng, trạng thái lỗi, ListingCard không hiển thị số điện thoại.
4. SellPage: validate form, upload ảnh (mock Cloudinary), lưu/khôi phục/xóa bản nháp, gửi tin, thông báo chờ duyệt.
5. InboxPage: danh sách hội thoại, gửi/nhận tin (mock WebSocket), các loại tin TEXT/LOCATION/IMAGE/VIDEO, xác nhận đã bán, đánh giá, trạng thái cuộc gọi (mock WebRTC).
6. AdminPage: duyệt/từ chối tin, xử lý báo cáo, khóa người dùng, tạo danh mục, thống kê.
7. Còn lại: FavoritesPage, MyListingsPage, ProfilePage (theo dõi, avatar), NotificationsPage (đánh dấu đã đọc), ReportButton.
8. Cuối cùng: BuyingGuidePage, SafetyPolicyPage, CheckInPage (localStorage), ScrollToTopButton, ChoHoiWordmark.

## E2E (Playwright)
- Chỉ viết vài luồng quan trọng, chạy với backend thật hoặc backend mock đã thống nhất với người dùng (HỎI trước nếu chưa rõ).
- Luồng: (1) đăng ký + OTP + đăng nhập, (2) đăng tin rồi admin duyệt rồi tin hiện công khai, (3) hai người dùng nhắn tin trong cùng hội thoại, (4) MEMBER không truy cập được trang admin.
- WebRTC: dùng cờ Chromium `--use-fake-ui-for-media-stream --use-fake-device-for-media-stream`, kiểm tra luồng báo hiệu và trạng thái UI, không kiểm tra chất lượng media.
- Mỗi test tự tạo dữ liệu riêng, không dựa vào dữ liệu có sẵn trong DB.
- Bật trace khi retry (`trace: 'on-first-retry'`).

## Lệnh
(Điền sau khi cài đặt)
- Unit: `npm run test`
- Unit watch: `npm run test:watch`
- E2E: `npm run test:e2e`
