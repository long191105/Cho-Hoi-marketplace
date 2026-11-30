package com.example.demo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.example.demo.dto.CategoryResponse;
import com.example.demo.model.AccountStatus;
import com.example.demo.model.ListingStatus;
import com.example.demo.model.UserAccount;
import com.example.demo.support.AbstractSecuredMvcTest;
import com.example.demo.support.JwtTestTokens;
import com.example.demo.support.TestDataFactory;

class AdminControllerHttpTest extends AbstractSecuredMvcTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtTestTokens tokens;

    private UserAccount admin;

    @BeforeEach
    void setUpAdmin() {
        admin = TestDataFactory.admin();
        TestDataFactory.assignIdIfMissing(admin, 102L);
        when(userDetailsService.loadUserByUsername(admin.getEmail())).thenReturn(admin);
    }

    @Test
    void adminListingsEndpointForwardsStatusAndPagination() throws Exception {
        when(listingService.adminSearch("ACTIVE", 2, 7)).thenReturn(Page.empty(PageRequest.of(2, 7)));

        mockMvc.perform(adminRequest(HttpMethod.GET, "/api/admin/listings")
                        .param("status", "ACTIVE").param("page", "2").param("size", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(2))
                .andExpect(jsonPath("$.size").value(7));

        verify(listingService).adminSearch("ACTIVE", 2, 7);
    }

    @Test
    void adminUsersEndpointFiltersAndPagesWithoutRepeatingSensitiveFieldAssertions() throws Exception {
        UserAccount member = TestDataFactory.member();
        TestDataFactory.assignIdIfMissing(member, 7L);
        Page<UserAccount> users = new PageImpl<>(List.of(member), PageRequest.of(1, 2), 3);
        when(userAccountRepository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                eq("mai"), eq("mai"), any())).thenReturn(users);
        when(listingService.countListingsBySeller(7L)).thenReturn(4L);

        mockMvc.perform(adminRequest(HttpMethod.GET, "/api/admin/users")
                        .param("keyword", "  mai  ").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].listingCount").value(4));
    }

    @Test
    void adminCanLockAndUnlockMember() throws Exception {
        UserAccount member = TestDataFactory.member();
        TestDataFactory.assignIdIfMissing(member, 7L);
        when(userAccountRepository.findById(7L)).thenReturn(Optional.of(member));
        when(userAccountRepository.save(any(UserAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(listingService.countListingsBySeller(7L)).thenReturn(2L);

        mockMvc.perform(adminRequest(HttpMethod.PATCH, "/api/admin/users/7/status")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"LOCKED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LOCKED"));
        mockMvc.perform(adminRequest(HttpMethod.PATCH, "/api/admin/users/7/status")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(userAccountRepository, org.mockito.Mockito.times(2)).save(member);
    }

    @Test
    void adminCannotLockSelfOrAnotherAdminAccount() throws Exception {
        UserAccount otherAdmin = TestDataFactory.admin();
        TestDataFactory.assignIdIfMissing(otherAdmin, 103L);
        when(userAccountRepository.findById(102L)).thenReturn(Optional.of(admin));
        when(userAccountRepository.findById(103L)).thenReturn(Optional.of(otherAdmin));
        when(userAccountRepository.save(any(UserAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(listingService.countListingsBySeller(102L)).thenReturn(0L);

        mockMvc.perform(adminRequest(HttpMethod.PATCH, "/api/admin/users/102/status")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"LOCKED\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(adminRequest(HttpMethod.PATCH, "/api/admin/users/103/status")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"LOCKED\"}"))
                .andExpect(status().isConflict());

        verify(userAccountRepository, never()).save(any(UserAccount.class));
    }

    @Test
    void invalidAccountStatusIsRejectedBeforeRepositoryLookup() throws Exception {
        mockMvc.perform(adminRequest(HttpMethod.PATCH, "/api/admin/users/7/status")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DISABLED\"}"))
                .andExpect(status().isBadRequest());

        verify(userAccountRepository, never()).findById(anyLong());
    }

    @Test
    void statsReturnCountersFromTheirSpecifiedSources() throws Exception {
        when(listingService.countByStatus(ListingStatus.ACTIVE)).thenReturn(8L);
        when(listingService.countByStatus(ListingStatus.PENDING)).thenReturn(3L);
        when(userAccountRepository.count()).thenReturn(21L);
        when(listingReportService.countOpenReports()).thenReturn(5L);

        mockMvc.perform(adminRequest(HttpMethod.GET, "/api/admin/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeListings").value(8))
                .andExpect(jsonPath("$.pendingListings").value(3))
                .andExpect(jsonPath("$.users").value(21))
                .andExpect(jsonPath("$.openReports").value(5));

        verify(listingService).countByStatus(ListingStatus.ACTIVE);
        verify(listingService).countByStatus(ListingStatus.PENDING);
        verify(userAccountRepository).count();
        verify(listingReportService).countOpenReports();
    }

    @Test
    void rejectingListingRequiresAReason() throws Exception {
        mockMvc.perform(adminRequest(HttpMethod.POST, "/api/admin/listings/41/reject")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"   \"}"))
                .andExpect(status().isBadRequest());

        verify(listingService, never()).moderate(eq(41L), eq(ListingStatus.REJECTED), any());
    }

    @Test
    void invalidListingReportActionIsRejectedAsBadRequest() throws Exception {
        mockMvc.perform(adminRequest(HttpMethod.PATCH, "/api/admin/reports/12")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"action\":\"REOPEN\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidUserReportStatusIsRejectedAsBadRequest() throws Exception {
        mockMvc.perform(adminRequest(HttpMethod.PATCH, "/api/admin/user-reports/12")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"REOPEN\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createdCategoryCanBeReadThroughThePublicCategoriesEndpoint() throws Exception {
        CategoryResponse created = new CategoryResponse(77L, "Mỹ phẩm", "my-pham");
        when(categoryService.create("Mỹ phẩm")).thenReturn(created);
        when(categoryService.listActive()).thenReturn(List.of(created));

        mockMvc.perform(adminRequest(HttpMethod.POST, "/api/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Mỹ phẩm\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(77))
                .andExpect(jsonPath("$.slug").value("my-pham"));
        mockMvc.perform(get("/api/categories").servletPath("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Mỹ phẩm"));
    }

    @Test
    void blankAndOverlongCategoryNamesAreRejected() throws Exception {
        mockMvc.perform(adminRequest(HttpMethod.POST, "/api/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(adminRequest(HttpMethod.POST, "/api/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + "x".repeat(81) + "\"}"))
                .andExpect(status().isBadRequest());

        verify(categoryService, never()).create(any());
    }

    private MockHttpServletRequestBuilder adminRequest(HttpMethod method, String path) {
        return org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request(method, path)
                .servletPath(path)
                .header("Authorization", "Bearer " + tokens.valid(admin));
    }
}
