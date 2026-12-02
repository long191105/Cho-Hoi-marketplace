package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import com.example.demo.model.ChatConversation;
import com.example.demo.model.ChatMessage;
import com.example.demo.model.ChatMessageType;
import com.example.demo.model.ChatSale;
import com.example.demo.support.TestDataFactory;
import com.example.demo.model.ChatReview;
import com.example.demo.model.Listing;
import com.example.demo.model.ListingCondition;
import com.example.demo.model.ListingStatus;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserRole;
import com.example.demo.repository.ChatConversationRepository;
import com.example.demo.repository.ChatMessageRepository;
import com.example.demo.repository.ChatReviewRepository;
import com.example.demo.repository.ChatSaleRepository;
import com.example.demo.repository.ListingRepository;
import com.example.demo.repository.UserAccountRepository;
import com.example.demo.dto.ChatReviewRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatConversationRepository conversationRepository;

    @Mock
    private ChatMessageRepository messageRepository;

    @Mock
    private ChatReviewRepository reviewRepository;

    @Mock
    private ChatSaleRepository saleRepository;

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private UserNotificationService notificationService;

    private ChatService chatService;
    private UserAccount buyer;
    private UserAccount seller;
    private Listing listing;
    private ChatConversation conversation;

    @BeforeEach
    void setUp() {
        chatService = new ChatService(
                conversationRepository,
                messageRepository,
                reviewRepository,
                saleRepository,
                listingRepository,
                userAccountRepository,
                currentUserService,
                notificationService);
        buyer = user(11L, "Nguyen Long");
        seller = user(12L, "Tran Mai");
        listing = new Listing(
                "Máy ảnh cần trao đổi",
                TestDataFactory.category("Điện tử"),
                BigDecimal.valueOf(1200),
                ListingCondition.USED,
                "TP. Hồ Chí Minh",
                null,
                "https://example.com/image.jpg",
                "Tran Mai",
                "TM",
                "Mô tả sản phẩm cần trao đổi.",
                false,
                "",
                seller);
        listing.changeStatus(ListingStatus.ACTIVE, null);
        ReflectionTestUtils.setField(listing, "id", 22L);
        conversation = new ChatConversation(listing, buyer, seller);
        ReflectionTestUtils.setField(conversation, "id", 31L);
    }

    @Test
    void opensConversationForBuyerAndListing() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(listingRepository.findById(22L)).thenReturn(Optional.of(listing));
        when(conversationRepository.findByBuyerIdAndListingId(11L, 22L)).thenReturn(Optional.empty());
        when(conversationRepository.save(any(ChatConversation.class))).thenAnswer(invocation -> {
            ChatConversation saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 31L);
            return saved;
        });
        when(messageRepository.findFirstByConversationIdOrderBySentAtDesc(31L)).thenReturn(Optional.empty());
        when(messageRepository.countUnreadByConversationAndUser(31L, 11L)).thenReturn(0L);

        var response = chatService.openForListing(22L);

        assertEquals("31", response.id());
        assertEquals("22", response.listingId());
        assertEquals("12", response.participantId());
        assertEquals("Tran Mai", response.participantName());
        verify(conversationRepository).save(any(ChatConversation.class));
    }

    @Test
    @Tag("TC-IDOR-008")
    void userCannotOpenConversationWithTheirOwnListingAndStartSelfReview() {
        when(currentUserService.requireUser()).thenReturn(seller);
        when(listingRepository.findById(22L)).thenReturn(Optional.of(listing));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> chatService.openForListing(22L));

        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(conversationRepository, never()).save(any(ChatConversation.class));
        verify(reviewRepository, never()).save(any(ChatReview.class));
    }

    @Test
    void listsChatPeersAndTheirLastActiveTimes() {
        Instant lastActiveAt = Instant.parse("2026-11-23T06:00:00Z");
        seller.setLastActiveAt(lastActiveAt);
        when(conversationRepository.findByBuyerIdOrSellerIdOrderByUpdatedAtDesc(11L, 11L))
                .thenReturn(List.of(conversation));
        when(userAccountRepository.findAllById(Set.of(12L))).thenReturn(List.of(seller));

        assertEquals(Set.of(12L), chatService.getConversationPeerIds(11L));
        assertEquals(lastActiveAt, chatService.getLastActiveAt(Set.of(12L)).get(12L));
    }

    @Test
    void updatesUserLastActiveTime() {
        Instant lastActiveAt = Instant.parse("2026-11-23T06:00:00Z");
        when(userAccountRepository.findById(12L)).thenReturn(Optional.of(seller));

        chatService.updateLastActiveAt(12L, lastActiveAt);

        assertEquals(lastActiveAt, seller.getLastActiveAt());
    }

    @Test
    void opensASeparateConversationForAnotherListingBetweenTheSameUsers() {
        Listing secondListing = new Listing(
                "Tai nghe",
                TestDataFactory.category("Điện tử"),
                BigDecimal.valueOf(500),
                ListingCondition.USED,
                "TP. Hồ Chí Minh",
                null,
                "https://example.com/headphones.jpg",
                "Tran Mai",
                "TM",
                "Mô tả tai nghe.",
                false,
                "",
                seller);
        secondListing.changeStatus(ListingStatus.ACTIVE, null);
        ReflectionTestUtils.setField(secondListing, "id", 23L);
        ChatConversation secondConversation = new ChatConversation(secondListing, buyer, seller);
        ReflectionTestUtils.setField(secondConversation, "id", 32L);
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(listingRepository.findById(23L)).thenReturn(Optional.of(secondListing));
        when(conversationRepository.findByBuyerIdAndListingId(11L, 23L)).thenReturn(Optional.empty());
        when(conversationRepository.save(any(ChatConversation.class))).thenReturn(secondConversation);
        when(messageRepository.findFirstByConversationIdOrderBySentAtDesc(32L)).thenReturn(Optional.empty());
        when(messageRepository.countUnreadByConversationAndUser(32L, 11L)).thenReturn(0L);

        var response = chatService.openForListing(23L);

        assertEquals("32", response.id());
        assertEquals("23", response.listingId());
        assertEquals(listing, conversation.getListing());
        verify(conversationRepository).save(any(ChatConversation.class));

        when(conversationRepository.findByIdForUpdate(32L)).thenReturn(Optional.of(secondConversation));
        when(messageRepository.countByConversationIdAndListingIdAndSenderIdAndMessageTypeIn(
                32L, 23L, buyer.getId(), Set.of(
                        ChatMessageType.TEXT,
                        ChatMessageType.LOCATION,
                        ChatMessageType.IMAGE,
                        ChatMessageType.VIDEO))).thenReturn(0L);
        when(messageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 46L);
            return saved;
        });

        var message = chatService.sendMessage(32L, "Trao đổi về tai nghe");

        assertEquals("46", message.id());
        verify(messageRepository).countByConversationIdAndListingIdAndSenderIdAndMessageTypeIn(
                32L, 23L, buyer.getId(), Set.of(
                        ChatMessageType.TEXT,
                        ChatMessageType.LOCATION,
                        ChatMessageType.IMAGE,
                        ChatMessageType.VIDEO));
        verify(messageRepository, never()).countByConversationIdAndListingIdAndSenderIdAndMessageTypeIn(
                31L, 23L, buyer.getId(), Set.of(
                        ChatMessageType.TEXT,
                        ChatMessageType.LOCATION,
                        ChatMessageType.IMAGE,
                        ChatMessageType.VIDEO));
    }

    @Test
    void inboxDefaultsToTheProductOfTheLastSentMessage() {
        Listing openedProduct = new Listing(
                "Tai nghe",
                TestDataFactory.category("Điện tử"),
                BigDecimal.valueOf(500),
                ListingCondition.USED,
                "TP. Hồ Chí Minh",
                null,
                "https://example.com/headphones.jpg",
                "Tran Mai",
                "TM",
                "Mô tả tai nghe.",
                false,
                "",
                seller);
        openedProduct.changeStatus(ListingStatus.ACTIVE, null);
        ReflectionTestUtils.setField(openedProduct, "id", 23L);
        ChatConversation inboxConversation = new ChatConversation(openedProduct, buyer, seller);
        ReflectionTestUtils.setField(inboxConversation, "id", 31L);
        ChatMessage latestMessage = new ChatMessage(inboxConversation, seller, "Tin nhắn về máy ảnh");
        ReflectionTestUtils.setField(latestMessage, "listing", listing);
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findByBuyerIdOrSellerIdOrderByUpdatedAtDesc(11L, 11L))
                .thenReturn(List.of(inboxConversation));
        when(messageRepository.findFirstByConversationIdOrderBySentAtDesc(31L))
                .thenReturn(Optional.of(latestMessage));
        when(messageRepository.countUnreadByConversationAndUser(31L, 11L)).thenReturn(0L);

        var response = chatService.listConversations().get(0);

        assertEquals("22", response.listingId());
        assertEquals("Máy ảnh cần trao đổi", response.listingTitle());
    }

    @Test
    void persistsMessagesFromConversationParticipants() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findByIdForUpdate(31L)).thenReturn(Optional.of(conversation));
        when(messageRepository.countByConversationIdAndListingIdAndSenderIdAndMessageTypeIn(
                31L, 22L, buyer.getId(), Set.of(
                        ChatMessageType.TEXT,
                        ChatMessageType.LOCATION,
                        ChatMessageType.IMAGE,
                        ChatMessageType.VIDEO))).thenReturn(2L);
        when(messageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 45L);
            return saved;
        });

        var response = chatService.sendMessage(31L, "  Chào bạn!  ");

        assertEquals("45", response.id());
        assertEquals("Chào bạn!", response.content());
        assertEquals("11", response.senderId());
        assertEquals("22", response.productId());
        verify(conversationRepository).save(conversation);
        verify(notificationService).notifyNewMessage(seller, conversation, buyer, "Chào bạn!");
        verify(messageRepository).countByConversationIdAndListingIdAndSenderIdAndMessageTypeIn(
                31L, 22L, buyer.getId(), Set.of(
                        ChatMessageType.TEXT,
                        ChatMessageType.LOCATION,
                        ChatMessageType.IMAGE,
                        ChatMessageType.VIDEO));
    }

    @Test
    void buyerCannotSendMoreThanThreeMessagesBeforeSellerApproval() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findByIdForUpdate(31L)).thenReturn(Optional.of(conversation));
        when(messageRepository.countByConversationIdAndListingIdAndSenderIdAndMessageTypeIn(
                31L, 22L, buyer.getId(), Set.of(
                        ChatMessageType.TEXT,
                        ChatMessageType.LOCATION,
                        ChatMessageType.IMAGE,
                        ChatMessageType.VIDEO))).thenReturn(3L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.sendMessage(31L, "Tin nhắn thứ tư"));

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, exception.getStatusCode());
        verify(messageRepository, never()).save(any(ChatMessage.class));
    }

    @ParameterizedTest
    @EnumSource(value = ChatMessageType.class, names = { "LOCATION", "IMAGE", "VIDEO" })
    void buyerCannotSendLocationOrMediaAfterThreePreApprovalMessages(ChatMessageType messageType) {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findByIdForUpdate(31L)).thenReturn(Optional.of(conversation));
        when(messageRepository.countByConversationIdAndListingIdAndSenderIdAndMessageTypeIn(
                31L, 22L, buyer.getId(), Set.of(
                        ChatMessageType.TEXT,
                        ChatMessageType.LOCATION,
                        ChatMessageType.IMAGE,
                        ChatMessageType.VIDEO))).thenReturn(3L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> {
                    if (messageType == ChatMessageType.LOCATION) {
                        chatService.sendLocationMessage(
                                31L, "Vị trí", null, null, "https://www.google.com/maps");
                    } else {
                        chatService.sendMediaMessage(
                                31L, "", "https://res.cloudinary.com/demo/image/upload/photo.jpg", messageType);
                    }
                });

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, exception.getStatusCode());
        verify(messageRepository, never()).save(any(ChatMessage.class));
    }

    @ParameterizedTest
    @EnumSource(value = ChatMessageType.class, names = { "IMAGE", "VIDEO" })
    void persistsImageAndVideoMessages(ChatMessageType messageType) {
        String mediaUrl = "https://res.cloudinary.com/demo/" + messageType.name().toLowerCase() + "/upload/media";
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findByIdForUpdate(31L)).thenReturn(Optional.of(conversation));
        when(messageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 50L);
            return saved;
        });

        var response = chatService.sendMediaMessage(31L, "", mediaUrl, messageType);

        assertEquals(messageType.name(), response.messageType());
        assertEquals(mediaUrl, response.mapUrl());
        assertEquals(messageType == ChatMessageType.IMAGE ? "Đã gửi ảnh" : "Đã gửi video", response.content());
    }

    @Test
    void sellerCanApproveContactAndBuyerMayContinueMessaging() {
        when(currentUserService.requireUser()).thenReturn(seller);
        when(conversationRepository.findByIdForUpdate(31L)).thenReturn(Optional.of(conversation));
        when(conversationRepository.save(conversation)).thenReturn(conversation);
        when(messageRepository.findFirstByConversationIdOrderBySentAtDesc(31L)).thenReturn(Optional.empty());
        when(messageRepository.countUnreadByConversationAndUser(31L, seller.getId())).thenReturn(0L);

        var response = chatService.approveSellerContact(31L);

        assertTrue(conversation.isSellerContactApproved());
        assertTrue(response.sellerContactApproved());
    }

    @Test
    void onlySellerCanApproveContact() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findByIdForUpdate(31L)).thenReturn(Optional.of(conversation));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.approveSellerContact(31L));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        assertFalse(conversation.isSellerContactApproved());
    }

    @Test
    void callsRequireSellerContactApproval() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.requireSellerContactApproval(31L));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        conversation.approveSellerContact();
        chatService.requireSellerContactApproval(31L);
    }

    @Test
    void approvedBuyerCanSendMessagesAfterTheInitialLimit() {
        conversation.approveSellerContact();
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findByIdForUpdate(31L)).thenReturn(Optional.of(conversation));
        when(messageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 49L);
            return saved;
        });

        var response = chatService.sendMessage(31L, "Tiếp tục trao đổi");

        assertEquals("49", response.id());
    }

    @Test
    void recordsBusyCallAsAMissedCallMessage() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));
        when(messageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 48L);
            return saved;
        });

        var response = chatService.recordMissedCall(31L, "video");

        assertEquals("48", response.id());
        assertEquals("Người nhận đang bận. Đã nhỡ cuộc gọi video", response.content());
        assertEquals("MISSED_CALL", response.messageType());
        verify(conversationRepository).save(conversation);
    }

    @Test
    void rejectsUnsupportedMissedCallTypes() {
        when(currentUserService.requireUser()).thenReturn(buyer);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.recordMissedCall(31L, "screen-share"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(conversationRepository, never()).findById(31L);
    }

    @Test
    void recordsCallFailuresInTheConversation() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));
        when(messageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 49L);
            return saved;
        });

        var declined = chatService.recordCallStatusMessage(31L, "audio", "declined");
        var unavailable = chatService.recordCallStatusMessage(31L, "video", "unavailable");
        var cancelled = chatService.recordCallStatusMessage(31L, "audio", "cancelled");
        var noAnswer = chatService.recordCallStatusMessage(31L, "video", "no-answer");

        assertEquals("Người nhận đã từ chối cuộc gọi thoại", declined.content());
        assertEquals("Người nhận hiện không trực tuyến để nhận cuộc gọi video", unavailable.content());
        assertEquals("Cuộc gọi thoại đã bị hủy", cancelled.content());
        assertEquals("Không có phản hồi cho cuộc gọi video", noAnswer.content());
        assertEquals("MISSED_CALL", declined.messageType());
        assertEquals("MISSED_CALL", unavailable.messageType());
    }

    @Test
    void attributesDeclinedCallToTheInitiatorWhenRecipientDeclines() {
        when(currentUserService.requireUser()).thenReturn(seller);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));
        when(messageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 51L);
            return saved;
        });

        var response = chatService.recordCallStatusMessage(31L, "video", "declined", 11L);

        assertEquals("11", response.senderId());
        assertEquals("Nguyen Long", response.senderName());
        assertEquals("MISSED_CALL", response.messageType());
    }

    @Test
    void recordsCompletedCallWithItsDuration() {
        when(currentUserService.requireUser()).thenReturn(seller);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));
        when(messageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 50L);
            return saved;
        });

        var response = chatService.recordCompletedCall(31L, "video", 125, 11L);

        assertEquals("Cuộc gọi video đã kết thúc • 2 phút 5 giây", response.content());
        assertEquals("11", response.senderId());
        assertEquals("CALL", response.messageType());
        verify(conversationRepository).save(conversation);
    }

    @Test
    void persistsGpsCoordinatesAsARestrictedGoogleMapsLocation() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findByIdForUpdate(31L)).thenReturn(Optional.of(conversation));
        when(messageRepository.countByConversationIdAndListingIdAndSenderIdAndMessageTypeIn(
                31L, 22L, buyer.getId(), Set.of(
                        ChatMessageType.TEXT,
                        ChatMessageType.LOCATION,
                        ChatMessageType.IMAGE,
                        ChatMessageType.VIDEO))).thenReturn(0L);
        when(messageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 46L);
            return saved;
        });

        var response = chatService.sendLocationMessage(
                31L,
                "Vị trí hiện tại",
                10.7769,
                106.7009,
                "https://www.google.com/maps/search/?api=1&query=10.7769%2C106.7009");

        assertEquals("LOCATION", response.messageType());
        assertEquals(Double.valueOf(10.7769), response.latitude());
        assertEquals(Double.valueOf(106.7009), response.longitude());
        assertEquals("https://www.google.com/maps/search/?api=1&query=10.7769%2C106.7009", response.mapUrl());
    }

    @Test
    void persistsPinnedGoogleMapsPlacesWithoutSharingDeviceCoordinates() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findByIdForUpdate(31L)).thenReturn(Optional.of(conversation));
        when(messageRepository.countByConversationIdAndListingIdAndSenderIdAndMessageTypeIn(
                31L, 22L, buyer.getId(), Set.of(
                        ChatMessageType.TEXT,
                        ChatMessageType.LOCATION,
                        ChatMessageType.IMAGE,
                        ChatMessageType.VIDEO))).thenReturn(0L);
        when(messageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 47L);
            return saved;
        });

        var response = chatService.sendLocationMessage(
                31L,
                "Vị trí ghim: Chợ Bến Thành",
                null,
                null,
                "https://www.google.com/maps/search/?api=1&query=Ch%E1%BB%A3+B%E1%BA%BFn+Th%C3%A0nh");

        assertEquals("LOCATION", response.messageType());
        assertNull(response.latitude());
        assertNull(response.longitude());
        assertTrue(response.mapUrl().startsWith("https://www.google.com/maps/"));
    }

    @Test
    void rejectsInvalidLocationCoordinatesAndNonGoogleLinks() {
        when(currentUserService.requireUser()).thenReturn(buyer);

        ResponseStatusException invalidCoordinates = assertThrows(
                ResponseStatusException.class,
                () -> chatService.sendLocationMessage(
                        31L,
                        "Vị trí ghim",
                        91.0,
                        106.0,
                        "https://www.google.com/maps/search/?api=1&query=10%2C106"));
        ResponseStatusException untrustedLink = assertThrows(
                ResponseStatusException.class,
                () -> chatService.sendLocationMessage(
                        31L,
                        "Vị trí ghim",
                        null,
                        null,
                        "https://example.com/maps"));

        assertEquals(HttpStatus.BAD_REQUEST, invalidCoordinates.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, untrustedLink.getStatusCode());
        verify(conversationRepository, never()).findById(31L);
        verify(messageRepository, never()).save(any(ChatMessage.class));
    }

    @Test
    void doesNotAllowUsersOutsideTheConversationToReadOrSendMessages() {
        UserAccount outsider = user(13L, "Le An");
        when(currentUserService.requireUser()).thenReturn(outsider);
        when(conversationRepository.findByIdForUpdate(31L)).thenReturn(Optional.of(conversation));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.sendMessage(31L, "Tin nhắn riêng tư"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(messageRepository, never()).save(any(ChatMessage.class));
    }

    @Test
    @Tag("TC-IDOR-005")
    void outsiderCannotReadMessagesOrMarkThemRead() {
        UserAccount outsider = user(13L, "Le An");
        when(currentUserService.requireUser()).thenReturn(outsider);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> chatService.getMessages(31L));

        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertFalse(exception.getReason().contains("private"));
        verify(messageRepository, never()).findByConversationIdOrderBySentAtAsc(31L);
        verify(messageRepository, never()).markUnreadAsRead(eq(31L), eq(13L), any(Instant.class));
    }

    @Test
    void conversationsAreQueriedForCurrentUserOnly() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findByBuyerIdOrSellerIdOrderByUpdatedAtDesc(11L, 11L)).thenReturn(List.of());

        assertTrue(chatService.listConversations().isEmpty());

        verify(conversationRepository).findByBuyerIdOrSellerIdOrderByUpdatedAtDesc(11L, 11L);
        verify(conversationRepository, never()).findByBuyerIdOrSellerIdOrderByUpdatedAtDesc(12L, 12L);
    }

    @Test
    void returnsParticipantIdsOnlyToConversationMembers() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));

        assertEquals(Set.of(11L, 12L), chatService.getParticipantIds(31L));
    }

    @Test
    void doesNotRevealParticipantIdsToUsersOutsideTheConversation() {
        UserAccount outsider = user(13L, "Le An");
        when(currentUserService.requireUser()).thenReturn(outsider);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.getParticipantIds(31L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void marksMessagesAsReadWhenAConversationIsOpened() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));
        when(messageRepository.findByConversationIdOrderBySentAtAsc(31L)).thenReturn(List.of());

        assertTrue(chatService.getMessages(31L).isEmpty());

        verify(messageRepository).markUnreadAsRead(
                eq(31L),
                eq(11L),
                any(Instant.class));
    }

    @Test
    void rejectsBlankMessages() {
        when(currentUserService.requireUser()).thenReturn(buyer);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.sendMessage(31L, "   "));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertTrue(exception.getReason().contains("2.000"));
        verify(conversationRepository, never()).findById(31L);
    }

    @Test
    @Tag("TC-IDOR-007")
    void onlySellerCanConfirmSaleForTheCurrentConversation() {
        when(currentUserService.requireUser()).thenReturn(seller);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));
        when(listingRepository.findByIdForUpdate(22L)).thenReturn(Optional.of(listing));
        when(saleRepository.existsByConversationIdAndListingId(31L, 22L)).thenReturn(false, true);
        when(messageRepository.findFirstByConversationIdOrderBySentAtDesc(31L)).thenReturn(Optional.empty());
        when(messageRepository.countUnreadByConversationAndUser(31L, 12L)).thenReturn(0L);

        var response = chatService.confirmSale(31L);

        assertEquals(ListingStatus.SOLD, listing.getStatus());
        verify(saleRepository).save(any(com.example.demo.model.ChatSale.class));
        assertTrue(response.saleConfirmed());
        assertTrue(response.currentUserIsSeller());

        when(currentUserService.requireUser()).thenReturn(buyer);
        assertThrows(ResponseStatusException.class, () -> chatService.confirmSale(31L));
        verify(listingRepository, org.mockito.Mockito.times(1)).findByIdForUpdate(22L);
    }

    @Test
    @Tag("TC-IDOR-007")
    void buyerCannotConfirmSaleForSellerListing() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> chatService.confirmSale(31L));

        assertEquals(org.springframework.http.HttpStatus.FORBIDDEN, exception.getStatusCode());
        assertEquals(ListingStatus.ACTIVE, listing.getStatus());
        verify(listingRepository, never()).findByIdForUpdate(22L);
        verify(saleRepository, never()).save(any(com.example.demo.model.ChatSale.class));
    }

    @Test
    @Tag("TC-IDOR-009")
    void buyerCanReviewOnlyAfterSaleAndReviewStaysHiddenForOneMinute() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));

        ResponseStatusException beforeSale = assertThrows(
                ResponseStatusException.class,
                () -> chatService.submitReview(31L, new ChatReviewRequest(5, "Tốt", List.of("Mô tả đúng thực tế"), List.of())));
        assertEquals(HttpStatus.CONFLICT, beforeSale.getStatusCode());

        ChatSale sale = new ChatSale(conversation, listing);
        when(saleRepository.findByConversationIdAndListingId(31L, 22L)).thenReturn(Optional.of(sale));
        AtomicReference<ChatReview> savedReview = new AtomicReference<>();
        when(reviewRepository.findByConversationIdAndListingIdAndReviewerId(31L, 22L, 11L)).thenReturn(Optional.empty());
        when(reviewRepository.save(any(ChatReview.class))).thenAnswer(invocation -> {
            ChatReview review = invocation.getArgument(0);
            ReflectionTestUtils.setField(review, "id", 61L);
            savedReview.set(review);
            return review;
        });
        when(reviewRepository.findByConversationIdAndListingIdOrderByCreatedAtAsc(31L, 22L)).thenAnswer(invocation ->
                savedReview.get() == null ? List.of() : List.of(savedReview.get()));

        var status = chatService.submitReview(
                31L,
                new ChatReviewRequest(5, "Tốt", List.of("Mô tả đúng thực tế"), List.of("https://example.com/item.jpg")));

        assertTrue(status.ownReviewSubmitted());
        assertEquals("61", status.ownReview().id());
        assertTrue(status.eligible());
        assertTrue(status.publishedReviews().isEmpty());
        assertEquals(sale.getConfirmedAt().plusSeconds(60), status.reviewDeadline());
    }

    @Test
    void shouldKeepBothReviewsHiddenUntilOneMinuteAfterSaleConfirmation() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));
        ChatSale sale = saleConfirmedAgoSeconds(30);
        when(saleRepository.findByConversationIdAndListingId(31L, 22L)).thenReturn(Optional.of(sale));
        when(reviewRepository.findByConversationIdAndListingIdOrderByCreatedAtAsc(31L, 22L))
                .thenReturn(List.of(
                        review(61L, buyer, seller),
                        review(62L, seller, buyer)));

        var status = chatService.getReviewStatus(31L);

        assertTrue(status.eligible());
        assertTrue(status.ownReviewSubmitted());
        assertTrue(status.publishedReviews().isEmpty());
    }

    @Test
    void shouldPublishReviewsAndCloseWindowAfterOneMinute() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));
        ChatSale sale = saleConfirmedAgoSeconds(61);
        ChatReview submittedReview = review(61L, seller, buyer);
        when(saleRepository.findByConversationIdAndListingId(31L, 22L)).thenReturn(Optional.of(sale));
        when(reviewRepository.findByConversationIdAndListingIdOrderByCreatedAtAsc(31L, 22L))
                .thenReturn(List.of(submittedReview));
        when(reviewRepository.findByRevieweeIdOrderByCreatedAtDesc(11L))
                .thenReturn(List.of(submittedReview));

        var status = chatService.getReviewStatus(31L);
        var profileReviews = chatService.getPublishedReviewsForUser(11L);

        assertFalse(status.eligible());
        assertFalse(status.ownReviewSubmitted());
        assertEquals(1, status.publishedReviews().size());
        assertEquals(1, profileReviews.size());
    }

    @Test
    void shouldHideProfileReviewsBeforeOneMinuteHasPassed() {
        ChatReview submittedReview = review(61L, seller, buyer);
        when(reviewRepository.findByRevieweeIdOrderByCreatedAtDesc(11L))
                .thenReturn(List.of(submittedReview));
        when(saleRepository.findByConversationIdAndListingId(31L, 22L))
                .thenReturn(
                        Optional.of(saleConfirmedAgoSeconds(30)),
                        Optional.of(saleConfirmedAgoSeconds(61)));

        assertTrue(chatService.getPublishedReviewsForUser(11L).isEmpty());
        assertEquals(1, chatService.getPublishedReviewsForUser(11L).size());
    }

    @Test
    void shouldRejectReviewAfterOneMinuteWindowExpires() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));
        when(saleRepository.findByConversationIdAndListingId(31L, 22L))
                .thenReturn(Optional.of(saleConfirmedAgoSeconds(61)));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.submitReview(
                        31L,
                        new ChatReviewRequest(5, "Tốt", List.of(), List.of())));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(reviewRepository, never()).save(any(ChatReview.class));
    }

    @Test
    @Tag("TC-IDOR-006")
    void outsiderCannotViewOrSubmitReviewForConversation() {
        UserAccount outsider = user(13L, "Le An");
        when(currentUserService.requireUser()).thenReturn(outsider);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));

        ResponseStatusException statusException = assertThrows(
                ResponseStatusException.class, () -> chatService.getReviewStatus(31L));
        ResponseStatusException submitException = assertThrows(
                ResponseStatusException.class,
                () -> chatService.submitReview(31L,
                        new ChatReviewRequest(5, "Good", List.of("Mô tả đúng thực tế"), List.of())));

        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND, statusException.getStatusCode());
        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND, submitException.getStatusCode());
        assertFalse(statusException.getReason().contains("Máy ảnh"));
        verify(reviewRepository, never()).save(any(ChatReview.class));
        verify(reviewRepository, never()).findByConversationIdAndListingIdOrderByCreatedAtAsc(31L, 22L);
    }

    @Test
    @Tag("TC-IDOR-009")
    void reviewerCannotSubmitSecondReviewForSameTransaction() {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));
        when(saleRepository.findByConversationIdAndListingId(31L, 22L))
                .thenReturn(Optional.of(new ChatSale(conversation, listing)));
        when(reviewRepository.findByConversationIdAndListingIdAndReviewerId(31L, 22L, 11L))
                .thenReturn(Optional.of(new ChatReview(conversation, listing, buyer, seller, 5, "First", List.of(), List.of())));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.submitReview(31L,
                        new ChatReviewRequest(5, "Second", List.of("Mô tả đúng thực tế"), List.of())));

        assertEquals(org.springframework.http.HttpStatus.CONFLICT, exception.getStatusCode());
        verify(reviewRepository, never()).save(any(ChatReview.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "http://www.google.com/maps",
            "https://evilgoogle.com/maps",
            "https://google.com.evil.example/maps",
            "https://user@google.com/maps",
            "https://google.com:443/maps",
            "https://maps.google.com.evil.example/",
            "https://goo.gl/abc",
            "https://maps.app.goo.gl/",
            "https://www.google.com/places",
            "https://example.com/maps",
            "javascript:alert(1)"
    })
    void rejectsUntrustedLocationMapUrls(String mapUrl) {
        when(currentUserService.requireUser()).thenReturn(buyer);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.sendLocationMessage(31L, "Vị trí ghim", null, null, mapUrl));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(conversationRepository, never()).findById(31L);
        verify(messageRepository, never()).save(any(ChatMessage.class));
    }

    @ParameterizedTest
    @ValueSource(strings = { "rejected", "complete", "no_answer", "BUSY", "unknown", "" })
    void rejectsUnsupportedCallOutcomes(String outcome) {
        when(currentUserService.requireUser()).thenReturn(buyer);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.recordCallStatusMessage(31L, "audio", outcome));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(conversationRepository, never()).findById(31L);
    }

    @ParameterizedTest
    @ValueSource(strings = { "screen", "voice", "telephone", "AUDIO", "Video", "" })
    void rejectsUnsupportedCompletedCallTypes(String callType) {
        when(currentUserService.requireUser()).thenReturn(buyer);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.recordCompletedCall(31L, callType, 60));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(conversationRepository, never()).findById(31L);
    }

    @ParameterizedTest
    @ValueSource(longs = { -1, -60, 86_401, 90_000, 172_800, Long.MAX_VALUE })
    void rejectsCompletedCallsOutsideDurationLimits(long durationSeconds) {
        when(currentUserService.requireUser()).thenReturn(buyer);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.recordCompletedCall(31L, "audio", durationSeconds));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(conversationRepository, never()).findById(31L);
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 6, 100 })
    void rejectsReviewRatingsOutsideOneToFive(int rating) {
        when(currentUserService.requireUser()).thenReturn(buyer);
        when(conversationRepository.findById(31L)).thenReturn(Optional.of(conversation));
        when(reviewRepository.findByConversationIdAndListingIdAndReviewerId(31L, 22L, 11L)).thenReturn(Optional.empty());
        when(saleRepository.findByConversationIdAndListingId(31L, 22L))
                .thenReturn(Optional.of(new ChatSale(conversation, listing)));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.submitReview(
                        31L,
                        new ChatReviewRequest(rating, "Đánh giá", List.of(), List.of())));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(reviewRepository, never()).save(any(ChatReview.class));
    }

    private ChatSale saleConfirmedAgoSeconds(long seconds) {
        ChatSale sale = new ChatSale(conversation, listing);
        ReflectionTestUtils.setField(sale, "confirmedAt", Instant.now().minusSeconds(seconds));
        return sale;
    }

    private ChatReview review(Long id, UserAccount reviewer, UserAccount reviewee) {
        ChatReview review = new ChatReview(conversation, listing, reviewer, reviewee, 5, "Tốt", List.of(), List.of());
        ReflectionTestUtils.setField(review, "id", id);
        return review;
    }

    private static UserAccount user(Long id, String name) {
        UserAccount user = new UserAccount(name, name.replace(" ", ".").toLowerCase() + "@example.com", "hashed", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
