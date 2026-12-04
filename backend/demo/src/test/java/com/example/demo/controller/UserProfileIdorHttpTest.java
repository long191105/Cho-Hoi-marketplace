package com.example.demo.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.dto.UserProfileResponse;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserRole;
import com.example.demo.support.AbstractSecuredMvcTest;
import com.example.demo.support.JwtTestTokens;
import com.example.demo.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

class UserProfileIdorHttpTest extends AbstractSecuredMvcTest {
    @Autowired MockMvc mockMvc;
    @Autowired JwtTestTokens jwtTestTokens;

    private UserAccount tokenUser;
    private String token;

    @BeforeEach
    void setUpTokenUser() {
        tokenUser = TestDataFactory.member();
        ReflectionTestUtils.setField(tokenUser, "id", 41L);
        token = jwtTestTokens.valid(tokenUser);
        when(userDetailsService.loadUserByUsername(tokenUser.getEmail())).thenReturn(tokenUser);
    }

    @Test
    void profileControllerPassesAuthenticatedPrincipalAlongsideRequestedProfileId() throws Exception {
        when(userProfileService.getProfile(eq(99L), eq(tokenUser)))
                .thenReturn(new UserProfileResponse(99L, "Other", null, 0, false, false));

        mockMvc.perform(get("/api/users/99/profile").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        verify(userProfileService).getProfile(99L, tokenUser);
    }

    @Test
    void avatarRouteKeepsOtherPathIdAsTargetWhileTokenAuthenticatesCaller() throws Exception {
        when(userProfileService.updateAvatar(99L, "https://example.com/avatar.png"))
                .thenReturn(new UserProfileResponse(99L, "Other", "https://example.com/avatar.png", 0, false, false));

        mockMvc.perform(put("/api/users/99/avatar")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"avatarUrl\":\"https://example.com/avatar.png\"}"))
                .andExpect(status().isOk());

        verify(userProfileService).updateAvatar(99L, "https://example.com/avatar.png");
        verify(userDetailsService).loadUserByUsername(tokenUser.getEmail());
    }

    @Test
    void followRouteUsesPathIdAsFollowTargetAndTokenForAuthentication() throws Exception {
        when(userProfileService.follow(99L)).thenReturn(new UserProfileResponse(99L, "Other", null, 1, true, false));

        mockMvc.perform(put("/api/users/99/follow").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        verify(userProfileService).follow(99L);
        verify(userDetailsService).loadUserByUsername(tokenUser.getEmail());
    }

    @Test
    void unfollowRouteUsesPathIdAsFollowTargetAndTokenForAuthentication() throws Exception {
        when(userProfileService.unfollow(99L)).thenReturn(new UserProfileResponse(99L, "Other", null, 0, false, false));

        mockMvc.perform(delete("/api/users/99/follow").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        verify(userProfileService).unfollow(99L);
        verify(userDetailsService).loadUserByUsername(tokenUser.getEmail());
    }
}
