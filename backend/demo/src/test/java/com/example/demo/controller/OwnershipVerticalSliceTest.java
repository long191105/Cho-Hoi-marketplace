package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import com.example.demo.model.ChatConversation;
import com.example.demo.model.ChatMessage;
import com.example.demo.model.Listing;
import com.example.demo.model.ListingStatus;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserNotification;
import com.example.demo.model.UserNotificationType;
import com.example.demo.model.UserRole;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ChatConversationRepository;
import com.example.demo.repository.ChatMessageRepository;
import com.example.demo.repository.ChatReviewRepository;
import com.example.demo.repository.ChatSaleRepository;
import com.example.demo.repository.ListingDraftRepository;
import com.example.demo.repository.ListingReportRepository;
import com.example.demo.repository.ListingRepository;
import com.example.demo.repository.UserAccountRepository;
import com.example.demo.repository.UserFollowRepository;
import com.example.demo.repository.UserNotificationRepository;
import com.example.demo.security.JwtAuthenticationFilter;
import com.example.demo.security.JwtService;
import com.example.demo.security.MarketplaceUserDetailsService;
import com.example.demo.security.SecurityConfig;
import com.example.demo.service.CallIceServerService;
import com.example.demo.service.ChatService;
import com.example.demo.service.CurrentUserService;
import com.example.demo.service.ListingDraftService;
import com.example.demo.service.ListingService;
import com.example.demo.service.UserNotificationService;
import com.example.demo.service.UserProfileService;
import com.example.demo.support.JwtTestTokens;
import com.example.demo.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {
        ListingController.class,
        ChatController.class,
        NotificationController.class,
        UserProfileController.class
})
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtService.class,
        ApiExceptionHandler.class,
        JwtTestTokens.class,
        CurrentUserService.class,
        ListingService.class,
        ListingDraftService.class,
        ChatService.class,
        UserNotificationService.class,
        UserProfileService.class
})
@ActiveProfiles("test")
class OwnershipVerticalSliceTest {
    private static final long LISTING_ID = 501L;
    private static final long CONVERSATION_ID = 701L;
    private static final long NOTIFICATION_ID = 801L;
    private static final String PRIVATE_MESSAGE = "A-only-private-message";
    private static final String PRIVATE_NOTIFICATION = "A-only-private-notification";

    @Autowired MockMvc mockMvc;
    @Autowired JwtTestTokens jwtTestTokens;

    @MockitoBean MarketplaceUserDetailsService userDetailsService;
    @MockitoBean CallIceServerService callIceServerService;
    @MockitoBean ListingRepository listingRepository;
    @MockitoBean CategoryRepository categoryRepository;
    @MockitoBean ChatConversationRepository conversationRepository;
    @MockitoBean ChatMessageRepository messageRepository;
    @MockitoBean ChatReviewRepository reviewRepository;
    @MockitoBean ChatSaleRepository saleRepository;
    @MockitoBean ListingReportRepository listingReportRepository;
    @MockitoBean UserNotificationRepository notificationRepository;
    @MockitoBean ListingDraftRepository listingDraftRepository;
    @MockitoBean UserAccountRepository userAccountRepository;
    @MockitoBean UserFollowRepository userFollowRepository;

    private UserAccount userA;
    private UserAccount userB;
    private String tokenA;
    private String tokenB;
    private Listing listingA;
    private ChatConversation conversationA;

    @BeforeEach
    void setUpUsersAndListing() {
        userA = user(101L, "Owner A", "owner-a@example.test");
        userB = user(102L, "Caller B", "caller-b@example.test");
        tokenA = jwtTestTokens.valid(userA);
        tokenB = jwtTestTokens.valid(userB);
        when(userDetailsService.loadUserByUsername(userA.getEmail())).thenReturn(userA);
        when(userDetailsService.loadUserByUsername(userB.getEmail())).thenReturn(userB);

        listingA = TestDataFactory.listing(userA);
        ReflectionTestUtils.setField(listingA, "id", LISTING_ID);
    }

    @Test
    @Tag("TC-IDOR-001")
    void statusChangeRejectsOtherOwnerAndAllowsOwner() throws Exception {
        lenient().when(listingRepository.findById(LISTING_ID)).thenReturn(Optional.of(listingA));
        when(listingRepository.findByIdAndSellerId(LISTING_ID, userA.getId())).thenReturn(Optional.of(listingA));

        mockMvc.perform(patch("/api/listings/{id}/status", LISTING_ID)
                        .header("Authorization", bearer(tokenB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"HIDDEN\"}"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(listingA.getTitle()))));

        assertEquals(ListingStatus.ACTIVE, listingA.getStatus());
        verify(listingRepository, never()).save(any(Listing.class));
        verify(listingRepository, never()).delete(any(Listing.class));

        mockMvc.perform(patch("/api/listings/{id}/status", LISTING_ID)
                        .header("Authorization", bearer(tokenA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"HIDDEN\"}"))
                .andExpect(status().isOk());
        assertEquals(ListingStatus.HIDDEN, listingA.getStatus());
    }

    @Test
    @Tag("TC-IDOR-002")
    void deleteRejectsOtherOwnerAndAllowsOwner() throws Exception {
        listingA.changeStatus(ListingStatus.HIDDEN, null);
        lenient().when(listingRepository.findById(LISTING_ID)).thenReturn(Optional.of(listingA));
        when(listingRepository.findByIdAndSellerId(LISTING_ID, userA.getId())).thenReturn(Optional.of(listingA));

        mockMvc.perform(delete("/api/listings/{id}", LISTING_ID)
                        .header("Authorization", bearer(tokenB)))
                .andExpect(status().isNotFound());

        assertFalse(listingA.isSellerRemoved());
        verify(listingRepository, never()).save(any(Listing.class));
        verify(listingRepository, never()).delete(any(Listing.class));

        mockMvc.perform(delete("/api/listings/{id}", LISTING_ID)
                        .header("Authorization", bearer(tokenA)))
                .andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertTrue(listingA.isSellerRemoved());
    }

    @Test
    @Tag("TC-IDOR-005")
    void messagesHideNonParticipantConversationAndAllowParticipant() throws Exception {
        UserAccount buyer = user(103L, "Buyer C", "buyer-c@example.test");
        conversationA = new ChatConversation(listingA, buyer, userA);
        ReflectionTestUtils.setField(conversationA, "id", CONVERSATION_ID);
        ChatMessage privateMessage = new ChatMessage(conversationA, userA, PRIVATE_MESSAGE);
        ReflectionTestUtils.setField(privateMessage, "id", 901L);
        when(conversationRepository.findById(CONVERSATION_ID)).thenReturn(Optional.of(conversationA));
        when(messageRepository.findByConversationIdOrderBySentAtAsc(CONVERSATION_ID)).thenReturn(List.of(privateMessage));

        mockMvc.perform(get("/api/chat/conversations/{id}/messages", CONVERSATION_ID)
                        .header("Authorization", bearer(tokenB)))
                .andExpect(status().isNotFound())
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(PRIVATE_MESSAGE))));
        verify(messageRepository, never()).findByConversationIdOrderBySentAtAsc(CONVERSATION_ID);

        mockMvc.perform(get("/api/chat/conversations/{id}/messages", CONVERSATION_ID)
                        .header("Authorization", bearer(tokenA)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(PRIVATE_MESSAGE)));
    }

    @Test
    @Tag("TC-IDOR-007")
    void buyerCannotConfirmSaleButSellerCan() throws Exception {
        UserAccount buyer = userB;
        conversationA = new ChatConversation(listingA, buyer, userA);
        ReflectionTestUtils.setField(conversationA, "id", CONVERSATION_ID);
        when(conversationRepository.findById(CONVERSATION_ID)).thenReturn(Optional.of(conversationA));
        when(listingRepository.findByIdForUpdate(LISTING_ID)).thenReturn(Optional.of(listingA));
        when(saleRepository.existsByConversationIdAndListingId(CONVERSATION_ID, LISTING_ID)).thenReturn(false, true);
        when(messageRepository.findFirstByConversationIdOrderBySentAtDesc(CONVERSATION_ID)).thenReturn(Optional.empty());
        when(messageRepository.countUnreadByConversationAndUser(CONVERSATION_ID, userA.getId())).thenReturn(0L);

        mockMvc.perform(post("/api/chat/conversations/{id}/sold", CONVERSATION_ID)
                        .header("Authorization", bearer(tokenB)))
                .andExpect(status().isForbidden());
        assertEquals(ListingStatus.ACTIVE, listingA.getStatus());
        verify(listingRepository, never()).findByIdForUpdate(LISTING_ID);
        verify(saleRepository, never()).save(any(com.example.demo.model.ChatSale.class));

        mockMvc.perform(post("/api/chat/conversations/{id}/sold", CONVERSATION_ID)
                        .header("Authorization", bearer(tokenA)))
                .andExpect(status().isOk());
        assertEquals(ListingStatus.SOLD, listingA.getStatus());
        verify(saleRepository).save(any(com.example.demo.model.ChatSale.class));
    }

    @Test
    @Tag("TC-IDOR-010")
    void notificationReadRejectsOtherRecipientAndAllowsOwner() throws Exception {
        UserNotification notificationA = new UserNotification(
                userA, UserNotificationType.NEW_MESSAGE, "Private title", PRIVATE_NOTIFICATION, "701");
        ReflectionTestUtils.setField(notificationA, "id", NOTIFICATION_ID);
        lenient().when(notificationRepository.findById(NOTIFICATION_ID)).thenReturn(Optional.of(notificationA));
        when(notificationRepository.findByIdAndRecipientId(NOTIFICATION_ID, userA.getId()))
                .thenReturn(Optional.of(notificationA));

        mockMvc.perform(patch("/api/notifications/{id}/read", NOTIFICATION_ID)
                        .header("Authorization", bearer(tokenB)))
                .andExpect(status().isNotFound())
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(PRIVATE_NOTIFICATION))));
        assertEquals(null, notificationA.getReadAt());

        mockMvc.perform(patch("/api/notifications/{id}/read", NOTIFICATION_ID)
                        .header("Authorization", bearer(tokenA)))
                .andExpect(status().isNoContent());
        assertNotNull(notificationA.getReadAt());
    }

    @Test
    @Tag("TC-IDOR-011")
    void avatarRejectsOwnerMismatchAndAllowsAuthenticatedUser() throws Exception {
        when(userAccountRepository.findById(userB.getId())).thenReturn(Optional.of(userB));
        when(userFollowRepository.countByFollowedId(userB.getId())).thenReturn(0L);

        mockMvc.perform(put("/api/users/{id}/avatar", userA.getId())
                        .header("Authorization", bearer(tokenB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"avatarUrl\":\"https://example.com/b-avatar.png\"}"))
                .andExpect(status().isForbidden());
        verify(userAccountRepository, never()).save(any(UserAccount.class));

        mockMvc.perform(put("/api/users/{id}/avatar", userB.getId())
                        .header("Authorization", bearer(tokenB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"avatarUrl\":\"https://example.com/b-avatar.png\"}"))
                .andExpect(status().isOk());
        assertEquals("https://example.com/b-avatar.png", userB.getAvatarUrl());
        verify(userAccountRepository).save(userB);
    }

    private static UserAccount user(long id, String name, String email) {
        UserAccount user = new UserAccount(name, email, "test-hash", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }
}
