package com.openrun.global.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final long accessExpMs;
    private final long refreshExpMs;

    public JwtTokenProvider(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-exp-min}") long accessExpMin,
            @Value("${app.jwt.refresh-exp-days}") long refreshExpDays) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpMs = accessExpMin * 60 * 1000;
        this.refreshExpMs = refreshExpDays * 24 * 60 * 60 * 1000;
    }

    public String createAccessToken(Long memberId, String role) {
        return build(memberId, role, accessExpMs);
    }

    public String createRefreshToken(Long memberId) {
        return build(memberId, null, refreshExpMs);
    }

    private String build(Long memberId, String role, long expMs) {
        Date now = new Date();
        var builder = Jwts.builder()
                .subject(String.valueOf(memberId))
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expMs))
                .signWith(key);
        if (role != null) builder.claim("role", role);
        return builder.compact();
    }

    /** 유효하면 Claims, 만료·위변조면 JwtException. */
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload();
    }
}
