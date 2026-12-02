package com.example.demo.service;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.GenerateDescriptionRequest;
import tools.jackson.databind.ObjectMapper;

class GroqDescriptionServiceTest {

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String UNAVAILABLE_MESSAGE =
            "Trợ lý AI hiện đang bận, bạn vui lòng nhập mô tả thủ công nhé!";

    private RestClient.Builder restClientBuilder;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        restClientBuilder = RestClient.builder();
        server = MockRestServiceServer.bindTo(restClientBuilder).build();
    }

    @Test
    void sendsOpenAiCompatibleRequestAndReturnsChoiceContent() {
        server.expect(requestTo(GROQ_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer groq-test-key"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.model").value("openai/gpt-oss-20b"))
                .andExpect(jsonPath("$.temperature").value(0.7))
                .andExpect(jsonPath("$.messages[0].role").value("user"))
                .andExpect(jsonPath("$.messages[0].content").value(containsString("Máy ảnh film")))
                .andExpect(jsonPath("$.messages[0].content").value(containsString("Điện tử")))
                .andRespond(withSuccess("""
                        {"choices":[{"message":{"content":"Máy ảnh film còn tốt.\\n- Danh mục: Điện tử"}}]}
                        """, MediaType.APPLICATION_JSON));

        String description = service("groq-test-key").generate(request());

        assertEquals("Máy ảnh film còn tốt.\n- Danh mục: Điện tử", description);
        server.verify();
    }

    @Test
    void mapsRateLimitResponseToFriendlyServiceUnavailable() {
        server.expect(requestTo(GROQ_URL))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\":{\"message\":\"Rate limit reached\"}}"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service("groq-test-key").generate(request()));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
        assertEquals(UNAVAILABLE_MESSAGE, exception.getReason());
        server.verify();
    }

    @Test
    void mapsNetworkFailureToFriendlyServiceUnavailable() throws IOException {
        server.expect(requestTo(GROQ_URL))
                .andRespond(withException(new IOException("Connection reset")));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service("groq-test-key").generate(request()));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
        assertEquals(UNAVAILABLE_MESSAGE, exception.getReason());
        server.verify();
    }

    @Test
    void mapsMissingApiKeyToFriendlyServiceUnavailable() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service("").generate(request()));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
        assertEquals(UNAVAILABLE_MESSAGE, exception.getReason());
    }

    private GroqDescriptionService service(String apiKey) {
        return new GroqDescriptionService(
                restClientBuilder,
                new ObjectMapper(),
                apiKey,
                GROQ_URL,
                "openai/gpt-oss-20b");
    }

    private static GenerateDescriptionRequest request() {
        return new GenerateDescriptionRequest(
                "Máy ảnh film",
                "Điện tử",
                new BigDecimal("1200000"),
                "TP. Hồ Chí Minh",
                Map.of("condition", "Đã sử dụng"));
    }
}
