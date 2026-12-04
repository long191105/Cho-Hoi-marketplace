package com.example.demo.support;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.test.util.ReflectionTestUtils;

import com.example.demo.model.AccountStatus;
import com.example.demo.model.Category;
import com.example.demo.model.ChatConversation;
import com.example.demo.model.Listing;
import com.example.demo.model.ListingCondition;
import com.example.demo.model.ListingStatus;
import com.example.demo.model.UserAccount;
import com.example.demo.model.UserRole;

/** Shared fixtures for HTTP and service tests added after the infrastructure baseline. */
public final class TestDataFactory {

    private TestDataFactory() {}

    public static UserAccount member() {
        return user(UserRole.MEMBER, AccountStatus.ACTIVE);
    }

    public static UserAccount admin() {
        return user(UserRole.ADMIN, AccountStatus.ACTIVE);
    }

    public static UserAccount lockedMember() {
        return user(UserRole.MEMBER, AccountStatus.LOCKED);
    }

    public static UserAccount user(UserRole role, AccountStatus status) {
        String email = role.name().toLowerCase() + "." + status.name().toLowerCase() + "@example.invalid";
        UserAccount user = new UserAccount("Test User", email, "test-hash", null, role);
        user.setStatus(status);
        return user;
    }

    public static Category category() {
        return category("test-category");
    }

    public static Category category(String name) {
        return new Category(name, "test-" + Integer.toUnsignedString(name.toLowerCase(java.util.Locale.ROOT).hashCode(), 36));
    }

    public static Listing listing(UserAccount seller) {
        Listing listing = new Listing("Test listing", category(),
                BigDecimal.valueOf(100),
                ListingCondition.USED, "Test location", "0900000000", "https://example.invalid/image.png",
                List.of("https://example.invalid/image.png"), "Test User", "TU", "Test description",
                true, "", seller);
        listing.changeStatus(ListingStatus.ACTIVE, null);
        return listing;
    }

    public static ChatConversation conversation(Listing listing, UserAccount buyer, UserAccount seller) {
        assignIdIfMissing(buyer, 101L);
        assignIdIfMissing(seller, 102L);
        return new ChatConversation(listing, buyer, seller);
    }

    public static void assignIdIfMissing(Object entity, Long id) {
        if (ReflectionTestUtils.getField(entity, "id") == null) {
            ReflectionTestUtils.setField(entity, "id", id);
        }
    }
}
