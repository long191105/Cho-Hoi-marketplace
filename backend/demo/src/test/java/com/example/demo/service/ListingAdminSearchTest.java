package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.demo.dto.ListingResponse;
import com.example.demo.model.Listing;
import com.example.demo.model.ListingStatus;
import com.example.demo.model.UserAccount;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ChatConversationRepository;
import com.example.demo.repository.ListingReportRepository;
import com.example.demo.repository.ListingRepository;
import com.example.demo.repository.UserNotificationRepository;
import com.example.demo.support.TestDataFactory;

@ExtendWith(MockitoExtension.class)
class ListingAdminSearchTest {

    @Mock private ListingRepository listingRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private ChatConversationRepository chatConversationRepository;
    @Mock private ListingReportRepository listingReportRepository;
    @Mock private UserNotificationRepository userNotificationRepository;
    @Mock private CurrentUserService currentUserService;
    @Mock private ListingDraftService listingDraftService;
    @Mock private UserNotificationService notificationService;

    private ListingService listingService;

    @BeforeEach
    void setUp() {
        listingService = new ListingService(
                listingRepository,
                categoryRepository,
                chatConversationRepository,
                listingReportRepository,
                userNotificationRepository,
                currentUserService,
                listingDraftService,
                notificationService);
    }

    @Test
    void adminSearchFiltersByStatusAndUsesRequestedPage() {
        UserAccount seller = TestDataFactory.member();
        TestDataFactory.assignIdIfMissing(seller, 7L);
        Listing listing = TestDataFactory.listing(seller);
        listing.changeStatus(ListingStatus.PENDING, null);
        TestDataFactory.assignIdIfMissing(listing, 42L);
        PageRequest pageable = PageRequest.of(1, 2, Sort.by(Sort.Direction.ASC, "createdAt"));
        when(listingRepository.findAllByStatus(eq(ListingStatus.PENDING), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(listing), pageable, 3));

        Page<ListingResponse> result = listingService.adminSearch("PENDING", 1, 2);

        assertEquals(1, result.getNumber());
        assertEquals(2, result.getSize());
        assertEquals(3, result.getTotalElements());
        assertEquals("PENDING", result.getContent().getFirst().status());
        verify(listingRepository).findAllByStatus(ListingStatus.PENDING, pageable);
    }

    @Test
    void statusCountersReadTheRequestedListingStatus() {
        when(listingRepository.countByStatus(ListingStatus.ACTIVE)).thenReturn(8L);
        when(listingRepository.countByStatus(ListingStatus.PENDING)).thenReturn(3L);

        assertEquals(8L, listingService.countByStatus(ListingStatus.ACTIVE));
        assertEquals(3L, listingService.countByStatus(ListingStatus.PENDING));

        verify(listingRepository).countByStatus(ListingStatus.ACTIVE);
        verify(listingRepository).countByStatus(ListingStatus.PENDING);
    }
}
