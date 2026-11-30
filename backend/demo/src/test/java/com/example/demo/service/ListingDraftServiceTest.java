package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.example.demo.dto.ListingDraftRequest;
import com.example.demo.model.ListingDraft;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserRole;
import com.example.demo.repository.ListingDraftRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class ListingDraftServiceTest {

    @Mock
    private ListingDraftRepository listingDraftRepository;

    @Mock
    private CurrentUserService currentUserService;

    private ListingDraftService listingDraftService;
    private UserAccount seller;

    @BeforeEach
    void setUp() {
        listingDraftService = new ListingDraftService(listingDraftRepository, currentUserService, new ObjectMapper());
        seller = new UserAccount("Nguyen Long", "long@example.com", "hashed", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(seller, "id", 7L);
    }

    @Test
    @Tag("TC-LST-001")
    @Tag("TC-LST-023")
    void savesAndRestoresAnIncompleteDraftForTheCurrentUser() {
        ListingDraftRequest request = new ListingDraftRequest(
                "Máy ảnh",
                "Điện tử",
                "",
                null,
                "TP. Hồ Chí Minh",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                true,
                false,
                List.of(),
                null,
                1);
        when(currentUserService.requireUser()).thenReturn(seller);
        when(listingDraftRepository.findBySellerId(7L)).thenReturn(Optional.empty());

        listingDraftService.saveCurrentDraft(request);

        ArgumentCaptor<ListingDraft> savedDraft = ArgumentCaptor.forClass(ListingDraft.class);
        verify(listingDraftRepository).save(savedDraft.capture());
        when(listingDraftRepository.findBySellerId(7L)).thenReturn(Optional.of(savedDraft.getValue()));

        assertEquals(request, listingDraftService.getCurrentDraft());
    }

    @Test
    void removesTheUsersDraftAfterPublishing() {
        listingDraftService.deleteForSeller(7L);

        verify(listingDraftRepository).deleteBySellerId(7L);
    }

    @Test
    @Tag("TC-LST-023")
    void deletesTheCurrentUsersDraft() {
        when(currentUserService.requireUser()).thenReturn(seller);

        listingDraftService.deleteCurrentDraft();

        verify(listingDraftRepository).deleteBySellerId(7L);
    }

    @Test
    @Tag("TC-IDOR-003")
    void secondSellerCannotReadFirstSellersDraft() {
        UserAccount otherSeller = new UserAccount("Other", "other@example.com", "hashed", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(otherSeller, "id", 8L);
        ListingDraft draftA = new ListingDraft(seller, "{\"title\":\"A secret draft\"}", Instant.now());
        when(currentUserService.requireUser()).thenReturn(otherSeller);
        when(listingDraftRepository.findBySellerId(8L)).thenReturn(Optional.empty());

        assertEquals(null, listingDraftService.getCurrentDraft());
        assertEquals("{\"title\":\"A secret draft\"}", draftA.getContentJson());
        verify(listingDraftRepository).findBySellerId(8L);
        org.mockito.Mockito.verify(listingDraftRepository, org.mockito.Mockito.never()).findBySellerId(7L);
    }

    @Test
    @Tag("TC-IDOR-003")
    void secondSellerWritesAndDeletesOnlyTheirOwnDraft() {
        UserAccount otherSeller = new UserAccount("Other", "other@example.com", "hashed", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(otherSeller, "id", 8L);
        ListingDraft draftA = new ListingDraft(seller, "A secret draft", Instant.now());
        ListingDraftRequest request = new ListingDraftRequest(
                "B draft", null, null, null, null, null, null, null, null, null, null, null,
                false, false, List.of(), null, 1);
        when(currentUserService.requireUser()).thenReturn(otherSeller);
        when(listingDraftRepository.findBySellerId(8L)).thenReturn(Optional.empty());

        listingDraftService.saveCurrentDraft(request);
        listingDraftService.deleteCurrentDraft();

        org.mockito.ArgumentCaptor<ListingDraft> saved = org.mockito.ArgumentCaptor.forClass(ListingDraft.class);
        verify(listingDraftRepository).save(saved.capture());
        org.junit.jupiter.api.Assertions.assertEquals(otherSeller, ReflectionTestUtils.getField(saved.getValue(), "seller"));
        assertEquals("A secret draft", draftA.getContentJson());
        verify(listingDraftRepository).deleteBySellerId(8L);
        org.mockito.Mockito.verify(listingDraftRepository, org.mockito.Mockito.never()).deleteBySellerId(7L);
    }

    @Test
    @Tag("TC-LST-023")
    void savingDraftAgainOverwritesExistingDraftForTheSameSeller() {
        ListingDraftRequest firstRequest = draftRequest("First title");
        ListingDraftRequest secondRequest = draftRequest("Replacement title");
        when(currentUserService.requireUser()).thenReturn(seller);
        when(listingDraftRepository.findBySellerId(7L)).thenReturn(Optional.empty());

        listingDraftService.saveCurrentDraft(firstRequest);
        ArgumentCaptor<ListingDraft> firstSave = ArgumentCaptor.forClass(ListingDraft.class);
        verify(listingDraftRepository).save(firstSave.capture());

        when(listingDraftRepository.findBySellerId(7L)).thenReturn(Optional.of(firstSave.getValue()));
        listingDraftService.saveCurrentDraft(secondRequest);

        ArgumentCaptor<ListingDraft> saves = ArgumentCaptor.forClass(ListingDraft.class);
        verify(listingDraftRepository, org.mockito.Mockito.times(2)).save(saves.capture());
        assertEquals(secondRequest.title(), listingDraftService.getCurrentDraft().title());
        assertEquals(seller, ReflectionTestUtils.getField(saves.getAllValues().getLast(), "seller"));
    }


    @Test
    @Tag("TC-LST-023")
    void readingDraftAfterDeletionReturnsEmpty() {
        java.util.concurrent.atomic.AtomicBoolean deleted = new java.util.concurrent.atomic.AtomicBoolean(false);
        ListingDraft existing = new ListingDraft(seller, "{}", Instant.now());
        when(currentUserService.requireUser()).thenReturn(seller);
        when(listingDraftRepository.findBySellerId(7L)).thenAnswer(invocation ->
                deleted.get() ? Optional.empty() : Optional.of(existing));
        org.mockito.Mockito.doAnswer(invocation -> {
            deleted.set(true);
            return null;
        }).when(listingDraftRepository).deleteBySellerId(7L);

        listingDraftService.deleteCurrentDraft();

        assertEquals(null, listingDraftService.getCurrentDraft());
        verify(listingDraftRepository).deleteBySellerId(7L);
    }

    private static ListingDraftRequest draftRequest(String title) {
        return new ListingDraftRequest(
                title, null, null, null, null, null, null, null, null, null, null, null,
                false, false, List.of(), null, 1);
    }
}
