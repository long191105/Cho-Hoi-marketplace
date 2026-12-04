package com.example.demo.security;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Page;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.model.UserAccount;
import com.example.demo.service.ListingService;
import com.example.demo.support.AbstractSecuredMvcTest;
import com.example.demo.support.JwtTestTokens;
import com.example.demo.support.TestDataFactory;

class JwtHttpAuthenticationTest extends AbstractSecuredMvcTest {

    @Autowired MockMvc mockMvc;
    @Autowired JwtTestTokens tokens;
    @Autowired ListingService listings;
    private UserAccount member;
    private UserAccount admin;

    @BeforeEach
    void setUpUsers() {
        member = TestDataFactory.member();
        admin = TestDataFactory.admin();
        TestDataFactory.assignIdIfMissing(member, 101L);
        TestDataFactory.assignIdIfMissing(admin, 102L);
        when(userDetailsService.loadUserByUsername(member.getEmail())).thenReturn(member);
        when(userDetailsService.loadUserByUsername(admin.getEmail())).thenReturn(admin);
        when(listings.adminSearch("PENDING", 0, 20)).thenReturn(Page.empty());
        when(listings.search(null, null, null, null, null, null, "newest", 0, 20)).thenReturn(Page.empty());
        when(categoryService.listActive()).thenReturn(java.util.List.of());
        when(jdbcTemplate.queryForObject("select 1", Integer.class)).thenReturn(1);
    }

    @ParameterizedTest(name = "invalid bearer variant {0}")
    @MethodSource("invalidBearerHeaders")
    @Tag("TC-AUTH-024")
    void invalidOrMissingBearerIsAnonymousOnProtectedRoute(String authorization) throws Exception {
        var request = get("/api/listings/mine").servletPath("/api/listings/mine");
        if (authorization != null) request.header("Authorization", authorization);
        mockMvc.perform(request).andExpect(status().isUnauthorized());
    }

    static Stream<String> invalidBearerHeaders() {
        // Token-producing variants are added in the instance test below; this source
        // covers header absence, wrong scheme, blank bearer, and syntactically invalid text.
        return Stream.of("", "Basic some-token", "Bearer ", "Bearer definitely-not-a-jwt");
    }

    @Test
    @Tag("TC-AUTH-024")
    void missingAuthorizationHeaderIsAnonymous() throws Exception {
        mockMvc.perform(get("/api/listings/mine").servletPath("/api/listings/mine"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Tag("TC-AUTH-025")
    @Tag("TC-AUTH-026")
    void badSignatureAndExpiredTokenAreAnonymousOnProtectedRoute() throws Exception {
        mockMvc.perform(get("/api/listings/mine").servletPath("/api/listings/mine")
                        .header("Authorization", "Bearer " + tokens.badSignature(member)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/listings/mine").servletPath("/api/listings/mine")
                        .header("Authorization", "Bearer " + tokens.expired(member)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Tag("TC-AUTH-027")
    void tokenForAnEmailMissingFromDatabaseIsAnonymous() throws Exception {
        String missingEmail = "deleted@example.invalid";
        when(userDetailsService.loadUserByUsername(missingEmail))
                .thenThrow(new org.springframework.security.core.userdetails.UsernameNotFoundException(missingEmail));

        mockMvc.perform(get("/api/listings/mine").servletPath("/api/listings/mine")
                        .header("Authorization", "Bearer " + tokens.withRole(missingEmail, "MEMBER")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Tag("TC-AUTH-024")
    void invalidBearerDoesNotBreakPublicCategories() throws Exception {
        mockMvc.perform(get("/api/categories").servletPath("/api/categories")
                        .header("Authorization", "Bearer definitely-not-a-jwt"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/listings").servletPath("/api/listings")
                        .header("Authorization", "Bearer definitely-not-a-jwt"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/listings/42").servletPath("/api/listings/42")
                        .header("Authorization", "Bearer definitely-not-a-jwt"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/health").servletPath("/api/health")
                        .header("Authorization", "Bearer definitely-not-a-jwt"))
                .andExpect(status().isOk());
    }

    @Test
    @Tag("TC-AUTH-028")
    void roleClaimDoesNotGrantAdminWhenCurrentDatabaseUserIsMember() throws Exception {
        mockMvc.perform(get("/api/admin/listings").servletPath("/api/admin/listings")
                        .header("Authorization", "Bearer " + tokens.withRole(member.getEmail(), "ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    @Tag("TC-AUTH-029")
    void currentDatabaseAdminCanEnterAdminRouteWithMemberRoleClaim() throws Exception {
        mockMvc.perform(get("/api/admin/listings").servletPath("/api/admin/listings")
                        .header("Authorization", "Bearer " + tokens.withRole(admin.getEmail(), "MEMBER")))
                .andExpect(status().isOk());
    }

    @Test
    void signedTokenWithoutRoleClaimAuthenticatesWithCurrentDatabaseRole() throws Exception {
        mockMvc.perform(get("/api/auth/me").servletPath("/api/auth/me")
                        .header("Authorization", "Bearer " + tokens.withoutRole(member.getEmail())))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.role").value("MEMBER"));
    }
}
