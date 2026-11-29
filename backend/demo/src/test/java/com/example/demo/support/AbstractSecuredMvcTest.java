package com.example.demo.support;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.demo.controller.AdminController;
import com.example.demo.controller.AuthController;
import com.example.demo.controller.CategoryController;
import com.example.demo.controller.ChatController;
import com.example.demo.controller.FavoriteController;
import com.example.demo.controller.HealthController;
import com.example.demo.controller.ListingController;
import com.example.demo.controller.ApiExceptionHandler;
import com.example.demo.controller.NotificationController;
import com.example.demo.controller.ReportController;
import com.example.demo.controller.UserProfileController;
import com.example.demo.security.JwtAuthenticationFilter;
import com.example.demo.security.JwtService;
import com.example.demo.security.MarketplaceUserDetailsService;
import com.example.demo.security.SecurityConfig;
import com.example.demo.security.GoogleIdentityTokenVerifier;
import com.example.demo.repository.UserAccountRepository;
import com.example.demo.service.CategoryService;
import com.example.demo.service.ListingReportService;
import com.example.demo.service.ListingService;
import com.example.demo.service.ListingDraftService;
import com.example.demo.service.UserReportService;
import com.example.demo.service.ChatService;
import com.example.demo.service.CallIceServerService;
import com.example.demo.service.FavoriteService;
import com.example.demo.service.UserNotificationService;
import com.example.demo.service.UserProfileService;
import com.example.demo.service.AuthService;
import com.example.demo.service.BrevoEmailService;
import com.example.demo.repository.PendingRegistrationRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@WebMvcTest(controllers = {HealthController.class, CategoryController.class,
        ListingController.class, AdminController.class, AuthController.class, FavoriteController.class,
        ChatController.class, UserProfileController.class, NotificationController.class, ReportController.class})
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtService.class, AuthService.class,
        ApiExceptionHandler.class, JwtTestTokens.class})
@ActiveProfiles("test")
public abstract class AbstractSecuredMvcTest {

    @MockitoBean protected MarketplaceUserDetailsService userDetailsService;
    @MockitoBean protected JdbcTemplate jdbcTemplate;
    @MockitoBean protected CategoryService categoryService;
    @MockitoBean protected ListingService listingService;
    @MockitoBean protected ListingDraftService listingDraftService;
    @MockitoBean protected ListingReportService listingReportService;
    @MockitoBean protected UserReportService userReportService;
    @MockitoBean protected UserAccountRepository userAccountRepository;
    @MockitoBean protected PendingRegistrationRepository pendingRegistrationRepository;
    @MockitoBean protected PasswordEncoder passwordEncoder;
    @MockitoBean protected GoogleIdentityTokenVerifier googleIdentityTokenVerifier;
    @MockitoBean protected BrevoEmailService brevoEmailService;
    @MockitoBean protected FavoriteService favoriteService;
    @MockitoBean protected ChatService chatService;
    @MockitoBean protected CallIceServerService callIceServerService;
    @MockitoBean protected UserProfileService userProfileService;
    @MockitoBean protected UserNotificationService userNotificationService;
}
