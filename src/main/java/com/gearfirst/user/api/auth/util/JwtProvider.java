package com.gearfirst.user.api.auth.util;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtProvider {
    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.access-token-expire-ms}")
    private long accessTokenExpireMs;
    @Value("${jwt.refresh-token-expire-ms}")
    private long refreshTokenExpireMs;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        this.secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),
                Jwts.SIG.HS256.key().build().getAlgorithm());
    }

    /**
     * category: "access" 또는 "refresh" id: 사용자 id role: 사용자 권한 expiredMs: 만료 시간(ms)
     */
    public String createJwt(String category, Long id, String role, String email, Long expiredMs) {
        return Jwts.builder()
                .claim("category", category)
                .claim("id", id)
                .claim("role", role)
                .claim("email", email)
                .claim("authorities", java.util.Collections.singletonList(role))
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiredMs))
                .signWith(secretKey)
                .compact();
    }

    public String createAccessToken(Long id, String role, String email) {
        return createJwt("access", id, role, email, accessTokenExpireMs);
    }

    public String createRefreshToken(Long id, String role, String email) {
        return createJwt("refresh", id, role, email, refreshTokenExpireMs);
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Long getId(String token) {
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().get("id", Long.class);
    }

    public String getRole(String token) {
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload()
                .get("role", String.class);
    }

    public String getCategory(String token) {
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload()
                .get("category", String.class);
    }

    public String getEmail(String token) {
        // JJWT 0.11.x 이상에서 권장되는 방식: verifyWith + build + parseSignedClaims
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().get("email", String.class);
    }

    public boolean isExpired(String token) {
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().getExpiration()
                .before(new Date());
    }
}
