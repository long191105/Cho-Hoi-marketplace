package com.example.demo.support;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.example.demo.model.UserAccount;
import com.example.demo.model.UserRole;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/** Test-only token variants signed with the isolated test secret. */
@Component
public class JwtTestTokens {

    private final String secret;
    private final long expirationMs;
    private final SecretKey signingKey;

    public JwtTestTokens(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.secret = secret;
        this.expirationMs = expirationMs;
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String valid(UserAccount user) {
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("role", user.getRole().name())
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusMillis(expirationMs)))
                .signWith(signingKey)
                .compact();
    }

    public String expired(UserAccount user) {
        Instant now = Instant.now();
        return Jwts.builder().subject(user.getEmail()).claim("role", user.getRole().name())
                .issuedAt(Date.from(now.minusSeconds(120))).expiration(Date.from(now.minusSeconds(60)))
                .signWith(signingKey).compact();
    }

    public String badSignature(UserAccount user) {
        SecretKey otherKey = Keys.hmacShaKeyFor(
                "different-test-only-secret-with-at-least-32-bytes".getBytes(StandardCharsets.UTF_8));
        return Jwts.builder().subject(user.getEmail()).claim("role", user.getRole().name())
                .issuedAt(new Date()).expiration(Date.from(Instant.now().plusSeconds(300)))
                .signWith(otherKey).compact();
    }

    public String missingRoleClaim(UserAccount user) {
        return Jwts.builder().subject(user.getEmail()).issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(300))).signWith(signingKey).compact();
    }

    public String withRole(String email, String role) {
        return Jwts.builder().subject(email).claim("role", role).issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(300))).signWith(signingKey).compact();
    }

    public String withoutRole(String email) {
        return Jwts.builder().subject(email).issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(300))).signWith(signingKey).compact();
    }

    public String member() {
        return valid(TestDataFactory.member());
    }

    public String admin() {
        return valid(TestDataFactory.admin());
    }

    public String lockedMember() {
        return valid(TestDataFactory.lockedMember());
    }

    public String forRole(UserRole role) {
        return valid(TestDataFactory.user(role, com.example.demo.model.AccountStatus.ACTIVE));
    }
}
