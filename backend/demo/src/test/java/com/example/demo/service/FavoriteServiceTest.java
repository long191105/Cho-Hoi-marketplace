package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import com.example.demo.model.Favorite;
import com.example.demo.model.Listing;
import com.example.demo.support.TestDataFactory;
import com.example.demo.model.ListingCondition;
import com.example.demo.model.ListingStatus;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserRole;
import com.example.demo.repository.FavoriteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {
    @Mock FavoriteRepository favoriteRepository;
    @Mock ListingService listingService;
    @Mock CurrentUserService currentUserService;
    FavoriteService service;
    UserAccount userA;
    UserAccount userB;
    Listing listingA;

    @BeforeEach void setUp() {
        service = new FavoriteService(favoriteRepository, listingService, currentUserService);
        userA = user(1L, "A");
        userB = user(2L, "B");
        listingA = new Listing("A private favorite", TestDataFactory.category("Other"), java.math.BigDecimal.ONE, ListingCondition.USED,
                "Somewhere", null, "https://example.com/a.jpg", "A", "A", "", false, "", userA);
        ReflectionTestUtils.setField(listingA, "id", 11L);
        listingA.changeStatus(ListingStatus.ACTIVE, null);
    }

    @Test
    @Tag("TC-IDOR-004")
    void listReturnsOnlyFavoritesOwnedByCurrentUser() {
        when(currentUserService.requireUser()).thenReturn(userB);
        when(favoriteRepository.findAllByUserIdOrderByCreatedAtDesc(2L)).thenReturn(List.of());

        assertEquals(List.of(), service.list());
        verify(favoriteRepository).findAllByUserIdOrderByCreatedAtDesc(2L);
        verify(favoriteRepository, never()).findAllByUserIdOrderByCreatedAtDesc(1L);
    }

    @Test
    @Tag("TC-IDOR-004")
    void removingListingFavoriteOnlyDeletesCurrentUsersFavorite() {
        when(currentUserService.requireUser()).thenReturn(userB);
        when(favoriteRepository.findByUserIdAndListingId(2L, 11L)).thenReturn(Optional.empty());

        service.remove(11L);

        verify(favoriteRepository).findByUserIdAndListingId(2L, 11L);
        verify(favoriteRepository, never()).delete(any(Favorite.class));
    }

    @Test
    @Tag("TC-IDOR-004")
    void cannotAddFavoriteForListingThatIsNotActive() {
        when(currentUserService.requireUser()).thenReturn(userB);
        when(favoriteRepository.existsByUserIdAndListingId(2L, 11L)).thenReturn(false);
        when(listingService.getListingForFavorite(11L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tin đăng."));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.add(11L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(favoriteRepository, never()).save(any(Favorite.class));
    }

    private static UserAccount user(long id, String name) {
        UserAccount user = new UserAccount(name, name.toLowerCase() + "@example.com", "hash", null, UserRole.MEMBER);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
