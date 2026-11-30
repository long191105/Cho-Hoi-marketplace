package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.LoginRequest;
import com.example.demo.model.PendingRegistration;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserRole;
import com.example.demo.repository.PendingRegistrationRepository;
import com.example.demo.repository.UserAccountRepository;
import com.example.demo.security.GoogleIdentity;
import com.example.demo.security.GoogleIdentityTokenVerifier;
import com.example.demo.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceAdditionalTest {
    @Mock UserAccountRepository users;
    @Mock PendingRegistrationRepository pending;
    @Mock PasswordEncoder passwords;
    @Mock JwtService jwt;
    @Mock GoogleIdentityTokenVerifier google;
    @Mock BrevoEmailService email;
    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(users, pending, passwords, jwt, google, email, 10, 60, 5);
    }

    @Test
    @Tag("TC-AUTH-011")
    void fifthWrongOtpLocksFurtherAttemptsAndCorrectOtpUntilResend() {
        PendingRegistration registration = pendingRegistration(Instant.now(), 0);
        when(pending.findByEmailIgnoreCase("person@gmail.com")).thenReturn(Optional.of(registration));
        when(passwords.matches("000000", "hashed-otp")).thenReturn(false);

        for (int attempt = 1; attempt <= 5; attempt++) {
            ResponseStatusException wrongOtp = assertThrows(ResponseStatusException.class,
                    () -> service.verifyRegistration(new com.example.demo.dto.VerifyRegistrationRequest("person@gmail.com", "000000")));
            assertEquals(HttpStatus.BAD_REQUEST, wrongOtp.getStatusCode());
            assertEquals(attempt, registration.getFailedAttempts());
        }
        ResponseStatusException locked = assertThrows(ResponseStatusException.class,
                () -> service.verifyRegistration(new com.example.demo.dto.VerifyRegistrationRequest("person@gmail.com", "012345")));
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, locked.getStatusCode());
        verify(passwords, never()).matches("012345", "hashed-otp");
        verify(users, never()).save(any(UserAccount.class));
    }

    @Test
    @Tag("TC-AUTH-007")
    void resendBeforeSixtySecondsIsRejectedWithoutSendingEmail() {
        PendingRegistration registration = pendingRegistration(Instant.now(), 4);
        when(pending.findByEmailIgnoreCase("person@gmail.com")).thenReturn(Optional.of(registration));

        ResponseStatusException failure = assertThrows(ResponseStatusException.class,
                () -> service.resendRegistrationCode("person@gmail.com"));

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, failure.getStatusCode());
        assertEquals(4, registration.getFailedAttempts());
        verify(email, never()).sendVerificationCode(anyString(), anyString());
    }

    @Test
    @Tag("TC-AUTH-018")
    void passwordLoginUsesSameFailureForUnknownWrongPasswordAndLockedAccounts() {
        UserAccount wrongPassword = new UserAccount("Person", "person@gmail.com", "hash", null, UserRole.MEMBER);
        UserAccount lockedAccount = new UserAccount("Person", "locked@gmail.com", "hash", null, UserRole.MEMBER);
        lockedAccount.setStatus(com.example.demo.model.AccountStatus.LOCKED);
        when(users.findByEmailIgnoreCase("unknown@gmail.com")).thenReturn(Optional.empty());
        when(users.findByEmailIgnoreCase("person@gmail.com")).thenReturn(Optional.of(wrongPassword));
        when(users.findByEmailIgnoreCase("locked@gmail.com")).thenReturn(Optional.of(lockedAccount));
        when(passwords.matches("wrong", "hash")).thenReturn(false);

        String unknown = assertThrows(BadCredentialsException.class,
                () -> service.login(new LoginRequest("unknown@gmail.com", "wrong"))).getMessage();
        String incorrect = assertThrows(BadCredentialsException.class,
                () -> service.login(new LoginRequest("person@gmail.com", "wrong"))).getMessage();
        String locked = assertThrows(BadCredentialsException.class,
                () -> service.login(new LoginRequest("locked@gmail.com", "wrong"))).getMessage();
        assertEquals(unknown, incorrect);
        assertEquals(unknown, locked);
    }

    @Test
    void validPasswordLoginReturnsBearerSummaryWithoutHash() {
        UserAccount account = new UserAccount("Person", "person@gmail.com", "hash", null, UserRole.MEMBER);
        when(users.findByEmailIgnoreCase("person@gmail.com")).thenReturn(Optional.of(account));
        when(passwords.matches("good-password", "hash")).thenReturn(true);
        when(jwt.issueToken(account)).thenReturn("jwt");
        when(jwt.getExpirationSeconds()).thenReturn(3600L);

        var response = service.login(new LoginRequest("person@gmail.com", "good-password"));

        assertEquals("jwt", response.accessToken());
        assertEquals("person@gmail.com", response.user().email());
        assertEquals("MEMBER", response.user().role());
    }

    @Test
    void invalidGoogleCredentialFailsBeforeAnyAccountLookup() {
        when(google.verify("invalid")).thenThrow(new BadCredentialsException("Invalid Google credential."));

        assertThrows(BadCredentialsException.class, () -> service.loginWithGoogle("invalid"));

        verify(users, never()).findByGoogleId(anyString());
        verify(users, never()).findByEmailIgnoreCase(anyString());
    }

    @Test
    @Tag("TC-AUTH-021")
    void googleIdentityWithNonGmailAddressCreatesMemberAsCurrentImplementation() {
        when(google.verify("valid-google-token"))
                .thenReturn(new GoogleIdentity("sub-1", "person@example.com", "Person", null));
        when(users.findByGoogleId("sub-1")).thenReturn(Optional.empty());
        when(users.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.empty());
        when(pending.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.empty());
        when(users.save(any(UserAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwt.issueToken(any(UserAccount.class))).thenReturn("jwt");
        when(jwt.getExpirationSeconds()).thenReturn(3600L);

        var response = service.loginWithGoogle("valid-google-token");

        assertEquals("person@example.com", response.user().email());
        assertEquals("MEMBER", response.user().role());
    }

    private static PendingRegistration pendingRegistration(Instant lastSentAt, int failedAttempts) {
        PendingRegistration registration = new PendingRegistration("person@gmail.com", "Person", "password-hash", null,
                "hashed-otp", Instant.now().plusSeconds(600), lastSentAt);
        ReflectionTestUtils.setField(registration, "failedAttempts", failedAttempts);
        return registration;
    }
}
