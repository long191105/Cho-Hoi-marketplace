package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.demo.security.JwtService;
import com.example.demo.security.MarketplaceUserDetailsService;
import com.example.demo.service.ListingDraftService;
import com.example.demo.service.ListingService;
import com.example.demo.model.UserAccount;
import com.example.demo.support.TestDataFactory;
import com.example.testfixture.ApiExceptionHandlerTestApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(
        classes = ApiExceptionHandlerTestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"debug=false", "logging.level.root=ERROR"})
@ActiveProfiles("test")
class ApiExceptionHandlerCoverageHttpTest {

    @Autowired JwtService jwtService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Value("${local.server.port}") int port;

    @MockitoBean ListingService listingService;
    @MockitoBean ListingDraftService listingDraftService;
    @MockitoBean MarketplaceUserDetailsService userDetailsService;

    private UserAccount member;

    @BeforeEach
    void setUp() {
        member = TestDataFactory.member();
        when(userDetailsService.loadUserByUsername(member.getEmail())).thenReturn(member);
}
    @Test
    void invalidPathIdUsesApiError() throws Exception {
        HttpResponse<String> response = get("/api/listings/abc");
        JsonNode body = objectMapper.readTree(response.body());

        assertEquals(400, response.statusCode());
        assertTrue(body.hasNonNull("timestamp"));
        assertEquals(400, body.path("status").asInt());
        assertEquals("Bad Request", body.path("error").asText());
        assertEquals("Mã tin đăng không hợp lệ.", body.path("message").asText());
        assertEquals("/api/listings/abc", body.path("path").asText());
    }

    @Test
    void missingRequiredRequestParameterReturnsSpringErrorBody() throws Exception {
        HttpResponse<String> response = get("/api/test/required-param");
        JsonNode body = objectMapper.readTree(response.body());

        assertEquals(400, response.statusCode());
        assertEquals(400, body.path("status").asInt());
        assertTrue(body.hasNonNull("timestamp"));
        assertEquals("Bad Request", body.path("error").asText());
        assertEquals("/api/test/required-param", body.path("path").asText());
        assertFalse(body.has("message"));
    }

    @Disabled("BUG-002: MissingServletRequestParameterException hiện trả body mặc định của Spring; kỳ vọng ApiError")
    @Test
    void missingRequiredRequestParameterUsesApiError() throws Exception {
        HttpResponse<String> response = get("/api/test/required-param");
        JsonNode body = objectMapper.readTree(response.body());

        assertEquals(400, response.statusCode());
        assertEquals(400, body.path("status").asInt());
        assertTrue(body.hasNonNull("timestamp"));
        assertTrue(body.hasNonNull("error"));
        assertTrue(body.hasNonNull("message"));
        assertEquals("/api/test/required-param", body.path("path").asText());
    }

    @Test
    void unexpectedServiceExceptionReturnsSpringErrorBody() throws Exception {
        when(listingService.getActiveListing(42L)).thenThrow(new IllegalStateException("unexpected service failure"));

        HttpResponse<String> response = get("/api/listings/42");
        JsonNode body = objectMapper.readTree(response.body());

        assertEquals(500, response.statusCode());
        assertEquals(500, body.path("status").asInt());
        assertTrue(body.hasNonNull("timestamp"));
        assertEquals("Internal Server Error", body.path("error").asText());
        assertEquals("/api/listings/42", body.path("path").asText());
        assertFalse(body.has("message"));
    }

    @Disabled("BUG-002: RuntimeException từ service hiện trả body mặc định của Spring; kỳ vọng ApiError")
    @Test
    void unexpectedServiceExceptionUsesApiError() throws Exception {
        when(listingService.getActiveListing(42L)).thenThrow(new IllegalStateException("unexpected service failure"));

        HttpResponse<String> response = get("/api/listings/42");
        JsonNode body = objectMapper.readTree(response.body());

        assertEquals(500, response.statusCode());
        assertEquals(500, body.path("status").asInt());
        assertTrue(body.hasNonNull("timestamp"));
        assertTrue(body.hasNonNull("error"));
        assertTrue(body.hasNonNull("message"));
        assertEquals("/api/listings/42", body.path("path").asText());
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .header("Authorization", "Bearer " + jwtService.issueToken(member))
                .GET()
                .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

}
