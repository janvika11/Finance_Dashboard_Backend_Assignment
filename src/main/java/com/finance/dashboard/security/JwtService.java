package com.finance.dashboard.security;

import com.finance.dashboard.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;

/**
 * Service for JWT token generation and validation.
 * Handles creating tokens from user details and extracting claims from tokens.
 */
@Service
public class JwtService {

    private static final String SECRET_KEY = "finance_dashboard_secret_key_2024_very_long_key";
    private static final long EXPIRATION_TIME = 86400000; // 24 hours in milliseconds

    /**
     * Returns the signing key used to sign and verify JWT tokens.
     */
    private Key getSigningKey() {
        byte[] keyBytes = SECRET_KEY.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Generates a JWT token for the given user.
     * @param user the authenticated user
     * @return signed JWT token string
     */
    public String generateToken(User user) {
        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("role", user.getRole().name())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extracts email from a JWT token.
     * @param token JWT token string
     * @return email stored in token
     */
    public String extractEmail(String token) {
        return extractClaims(token).getSubject();
    }

    /**
     * Validates a JWT token against a user.
     * @param token JWT token string
     * @param user user to validate against
     * @return true if token is valid and not expired
     */
    public boolean isTokenValid(String token, User user) {
        String email = extractEmail(token);
        return email.equals(user.getEmail()) && !isTokenExpired(token);
    }

    /**
     * Checks if a JWT token has expired.
     * @param token JWT token string
     * @return true if token is expired
     */
    private boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }

    /**
     * Extracts all claims from a JWT token.
     * @param token JWT token string
     * @return Claims object containing all token data
     */
    private Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}