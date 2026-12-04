package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.model.PendingRegistration;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserRole;
import com.example.demo.security.GoogleIdentity;
import com.example.demo.service.AuthService;
import com.example.demo.support.AbstractSecuredMvcTest;
import com.example.demo.support.JwtTestTokens;
import com.example.demo.support.TestDataFactory;

class AuthHttpContractTest extends AbstractSecuredMvcTest {

    @Autowired MockMvc mockMvc;
    @Autowired JwtTestTokens tokens;
    @Autowired AuthService authService;

    @Disabled("BUG-002: malformed JSON is handled by Spring's default resolver, not ApiExceptionHandler's ApiError format")
    @Test
    void malformedJsonUsesApiExceptionHandlerErrorFormat() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/auth/register"));
    }

    @Test
    @Tag("TC-AUTH-003")
    void uppercaseGmailDomainIsNormalizedAndOtpIsSentToLowercaseAddress() throws Exception {
        when(userAccountRepository.existsByEmailIgnoreCase("person@gmail.com")).thenReturn(false);
        when(pendingRegistrationRepository.findByEmailIgnoreCase("person@gmail.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        when(pendingRegistrationRepository.save(any(PendingRegistration.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Person\",\"email\":\"person@GMAIL.COM\",\"password\":\"password123\"}"))
                .andExpect(status().isOk());

        var pending = org.mockito.ArgumentCaptor.forClass(PendingRegistration.class);
        verify(pendingRegistrationRepository).save(pending.capture());
        assertEquals("person@gmail.com", pending.getValue().getEmail());
        var otp = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(brevoEmailService).sendVerificationCode(org.mockito.ArgumentMatchers.eq("person@gmail.com"), otp.capture());
        assertTrue(otp.getValue().matches("[0-9]{6}"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{\"email\":\"bad\",\"fullName\":\"A\",\"password\":\"short\"}",
            "{\"email\":\"person@gmail.com\",\"fullName\":\"\",\"password\":\"password123\"}",
            "{\"email\":\"person@gmail.com\",\"fullName\":\"Person\",\"password\":\"short\"}",
            "{\"email\":\"person@gmail.com\",\"fullName\":\"Person\",\"password\":\"password123\",\"phone\":\"123\"}"
    })
    @Tag("TC-AUTH-006")
    void shouldReturnApiValidationErrorForInvalidRegistrationBody(String body) throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/auth/register"));
        verify(userAccountRepository, never()).existsByEmailIgnoreCase(anyString());
        verify(brevoEmailService, never()).sendVerificationCode(anyString(), anyString());
    }

    @Test
    @Tag("TC-AUTH-006")
    void invalidRegistrationResponseDoesNotExposeCredentialsOrOtp() throws Exception {
        String body = mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Person\",\"email\":\"person@gmail.com\",\"password\":\"super-secret-password\",\"phone\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andReturn().getResponse().getContentAsString();

        assertFalse(body.contains("super-secret-password"));
        assertFalse(body.contains("hashed:"));
        assertFalse(body.matches("(?s).*\\b[0-9]{6}\\b.*"));
        verify(pendingRegistrationRepository, never()).save(any(PendingRegistration.class));
        verify(brevoEmailService, never()).sendVerificationCode(anyString(), anyString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"person@example.com", "a@gmail.com.evil.com", "person@sub.gmail.com", " person@gmail.com "})
    @Tag("TC-AUTH-002")
    @Tag("TC-AUTH-004")
    void shouldReturnBadRequestForNonGmailRegistrationAndNotSendOtp(String email) throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Person\",\"email\":\"" + email + "\",\"password\":\"password123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/auth/register"));
        verify(userAccountRepository, never()).existsByEmailIgnoreCase(anyString());
        verify(brevoEmailService, never()).sendVerificationCode(anyString(), anyString());
    }

    @Test
    @Tag("TC-AUTH-001")
    void shouldRegisterAndEmailOtpToNormalizedAddressWithoutExposingCredentials() throws Exception {
        when(userAccountRepository.existsByEmailIgnoreCase("person@gmail.com")).thenReturn(false);
        when(pendingRegistrationRepository.findByEmailIgnoreCase("person@gmail.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenAnswer(invocation -> "hashed:" + invocation.getArgument(0));
        when(pendingRegistrationRepository.save(any(PendingRegistration.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        String body = mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Person\",\"email\":\"Person@Gmail.com\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        var recipient = org.mockito.ArgumentCaptor.forClass(String.class);
        var otp = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(brevoEmailService).sendVerificationCode(recipient.capture(), otp.capture());
        assertEquals("person@gmail.com", recipient.getValue());
        assertTrue(otp.getValue().matches("[0-9]{6}"));
        assertFalse(body.contains("password123"));
        assertFalse(body.contains("hashed:"));
        assertFalse(body.contains(otp.getValue()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "1234567", "12a456"})
    @Tag("TC-AUTH-013")
    void shouldRejectOtpThatIsNotExactlySixDigits(String otp) throws Exception {
        mockMvc.perform(post("/api/auth/register/verify").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"person@gmail.com\",\"otp\":\"" + otp + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        verify(pendingRegistrationRepository, never()).findByEmailIgnoreCase(anyString());
    }

    @Test
    @Tag("TC-AUTH-014")
    void sixDigitOtpWithLeadingZeroPassesHttpValidation() throws Exception {
        PendingRegistration registration = pending(Instant.now(), 0);
        when(pendingRegistrationRepository.findByEmailIgnoreCase("person@gmail.com")).thenReturn(Optional.of(registration));
        when(passwordEncoder.matches("012345", "hashed-otp")).thenReturn(false);

        mockMvc.perform(post("/api/auth/register/verify").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"person@gmail.com\",\"otp\":\"012345\"}"))
                .andExpect(status().isBadRequest());
        verify(passwordEncoder).matches("012345", "hashed-otp");
        assertEquals(1, registration.getFailedAttempts());
    }

    @Test
    @Tag("TC-AUTH-011")
    void fifthWrongOtpLocksFurtherHttpVerificationUntilResend() throws Exception {
        PendingRegistration registration = pending(Instant.now().minusSeconds(61), 0);
        when(pendingRegistrationRepository.findByEmailIgnoreCase("person@gmail.com")).thenReturn(Optional.of(registration));
        when(passwordEncoder.matches("000000", "hashed-otp")).thenReturn(false);

        for (int attempt = 0; attempt < 5; attempt++) {
            mockMvc.perform(post("/api/auth/register/verify").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"person@gmail.com\",\"otp\":\"000000\"}"))
                    .andExpect(status().isBadRequest());
        }
        assertEquals(5, registration.getFailedAttempts());
        mockMvc.perform(post("/api/auth/register/verify").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"person@gmail.com\",\"otp\":\"000000\"}"))
                .andExpect(status().isTooManyRequests());
        mockMvc.perform(post("/api/auth/register/verify").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"person@gmail.com\",\"otp\":\"012345\"}"))
                .andExpect(status().isTooManyRequests());
        verify(passwordEncoder, never()).matches("012345", "hashed-otp");
    }

    @Test
    @Tag("TC-AUTH-007")
    void resendBeforeSixtySecondsReturns429AndDoesNotSendEmail() throws Exception {
        when(pendingRegistrationRepository.findByEmailIgnoreCase("person@gmail.com"))
                .thenReturn(Optional.of(pending(Instant.now(), 2)));

        mockMvc.perform(post("/api/auth/register/resend").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"person@gmail.com\"}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.status").value(429))
                .andExpect(jsonPath("$.path").value("/api/auth/register/resend"));
        verify(brevoEmailService, never()).sendVerificationCode(anyString(), anyString());
    }

    @Test
    @Tag("TC-AUTH-008")
    void resendAfterSixtySecondsSendsNewOtpAndResetsFailedCounter() throws Exception {
        PendingRegistration registration = pending(Instant.now().minusSeconds(61), 4);
        when(pendingRegistrationRepository.findByEmailIgnoreCase("person@gmail.com")).thenReturn(Optional.of(registration));
        when(passwordEncoder.encode(anyString())).thenAnswer(invocation -> "hashed:" + invocation.getArgument(0));
        when(pendingRegistrationRepository.save(registration)).thenReturn(registration);

        mockMvc.perform(post("/api/auth/register/resend").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"person@gmail.com\"}"))
                .andExpect(status().isOk());
        var otp = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(brevoEmailService).sendVerificationCode(org.mockito.ArgumentMatchers.eq("person@gmail.com"), otp.capture());
        assertTrue(otp.getValue().matches("[0-9]{6}"));
        assertEquals(0, registration.getFailedAttempts());
    }

    @Test
    @Tag("TC-AUTH-016")
    @Tag("TC-AUTH-017")
    void badPasswordAndUnknownEmailHaveSameLoginErrorAndDoNotExposeHash() throws Exception {
        UserAccount known = new UserAccount("Person", "known@gmail.com", "stored-hash", null, UserRole.MEMBER);
        when(userAccountRepository.findByEmailIgnoreCase("known@gmail.com")).thenReturn(Optional.of(known));
        when(userAccountRepository.findByEmailIgnoreCase("unknown@gmail.com")).thenReturn(Optional.empty());
        when(passwordEncoder.matches("wrong-password", "stored-hash")).thenReturn(false);

        String knownBody = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"known@gmail.com\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();
        String unknownBody = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"unknown@gmail.com\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();
        assertEquals(jsonMessage(knownBody), jsonMessage(unknownBody));
        assertFalse(knownBody.contains("known@gmail.com"));
        assertFalse(unknownBody.contains("unknown@gmail.com"));
        assertFalse(knownBody.contains("stored-hash"));
    }

    @Test
    @Tag("TC-AUTH-015")
    void correctPasswordReturnsBearerAndSummaryWithoutPasswordHash() throws Exception {
        UserAccount member = TestDataFactory.member();
        when(userAccountRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(passwordEncoder.matches("correct-password", "test-hash")).thenReturn(true);

        String body = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + member.getEmail() + "\",\"password\":\"correct-password\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value(member.getEmail()))
                .andReturn().getResponse().getContentAsString();
        assertFalse(body.contains("test-hash"));
        assertFalse(body.contains("correct-password"));
    }

    @Test
    @Tag("TC-AUTH-018")
    void lockedPasswordAccountReturns401AsImplemented() throws Exception {
        UserAccount locked = TestDataFactory.lockedMember();
        when(userAccountRepository.findByEmailIgnoreCase(locked.getEmail())).thenReturn(Optional.of(locked));
        when(passwordEncoder.matches("correct-password", "test-hash")).thenReturn(true);

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + locked.getEmail() + "\",\"password\":\"correct-password\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Tag("TC-AUTH-020")
    void invalidGoogleCredentialIsUnauthorized() throws Exception {
        when(googleIdentityTokenVerifier.verify("invalid-token"))
                .thenThrow(new BadCredentialsException("Google credential is invalid."));

        mockMvc.perform(post("/api/auth/google").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"credential\":\"invalid-token\"}"))
                .andExpect(status().isUnauthorized());
        verify(userAccountRepository, never()).findByGoogleId(anyString());
    }

    @Test
    @Tag("TC-AUTH-021")
    void googleLoginAcceptsVerifiedNonGmailIdentityAsImplemented() throws Exception {
        when(googleIdentityTokenVerifier.verify("valid-google-token"))
                .thenReturn(new GoogleIdentity("google-sub", "person@example.com", "Person", null));
        when(userAccountRepository.findByGoogleId("google-sub")).thenReturn(Optional.empty());
        when(userAccountRepository.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.empty());
        when(pendingRegistrationRepository.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.empty());
        when(userAccountRepository.save(any(UserAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String body = mockMvc.perform(post("/api/auth/google").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"credential\":\"valid-google-token\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value("person@example.com"))
                .andReturn().getResponse().getContentAsString();
        assertFalse(body.contains("password"));
    }

    @Test
    @Tag("TC-AUTH-019")
    void googleLoginCreatesVerifiedMemberAndReturnsJwt() throws Exception {
        when(googleIdentityTokenVerifier.verify("valid-google-token"))
                .thenReturn(new GoogleIdentity("new-google-sub", "newperson@gmail.com", "New Person", null));
        when(userAccountRepository.findByGoogleId("new-google-sub")).thenReturn(Optional.empty());
        when(userAccountRepository.findByEmailIgnoreCase("newperson@gmail.com")).thenReturn(Optional.empty());
        when(pendingRegistrationRepository.findByEmailIgnoreCase("newperson@gmail.com")).thenReturn(Optional.empty());

        String body = mockMvc.perform(post("/api/auth/google").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"credential\":\"valid-google-token\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value("newperson@gmail.com"))
                .andExpect(jsonPath("$.user.role").value("MEMBER"))
                .andReturn().getResponse().getContentAsString();

        assertFalse(body.contains("password"));
        var savedAccount = org.mockito.ArgumentCaptor.forClass(UserAccount.class);
        verify(userAccountRepository).save(savedAccount.capture());
        assertEquals("new-google-sub", savedAccount.getValue().getGoogleId());
        assertTrue(savedAccount.getValue().isEmailVerified());
    }

    @Test
    void googleLoginLinksExistingPasswordAccountAndPreservesItsHash() throws Exception {
        UserAccount existing = new UserAccount("Existing Name", "person@gmail.com", "existing-password-hash", null, UserRole.MEMBER);
        when(googleIdentityTokenVerifier.verify("valid-google-token"))
                .thenReturn(new GoogleIdentity("google-sub", "person@gmail.com", "Google Name", "https://example.invalid/avatar.png"));
        when(userAccountRepository.findByGoogleId("google-sub")).thenReturn(Optional.empty());
        when(userAccountRepository.findByEmailIgnoreCase("person@gmail.com")).thenReturn(Optional.of(existing));
        when(userAccountRepository.save(existing)).thenReturn(existing);

        String body = mockMvc.perform(post("/api/auth/google").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"credential\":\"valid-google-token\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value("person@gmail.com"))
                .andReturn().getResponse().getContentAsString();
        assertEquals("existing-password-hash", existing.getPassword());
        assertFalse(body.contains("existing-password-hash"));
        assertEquals("google-sub", existing.getGoogleId());
    }

    @Test
    @Tag("TC-AUTH-023")
    void currentUserRequiresTokenAndReturnsOnlyTheAuthenticatedAccountSummary() throws Exception {
        UserAccount member = TestDataFactory.member();
        when(userDetailsService.loadUserByUsername(member.getEmail())).thenReturn(member);

        mockMvc.perform(get("/api/auth/me").servletPath("/api/auth/me"))
                .andExpect(status().isUnauthorized());
        String body = mockMvc.perform(get("/api/auth/me").servletPath("/api/auth/me")
                        .header("Authorization", "Bearer " + tokens.valid(member)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(member.getEmail()))
                .andReturn().getResponse().getContentAsString();
        assertFalse(body.contains("test-hash"));
        assertFalse(body.contains("password"));
    }

    private static PendingRegistration pending(Instant lastSent, int failedAttempts) {
        PendingRegistration pending = new PendingRegistration("person@gmail.com", "Person", "password-hash", null,
                "hashed-otp", Instant.now().plusSeconds(600), lastSent);
        ReflectionTestUtils.setField(pending, "failedAttempts", failedAttempts);
        return pending;
    }

    private static String jsonMessage(String body) {
        return body.substring(body.indexOf("\"message\":") + 10, body.indexOf(",\"path\""));
    }
}
