package com.example.demo.security;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.model.UserAccount;
import com.example.demo.service.ListingService;
import com.example.demo.support.AbstractSecuredMvcTest;
import com.example.demo.support.JwtTestTokens;
import com.example.demo.support.TestDataFactory;

class SecuredMvcInfrastructureTest extends AbstractSecuredMvcTest {

    @Autowired MockMvc mockMvc;
    @Autowired JwtTestTokens tokens;
    @Autowired ListingService listingServiceMock;

    @Test
    void shouldAllowHealthAndPublicCategoriesWithoutToken() throws Exception {
        when(jdbcTemplate.queryForObject("select 1", Integer.class)).thenReturn(1);
        when(categoryService.listActive()).thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/health")).andExpect(status().isOk());
        mockMvc.perform(get("/api/categories")).andExpect(status().isOk());
    }

    @Test
    void shouldRejectProtectedRouteWithoutToken() throws Exception {
        mockMvc.perform(get("/api/listings/mine")).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldForbidMemberAndAllowAdminOnAdminRoute() throws Exception {
        UserAccount member = TestDataFactory.member();
        UserAccount admin = TestDataFactory.admin();
        when(userDetailsService.loadUserByUsername(member.getEmail())).thenReturn(member);
        when(userDetailsService.loadUserByUsername(admin.getEmail())).thenReturn(admin);
        when(listingServiceMock.adminSearch("PENDING", 0, 20)).thenReturn(Page.empty());

        mockMvc.perform(get("/api/admin/listings").header("Authorization", "Bearer " + tokens.valid(member)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/listings").header("Authorization", "Bearer " + tokens.valid(admin)))
                .andExpect(status().isOk());
    }
}
