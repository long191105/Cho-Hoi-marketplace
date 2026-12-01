package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Answers;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.CreateListingRequest;
import com.example.demo.dto.ListingResponse;
import com.example.demo.dto.PhoneResponse;
import com.example.demo.model.ChatConversation;
import com.example.demo.support.TestDataFactory;
import com.example.demo.model.Listing;
import com.example.demo.model.ListingCondition;
import com.example.demo.model.ListingStatus;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserNotificationType;
import com.example.demo.model.UserRole;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ChatConversationRepository;
import com.example.demo.repository.ListingReportRepository;
import com.example.demo.repository.ListingRepository;
import com.example.demo.repository.UserNotificationRepository;

@ExtendWith(MockitoExtension.class)
class ListingServiceTest {

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ChatConversationRepository chatConversationRepository;

    @Mock
    private ListingReportRepository listingReportRepository;

    @Mock
    private UserNotificationRepository userNotificationRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private ListingDraftService listingDraftService;

    @Mock
    private UserNotificationService notificationService;

    private ListingService listingService;
    private UserAccount seller;
    private Listing pendingListing;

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
        seller = new UserAccount("Nguyen Long", "long@example.com", "hashed", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(seller, "id", 7L);
        pendingListing = new Listing(
                "Máy ảnh film Canon AE-1",
                TestDataFactory.category("Điện tử"),
                BigDecimal.valueOf(3_900_000),
                ListingCondition.USED,
                "Quận 3, TP. Hồ Chí Minh",
                "0912345678",
                "https://example.com/camera.jpg",
                seller.getFullName(),
                "NL",
                "Máy ảnh còn hoạt động tốt, có bao da và dây đeo.",
                true,
                "Canon\n35mm",
                seller);
        ReflectionTestUtils.setField(pendingListing, "id", 41L);
    }

    @Test
    void memberCannotApproveOwnPendingListing() {
        when(currentUserService.requireUser()).thenReturn(seller);
        when(listingRepository.findByIdAndSellerId(41L, 7L)).thenReturn(java.util.Optional.of(pendingListing));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> listingService.updateStatus(41L, ListingStatus.ACTIVE));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals(ListingStatus.PENDING, pendingListing.getStatus());
    }

    @Test
    void memberCannotChangeAnotherUsersListingStatus() {
        UserAccount otherSeller = user("Other seller", 8L);
        pendingListing.changeStatus(ListingStatus.ACTIVE, null);
        when(currentUserService.requireUser()).thenReturn(otherSeller);
        when(listingRepository.findByIdAndSellerId(41L, 8L)).thenReturn(java.util.Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> listingService.updateStatus(41L, ListingStatus.HIDDEN));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals(ListingStatus.ACTIVE, pendingListing.getStatus());
        assertFalse(exception.getReason().contains(pendingListing.getTitle()));
        verify(listingRepository, org.mockito.Mockito.never()).save(any(Listing.class));
    }

    @Test
    void missingAndOtherOwnersListingUseSameNotFoundResponse() {
        UserAccount otherSeller = user("Other seller", 8L);
        when(currentUserService.requireUser()).thenReturn(otherSeller);
        when(listingRepository.findByIdAndSellerId(41L, 8L)).thenReturn(java.util.Optional.empty());
        when(listingRepository.findByIdAndSellerId(42L, 8L)).thenReturn(java.util.Optional.empty());

        ResponseStatusException otherOwnersListing = assertThrows(
                ResponseStatusException.class,
                () -> listingService.updateStatus(41L, ListingStatus.HIDDEN));
        ResponseStatusException missingListing = assertThrows(
                ResponseStatusException.class,
                () -> listingService.updateStatus(42L, ListingStatus.HIDDEN));

        assertEquals(otherOwnersListing.getStatusCode(), missingListing.getStatusCode());
        assertEquals(otherOwnersListing.getReason(), missingListing.getReason());
    }

    @Test
    void memberCannotDeleteAnotherUsersListing() {
        UserAccount otherSeller = user("Other seller", 8L);
        pendingListing.changeStatus(ListingStatus.HIDDEN, null);
        when(currentUserService.requireUser()).thenReturn(otherSeller);
        when(listingRepository.findByIdAndSellerId(41L, 8L)).thenReturn(java.util.Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> listingService.deleteOwnListing(41L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals(ListingStatus.HIDDEN, pendingListing.getStatus());
        assertFalse(pendingListing.isSellerRemoved());
        verify(listingRepository, org.mockito.Mockito.never()).delete(any(Listing.class));
        verify(listingRepository, org.mockito.Mockito.never()).save(any(Listing.class));
    }

    @Test
    void myListingsQueryIsScopedToAuthenticatedSeller() {
        UserAccount otherSeller = user("Other seller", 8L);
        when(currentUserService.requireUser()).thenReturn(otherSeller);
        when(listingRepository.findAllBySellerIdAndSellerRemovedFalseAndStatusNot(
                org.mockito.ArgumentMatchers.eq(8L),
                org.mockito.ArgumentMatchers.eq(ListingStatus.DELETED),
                any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(org.springframework.data.domain.Page.empty());

        var result = listingService.getMyListings(null, 0, 20);

        assertTrue(result.isEmpty());
        verify(listingRepository).findAllBySellerIdAndSellerRemovedFalseAndStatusNot(
                org.mockito.ArgumentMatchers.eq(8L),
                org.mockito.ArgumentMatchers.eq(ListingStatus.DELETED),
                any(org.springframework.data.domain.Pageable.class));
    }

    @Test
    void favoriteCannotResolveAListingThatIsNotActive() {
        pendingListing.changeStatus(ListingStatus.PENDING, null);
        when(listingRepository.findById(41L)).thenReturn(java.util.Optional.of(pendingListing));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> listingService.getListingForFavorite(41L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertFalse(exception.getReason().contains(pendingListing.getTitle()));
    }

    @Test
    @Tag("TC-LST-019")
    void memberCanRemoveOwnHiddenListingWithoutDeletingConversationData() {
        pendingListing.changeStatus(ListingStatus.HIDDEN, null);
        when(currentUserService.requireUser()).thenReturn(seller);
        when(listingRepository.findByIdAndSellerId(41L, 7L)).thenReturn(java.util.Optional.of(pendingListing));

        listingService.deleteOwnListing(41L);

        assertEquals(ListingStatus.HIDDEN, pendingListing.getStatus());
        assertTrue(pendingListing.isSellerRemoved());
        verify(listingRepository, org.mockito.Mockito.never()).delete(pendingListing);
    }

    @Test
    void memberCanRemoveOwnSoldListingWithoutDeletingConversationData() {
        pendingListing.changeStatus(ListingStatus.SOLD, null);
        when(currentUserService.requireUser()).thenReturn(seller);
        when(listingRepository.findByIdAndSellerId(41L, 7L)).thenReturn(java.util.Optional.of(pendingListing));

        listingService.deleteOwnListing(41L);

        assertEquals(ListingStatus.SOLD, pendingListing.getStatus());
        assertTrue(pendingListing.isSellerRemoved());
        verify(listingRepository, org.mockito.Mockito.never()).delete(pendingListing);
        verifyNoInteractions(chatConversationRepository, userNotificationRepository);
    }

    @Test
    void memberCannotDeleteListingThatIsNotHidden() {
        pendingListing.changeStatus(ListingStatus.ACTIVE, null);
        when(currentUserService.requireUser()).thenReturn(seller);
        when(listingRepository.findByIdAndSellerId(41L, 7L)).thenReturn(java.util.Optional.of(pendingListing));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> listingService.deleteOwnListing(41L));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals(ListingStatus.ACTIVE, pendingListing.getStatus());
    }

    @Test
    void memberCanRemoveListingWithAnOpenReportWithoutDeletingIt() {
        pendingListing.changeStatus(ListingStatus.HIDDEN, null);
        when(currentUserService.requireUser()).thenReturn(seller);
        when(listingRepository.findByIdAndSellerId(41L, 7L)).thenReturn(java.util.Optional.of(pendingListing));

        listingService.deleteOwnListing(41L);

        assertEquals(ListingStatus.HIDDEN, pendingListing.getStatus());
        assertTrue(pendingListing.isSellerRemoved());
        verify(listingRepository, org.mockito.Mockito.never()).delete(pendingListing);
    }

    @Test
    @Tag("TC-LST-020")
    void memberCanPermanentlyDeleteOwnRejectedListing() {
        pendingListing.changeStatus(ListingStatus.REJECTED, "Tin không phù hợp.");
        when(currentUserService.requireUser()).thenReturn(seller);
        when(listingRepository.findByIdAndSellerId(41L, 7L)).thenReturn(java.util.Optional.of(pendingListing));

        listingService.deleteOwnListing(41L);

        verify(listingRepository).delete(pendingListing);
        verify(listingReportRepository).deleteAllByListingId(41L);
    }

    @Test
    void memberMustConfirmSaleInTheBuyerConversation() {
        pendingListing.changeStatus(ListingStatus.ACTIVE, null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> listingService.updateStatus(41L, ListingStatus.SOLD));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals(ListingStatus.ACTIVE, pendingListing.getStatus());
    }

    @Test
    @Tag("TC-CTC-003")
    void authenticatedMemberCanRetrieveActiveListingContactPhone() {
        when(currentUserService.requireUser()).thenReturn(seller);
        pendingListing.changeStatus(ListingStatus.ACTIVE, null);
        when(listingRepository.findById(41L)).thenReturn(java.util.Optional.of(pendingListing));

        PhoneResponse response = listingService.getSellerPhone(41L);

        assertEquals("0912345678", response.phone());
    }

    @Test
    void listingContactPhoneRequiresAuthenticationBeforeLookup() {
        ResponseStatusException unauthorized = new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        when(currentUserService.requireUser()).thenThrow(unauthorized);

        assertThrows(ResponseStatusException.class, () -> listingService.getSellerPhone(41L));
        verifyNoInteractions(listingRepository);
    }

    @Test
    void moderationNotifiesSellerAboutApprovedListing() {
        pendingListing.changeStatus(ListingStatus.PENDING, null);
        when(listingRepository.findById(41L)).thenReturn(java.util.Optional.of(pendingListing));

        listingService.moderate(41L, ListingStatus.ACTIVE, null);

        verify(notificationService).notifyListingStatus(seller, pendingListing, ListingStatus.ACTIVE, null);
        verify(listingRepository, org.mockito.Mockito.never()).delete(any(Listing.class));
    }

    @Test
    void moderationNotifiesSellerAboutRejectedListing() {
        when(listingRepository.findById(41L)).thenReturn(java.util.Optional.of(pendingListing));

        listingService.moderate(41L, ListingStatus.REJECTED, "Thiếu hình ảnh rõ nét.");

        verify(notificationService).notifyListingStatus(
                seller,
                pendingListing,
                ListingStatus.REJECTED,
                "Thiếu hình ảnh rõ nét.");
        assertEquals(ListingStatus.REJECTED, pendingListing.getStatus());
        assertEquals("Thiếu hình ảnh rõ nét.", pendingListing.getReviewReason());
        verify(listingRepository, never()).delete(any(Listing.class));
    }

    @Test
    @Tag("TC-LST-014")
    void rejectingListingKeepsListingAndConversationData() {
        UserAccount buyer = new UserAccount("Buyer", "buyer@example.com", "hashed", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(buyer, "id", 8L);
        ChatConversation conversation = new ChatConversation(pendingListing, buyer, seller);
        ReflectionTestUtils.setField(conversation, "id", 52L);
        when(listingRepository.findById(41L)).thenReturn(java.util.Optional.of(pendingListing));

        listingService.moderate(41L, ListingStatus.REJECTED, "Tin không phù hợp.");

        assertEquals(ListingStatus.REJECTED, pendingListing.getStatus());
        assertEquals("Tin không phù hợp.", pendingListing.getReviewReason());
        verifyNoInteractions(chatConversationRepository);
        verify(listingRepository, never()).delete(any(Listing.class));
    }

    @Test
    void rejectedListingCleanupCannotBeUsedForAnotherStatus() {
        pendingListing.changeStatus(ListingStatus.ACTIVE, null);

        assertThrows(IllegalArgumentException.class,
                () -> listingService.deleteRejectedListingAndRelatedData(pendingListing));

        verifyNoInteractions(chatConversationRepository, listingReportRepository, userNotificationRepository);
        verify(listingRepository, org.mockito.Mockito.never()).delete(any(Listing.class));
    }

    @Test
    void createListingPersistsCoverFirstImageGallery() {
        when(currentUserService.requireUser()).thenReturn(seller);
        when(categoryRepository.findByNameIgnoreCaseAndActiveTrue("Điện tử"))
                .thenReturn(Optional.of(TestDataFactory.category("Điện tử")));
        when(listingRepository.save(any(Listing.class))).thenAnswer(invocation -> {
            Listing saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 42L);
            return saved;
        });
        List<String> images = List.of(
                "https://example.com/cover.jpg",
                "https://example.com/detail.jpg");
        CreateListingRequest request = new CreateListingRequest(
                "Máy ảnh film Canon AE-1",
                "Điện tử",
                BigDecimal.valueOf(3_900_000),
                ListingCondition.USED,
                "Quận 3, TP. Hồ Chí Minh",
                "0912345678",
                images.getFirst(),
                images,
                "Máy ảnh còn hoạt động tốt, có bao da và dây đeo.",
                true,
                false,
                List.of("Canon", "35mm"));

        ListingResponse response = listingService.create(request);

        assertEquals(images, response.images());
        assertEquals(images.getFirst(), response.image());
        verify(listingRepository).save(any(Listing.class));
        verify(listingDraftService).deleteForSeller(7L);
    }

    @Test
    @Tag("TC-LST-010")
    void createGiveawayListingPersistsFreePriceAndGiveawayFlag() {
        when(currentUserService.requireUser()).thenReturn(seller);
        when(categoryRepository.findByNameIgnoreCaseAndActiveTrue("Điện tử"))
                .thenReturn(Optional.of(TestDataFactory.category("Điện tử")));
        when(listingRepository.save(any(Listing.class))).thenAnswer(invocation -> {
            Listing saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 43L);
            return saved;
        });
        CreateListingRequest request = new CreateListingRequest(
                "Tặng máy ảnh film Canon",
                "Điện tử",
                BigDecimal.ZERO,
                ListingCondition.USED,
                "Quận 3, TP. Hồ Chí Minh",
                "0912345678",
                "https://example.com/camera.jpg",
                List.of("https://example.com/camera.jpg"),
                "Máy ảnh còn hoạt động tốt, tặng cho người cần dùng.",
                true,
                true,
                List.of("Canon", "35mm"));

        ListingResponse response = listingService.create(request);

        assertEquals(BigDecimal.ZERO, response.price());
        assertTrue(response.giveaway());
        assertFalse(response.negotiable());
        verify(listingDraftService).deleteForSeller(7L);
    }

    @Test
    @Tag("TC-LST-010")
    void giveawayListingCannotHaveACharge() {
        when(currentUserService.requireUser()).thenReturn(seller);
        when(categoryRepository.findByNameIgnoreCaseAndActiveTrue("Điện tử"))
                .thenReturn(Optional.of(TestDataFactory.category("Điện tử")));
        CreateListingRequest request = new CreateListingRequest(
                "Tặng máy ảnh film Canon",
                "Điện tử",
                BigDecimal.valueOf(100_000),
                ListingCondition.USED,
                "Quận 3, TP. Hồ Chí Minh",
                "0912345678",
                "https://example.com/camera.jpg",
                List.of("https://example.com/camera.jpg"),
                "Máy ảnh còn hoạt động tốt, tặng cho người cần dùng.",
                false,
                true,
                List.of("Canon", "35mm"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> listingService.create(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void createListingRejectsMoreThanTenImages() {
        when(currentUserService.requireUser()).thenReturn(seller);
        when(categoryRepository.findByNameIgnoreCaseAndActiveTrue("Điện tử"))
                .thenReturn(Optional.of(TestDataFactory.category("Điện tử")));
        List<String> images = java.util.Collections.nCopies(11, "https://example.com/item.jpg");
        CreateListingRequest request = new CreateListingRequest(
                "Máy ảnh film Canon AE-1",
                "Điện tử",
                BigDecimal.valueOf(3_900_000),
                ListingCondition.USED,
                "Quận 3, TP. Hồ Chí Minh",
                "0912345678",
                images.getFirst(),
                images,
                "Máy ảnh còn hoạt động tốt, có bao da và dây đeo.",
                true,
                false,
                List.of("Canon", "35mm"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> listingService.create(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @ParameterizedTest
    @CsvSource({
            "-1, 10",
            "-1, 0",
            "-1, 101",
            "0, 0",
            "0, 101",
            "1, 0",
            "1, 101",
            "5, 101",
            "2147483647, 101",
            "-2147483648, 10",
            "-1, 1",
            "0, -1"
    })
    @Tag("TC-LST-025")
    void searchRejectsInvalidPagingParameters(int page, int size) {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> listingService.search(null, null, null, null, null, null, null, page, size));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(listingRepository);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "newer",
            "damaged",
            "unknown",
            "USED ",
            "new-condition",
            "factory-new",
            "secondhand",
            "mới 100%"
    })
    void searchRejectsUnsupportedConditionFilters(String condition) {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> listingService.search(null, null, null, condition, null, null, null, 0, 20));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(listingRepository);
    }

    @ParameterizedTest
    @CsvSource({
            "1.01, 1.00",
            "100, 99.99",
            "999999, 0",
            "0.01, 0"
    })
    @Tag("TC-LST-025")
    void searchRejectsMinimumPriceAboveMaximum(String minimum, String maximum) {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> listingService.search(
                        null,
                        null,
                        null,
                        null,
                        new BigDecimal(minimum),
                        new BigDecimal(maximum),
                        null,
                        0,
                        20));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(listingRepository);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "http://example.com/photo.jpg",
            "data:image/png;base64,abc",
            "ftp://example.com/photo.jpg",
            "/uploads/photo.jpg",
            "javascript:alert(1)",
            "https://example.com/photo with space.jpg",
            "https://",
            "",
            "https://example.com/photo\nimage.jpg",
            "blob:https://example.com/photo.jpg"
    })
    @Tag("TC-LST-007")
    void createRejectsImageValuesThatAreNotHttpsUrls(String image) {
        when(currentUserService.requireUser()).thenReturn(seller);
        when(categoryRepository.findByNameIgnoreCaseAndActiveTrue("Điện tử"))
                .thenReturn(Optional.of(TestDataFactory.category("Điện tử")));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> listingService.create(listingRequestWithImage(image)));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(listingRepository, org.mockito.Mockito.never()).save(any(Listing.class));
    }

    @Test
    @Tag("TC-LST-001")
    void newlyCreatedListingStartsPendingAndZeroPriceIsAllowedForRegularListing() {
        when(currentUserService.requireUser()).thenReturn(seller);
        when(categoryRepository.findByNameIgnoreCaseAndActiveTrue("Điện tử"))
                .thenReturn(Optional.of(TestDataFactory.category("Điện tử")));
        when(listingRepository.save(any(Listing.class))).thenAnswer(invocation -> {
            Listing saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 44L);
            return saved;
        });

        ListingResponse response = listingService.create(listingRequestWithPrice(BigDecimal.ZERO));

        assertEquals("PENDING", response.status());
        assertEquals(BigDecimal.ZERO, response.price());
        ArgumentCaptor<Listing> saved = ArgumentCaptor.forClass(Listing.class);
        verify(listingRepository).save(saved.capture());
        assertEquals(ListingStatus.PENDING, saved.getValue().getStatus());
        assertEquals("Điện tử", saved.getValue().getCategory());
        verify(listingDraftService).deleteForSeller(7L);
    }

    @Test
    @Tag("TC-LST-008")
    void createRejectsUnknownCategoryWithoutSavingListing() {
        when(currentUserService.requireUser()).thenReturn(seller);
        when(categoryRepository.findByNameIgnoreCaseAndActiveTrue("Điện tử")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> listingService.create(listingRequestWithPrice(BigDecimal.TEN)));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(listingRepository, never()).save(any(Listing.class));
        verify(listingDraftService, never()).deleteForSeller(7L);
    }

    @Test
    void serviceDoesNotApplyAnUpperPriceLimitBeyondTheDatabaseColumnPrecision() {
        BigDecimal aboveNumericPrecision = new BigDecimal("10000000000000.00");
        when(currentUserService.requireUser()).thenReturn(seller);
        when(categoryRepository.findByNameIgnoreCaseAndActiveTrue("Điện tử"))
                .thenReturn(Optional.of(TestDataFactory.category("Điện tử")));
        when(listingRepository.save(any(Listing.class))).thenAnswer(invocation -> {
            Listing saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 45L);
            return saved;
        });

        ListingResponse response = listingService.create(listingRequestWithPrice(aboveNumericPrecision));

        assertEquals(aboveNumericPrecision, response.price());
        verify(listingRepository).save(any(Listing.class));
    }

    @ParameterizedTest
    @MethodSource("listingStatuses")
    @Tag("TC-LST-027")
    void publicDetailReturnsOnlyActiveListings(ListingStatus status) {
        pendingListing.changeStatus(status, null);
        when(listingRepository.findById(41L)).thenReturn(Optional.of(pendingListing));

        if (status == ListingStatus.ACTIVE) {
            ListingResponse response = listingService.getActiveListing(41L);
            assertEquals("ACTIVE", response.status());
            assertEquals(1L, pendingListing.getViews());
        } else {
            ResponseStatusException exception = assertThrows(
                    ResponseStatusException.class, () -> listingService.getActiveListing(41L));
            assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
            assertFalse(exception.getReason().contains(pendingListing.getTitle()));
            assertEquals(0L, pendingListing.getViews());
        }
    }

    @ParameterizedTest(name = "{0} -> {1} returns {2}")
    @MethodSource("statusTransitionMatrix")
    @Tag("TC-LST-015")
    @Tag("TC-LST-016")
    @Tag("TC-LST-017")
    void patchStatusUsesCurrentStatusAndAllowedTargets(
            ListingStatus current,
            ListingStatus target,
            HttpStatus expectedStatus) {
        pendingListing.changeStatus(current, null);
        lenient().when(currentUserService.requireUser()).thenReturn(seller);
        lenient().when(listingRepository.findByIdAndSellerId(41L, 7L)).thenReturn(Optional.of(pendingListing));

        if (expectedStatus == HttpStatus.OK) {
            ListingResponse response = listingService.updateStatus(41L, target);
            assertEquals(target.name(), response.status());
            assertEquals(target, pendingListing.getStatus());
        } else {
            ResponseStatusException exception = assertThrows(
                    ResponseStatusException.class, () -> listingService.updateStatus(41L, target));
            assertEquals(expectedStatus, exception.getStatusCode());
            assertEquals(current, pendingListing.getStatus());
        }
        verify(listingRepository, never()).delete(any(Listing.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"PENDING", "EXPIRED", "DELETED"})
    @Tag("TC-LST-021")
    void deleteRejectsPendingExpiredAndDeletedListings(String currentStatus) {
        ListingStatus status = ListingStatus.valueOf(currentStatus);
        pendingListing.changeStatus(status, null);
        when(currentUserService.requireUser()).thenReturn(seller);
        when(listingRepository.findByIdAndSellerId(41L, 7L)).thenReturn(Optional.of(pendingListing));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> listingService.deleteOwnListing(41L));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals(status, pendingListing.getStatus());
        assertFalse(pendingListing.isSellerRemoved());
        verify(listingRepository, never()).delete(any(Listing.class));
        verifyNoInteractions(chatConversationRepository);
    }

    @Test
    @Tag("TC-LST-011")
    void moderationApprovesPendingListingAndChangesItsStatus() {
        when(listingRepository.findById(41L)).thenReturn(Optional.of(pendingListing));

        ListingResponse response = listingService.moderate(41L, ListingStatus.ACTIVE, null);

        assertEquals("ACTIVE", response.status());
        assertEquals(ListingStatus.ACTIVE, pendingListing.getStatus());
        verify(notificationService).notifyListingStatus(seller, pendingListing, ListingStatus.ACTIVE, null);
    }

    @Test
    @Tag("TC-LST-014")
    void rejectedPendingListingIsKeptAndCannotBeViewedPublicly() {
        when(listingRepository.findById(41L)).thenReturn(Optional.of(pendingListing));

        ListingResponse moderationResponse = listingService.moderate(41L, ListingStatus.REJECTED, "Chưa đạt yêu cầu.");
        ResponseStatusException publicLookup = assertThrows(
                ResponseStatusException.class, () -> listingService.getActiveListing(41L));

        assertEquals("REJECTED", moderationResponse.status());
        assertEquals(ListingStatus.REJECTED, pendingListing.getStatus());
        assertEquals("Chưa đạt yêu cầu.", pendingListing.getReviewReason());
        assertEquals(HttpStatus.NOT_FOUND, publicLookup.getStatusCode());
        verify(listingRepository, never()).delete(any(Listing.class));
    }

    @ParameterizedTest
    @MethodSource("alreadyModeratedStatuses")
    @Tag("TC-LST-012")
    void moderationRejectsListingsThatAreNoLongerPending(ListingStatus currentStatus) {
        pendingListing.changeStatus(currentStatus, null);
        when(listingRepository.findById(41L)).thenReturn(Optional.of(pendingListing));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> listingService.moderate(41L, ListingStatus.ACTIVE, null));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals(currentStatus, pendingListing.getStatus());
        verifyNoInteractions(notificationService);
        verify(listingRepository, never()).delete(any(Listing.class));
    }

    @Test
    @Tag("TC-LST-012")
    void moderationReturnsNotFoundForMissingListing() {
        when(listingRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> listingService.moderate(99L, ListingStatus.ACTIVE, null));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(notificationService);
    }

    @ParameterizedTest
    @MethodSource("listingStatuses")
    @Tag("TC-LST-022")
    void mineFiltersByValidStatusAndHandlesDeletedStatus(ListingStatus status) {
        when(currentUserService.requireUser()).thenReturn(seller);
        if (status != ListingStatus.DELETED) {
            when(listingRepository.findAllBySellerIdAndStatusAndSellerRemovedFalse(
                    eq(7L), eq(status), any(Pageable.class))).thenReturn(Page.empty());
        }

        Page<ListingResponse> result = listingService.getMyListings(status.name(), 0, 100);

        assertTrue(result.isEmpty());
        if (status == ListingStatus.DELETED) {
            verify(listingRepository, never()).findAllBySellerIdAndStatusAndSellerRemovedFalse(
                    eq(7L), eq(status), any(Pageable.class));
        } else {
            ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
            verify(listingRepository).findAllBySellerIdAndStatusAndSellerRemovedFalse(
                    eq(7L), eq(status), pageable.capture());
            assertEquals(100, pageable.getValue().getPageSize());
        }
    }

    @Test
    @Tag("TC-LST-022")
    void mineRejectsUnknownStatus() {
        when(currentUserService.requireUser()).thenReturn(seller);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> listingService.getMyListings("unknown", 0, 20));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(listingRepository);
    }

    @Test
    @Tag("TC-LST-022")
    void mineRejectsSizeAboveOneHundred() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> listingService.getMyListings("ACTIVE", 0, 101));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(listingRepository);
    }

    @Test
    @Tag("TC-LST-024")
    @Tag("TC-LST-026")
    void searchNormalizesKeywordCategoryLocationAndFallsBackForUnknownSort() {
        SearchCall search = captureSearch("  Canon  ", "  Điện tử ", "  Hà Nội  ", "used",
                new BigDecimal("1.00"), new BigDecimal("9.00"), "surprise", 2, 100);
        CriteriaBuilder builder = invokeSpecification(search.specification());

        verify(builder, atLeastOnce()).like(Mockito.any(Expression.class), eq("%canon%"));
        verify(builder, atLeastOnce()).like(Mockito.any(Expression.class), eq("%hà nội%"));
        verify(builder).equal(Mockito.any(Expression.class), eq("Điện tử"));
        verify(builder).equal(Mockito.any(Expression.class), eq(ListingCondition.USED));
        verify(builder).equal(Mockito.any(Expression.class), eq(ListingStatus.ACTIVE));
        verify(builder).greaterThanOrEqualTo(Mockito.any(Expression.class), eq(new BigDecimal("1.00")));
        verify(builder).lessThanOrEqualTo(Mockito.any(Expression.class), eq(new BigDecimal("9.00")));
        assertEquals(2, search.pageable().getPageNumber());
        assertEquals(100, search.pageable().getPageSize());
        assertEquals("createdAt", search.pageable().getSort().getOrderFor("createdAt").getProperty());
        assertEquals(org.springframework.data.domain.Sort.Direction.DESC,
                search.pageable().getSort().getOrderFor("createdAt").getDirection());
    }

    @Test
    void searchTreatsWhitespaceOnlyKeywordAsNoKeywordFilter() {
        SearchCall search = captureSearch(" \t ", null, null, null, null, null, "newest", 0, 20);
        CriteriaBuilder builder = invokeSpecification(search.specification());

        verify(builder, never()).like(Mockito.any(Expression.class), anyString());
        verify(builder).equal(Mockito.any(Expression.class), eq(ListingStatus.ACTIVE));
    }

    @Test
    void searchTreatsPercentAsUnescapedLikeWildcardInSpecification() {
        SearchCall search = captureSearch("%", null, null, null, null, null, "newest", 0, 20);
        CriteriaBuilder builder = invokeSpecification(search.specification());

        verify(builder).like(Mockito.any(Expression.class), eq("%%%"));
    }

    @Test
    void searchPassesVeryLongKeywordIntoSpecificationWithoutTruncation() {
        String longKeyword = "x".repeat(4096);
        SearchCall search = captureSearch(longKeyword, null, null, null, null, null, "newest", 0, 20);
        CriteriaBuilder builder = invokeSpecification(search.specification());

        verify(builder, atLeastOnce()).like(Mockito.any(Expression.class), eq("%" + longKeyword + "%"));
    }

    @Test
    void searchAllowsNegativePriceBoundsAndPassesThemToRepositorySpecification() {
        SearchCall search = captureSearch(null, null, null, null,
                new BigDecimal("-10.00"), new BigDecimal("-1.00"), "newest", 0, 20);
        CriteriaBuilder builder = invokeSpecification(search.specification());

        verify(builder).greaterThanOrEqualTo(Mockito.any(Expression.class), eq(new BigDecimal("-10.00")));
        verify(builder).lessThanOrEqualTo(Mockito.any(Expression.class), eq(new BigDecimal("-1.00")));
    }

    private SearchCall captureSearch(
            String keyword, String category, String location, String condition,
            BigDecimal minPrice, BigDecimal maxPrice, String sort, int page, int size) {
        when(listingRepository.findAll(Mockito.<Specification<Listing>>any(), any(Pageable.class)))
                .thenReturn(Page.empty());
        listingService.search(keyword, category, location, condition, minPrice, maxPrice, sort, page, size);

        @SuppressWarnings({"unchecked", "rawtypes"})
        ArgumentCaptor<Specification<Listing>> specification = (ArgumentCaptor) ArgumentCaptor.forClass(Specification.class);
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(listingRepository).findAll(specification.capture(), pageable.capture());
        return new SearchCall(specification.getValue(), pageable.getValue());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static CriteriaBuilder invokeSpecification(Specification<Listing> specification) {
        Root<Listing> root = (Root) Mockito.mock(Root.class, Answers.RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = Mockito.mock(CriteriaQuery.class);
        CriteriaBuilder builder = Mockito.mock(CriteriaBuilder.class, Answers.RETURNS_DEEP_STUBS);
        specification.toPredicate(root, query, builder);
        return builder;
    }

    private static Stream<ListingStatus> listingStatuses() {
        return Arrays.stream(ListingStatus.values());
    }

    private static Stream<ListingStatus> alreadyModeratedStatuses() {
        return Stream.of(ListingStatus.ACTIVE, ListingStatus.HIDDEN, ListingStatus.SOLD,
                ListingStatus.REJECTED, ListingStatus.EXPIRED, ListingStatus.DELETED);
    }

    private static Stream<Arguments> statusTransitionMatrix() {
        return Arrays.stream(ListingStatus.values()).flatMap(current -> Arrays.stream(ListingStatus.values())
                .map(target -> Arguments.of(current, target, transitionResponse(current, target))));
    }

    private static HttpStatus transitionResponse(ListingStatus current, ListingStatus target) {
        if (target != ListingStatus.ACTIVE && target != ListingStatus.HIDDEN) return HttpStatus.BAD_REQUEST;
        if (current == ListingStatus.ACTIVE && (target == ListingStatus.ACTIVE || target == ListingStatus.HIDDEN)) {
            return HttpStatus.OK;
        }
        if (current == ListingStatus.HIDDEN && target == ListingStatus.ACTIVE) return HttpStatus.OK;
        return HttpStatus.CONFLICT;
    }

    private record SearchCall(Specification<Listing> specification, Pageable pageable) {}

    private static CreateListingRequest listingRequestWithPrice(BigDecimal price) {
        return new CreateListingRequest(
                "Máy ảnh film Canon AE-1", "Điện tử", price, ListingCondition.USED,
                "Quận 3, TP. Hồ Chí Minh", "0912345678", "https://example.com/camera.jpg",
                List.of("https://example.com/camera.jpg"),
                "Máy ảnh còn hoạt động tốt, có bao da và dây đeo.", true, false, List.of("Canon"));
    }

    private static CreateListingRequest listingRequestWithImage(String image) {
        return new CreateListingRequest(
                "Máy ảnh film Canon AE-1",
                "Điện tử",
                BigDecimal.valueOf(3_900_000),
                ListingCondition.USED,
                "Quận 3, TP. Hồ Chí Minh",
                "0912345678",
                image,
                List.of(image),
                "Máy ảnh còn hoạt động tốt, có bao da và dây đeo.",
                true,
                false,
                List.of("Canon", "35mm"));
    }

    private static UserAccount user(String name, long id) {
        UserAccount user = new UserAccount(name, name.toLowerCase().replace(' ', '.') + "@example.com",
                "hashed", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
