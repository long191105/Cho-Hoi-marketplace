package com.example.demo.service;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.ListingStatus;

import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

@Service
public class BrevoEmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BrevoEmailService.class);
    private static final String BREVO_SEND_URL = "https://api.brevo.com/v3/smtp/email";

    private final RestClient restClient;
    private final String apiKey;
    private final String senderEmail;
    private final String senderName;
    private final long expirationMinutes;

    public BrevoEmailService(
            RestClient.Builder restClientBuilder,
            @Value("${app.brevo.api-key:}") String apiKey,
            @Value("${app.brevo.from-email:}") String senderEmail,
            @Value("${app.brevo.from-name:Chợ Hời}") String senderName,
            @Value("${app.otp.expiration-minutes:10}") long expirationMinutes) {
        this.restClient = restClientBuilder.build();
        this.apiKey = apiKey;
        this.senderEmail = senderEmail;
        this.senderName = senderName;
        this.expirationMinutes = expirationMinutes;
    }

    public void sendVerificationCode(String recipient, String code) {
        String textContent = "Mã xác minh đăng ký Chợ Hời của bạn là: " + code
                + "\nMã có hiệu lực trong " + expirationMinutes
                + " phút. Không chia sẻ mã này với người khác.";
        sendEmail(recipient, "Mã xác minh tài khoản Chợ Hời", textContent);
    }

    public void sendListingModerationUpdate(
            String recipient,
            String recipientName,
            String listingTitle,
            ListingStatus status,
            String reason) {
        String outcome = switch (status) {
            case ACTIVE -> "đã được duyệt";
            case REJECTED -> "chưa được duyệt";
            default -> throw new IllegalArgumentException("Only moderation outcomes can be emailed.");
        };
        boolean approved = status == ListingStatus.ACTIVE;
        String subject = approved
                ? "Tin đăng của bạn đã được duyệt | Chợ Hời"
                : "Cần cập nhật tin đăng của bạn | Chợ Hời";
        String normalizedName = recipientName == null || recipientName.isBlank() ? "bạn" : recipientName.trim();
        String normalizedTitle = listingTitle == null ? "" : listingTitle.trim();
        String normalizedReason = reason == null ? "" : reason.trim();

        String textContent = "Chợ Hời\n\n"
                + "Xin chào " + normalizedName + ",\n\n"
                + (approved
                        ? "Tin đăng \"" + normalizedTitle + "\" đã được duyệt và hiện có thể hiển thị trên Chợ Hời."
                        : "Tin đăng \"" + normalizedTitle + "\" chưa thể được duyệt.")
                + (!approved && !normalizedReason.isBlank()
                        ? "\n\nLý do: " + normalizedReason
                        : "")
                + "\n\nĐăng nhập vào Chợ Hời để xem chi tiết và "
                + (approved ? "quản lý tin đăng của bạn." : "chỉnh sửa, gửi lại tin đăng.")
                + "\nhttps://chohoi.vercel.app/"
                + "\n\nCảm ơn bạn đã sử dụng Chợ Hời.\nĐội ngũ Chợ Hời";

        String htmlContent = moderationHtml(
                normalizedName, normalizedTitle, normalizedReason, approved);
        sendEmail(recipient, subject, textContent, htmlContent);
    }

    private void sendEmail(String recipient, String subject, String textContent) {
        sendEmail(recipient, subject, textContent, null);
    }

    private void sendEmail(String recipient, String subject, String textContent, String htmlContent) {
        if (apiKey.isBlank() || senderEmail.isBlank()) {
            throw new ResponseStatusException(
                    SERVICE_UNAVAILABLE,
                    "Chưa cấu hình Brevo. Hãy đặt BREVO_API_KEY và BREVO_FROM_EMAIL.");
        }

        Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("sender", Map.of("email", senderEmail, "name", senderName));
        payload.put("to", List.of(Map.of("email", recipient)));
        payload.put("subject", subject);
        payload.put("textContent", textContent);
        if (htmlContent != null) payload.put("htmlContent", htmlContent);
        try {
            restClient.post()
                    .uri(BREVO_SEND_URL)
                    .header("api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            String response = redact(exception.getResponseBodyAsString(), recipient);
            LOGGER.error("Brevo returned HTTP {} while sending email: {}",
                    exception.getStatusCode().value(), response);
            throw deliveryException(exception);
        } catch (RestClientException exception) {
            Throwable rootCause = exception;
            while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
                rootCause = rootCause.getCause();
            }
            LOGGER.error("Brevo request failed while sending email: {}: {}",
                    rootCause.getClass().getSimpleName(),
                    redact(rootCause.getMessage() == null ? "" : rootCause.getMessage(), recipient));
            throw deliveryException(exception);
        }
    }

    private static String moderationHtml(
            String recipientName,
            String listingTitle,
            String reason,
            boolean approved) {
        String heading = approved ? "Tin đăng đã được duyệt" : "Tin đăng cần được cập nhật";
        String message = approved
                ? "Tin đăng của bạn đã được duyệt và hiện có thể hiển thị trên Chợ Hời."
                : "Tin đăng của bạn chưa thể được duyệt. Vui lòng xem lý do bên dưới và cập nhật nội dung trước khi gửi lại.";
        String reasonSection = !approved && !reason.isBlank()
                ? "<div style=\"margin:24px 0;padding:16px 18px;background:#fff7ed;border-left:4px solid #c2410c;border-radius:4px;\">"
                        + "<strong style=\"display:block;margin-bottom:6px;color:#7c2d12;\">Lý do cần cập nhật</strong>"
                        + "<span style=\"color:#431407;\">" + escapeHtml(reason) + "</span></div>"
                : "";
        String action = approved ? "Quản lý tin đăng" : "Chỉnh sửa tin đăng";

        return "<!doctype html><html lang=\"vi\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\"></head>"
                + "<body style=\"margin:0;padding:32px 12px;background:#f4f6f4;font-family:Arial,Helvetica,sans-serif;color:#243128;\">"
                + "<div style=\"max-width:600px;margin:0 auto;background:#ffffff;border:1px solid #e3e9e4;border-radius:12px;overflow:hidden;\">"
                + "<div style=\"padding:22px 28px;background:#24583b;color:#ffffff;font-size:20px;font-weight:700;\">Chợ Hời</div>"
                + "<div style=\"padding:30px 28px;\">"
                + "<p style=\"margin:0 0 12px;font-size:15px;line-height:1.6;\">Xin chào "
                + escapeHtml(recipientName) + ",</p>"
                + "<h1 style=\"margin:0 0 16px;font-size:22px;line-height:1.35;color:#183b28;\">"
                + heading + "</h1>"
                + "<p style=\"margin:0 0 20px;font-size:15px;line-height:1.7;\">" + message + "</p>"
                + "<div style=\"padding:16px 18px;background:#f6f8f6;border-radius:8px;\">"
                + "<span style=\"display:block;margin-bottom:6px;font-size:12px;color:#5a6b60;\">TIN ĐĂNG</span>"
                + "<strong style=\"font-size:16px;line-height:1.5;color:#243128;\">"
                + escapeHtml(listingTitle) + "</strong></div>"
                + reasonSection
                + "<p style=\"margin:24px 0;font-size:14px;line-height:1.7;color:#46564b;\">"
                + (approved
                        ? "Bạn có thể đăng nhập để quản lý tin và theo dõi các trao đổi với người mua."
                        : "Sau khi chỉnh sửa theo hướng dẫn, bạn có thể gửi lại tin để đội ngũ kiểm duyệt xem xét.")
                + "</p>"
                + "<a href=\"https://chohoi.vercel.app/\" style=\"display:inline-block;padding:12px 20px;background:#24583b;color:#ffffff;text-decoration:none;font-size:14px;font-weight:700;border-radius:6px;\">"
                + action + "</a>"
                + "<p style=\"margin:28px 0 0;font-size:13px;line-height:1.7;color:#657268;\">"
                + "Cảm ơn bạn đã sử dụng Chợ Hời.<br>Đội ngũ Chợ Hời</p></div>"
                + "<div style=\"padding:16px 28px;background:#f6f8f6;border-top:1px solid #e3e9e4;font-size:12px;line-height:1.6;color:#657268;\">"
                + "Email được gửi tự động để thông báo về trạng thái tin đăng của bạn.</div>"
                + "</div></body></html>";
    }

    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private ResponseStatusException deliveryException(Exception cause) {
        return new ResponseStatusException(
                SERVICE_UNAVAILABLE,
                "Không gửi được email. Vui lòng thử lại sau.",
                cause);
    }

    private String redact(String message, String recipient) {
        String redacted = message
                .replace("\r", " ")
                .replace("\n", " ");
        for (String sensitiveValue : new String[]{apiKey, senderEmail, recipient}) {
            if (sensitiveValue != null && !sensitiveValue.isBlank()) {
                redacted = redacted.replace(sensitiveValue, "[redacted]");
            }
        }
        return redacted;
    }
}
