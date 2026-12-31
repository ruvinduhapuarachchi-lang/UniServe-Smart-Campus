package com.uniserve.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

// Creates and reads the login token
@Service
public class JwtService {

    private final SecretKey key;

    public JwtService(@Value("${jwt.secret:}") String secret) {
        if (secret.length() < 32) {
            throw new IllegalStateException("Add jwt.secret (32+ characters) to secret.properties");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String createToken(int userId, int tokenVersion) {
        long now = System.currentTimeMillis();

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("version", tokenVersion)
                .issuedAt(new Date(now))
                .expiration(new Date(now + Duration.ofHours(2).toMillis()))
                .signWith(key)
                .compact();
    }

    // Throws an exception if the token is fake or expired
    public Claims readToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
