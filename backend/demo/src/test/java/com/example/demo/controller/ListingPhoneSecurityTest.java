package com.example.demo.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.dto.PhoneResponse;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserRole;
import com.example.demo.support.AbstractSecuredMvcTest;
import com.example.demo.support.JwtTestTokens;
import com.example.demo.support.TestDataFactory;

class ListingPhoneSecurityTest extends AbstractSecuredMvcTest {

    private static final long LISTING_ID = 42L;
    private static final String PHONE = "0912345678";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTestTokens tokens;

    private UserAccount member;
    private UserAccount admin;
    private UserAccount lockedMember;

    @BeforeEach
    void setUpAccounts() {
        member = TestDataFactory.member();
        admin = TestDataFactory.admin();
        lockedMember = TestDataFactory.lockedMember();
        List<UserAccount> accounts = List.of(member, admin, lockedMember);

        when(userDetailsService.loadUserByUsername(anyString())).thenAnswer(invocation -> {
            String email = invocation.getArgument(0);
            return accounts.stream()
                    .filter(account -> account.getEmail().equals(email))
                    .findFirst()
                    .orElseThrow(() -> new UsernameNotFoundException(email));
        });
        when(listingService.getSellerPhone(LISTING_ID)).thenReturn(new PhoneResponse(PHONE));
    }

    @Test
    @Tag("TC-CTC-001")
    void anonymousCannotRetrieveSellerPhone() throws Exception {
        mockMvc.perform(get("/api/listings/{id}/phone", LISTING_ID))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(not(containsString(PHONE))));

        verifyNoInteractions(listingService);
    }

    @ParameterizedTest
    @EnumSource(value = UserRole.class, names = { "MEMBER", "ADMIN" })
    @Tag("TC-CTC-003")
    void authenticatedUserCanRetrieveSellerPhone(UserRole role) throws Exception {
        UserAccount account = role == UserRole.ADMIN ? admin : member;

        mockMvc.perform(get("/api/listings/{id}/phone", LISTING_ID)
                        .header("Authorization", "Bearer " + tokens.valid(account)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value(PHONE));

        verify(listingService).getSellerPhone(LISTING_ID);
    }

    @Test
    @org.junit.jupiter.api.Tag("TC-CTC-003")
    void repeatedAuthenticatedPhoneRequestsRemainAllowed() throws Exception {
        for (int request = 0; request < 5; request++) {
            mockMvc.perform(get("/api/listings/{id}/phone", LISTING_ID)
                            .header("Authorization", "Bearer " + tokens.valid(member)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.phone").value(PHONE));
        }
    }

    @Test
    @Tag("TC-CTC-002")
    void lockedUserCannotRetrieveSellerPhone() throws Exception {
        mockMvc.perform(get("/api/listings/{id}/phone", LISTING_ID)
                        .header("Authorization", "Bearer " + tokens.valid(lockedMember)))
                .andExpect(status().isLocked())
                .andExpect(content().string(not(containsString(PHONE))));

        verifyNoInteractions(listingService);
    }
}
