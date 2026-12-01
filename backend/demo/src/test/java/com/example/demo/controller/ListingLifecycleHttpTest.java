package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import com.example.demo.dto.CreateListingRequest;
import com.example.demo.dto.ListingResponse;
import com.example.demo.model.Listing;
import com.example.demo.model.ListingStatus;
import com.example.demo.model.UserAccount;
import com.example.demo.support.AbstractSecuredMvcTest;
import com.example.demo.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

class ListingLifecycleHttpTest extends AbstractSecuredMvcTest {
    @Autowired MockMvc mockMvc;
    @Autowired com.example.demo.support.JwtTestTokens tokens;

    private UserAccount member;
    private String token;

    @BeforeEach
    void setUpAuthenticatedMember() {
        member = TestDataFactory.member();
        ReflectionTestUtils.setField(member, "id", 211L);
        token = tokens.valid(member);
        when(userDetailsService.loadUserByUsername(member.getEmail())).thenReturn(member);
    }

    @Test
    @Tag("TC-LST-001")
    void validCreatePassesValidatedRequestToServiceAndReturnsCreated() throws Exception {
        Listing listing = TestDataFactory.listing(member);
        listing.changeStatus(ListingStatus.PENDING, null);
        ReflectionTestUtils.setField(listing, "id", 212L);
        when(listingService.create(any(CreateListingRequest.class))).thenReturn(ListingResponse.from(listing));

        mockMvc.perform(post("/api/listings")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody("0.00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));

        org.mockito.ArgumentCaptor<CreateListingRequest> request =
                org.mockito.ArgumentCaptor.forClass(CreateListingRequest.class);
        verify(listingService).create(request.capture());
        assertEquals(0, request.getValue().price().compareTo(BigDecimal.ZERO));
    }

    @Test
    void createAcceptsListingWithoutContactPhone() throws Exception {
        Listing listing = TestDataFactory.listing(member);
        listing.changeStatus(ListingStatus.PENDING, null);
        ReflectionTestUtils.setField(listing, "id", 212L);
        when(listingService.create(any(CreateListingRequest.class))).thenReturn(ListingResponse.from(listing));

        mockMvc.perform(post("/api/listings")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody("10.00").replace("\"contactPhone\":\"0912345678\",", "")))
                .andExpect(status().isCreated());

        org.mockito.ArgumentCaptor<CreateListingRequest> request =
                org.mockito.ArgumentCaptor.forClass(CreateListingRequest.class);
        verify(listingService).create(request.capture());
        org.junit.jupiter.api.Assertions.assertNull(request.getValue().contactPhone());
    }

    @Test
    @Tag("TC-LST-009")
    void createRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody("10.00")))
                .andExpect(status().isUnauthorized());

        verify(listingService, never()).create(any(CreateListingRequest.class));
    }

    @Test
    @Tag("TC-LST-009")
    void lockedAccountCannotCreateListing() throws Exception {
        UserAccount locked = TestDataFactory.lockedMember();
        when(userDetailsService.loadUserByUsername(locked.getEmail())).thenReturn(locked);

        mockMvc.perform(post("/api/listings")
                        .header("Authorization", bearer(tokens.valid(locked)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody("10.00")))
                .andExpect(status().isLocked());

        verify(listingService, never()).create(any(CreateListingRequest.class));
    }

    @ParameterizedTest(name = "invalid create body: {0}")
    @Tag("TC-LST-003")
    @Tag("TC-LST-004")
    @Tag("TC-LST-005")
    @Tag("TC-LST-006")
    @MethodSource("invalidListingBodies")
    void invalidCreateFieldsAreRejectedBeforeService(String label, String body) throws Exception {
        mockMvc.perform(post("/api/listings")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verify(listingService, never()).create(any(CreateListingRequest.class));
    }

    @ParameterizedTest
    @Tag("TC-LST-018")
    @MethodSource("invalidStatusBodies")
    void invalidPatchStatusBodyReturnsBadRequest(String body) throws Exception {
        mockMvc.perform(patch("/api/listings/212/status")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verify(listingService, never()).updateStatus(any(Long.class), any(ListingStatus.class));
    }

    @Test
    @Tag("TC-LST-022")
    void mineAcceptsSizeOneHundredAndReturnsFilteredPage() throws Exception {
        when(listingService.getMyListings("ACTIVE", 0, 100)).thenReturn(org.springframework.data.domain.Page.empty(
                org.springframework.data.domain.PageRequest.of(0, 100)));

        mockMvc.perform(get("/api/listings/mine").param("status", "ACTIVE").param("size", "100")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));

        verify(listingService).getMyListings("ACTIVE", 0, 100);
    }

    @ParameterizedTest
    @Tag("TC-LST-022")
    @MethodSource("invalidMineQueries")
    void mineInvalidStatusOrOversizedPageReturnsActualHttp400(String statusValue, String sizeValue) throws Exception {
        String queryStatus = statusValue == null ? "ACTIVE" : statusValue;
        int querySize = Integer.parseInt(sizeValue);
        when(listingService.getMyListings(queryStatus, 0, querySize))
                .thenThrow(new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST));

        mockMvc.perform(get("/api/listings/mine").param("status", queryStatus).param("size", sizeValue)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Tag("TC-LST-002")
    @Tag("TC-CTC-007")
    void publicListingJsonOmitsPhoneEmailAndPasswordHash() throws Exception {
        Listing publicListing = TestDataFactory.listing(member);
        ReflectionTestUtils.setField(publicListing, "id", 213L);
        when(listingService.getActiveListing(213L)).thenReturn(ListingResponse.from(publicListing));

        mockMvc.perform(get("/api/listings/213"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(publicListing.getTitle())))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(publicListing.getContactPhone()))))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(member.getEmail()))))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("test-hash"))));
    }

    @Test
    @Tag("TC-LST-002")
    @Tag("TC-LST-024")
    void publicSearchResponseContainsOnlyActiveListingResults() throws Exception {
        Listing active = TestDataFactory.listing(member);
        ReflectionTestUtils.setField(active, "id", 214L);
        active.changeStatus(ListingStatus.ACTIVE, null);
        when(listingService.search(null, null, null, null, null, null, "newest", 0, 20))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(
                        List.of(ListingResponse.from(active)),
                        org.springframework.data.domain.PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].status").value("ACTIVE"))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("PENDING"))));
    }

    @Test
    @Tag("TC-LST-003")
    void titleWithNineCharactersReturnsActualHttp400() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody("10.00").replace("Valid listing title", "123456789")))
                .andExpect(status().isBadRequest());
        verify(listingService, never()).create(any(CreateListingRequest.class));
    }

    @Test
    @Tag("TC-LST-004")
    void descriptionWithNineteenCharactersReturnsActualHttp400() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody("10.00").replace(
                                "A sufficiently long description for this listing.", "1234567890123456789")))
                .andExpect(status().isBadRequest());
        verify(listingService, never()).create(any(CreateListingRequest.class));
    }

    @Test
    @Tag("TC-LST-018")
    void unsupportedStatusTargetsReturnActualHttp400() throws Exception {
        for (String target : List.of("SOLD", "PENDING")) {
            when(listingService.updateStatus(212L, ListingStatus.valueOf(target)))
                    .thenThrow(new org.springframework.web.server.ResponseStatusException(
                            org.springframework.http.HttpStatus.BAD_REQUEST));
            mockMvc.perform(patch("/api/listings/212/status")
                            .header("Authorization", bearer(token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"status\":\"" + target + "\"}"))
                    .andExpect(status().isBadRequest());
        }
        verify(listingService, org.mockito.Mockito.times(2))
                .updateStatus(any(Long.class), any(ListingStatus.class));
    }

    @ParameterizedTest
    @Tag("TC-LST-028")
    @MethodSource("invalidDetailIds")
    void invalidDetailIdsReturnApiErrorBadRequest(String invalidId) throws Exception {
        mockMvc.perform(get("/api/listings/{id}", invalidId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Mã tin đăng không hợp lệ."))
                .andExpect(jsonPath("$.path").value("/api/listings/" + invalidId));
    }

    private static Stream<String> invalidDetailIds() {
        return Stream.of("abc", "-1", "9223372036854775808");
    }

    private static Stream<Arguments> invalidMineQueries() {
        return Stream.of(Arguments.of("UNKNOWN", "20"), Arguments.of(null, "101"));
    }

    private static Stream<Arguments> invalidListingBodies() {
        return Stream.of(
                Arguments.of("all required fields missing", "{}"),
                Arguments.of("blank title", validBody("10.00").replace("Valid listing title", "   ")),
                Arguments.of("title longer than 150", validBody("10.00").replace(
                        "Valid listing title", "x".repeat(151))),
                Arguments.of("blank description", validBody("10.00").replace(
                        "A sufficiently long description for this listing.", "   ")),
                Arguments.of("description longer than 2000", validBody("10.00").replace(
                        "A sufficiently long description for this listing.", "x".repeat(2001))),
                Arguments.of("negative price", validBody("-0.01")),
                Arguments.of("invalid optional contact phone", validBody("10.00").replace(
                        "\"contactPhone\":\"0912345678\"", "\"contactPhone\":\"123\"")),
                Arguments.of("title shorter than minimum", validBody("10.00").replace(
                        "Valid listing title", "Short")),
                Arguments.of("description shorter than minimum", validBody("10.00").replace(
                        "A sufficiently long description for this listing.", "Too short.")),
                Arguments.of("more than ten images", validBodyWithImages(11)));
    }

    private static Stream<String> invalidStatusBodies() {
        return Stream.of("{\"status\":null}", "{\"status\":\"NOT_A_STATUS\"}");
    }

    private static String validBody(String price) {
        return "{\"title\":\"Valid listing title\",\"category\":\"Điện tử\",\"price\":" + price
                + ",\"condition\":\"USED\",\"location\":\"Test location\","
                + "\"contactPhone\":\"0912345678\",\"image\":\"https://example.com/image.jpg\","
                + "\"images\":[],\"description\":\"A sufficiently long description for this listing.\","
                + "\"negotiable\":false,\"giveaway\":false,\"specs\":[]}";
    }

    private static String validBodyWithImages(int count) {
        String urls = java.util.stream.IntStream.range(0, count)
                .mapToObj(index -> "\"https://example.com/image-" + index + ".jpg\"")
                .collect(java.util.stream.Collectors.joining(","));
        return validBody("10.00").replace("\"images\":[]", "\"images\":[" + urls + "]");
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }
}
