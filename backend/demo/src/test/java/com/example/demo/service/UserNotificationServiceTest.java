package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.demo.model.ChatConversation;
import com.example.demo.model.Listing;
import com.example.demo.support.TestDataFactory;
import com.example.demo.model.ListingCondition;
import com.example.demo.model.ListingStatus;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserNotification;
import com.example.demo.model.UserNotificationType;
import com.example.demo.model.UserReport;
import com.example.demo.model.UserReportReason;
import com.example.demo.model.UserReportSourceType;
import com.example.demo.model.UserRole;
import com.example.demo.repository.UserNotificationRepository;

@ExtendWith(MockitoExtension.class)
class UserNotificationServiceTest {

    @Mock
    private UserNotificationRepository notificationRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private UserNotificationService notificationService;
    private UserAccount seller;
    private Listing listing;

    @BeforeEach
    void setUp() {
        notificationService = new UserNotificationService(
                notificationRepository,
                currentUserService,
                eventPublisher);
        seller = new UserAccount("Nguyen Long", "long@gmail.com", "hashed", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(seller, "id", 7L);
        listing = new Listing(
                "Máy ảnh",
                TestDataFactory.category("Điện tử"),
                BigDecimal.valueOf(1200),
                ListingCondition.USED,
                "TP. Hồ Chí Minh",
                null,
                "https://example.com/image.jpg",
                "Nguyen Long",
                "NL",
                "Máy ảnh còn hoạt động tốt.",
                false,
                "",
                seller);
        ReflectionTestUtils.setField(listing, "id", 22L);
    }

    @Test
    @Tag("TC-LST-011")
    @Tag("TC-LST-014")
    void savesWebsiteNotificationAndPublishesEmailAfterModerationOutcome() {
        notificationService.notifyListingStatus(seller, listing, ListingStatus.REJECTED, "Thiếu hình ảnh.");

        ArgumentCaptor<UserNotification> notificationCaptor = ArgumentCaptor.forClass(UserNotification.class);
        verify(notificationRepository).save(notificationCaptor.capture());
        UserNotification notification = notificationCaptor.getValue();
        assertEquals(UserNotificationType.LISTING_REJECTED, notification.getType());
        assertEquals("22", notification.getTargetId());
        assertEquals("Tin “Máy ảnh” đã bị từ chối. Lý do: Thiếu hình ảnh.", notification.getDetail());

        ArgumentCaptor<ListingModerationEmailEvent> eventCaptor =
                ArgumentCaptor.forClass(ListingModerationEmailEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        ListingModerationEmailEvent event = eventCaptor.getValue();
        assertEquals(22L, event.listingId());
        assertEquals("long@gmail.com", event.recipientEmail());
        assertEquals(ListingStatus.REJECTED, event.status());
        assertEquals("Thiếu hình ảnh.", event.reason());
    }

    @Test
    void publishesEmailEventWhenListingIsApproved() {
        notificationService.notifyListingStatus(seller, listing, ListingStatus.ACTIVE, null);

        ArgumentCaptor<ListingModerationEmailEvent> eventCaptor =
                ArgumentCaptor.forClass(ListingModerationEmailEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        ListingModerationEmailEvent event = eventCaptor.getValue();
        assertEquals("long@gmail.com", event.recipientEmail());
        assertEquals(ListingStatus.ACTIVE, event.status());
    }

    @Test
    void doesNotPublishEmailEventsForNewMessageNotifications() {
        UserAccount buyer = new UserAccount("Mai Tran", "mai@gmail.com", "hashed", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(buyer, "id", 8L);
        ChatConversation conversation = new ChatConversation(listing, buyer, seller);
        ReflectionTestUtils.setField(conversation, "id", 31L);

        notificationService.notifyNewMessage(
                buyer,
                conversation,
                seller,
                "Xin chào");

        verify(notificationRepository).save(any(UserNotification.class));
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void notifiesReporterWhenTheirReportIsAccepted() {
        UserAccount reporter = new UserAccount("Mai Tran", "mai@gmail.com", "hashed", null, UserRole.MEMBER);
        UserAccount reportedUser = new UserAccount("Dung Nguyen", "dung@gmail.com", "hashed", null, UserRole.MEMBER);
        UserReport report = new UserReport(
                reporter,
                reportedUser,
                UserReportSourceType.PROFILE,
                null,
                null,
                UserReportReason.HARASSMENT,
                "Mô tả báo cáo đủ chi tiết để quản trị viên xem xét.",
                List.of());
        ReflectionTestUtils.setField(report, "id", 12L);

        notificationService.notifyReportAccepted(report);

        ArgumentCaptor<UserNotification> notificationCaptor = ArgumentCaptor.forClass(UserNotification.class);
        verify(notificationRepository).save(notificationCaptor.capture());
        UserNotification notification = notificationCaptor.getValue();
        assertEquals(reporter, notification.getRecipient());
        assertEquals(UserNotificationType.REPORT_STATUS, notification.getType());
        assertEquals("Báo cáo vi phạm đã được tiếp nhận", notification.getTitle());
        assertEquals("12", notification.getTargetId());
    }

    @Test
    void notificationFeedIsScopedToAuthenticatedRecipient() {
        UserAccount other = new UserAccount("Other", "other@example.com", "hashed", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(other, "id", 8L);
        when(currentUserService.requireUser()).thenReturn(other);
        org.mockito.Mockito.when(notificationRepository.findTop100ByRecipientIdOrderByCreatedAtDesc(8L))
                .thenReturn(List.of());

        var feed = notificationService.listForCurrentUser();

        assertEquals(List.of(), feed.notifications());
        verify(notificationRepository).countByRecipientIdAndReadAtIsNull(8L);
        verify(notificationRepository, org.mockito.Mockito.never()).findTop100ByRecipientIdOrderByCreatedAtDesc(7L);
    }

    @Test
    @Tag("TC-IDOR-010")
    void recipientCannotReadAnotherUsersNotification() {
        UserAccount other = new UserAccount("Other", "other@example.com", "hashed", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(other, "id", 8L);
        UserNotification notificationA = new UserNotification(
                seller, UserNotificationType.NEW_MESSAGE, "Private title", "Private message", "31");
        when(currentUserService.requireUser()).thenReturn(other);
        org.mockito.Mockito.when(notificationRepository.findByIdAndRecipientId(501L, 8L))
                .thenReturn(java.util.Optional.empty());

        ResponseStatusException exception = org.junit.jupiter.api.Assertions.assertThrows(
                ResponseStatusException.class, () -> notificationService.markRead(501L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals(null, notificationA.getReadAt());
        assertEquals("Private message", notificationA.getDetail());
        verify(notificationRepository, org.mockito.Mockito.never()).save(notificationA);
        verify(notificationRepository, org.mockito.Mockito.never()).findByIdAndRecipientId(501L, 7L);
    }

    @Test
    @Tag("TC-IDOR-010")
    void markAllReadOnlyTargetsTheAuthenticatedRecipient() {
        UserAccount other = new UserAccount("Other", "other@example.com", "hashed", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(other, "id", 8L);
        when(currentUserService.requireUser()).thenReturn(other);

        notificationService.markAllRead();

        verify(notificationRepository).markUnreadAsReadByRecipient(
                org.mockito.ArgumentMatchers.eq(8L), org.mockito.ArgumentMatchers.any(java.time.Instant.class));
        verify(notificationRepository, org.mockito.Mockito.never()).markUnreadAsReadByRecipient(
                org.mockito.ArgumentMatchers.eq(7L), org.mockito.ArgumentMatchers.any(java.time.Instant.class));
    }
}
