package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import com.example.demo.model.Listing;
import com.example.demo.model.ListingCondition;
import com.example.demo.model.ListingStatus;
import com.example.demo.model.UserAccount;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ChatConversationRepository;
import com.example.demo.repository.ListingDraftRepository;
import com.example.demo.repository.ListingReportRepository;
import com.example.demo.repository.ListingRepository;
import com.example.demo.repository.UserNotificationRepository;
import com.example.demo.security.JwtAuthenticationFilter;
import com.example.demo.security.JwtService;
import com.example.demo.security.MarketplaceUserDetailsService;
import com.example.demo.security.SecurityConfig;
import com.example.demo.service.CurrentUserService;
import com.example.demo.service.ListingDraftService;
import com.example.demo.service.ListingService;
import com.example.demo.service.UserNotificationService;
import com.example.demo.support.JwtTestTokens;
import com.example.demo.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(controllers = ListingController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtService.class,
        ApiExceptionHandler.class,
        JwtTestTokens.class,
        CurrentUserService.class,
        ListingService.class,
        ListingDraftService.class,
        UserNotificationService.class
})
@ActiveProfiles("test")
class ListingPhoneVerticalSliceTest {

    private static final AtomicLong NEXT_ID = new AtomicLong();
    private static final String PHONE = "0900000001";
    private static final String NOT_FOUND_MESSAGE = "Không tìm thấy tin đăng.";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTestTokens tokens;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MarketplaceUserDetailsService userDetailsService;

    @MockitoBean
    private ListingRepository listingRepository;

    @MockitoBean
    private CategoryRepository categoryRepository;

    @MockitoBean
    private ChatConversationRepository chatConversationRepository;

    @MockitoBean
    private ListingReportRepository listingReportRepository;

    @MockitoBean
    private UserNotificationRepository userNotificationRepository;

    @MockitoBean
    private ListingDraftRepository listingDraftRepository;

    private UserAccount member;
    private Listing listing;
    private long listingId;
    private long missingListingId;
    private String bearerToken;

    @BeforeEach
    void setUp() {
        listingId = nextId();
        missingListingId = nextId();
        member = TestDataFactory.member();
        TestDataFactory.assignIdIfMissing(member, nextId());
        bearerToken = "Bearer " + tokens.valid(member);
        when(userDetailsService.loadUserByUsername(anyString())).thenAnswer(invocation -> {
            String email = invocation.getArgument(0);
            if (member.getEmail().equals(email)) return member;
            throw new UsernameNotFoundException(email);
        });

        listing = new Listing(
                "Máy ảnh film Canon AE-1",
                TestDataFactory.category("Điện tử"),
                BigDecimal.valueOf(3_900_000),
                ListingCondition.USED,
                "Quận 3, TP. Hồ Chí Minh",
                PHONE,
                "https://example.invalid/camera.jpg",
                "Contact Owner",
                "CO",
                "Máy ảnh còn hoạt động tốt.",
                true,
                "Canon",
                member);
        TestDataFactory.assignIdIfMissing(listing, listingId);
        when(listingRepository.findById(listingId)).thenReturn(Optional.of(listing));
    }

    @Test
    @Tag("TC-CTC-003")
    @Tag("TC-CTC-006")
    void activeListingReturnsPhoneThroughSecurityControllerAndRealService() throws Exception {
        listing.changeStatus(ListingStatus.ACTIVE, null);

        MvcResult result = mockMvc.perform(get("/api/listings/{id}/phone", listingId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value(PHONE))
                .andReturn();

        String cacheControl = result.getResponse().getHeader(HttpHeaders.CACHE_CONTROL);
        System.out.println("GET /api/listings/{id}/phone Cache-Control=" + cacheControl);
        assertNotNull(cacheControl, "Phản hồi phải có Cache-Control để ghi nhận chính sách bộ nhớ đệm.");
        assertTrue(cacheControl.contains("no-store"), "Cache-Control thực tế: " + cacheControl);
    }

    @Test
    @Tag("TC-LST-002")
    @Tag("TC-LST-027")
    void activePublicDetailReturnsActualResponseAndIncrementsViews() throws Exception {
        listing.changeStatus(ListingStatus.ACTIVE, null);

        mockMvc.perform(get("/api/listings/{id}", listingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        assertEquals(1L, listing.getViews());
    }

    @ParameterizedTest
    @Tag("TC-LST-002")
    @Tag("TC-LST-027")
    @EnumSource(value = ListingStatus.class, names = {
            "PENDING", "HIDDEN", "SOLD", "REJECTED", "EXPIRED", "DELETED"
    })
    void nonActivePublicDetailReturnsActualHttp404WithoutIncrementingViews(ListingStatus listingStatus)
            throws Exception {
        listing.changeStatus(listingStatus, null);

        mockMvc.perform(get("/api/listings/{id}", listingId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(NOT_FOUND_MESSAGE));

        assertEquals(0L, listing.getViews());
    }

    @ParameterizedTest
    @EnumSource(value = ListingStatus.class, names = {
            "PENDING", "HIDDEN", "SOLD", "REJECTED", "EXPIRED", "DELETED"
    })
    @Tag("TC-CTC-004")
    void nonActiveListingReturnsActualNotFoundMessageWithoutPhone(ListingStatus listingStatus) throws Exception {
        listing.changeStatus(listingStatus, null);

        mockMvc.perform(get("/api/listings/{id}/phone", listingId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(NOT_FOUND_MESSAGE))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(PHONE))));
    }

    @Test
    @Tag("TC-CTC-004")
    void missingListingReturnsSameNotFoundCodeAndMessageAsNonActiveListing() throws Exception {
        listing.changeStatus(ListingStatus.PENDING, null);
        MvcResult nonActive = mockMvc.perform(get("/api/listings/{id}/phone", listingId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(NOT_FOUND_MESSAGE))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(PHONE))))
                .andReturn();

        when(listingRepository.findById(missingListingId)).thenReturn(Optional.empty());
        MvcResult missing = mockMvc.perform(get("/api/listings/{id}/phone", missingListingId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(NOT_FOUND_MESSAGE))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(PHONE))))
                .andReturn();

        assertEquals(nonActive.getResponse().getStatus(), missing.getResponse().getStatus());
        assertEquals(
                objectMapper.readTree(nonActive.getResponse().getContentAsString()).path("message").asText(),
                objectMapper.readTree(missing.getResponse().getContentAsString()).path("message").asText());
    }

    @ParameterizedTest
    @MethodSource("invalidListingIds")
    @Tag("TC-CTC-005")
    void invalidListingIdReturnsBadRequestInsteadOfServerError(String invalidId) throws Exception {
        mockMvc.perform(get("/api/listings/{id}/phone", invalidId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Mã tin đăng không hợp lệ."))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(PHONE))));
    }

    private static Stream<String> invalidListingIds() {
        return Stream.of("abc", "-1", "9223372036854775808");
    }

    private static long nextId() {
        return NEXT_ID.incrementAndGet();
    }
}
