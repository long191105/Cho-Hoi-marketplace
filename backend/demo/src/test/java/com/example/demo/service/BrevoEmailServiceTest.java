package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.hamcrest.Matchers.containsString;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.ListingStatus;

class BrevoEmailServiceTest {

    private static final String BREVO_URL = "https://api.brevo.com/v3/smtp/email";

    private RestClient.Builder restClientBuilder;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        restClientBuilder = RestClient.builder();
        server = MockRestServiceServer.bindTo(restClientBuilder).build();
    }

    @Test
    void sendsBrevoPayloadUsingApiKeyHeader() {
        server.expect(requestTo(BREVO_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("api-key", "brevo-api-key"))
                .andExpect(content().json("""
                        {
                          "sender": {"email": "verified@example.com", "name": "Chợ Hời"},
                          "to": [{"email": "person@gmail.com"}],
                          "subject": "Mã xác minh tài khoản Chợ Hời",
                          "textContent": "Mã xác minh đăng ký Chợ Hời của bạn là: 123456\\nMã có hiệu lực trong 10 phút. Không chia sẻ mã này với người khác."
                        }
                        """))
                .andRespond(withSuccess("{\"messageId\":\"test-message-id\"}", MediaType.APPLICATION_JSON));

        service("brevo-api-key").sendVerificationCode("person@gmail.com", "123456");

        server.verify();
    }

    @Test
    void mapsBrevoRejectionToServiceUnavailable() {
        server.expect(requestTo(BREVO_URL))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"ErrorMessage\":\"Invalid API key\"}"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service("brevo-api-key").sendVerificationCode("person@gmail.com", "123456"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
        server.verify();
    }

    @Test
    void sendsListingModerationUpdateToSeller() {
        server.expect(requestTo(BREVO_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("api-key", "brevo-api-key"))
                .andExpect(jsonPath("$.htmlContent").value(containsString("Tin đăng cần được cập nhật")))
                .andExpect(jsonPath("$.htmlContent").value(containsString("Lý do cần cập nhật")))
                .andExpect(jsonPath("$.htmlContent").value(containsString("Thiếu hình ảnh.")))
                .andExpect(content().json("""
                        {
                          "sender": {"email": "verified@example.com", "name": "Chợ Hời"},
                          "to": [{"email": "person@gmail.com"}],
                          "subject": "Cần cập nhật tin đăng của bạn | Chợ Hời",
                          "textContent": "Chợ Hời\\n\\nXin chào Long,\\n\\nTin đăng \\"Máy ảnh\\" chưa thể được duyệt.\\n\\nLý do: Thiếu hình ảnh.\\n\\nĐăng nhập vào Chợ Hời để xem chi tiết và chỉnh sửa, gửi lại tin đăng.\\nhttps://chohoi.vercel.app/\\n\\nCảm ơn bạn đã sử dụng Chợ Hời.\\nĐội ngũ Chợ Hời"
                        }
                        """))
                .andRespond(withSuccess("{\"messageId\":\"test-message-id\"}", MediaType.APPLICATION_JSON));

        service("brevo-api-key").sendListingModerationUpdate(
                "person@gmail.com",
                "Long",
                "Máy ảnh",
                ListingStatus.REJECTED,
                "Thiếu hình ảnh.");

        server.verify();
    }

    @Test
    void sendsApprovalEmailWithoutRejectionReason() {
        server.expect(requestTo(BREVO_URL))
                .andExpect(jsonPath("$.htmlContent").value(containsString("charset=\"UTF-8\"")))
                .andExpect(jsonPath("$.htmlContent").value(containsString("Tin đăng đã được duyệt")))
                .andExpect(content().json("""
                        {
                          "to": [{"email": "person@gmail.com"}],
                          "subject": "Tin đăng của bạn đã được duyệt | Chợ Hời",
                          "textContent": "Chợ Hời\\n\\nXin chào Long,\\n\\nTin đăng \\"Máy ảnh\\" đã được duyệt và hiện có thể hiển thị trên Chợ Hời.\\n\\nĐăng nhập vào Chợ Hời để xem chi tiết và quản lý tin đăng của bạn.\\nhttps://chohoi.vercel.app/\\n\\nCảm ơn bạn đã sử dụng Chợ Hời.\\nĐội ngũ Chợ Hời"
                        }
                        """))
                .andRespond(withSuccess("{\"messageId\":\"test-message-id\"}", MediaType.APPLICATION_JSON));

        service("brevo-api-key").sendListingModerationUpdate(
                "person@gmail.com",
                "Long",
                "Máy ảnh",
                ListingStatus.ACTIVE,
                null);

        server.verify();
    }

    @Test
    void escapesUserProvidedTextInModerationHtml() {
        server.expect(requestTo(BREVO_URL))
                .andExpect(jsonPath("$.htmlContent").value(containsString("&lt;script&gt;Long&lt;/script&gt;")))
                .andExpect(jsonPath("$.htmlContent").value(containsString("&lt;máy&gt; &amp; ảnh")))
                .andRespond(withSuccess("{\"messageId\":\"test-message-id\"}", MediaType.APPLICATION_JSON));

        service("brevo-api-key").sendListingModerationUpdate(
                "person@gmail.com",
                "<script>Long</script>",
                "<máy> & ảnh",
                ListingStatus.ACTIVE,
                null);

        server.verify();
    }

    private BrevoEmailService service(String apiKey) {
        return new BrevoEmailService(
                restClientBuilder,
                apiKey,
                "verified@example.com",
                "Chợ Hời",
                10);
    }
}
