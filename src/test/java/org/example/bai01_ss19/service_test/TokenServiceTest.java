package org.example.bai01_ss19.service_test;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.example.bai01_ss19.service.TokenService;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TokenServiceTest {
    private static final String SECRET_KEY = "superSecretKey";

    @Test
    void testAccessTokenExpirationTime() {
        TokenService tokenService = new TokenService();
        String token = tokenService.generateAccessToken("minh");

        Claims claims = Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();

        long issuedAt = claims.getIssuedAt().getTime();
        long expiration = claims.getExpiration().getTime();

        long duration = expiration - issuedAt;

        assertEquals(TimeUnit.MINUTES.toMillis(15), duration);
    }
}