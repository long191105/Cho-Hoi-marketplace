package com.example.demo.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import java.net.URI;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.example.demo.model.AccountStatus;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserRole;
import com.example.demo.support.AbstractSecuredMvcTest;
import com.example.demo.support.JwtTestTokens;
import com.example.demo.support.TestDataFactory;

class SecurityRouteMatrixTest extends AbstractSecuredMvcTest {

    enum Access { PUBLIC, AUTHENTICATED, ADMIN }
    enum Actor { ANONYMOUS, MEMBER, ADMIN, LOCKED }
    record Route(String method, String path, Access access) {
        String key() { return method + " " + path; }
    }
    record Case(Route route, Actor actor) {
        @Override public String toString() { return actor + " " + route.key(); }
    }

    // Explicit policy inventory for the 49 REST operations. Test discovery below
    // compares this inventory to Spring's live handler mappings.
    private static final List<Route> ROUTES = List.of(
            route("POST", "/api/auth/google", Access.PUBLIC),
            route("POST", "/api/auth/register", Access.PUBLIC),
            route("POST", "/api/auth/register/verify", Access.PUBLIC),
            route("POST", "/api/auth/register/resend", Access.PUBLIC),
            route("POST", "/api/auth/login", Access.PUBLIC),
            route("GET", "/api/auth/me", Access.AUTHENTICATED),
            route("GET", "/api/categories", Access.PUBLIC),
            route("GET", "/api/listings", Access.PUBLIC),
            route("GET", "/api/listings/{id}", Access.PUBLIC),
            route("GET", "/api/listings/mine", Access.AUTHENTICATED),
            route("GET", "/api/listings/draft", Access.AUTHENTICATED),
            route("PUT", "/api/listings/draft", Access.AUTHENTICATED),
            route("DELETE", "/api/listings/draft", Access.AUTHENTICATED),
            route("POST", "/api/listings", Access.AUTHENTICATED),
            route("PATCH", "/api/listings/{id}/status", Access.AUTHENTICATED),
            route("DELETE", "/api/listings/{id}", Access.AUTHENTICATED),
            route("GET", "/api/listings/{id}/phone", Access.AUTHENTICATED),
            route("GET", "/api/favorites", Access.AUTHENTICATED),
            route("POST", "/api/favorites/{listingId}", Access.AUTHENTICATED),
            route("DELETE", "/api/favorites/{listingId}", Access.AUTHENTICATED),
            route("GET", "/api/chat/conversations", Access.AUTHENTICATED),
            route("POST", "/api/chat/listings/{listingId}", Access.AUTHENTICATED),
            route("GET", "/api/chat/conversations/{conversationId}/messages", Access.AUTHENTICATED),
            route("GET", "/api/chat/ice-servers", Access.AUTHENTICATED),
            route("POST", "/api/chat/conversations/{conversationId}/sold", Access.AUTHENTICATED),
            route("GET", "/api/chat/conversations/{conversationId}/reviews", Access.AUTHENTICATED),
            route("POST", "/api/chat/conversations/{conversationId}/reviews", Access.AUTHENTICATED),
            route("GET", "/api/chat/reviews/users/{userId}", Access.AUTHENTICATED),
            route("GET", "/api/users/{id}/profile", Access.PUBLIC),
            route("PUT", "/api/users/{id}/avatar", Access.AUTHENTICATED),
            route("PUT", "/api/users/{id}/follow", Access.AUTHENTICATED),
            route("DELETE", "/api/users/{id}/follow", Access.AUTHENTICATED),
            route("POST", "/api/reports", Access.AUTHENTICATED),
            route("GET", "/api/notifications", Access.AUTHENTICATED),
            route("PATCH", "/api/notifications/{id}/read", Access.AUTHENTICATED),
            route("PATCH", "/api/notifications/read-all", Access.AUTHENTICATED),
            route("GET", "/api/admin/listings", Access.ADMIN),
            route("POST", "/api/admin/listings/{id}/approve", Access.ADMIN),
            route("POST", "/api/admin/listings/{id}/reject", Access.ADMIN),
            route("GET", "/api/admin/users", Access.ADMIN),
            route("PATCH", "/api/admin/users/{id}/status", Access.ADMIN),
            route("GET", "/api/admin/reports", Access.ADMIN),
            route("PATCH", "/api/admin/reports/{id}", Access.ADMIN),
            route("GET", "/api/admin/user-reports", Access.ADMIN),
            route("PATCH", "/api/admin/user-reports/{id}", Access.ADMIN),
            route("GET", "/api/admin/stats", Access.ADMIN),
            route("GET", "/api/admin/categories", Access.ADMIN),
            route("POST", "/api/admin/categories", Access.ADMIN),
            route("GET", "/api/health", Access.PUBLIC));

    @Autowired MockMvc mockMvc;
    @Autowired JwtTestTokens tokens;
    @Autowired RequestMappingHandlerMapping handlerMapping;
    private UserAccount member;
    private UserAccount admin;
    private UserAccount locked;

    private static Route route(String method, String path, Access access) {
        return new Route(method, path, access);
    }

    @BeforeEach
    void setUpAccounts() {
        member = TestDataFactory.member();
        admin = TestDataFactory.admin();
        locked = TestDataFactory.lockedMember();
        TestDataFactory.assignIdIfMissing(member, 101L);
        TestDataFactory.assignIdIfMissing(admin, 102L);
        TestDataFactory.assignIdIfMissing(locked, 103L);
        when(userDetailsService.loadUserByUsername(anyString())).thenAnswer(invocation -> {
            String email = invocation.getArgument(0);
            if (email.equals(member.getEmail())) return member;
            if (email.equals(admin.getEmail())) return admin;
            if (email.equals(locked.getEmail())) return locked;
            throw new org.springframework.security.core.userdetails.UsernameNotFoundException(email);
        });
    }

    @Test
    @Tag("TC-AUTH-032")
    void explicitPolicyTableCoversEveryLiveRestHandlerMapping() {
        Set<String> expected = ROUTES.stream().map(Route::key).collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
        Set<String> actual = new LinkedHashSet<>();
        for (var entry : handlerMapping.getHandlerMethods().entrySet()) {
            HandlerMethod handler = entry.getValue();
            if (!handler.getBeanType().getPackageName().equals("com.example.demo.controller")) continue;
            RequestMappingInfo mapping = entry.getKey();
            var paths = mapping.getPathPatternsCondition().getPatterns();
            var methods = mapping.getMethodsCondition().getMethods();
            if (methods.isEmpty()) continue;
            paths.forEach(path -> methods.forEach(method -> actual.add(method.name() + " " + path)));
        }
        assertEquals(expected, actual, "Update the explicit route policy table when REST mappings change");
        assertEquals(49, actual.size());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("routeActorCases")
    @Tag("TC-AUTH-030")
    @Tag("TC-AUTH-031")
    void enforcesRoutePolicyWithRealSecurityFilters(Case testCase) throws Exception {
        Route route = testCase.route();
        Actor actor = testCase.actor();
        String path = concretePath(route.path());
        MockHttpServletRequestBuilder request = request(HttpMethod.valueOf(route.method()), path).servletPath(path);
        int expected;
        if (actor == Actor.ANONYMOUS) {
            expected = route.access() == Access.PUBLIC ? -1 : 401;
        } else {
            UserAccount user = actor == Actor.MEMBER ? member : actor == Actor.ADMIN ? admin : locked;
            request.header("Authorization", "Bearer " + tokens.valid(user));
            if (actor == Actor.MEMBER && route.access() == Access.ADMIN) expected = 403;
            else if (actor == Actor.LOCKED && !lockedAllowed(route)) expected = 423;
            else expected = -1;
        }

        int actual;
        try {
            actual = mockMvc.perform(request).andReturn().getResponse().getStatus();
        } catch (jakarta.servlet.ServletException handlerFailure) {
            actual = 500; // Handler mock/fixture failure is allowed by this authorization matrix.
        }
        if (expected > 0) assertEquals(expected, actual);
        else {
            assertFalse(actual == 401 || actual == 403, testCase + " returned " + actual);
            if (actor == Actor.LOCKED) assertFalse(actual == 423, testCase + " should be allowed by locked-user filter");
        }
    }

    static Stream<Case> routeActorCases() {
        return ROUTES.stream().flatMap(route -> Stream.of(Actor.values()).map(actor -> new Case(route, actor)));
    }

    private static String concretePath(String template) {
        return template.replaceAll("\\{[^/]+}", "42");
    }

    private static boolean lockedAllowed(Route route) {
        var mockRequest = new org.springframework.mock.web.MockHttpServletRequest(route.method(), concretePath(route.path()));
        mockRequest.setServletPath(concretePath(route.path()));
        return JwtAuthenticationFilter.isAllowedForLockedUser(mockRequest);
    }
}
