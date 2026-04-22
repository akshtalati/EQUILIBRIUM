package com.equilibrium.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Service
public class JwtService {
    private final SecretKey key;
    private final int accessMinutes;
    private final int refreshDays;

    public JwtService(@Value("${app.security.jwt-secret}") String secret,
                      @Value("${app.security.access-token-minutes}") int accessMinutes,
                      @Value("${app.security.refresh-token-days}") int refreshDays) {
        this.key = Keys.hmacShaKeyFor(secret.repeat(3).substring(0, 64).getBytes(StandardCharsets.UTF_8));
        this.accessMinutes = accessMinutes;
        this.refreshDays = refreshDays;
    }

    public String generateAccessToken(UserEntity user) {
        return token(user, Instant.now().plus(accessMinutes, ChronoUnit.MINUTES), "access");
    }

    public String generateRefreshToken(UserEntity user) {
        return token(user, Instant.now().plus(refreshDays, ChronoUnit.DAYS), "refresh");
    }

    private String token(UserEntity user, Instant exp, String type) {
        return Jwts.builder()
                .subject(user.getId().toString())
                .claims(Map.of("email", user.getEmail(), "role", user.getRole(), "type", type))
                .issuedAt(new Date())
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public UUID userId(String token) {
        return UUID.fromString(parse(token).getSubject());
    }
}
