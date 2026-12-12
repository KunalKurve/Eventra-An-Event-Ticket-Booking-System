package com.incubyte.booking.security;

import com.incubyte.booking.domain.User;
import com.incubyte.booking.domain.UserRole;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRET = "a-test-secret-key-that-is-at-least-32-characters";

    @Test
    void generateToken_withUserIdAndRole_canValidateSignedToken() {
        JwtService jwtService = new JwtService(SECRET);
        User user = new User("Maya Chen", "maya@example.com", "hashed-password", UserRole.ADMIN);
        UUID userId = UUID.randomUUID();
        ReflectionTestUtils.setField(user, "id", userId);

        String token = jwtService.generateToken(user);
        var claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertEquals(userId.toString(), claims.getSubject());
        assertEquals(UserRole.ADMIN.name(), claims.get("role"));
        assertTrue(jwtService.isTokenValid(token));
        assertFalse(jwtService.isTokenValid(token + "tampered"));

        String expiredToken = Jwts.builder()
                .subject(userId.toString())
                .issuedAt(Date.from(Instant.now().minusSeconds(120)))
                .expiration(Date.from(Instant.now().minusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();
        assertFalse(jwtService.isTokenValid(expiredToken));
    }
}