package com.example.demo.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.model.AccountStatus;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserRole;
import com.example.demo.repository.UserAccountRepository;

@ExtendWith(MockitoExtension.class)
class AdminAccountInitializerTest {
    @Mock UserAccountRepository users;
    @Mock PasswordEncoder encoder;

    @Test
    void configuredEmailCreatesSeparateAdminWithoutOverwritingOtherEmailAccount() throws Exception {
        UserAccount unrelated = new UserAccount("Unrelated", "other@example.com", "other-hash", null, UserRole.MEMBER);
        when(users.findByEmailIgnoreCase("admin@example.com")).thenReturn(Optional.empty());
        when(encoder.encode("long-admin-password")).thenReturn("encoded-admin-password");
        when(users.save(any(UserAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
        AdminAccountInitializer initializer = new AdminAccountInitializer(users, encoder,
                " Admin@Example.com ", "long-admin-password");

        initializer.run(new DefaultApplicationArguments(new String[0]));

        ArgumentCaptor<UserAccount> saved = ArgumentCaptor.forClass(UserAccount.class);
        verify(users).save(saved.capture());
        assertEquals("admin@example.com", saved.getValue().getEmail());
        assertEquals(UserRole.ADMIN, saved.getValue().getRole());
        assertEquals("other@example.com", unrelated.getEmail());
    }

    @Test
    void matchingEmailIsPromotedActivatedAndPasswordIsSynchronized() throws Exception {
        UserAccount existing = new UserAccount("Existing", "admin@example.com", "old-hash", null, UserRole.MEMBER);
        existing.setStatus(AccountStatus.LOCKED);
        when(users.findByEmailIgnoreCase("admin@example.com")).thenReturn(Optional.of(existing));
        when(encoder.matches("long-admin-password", "old-hash")).thenReturn(false);
        when(encoder.encode("long-admin-password")).thenReturn("new-hash");
        when(users.save(existing)).thenReturn(existing);
        AdminAccountInitializer initializer = new AdminAccountInitializer(users, encoder,
                "admin@example.com", "long-admin-password");

        initializer.run(new DefaultApplicationArguments(new String[0]));

        assertEquals(UserRole.ADMIN, existing.getRole());
        assertEquals(AccountStatus.ACTIVE, existing.getStatus());
        assertEquals("new-hash", existing.getPassword());
        verify(users).save(existing);
    }

    @Test
    void matchingEmailDoesNotRehashWhenConfiguredPasswordAlreadyMatches() throws Exception {
        UserAccount existing = new UserAccount("Admin", "admin@example.com", "matching-hash", null, UserRole.ADMIN);
        when(users.findByEmailIgnoreCase("admin@example.com")).thenReturn(Optional.of(existing));
        when(encoder.matches("long-admin-password", "matching-hash")).thenReturn(true);
        when(users.save(existing)).thenReturn(existing);
        AdminAccountInitializer initializer = new AdminAccountInitializer(users, encoder,
                "admin@example.com", "long-admin-password");

        initializer.run(new DefaultApplicationArguments(new String[0]));

        verify(encoder, never()).encode("long-admin-password");
        verify(users).save(existing);
    }
}
