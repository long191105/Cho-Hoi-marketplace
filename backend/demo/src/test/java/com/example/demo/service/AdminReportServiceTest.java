package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.AdminReportAction;
import com.example.demo.model.Listing;
import com.example.demo.model.ListingReport;
import com.example.demo.model.ListingReportStatus;
import com.example.demo.model.ListingStatus;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserReport;
import com.example.demo.model.UserReportReason;
import com.example.demo.model.UserReportSourceType;
import com.example.demo.model.UserReportStatus;
import com.example.demo.repository.ChatConversationRepository;
import com.example.demo.repository.ChatMessageRepository;
import com.example.demo.repository.ListingReportRepository;
import com.example.demo.repository.ListingRepository;
import com.example.demo.repository.UserAccountRepository;
import com.example.demo.repository.UserReportRepository;
import com.example.demo.support.TestDataFactory;

@ExtendWith(MockitoExtension.class)
class AdminReportServiceTest {

    @Mock private ListingReportRepository listingReportRepository;
    @Mock private ListingRepository listingRepository;
    @Mock private UserAccountRepository userAccountRepository;
    @Mock private UserReportRepository userReportRepository;
    @Mock private ChatConversationRepository conversationRepository;
    @Mock private ChatMessageRepository messageRepository;
    @Mock private CurrentUserService currentUserService;
    @Mock private UserNotificationService notificationService;
    @Mock private ListingService listingModerationService;

    private ListingReportService listingReportService;
    private UserReportService userReportService;

    @BeforeEach
    void setUp() {
        listingReportService = new ListingReportService(
                listingReportRepository,
                listingRepository,
                userAccountRepository,
                userReportRepository,
                currentUserService,
                listingModerationService);
        userReportService = new UserReportService(
                userReportRepository,
                userAccountRepository,
                listingRepository,
                listingReportRepository,
                conversationRepository,
                messageRepository,
                currentUserService,
                notificationService);
    }

    @Test
    void listingReportSearchUsesStatusAndRequestedPage() {
        PageRequest pageable = PageRequest.of(1, 5, Sort.by(Sort.Direction.DESC, "createdAt"));
        when(listingReportRepository.findAllByStatusOrderByCreatedAtDesc(eq(ListingReportStatus.OPEN), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(), pageable, 7));

        Page<?> result = listingReportService.search(ListingReportStatus.OPEN, 1, 5);

        assertEquals(1, result.getNumber());
        assertEquals(5, result.getSize());
        assertEquals(7, result.getTotalElements());
        verify(listingReportRepository).findAllByStatusOrderByCreatedAtDesc(ListingReportStatus.OPEN, pageable);
    }

    @Test
    void userReportSearchUsesStatusAndRequestedPage() {
        PageRequest pageable = PageRequest.of(2, 4, Sort.by(Sort.Direction.DESC, "createdAt"));
        when(userReportRepository.findAllByStatusOrderByCreatedAtDesc(eq(UserReportStatus.REVIEWED), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(), pageable, 9));

        Page<?> result = userReportService.searchAdmin(UserReportStatus.REVIEWED, 2, 4);

        assertEquals(2, result.getNumber());
        assertEquals(4, result.getSize());
        assertEquals(9, result.getTotalElements());
        verify(userReportRepository).findAllByStatusOrderByCreatedAtDesc(UserReportStatus.REVIEWED, pageable);
    }

    @Test
    void openReportCounterIncludesOpenListingAndActiveUserReportStatuses() {
        when(listingReportRepository.countByStatus(ListingReportStatus.OPEN)).thenReturn(2L);
        when(userReportRepository.countByStatus(UserReportStatus.PENDING)).thenReturn(3L);
        when(userReportRepository.countByStatus(UserReportStatus.REVIEWED)).thenReturn(5L);
        when(userReportRepository.countByStatus(UserReportStatus.INVESTIGATING)).thenReturn(7L);

        assertEquals(17L, listingReportService.countOpenReports());

        verify(listingReportRepository).countByStatus(ListingReportStatus.OPEN);
        verify(userReportRepository).countByStatus(UserReportStatus.PENDING);
        verify(userReportRepository).countByStatus(UserReportStatus.REVIEWED);
        verify(userReportRepository).countByStatus(UserReportStatus.INVESTIGATING);
    }

    @Test
    void dismissMovesOpenListingReportToDismissed() {
        ListingReport report = openListingReport();
        when(listingReportRepository.findById(41L)).thenReturn(Optional.of(report));
        when(listingReportRepository.save(report)).thenReturn(report);

        var result = listingReportService.process(41L, AdminReportAction.DISMISS);

        assertEquals("DISMISSED", result.status());
        assertEquals(ListingStatus.ACTIVE, report.getListing().getStatus());
        verify(listingReportRepository).save(report);
        verifyNoInteractions(listingModerationService);
    }

    @Test
    void processingMissingListingReportReturnsNotFound() {
        when(listingReportRepository.findById(404L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> listingReportService.process(404L, AdminReportAction.DISMISS));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(listingReportRepository, never()).save(any(ListingReport.class));
    }

    @Test
    void alreadyProcessedListingReportCannotBeProcessedAgain() {
        ListingReport report = openListingReport();
        report.setStatus(ListingReportStatus.DISMISSED);
        when(listingReportRepository.findById(41L)).thenReturn(Optional.of(report));
        lenient().when(listingReportRepository.save(report)).thenReturn(report);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> listingReportService.process(41L, AdminReportAction.DISMISS));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(listingReportRepository, never()).save(any(ListingReport.class));
        verifyNoInteractions(listingModerationService);
    }

    @Disabled("BUG-003: REMOVE_LISTING xóa vĩnh viễn tin thay vì giữ tin REJECTED cùng lý do")
    @Test
    void removeListingKeepsRejectedListingAndItsReasonInsteadOfDeletingIt() {
        ListingReport report = openListingReport();
        when(listingReportRepository.findById(41L)).thenReturn(Optional.of(report));
        when(listingReportRepository.save(report)).thenReturn(report);

        listingReportService.process(41L, AdminReportAction.REMOVE_LISTING);

        assertEquals(ListingStatus.REJECTED, report.getListing().getStatus());
        assertEquals("Tin đã bị gỡ sau khi xử lý báo cáo vi phạm.", report.getListing().getReviewReason());
        verify(listingModerationService, never()).deleteRejectedListingAndRelatedData(report.getListing());
    }

    @Test
    void processingMissingUserReportReturnsNotFound() {
        when(userReportRepository.findByIdForUpdate(404L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> userReportService.updateAdminStatus(404L, UserReportStatus.REVIEWED, null));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(userReportRepository, never()).save(any(UserReport.class));
        verifyNoInteractions(notificationService);
    }

    @Test
    void alreadyProcessedUserReportCannotBeProcessedAgain() {
        UserReport report = userReport(UserReportStatus.REVIEWED);
        when(userReportRepository.findByIdForUpdate(51L)).thenReturn(Optional.of(report));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> userReportService.updateAdminStatus(51L, UserReportStatus.REVIEWED, null));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(userReportRepository, never()).save(any(UserReport.class));
        verifyNoInteractions(notificationService);
    }

    @Test
    void pendingIsNotAValidAdminUserReportTargetStatus() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> userReportService.updateAdminStatus(51L, UserReportStatus.PENDING, null));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(userReportRepository, never()).findByIdForUpdate(any());
    }

    private ListingReport openListingReport() {
        UserAccount reporter = TestDataFactory.member();
        UserAccount seller = TestDataFactory.member();
        TestDataFactory.assignIdIfMissing(reporter, 9L);
        TestDataFactory.assignIdIfMissing(seller, 10L);
        Listing listing = TestDataFactory.listing(seller);
        TestDataFactory.assignIdIfMissing(listing, 15L);
        ListingReport report = new ListingReport(reporter, listing, "Vi phạm");
        ReflectionTestUtils.setField(report, "id", 41L);
        return report;
    }

    private UserReport userReport(UserReportStatus status) {
        UserAccount reporter = TestDataFactory.member();
        UserAccount reportedUser = TestDataFactory.member();
        TestDataFactory.assignIdIfMissing(reporter, 11L);
        TestDataFactory.assignIdIfMissing(reportedUser, 12L);
        UserReport report = new UserReport(
                reporter,
                reportedUser,
                UserReportSourceType.PROFILE,
                null,
                null,
                UserReportReason.OTHER,
                "Mô tả vi phạm đủ để xem xét.",
                List.of());
        report.setStatus(status);
        ReflectionTestUtils.setField(report, "id", 51L);
        return report;
    }
}
