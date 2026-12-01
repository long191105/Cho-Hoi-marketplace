package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

import com.example.demo.dto.ChatConversationResponse;
import com.example.demo.dto.ChatMessageResponse;
import com.example.demo.dto.ChatReviewResponse;
import com.example.demo.dto.ListingDraftRequest;
import com.example.demo.dto.ListingResponse;
import com.example.demo.dto.NotificationFeedResponse;
import com.example.demo.dto.UserNotificationResponse;
import com.example.demo.dto.UserProfileResponse;
import com.example.demo.model.Listing;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserRole;
import com.example.demo.support.AbstractSecuredMvcTest;
import com.example.demo.support.JwtTestTokens;
import com.example.demo.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

class ContactDataExposureHttpTest extends AbstractSecuredMvcTest {

    private static final AtomicLong NEXT_ID = new AtomicLong();
    private static final String CONTACT_PHONE = "0900000001";
    private static final String CONTACT_EMAIL = "contact-leak-check@example.test";
    private static final String PASSWORD_HASH = "private-password-hash-for-test";
    private static final Pattern SENSITIVE_FIELD_NAME = Pattern.compile(
            "(?i).*(phone|email|password|hash|token|secret|otp|credential|contact|mobile|zalo).*");

    private static final Map<String, String> RESPONSE_FIELD_ALLOWLIST = Map.of(
            "com.example.demo.dto.PhoneResponse#phone",
            "Chỉ là số được trả từ endpoint đã đăng nhập /api/listings/{id}/phone.",
            "com.example.demo.dto.AuthResponse#accessToken",
            "Token truy cập là dữ liệu bắt buộc trong phản hồi xác thực.",
            "com.example.demo.dto.AuthResponse#tokenType",
            "Nhãn giao thức Bearer, không chứa giá trị token bí mật.",
            "com.example.demo.dto.UserSummary#email",
            "Email nhận diện tài khoản trong phản hồi xác thực của chính người dùng.",
            "com.example.demo.dto.AdminUserResponse#email",
            "Email phục vụ quản trị tài khoản; endpoint chỉ dành cho ADMIN.",
            "com.example.demo.dto.ListingDraftRequest#phone",
            "Số điện thoại nằm trong bản nháp riêng của người dùng đã xác thực.",
            "com.example.demo.dto.ChatConversationResponse#sellerContactApproved",
            "Trạng thái đồng ý liên hệ, không chứa thông tin liên lạc cá nhân.");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RequestMappingHandlerMapping handlerMapping;

    @Autowired
    private JwtTestTokens tokens;

    private UserAccount seller;
    private UserAccount admin;
    private Listing listing;
    private ListingResponse listingResponse;
    private long userId;
    private long listingId;
    private long conversationId;
    private long messageId;
    private long notificationId;
    private long reviewId;
    private String memberToken;
    private String adminToken;

    @BeforeEach
    void setUpContactFixture() {
        userId = nextId();
        long adminId = nextId();
        listingId = nextId();
        conversationId = nextId();
        messageId = nextId();
        notificationId = nextId();
        reviewId = nextId();

        seller = new UserAccount("Contact Owner", CONTACT_EMAIL, PASSWORD_HASH, CONTACT_PHONE, UserRole.MEMBER);
        admin = new UserAccount("Admin Contact", "admin-contact@example.test", "admin-password-hash", null,
                UserRole.ADMIN);
        TestDataFactory.assignIdIfMissing(seller, userId);
        TestDataFactory.assignIdIfMissing(admin, adminId);
        memberToken = tokens.valid(seller);
        adminToken = tokens.valid(admin);
        when(userDetailsService.loadUserByUsername(anyString())).thenAnswer(invocation -> {
            String email = invocation.getArgument(0);
            if (seller.getEmail().equals(email)) return seller;
            if (admin.getEmail().equals(email)) return admin;
            throw new UsernameNotFoundException(email);
        });

        listing = TestDataFactory.listing(seller);
        TestDataFactory.assignIdIfMissing(listing, listingId);
        ReflectionTestUtils.setField(listing, "contactPhone", CONTACT_PHONE);
        ReflectionTestUtils.setField(listing, "createdAt", Instant.now());
        listingResponse = ListingResponse.from(listing);
    }

    @Test
    @Tag("TC-CTC-008")
    void everySensitiveResponseDtoFieldHasAnExplicitAllowlistReason() throws Exception {
        Set<Class<?>> returnedTypes = controllerResponseTypes(handlerMapping);
        assertTrue(returnedTypes.contains(ListingDraftRequest.class),
                "Handler mapping phải nhận diện ListingDraftRequest là kiểu trả về GET /api/listings/draft.");

        Set<String> responsePackages = new TreeSet<>();
        returnedTypes.stream().map(Class::getPackageName).forEach(responsePackages::add);

        java.util.ArrayList<String> violations = new java.util.ArrayList<>();
        int responseDtoCount = 0;

        // Quét mọi lớp trong package có kiểu payload controller trả về; class file dạng $ cũng gồm kiểu lồng.
        // Theo quy ước, tên kết thúc bằng Request là request trừ khi handler thật sự trả kiểu đó.
        for (String packageName : responsePackages) {
            String packagePath = packageName.replace('.', '/');
            Resource[] resources = new PathMatchingResourcePatternResolver()
                    .getResources("classpath*:" + packagePath + "/*.class");
            for (Resource resource : resources) {
                String filename = resource.getFilename();
                if (filename == null || !filename.endsWith(".class")
                        || filename.equals("package-info.class") || filename.equals("module-info.class")) {
                    continue;
                }
                String typeName = filename.substring(0, filename.length() - ".class".length());
                Class<?> dtoClass = Class.forName(packageName + "." + typeName, false,
                        Thread.currentThread().getContextClassLoader());
                if (!isApplicationClass(dtoClass)) continue;
                if (dtoClass.getSimpleName().endsWith("Request") && !returnedTypes.contains(dtoClass)) continue;

                responseDtoCount++;
                for (java.lang.reflect.Field field : dtoClass.getDeclaredFields()) {
                    if (!SENSITIVE_FIELD_NAME.matcher(field.getName()).matches()) continue;
                    String fieldKey = dtoClass.getName() + "#" + field.getName();
                    String reason = RESPONSE_FIELD_ALLOWLIST.get(fieldKey);
                    if (reason == null || reason.isBlank()) violations.add(fieldKey.replace('$', '.')
                            .replace("#", "."));
                }
            }
        }

        assertTrue(responseDtoCount > 0, "Phải quét được kiểu phản hồi trong package của payload controller.");
        assertTrue(violations.isEmpty(),
                () -> "DTO có trường nhạy cảm chưa được allowlist tường minh: " + String.join(", ", violations));
    }

    @Test
    void draftResponseMayReturnTheCurrentOwnersContactPhone() throws Exception {
        ListingDraftRequest draft = new ListingDraftRequest(
                null, null, null, null, null, null, null, null, null, null,
                CONTACT_PHONE, null, false, false, List.of(), null, 1);
        when(listingDraftService.getCurrentDraft()).thenReturn(draft);

        mockMvc.perform(get("/api/listings/draft")
                        .header(HttpHeaders.AUTHORIZATION, bearer(memberToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value(CONTACT_PHONE));
    }

    @Test
    @Tag("TC-CTC-007")
    void listingSearchJsonDoesNotContainSellerPhoneEmailOrPasswordHash() throws Exception {
        when(listingService.search(isNull(), isNull(), isNull(), isNull(), isNull(), isNull(),
                eq("newest"), eq(0), eq(20)))
                .thenReturn(new PageImpl<>(List.of(listingResponse), PageRequest.of(0, 20), 1));

        MvcResult result = mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andReturn();

        assertNoContactValues(result);
    }

    @Test
    @Tag("TC-CTC-007")
    void favoritesJsonDoesNotContainSellerPhoneEmailOrPasswordHash() throws Exception {
        when(favoriteService.list()).thenReturn(List.of(listingResponse));

        MvcResult result = mockMvc.perform(get("/api/favorites")
                        .header(HttpHeaders.AUTHORIZATION, bearer(memberToken)))
                .andExpect(status().isOk())
                .andReturn();

        assertNoContactValues(result);
    }

    @Test
    @Tag("TC-CTC-007")
    void publicProfileJsonDoesNotContainPhoneEmailOrPasswordHash() throws Exception {
        when(userProfileService.getProfile(eq(userId), isNull()))
                .thenReturn(new UserProfileResponse(userId, seller.getFullName(), null, 0, false, false));

        MvcResult result = mockMvc.perform(get("/api/users/{id}/profile", userId))
                .andExpect(status().isOk())
                .andReturn();

        assertNoContactValues(result);
    }

    @Test
    @Tag("TC-CTC-007")
    void chatConversationsJsonDoesNotContainSellerPhoneEmailOrPasswordHash() throws Exception {
        when(chatService.listConversations()).thenReturn(List.of(new ChatConversationResponse(
                Long.toString(conversationId), Long.toString(listingId), listing.getTitle(), listing.getImageUrl(),
                listing.getPrice(), false, Long.toString(userId), seller.getFullName(), "CO", "Tin nhắn mới",
                Instant.now(), 0, true, false, false, false)));

        MvcResult result = mockMvc.perform(get("/api/chat/conversations")
                        .header(HttpHeaders.AUTHORIZATION, bearer(memberToken)))
                .andExpect(status().isOk())
                .andReturn();

        assertNoContactValues(result);
    }

    @Test
    @Tag("TC-CTC-007")
    void chatMessagesJsonDoesNotContainSellerPhoneEmailOrPasswordHash() throws Exception {
        when(chatService.getMessages(conversationId)).thenReturn(List.of(new ChatMessageResponse(
                Long.toString(messageId), Long.toString(conversationId), Long.toString(userId), seller.getFullName(),
                "Nội dung tin nhắn mẫu", "TEXT", null, null, null, null, null, null, null, false, Instant.now())));

        MvcResult result = mockMvc.perform(get("/api/chat/conversations/{id}/messages", conversationId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(memberToken)))
                .andExpect(status().isOk())
                .andReturn();

        assertNoContactValues(result);
    }

    @Test
    @Tag("TC-CTC-007")
    void notificationsJsonDoesNotContainPhoneEmailOrPasswordHash() throws Exception {
        when(userNotificationService.listForCurrentUser()).thenReturn(new NotificationFeedResponse(
                List.of(new UserNotificationResponse(notificationId, "NEW_MESSAGE", "Tin nhắn mới", "Có tin nhắn mới",
                        Long.toString(conversationId), Instant.now(), false)), 1));

        MvcResult result = mockMvc.perform(get("/api/notifications")
                        .header(HttpHeaders.AUTHORIZATION, bearer(memberToken)))
                .andExpect(status().isOk())
                .andReturn();

        assertNoContactValues(result);
    }

    @Test
    @Tag("TC-CTC-007")
    void publicUserReviewsJsonDoesNotContainPhoneEmailOrPasswordHash() throws Exception {
        when(chatService.getPublishedReviewsForUser(userId)).thenReturn(List.of(new ChatReviewResponse(
                Long.toString(reviewId), Long.toString(userId), seller.getFullName(), listing.getTitle(), 5,
                "Giao dịch thuận lợi", List.of("Đúng mô tả"), List.of(), Instant.now())));

        MvcResult result = mockMvc.perform(get("/api/chat/reviews/users/{id}", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(memberToken)))
                .andExpect(status().isOk())
                .andReturn();

        assertNoContactValues(result);
    }

    @Test
    @Tag("TC-CTC-007")
    void createListingResponseDoesNotReturnSubmittedPhoneSellerEmailOrPasswordHash() throws Exception {
        when(listingService.create(any(com.example.demo.dto.CreateListingRequest.class))).thenReturn(listingResponse);
        String requestBody = """
                {
                  "title": "A test listing title",
                  "category": "Electronics",
                  "price": 100,
                  "condition": "USED",
                  "location": "Hanoi",
                  "contactPhone": "0900000001",
                  "image": "https://example.invalid/image.png",
                  "images": ["https://example.invalid/image.png"],
                  "description": "A sufficiently detailed private listing description.",
                  "negotiable": true,
                  "giveaway": false,
                  "specs": []
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/listings")
                        .header(HttpHeaders.AUTHORIZATION, bearer(memberToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn();

        assertNoContactValues(result);
    }

    @Test
    @Tag("TC-CTC-007")
    void myListingsJsonCurrentlyContainsNoPhoneOrEmail() throws Exception {
        when(listingService.getMyListings(isNull(), eq(0), eq(20)))
                .thenReturn(new PageImpl<>(List.of(listingResponse), PageRequest.of(0, 20), 1));

        MvcResult result = mockMvc.perform(get("/api/listings/mine")
                        .header(HttpHeaders.AUTHORIZATION, bearer(memberToken)))
                .andExpect(status().isOk())
                .andReturn();

        assertNoContactValues(result);
    }

    @Test
    @Tag("TC-CTC-007")
    void adminListingsJsonCurrentlyContainsNoPhoneOrEmail() throws Exception {
        when(listingService.adminSearch(eq("PENDING"), eq(0), eq(20)))
                .thenReturn(new PageImpl<>(List.of(listingResponse), PageRequest.of(0, 20), 1));

        MvcResult result = mockMvc.perform(get("/api/admin/listings")
                        .param("size", "20")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andReturn();

        assertNoContactValues(result);
    }

    @Test
    @Tag("TC-CTC-009")
    void adminUsersJsonCurrentlyIncludesEmailButNotPhoneOrPasswordHash() throws Exception {
        when(userAccountRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(seller)));
        when(listingService.countListingsBySeller(userId)).thenReturn(1L);

        MvcResult result = mockMvc.perform(get("/api/admin/users")
                        .param("size", "20")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        assertTrue(body.contains(CONTACT_EMAIL), "Email quản trị đang được trả về để nhận diện tài khoản.");
        assertFalse(body.contains(CONTACT_PHONE), "Danh sách quản trị không được trả số điện thoại.");
        assertFalse(body.contains(PASSWORD_HASH), "Danh sách quản trị không được trả password hash.");
    }

    private static void assertNoContactValues(MvcResult result) throws Exception {
        String body = result.getResponse().getContentAsString();
        assertFalse(body.contains(CONTACT_PHONE), "JSON không được chứa số điện thoại mẫu.");
        assertFalse(body.contains(CONTACT_EMAIL), "JSON không được chứa email mẫu.");
        assertFalse(body.contains(PASSWORD_HASH), "JSON không được chứa password hash mẫu.");
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private static Set<Class<?>> controllerResponseTypes(RequestMappingHandlerMapping mapping) {
        Set<Class<?>> responseTypes = new HashSet<>();
        for (HandlerMethod handler : mapping.getHandlerMethods().values()) {
            ResolvableType returnType = ResolvableType.forMethodReturnType(
                    handler.getMethod(), handler.getBeanType());
            collectResponseTypes(returnType, responseTypes);
        }
        return responseTypes;
    }

    private static void collectResponseTypes(ResolvableType type, Set<Class<?>> responseTypes) {
        Class<?> rawType = type.resolve();
        if (rawType == null || rawType == void.class) return;
        if (HttpEntity.class.isAssignableFrom(rawType)
                || Iterable.class.isAssignableFrom(rawType)
                || Map.class.isAssignableFrom(rawType)
                || java.util.Optional.class.isAssignableFrom(rawType)) {
            Arrays.stream(type.getGenerics()).forEach(generic -> collectResponseTypes(generic, responseTypes));
            return;
        }
        if (rawType.isArray()) {
            collectResponseTypes(ResolvableType.forClass(rawType.getComponentType()), responseTypes);
            return;
        }
        if (rawType.getName().startsWith("com.example.demo.")) responseTypes.add(rawType);
    }

    private static boolean isApplicationClass(Class<?> candidate) {
        return ListingController.class.getProtectionDomain().getCodeSource().getLocation()
                .equals(candidate.getProtectionDomain().getCodeSource().getLocation());
    }

    private static long nextId() {
        return NEXT_ID.incrementAndGet();
    }
}
