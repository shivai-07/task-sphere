package com.shashank.example.tasksphere.commonutility.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Utility component for all JWT operations.
 *
 * Uses JJWT 0.12.x API (Jwts.builder() / Jwts.parser()) which is the
 * current non-deprecated API.  The secret must be at least 256 bits
 * (32 characters) for HMAC-SHA256.
 */
@Slf4j
@Component
public class JwtUtil {

    /** Injected from application.properties */
    @Value("${jwt.secret}")
    private String secret;

    /** Token validity in milliseconds (default 24 h) */
    @Value("${jwt.expiration-ms:86400000}")
    private long expirationMs;

    // ─── Token Generation ────────────────────────────────────────────────────

    /**
     * Creates a signed JWT containing the user's email as the subject
     * and their role as an additional claim.
     *
     * @param email user's unique identifier
     * @param role  user's authorization role (e.g. "USER" / "ADMIN")
     * @return compact JWT string
     */
    public String generateToken(String email, String role,Long userId) {
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", role);
        extraClaims.put("userId",userId);
        return buildToken(extraClaims, email);
    }

    private String buildToken(Map<String, Object> extraClaims, String subject) {
        return Jwts.builder()
            .claims(extraClaims)
            .subject(subject)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expirationMs))
            .signWith(getSigningKey())
            .compact();
    }

    // ─── Token Validation ────────────────────────────────────────────────────

    /**
     * Returns true only if the token signature is valid AND the token
     * belongs to the supplied email AND it has not expired.
     */
    public boolean validateToken(String token, String email) {
        try {
            System.out.println(token);
            String tokenEmail = extractEmail(token);
            System.out.println(tokenEmail);
            System.out.println(tokenEmail.equals(email));
            System.out.println(!isTokenExpired(token));
            return tokenEmail.equals(email) && !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    // ─── Claim Extraction ────────────────────────────────────────────────────

    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    public Long extractUserId(String token) { return extractClaim(token, claims -> claims.get("userId", Long.class));
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
