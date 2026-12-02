package com.twitter.service.impl;

import com.twitter.config.JwtProperties;
import com.twitter.service.JwtService;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import io.jsonwebtoken.security.Keys;

@Service
public class JwtServiceImpl implements JwtService {

    private final SecretKey secretKey;

    private final Duration lifetime;

    public JwtServiceImpl(JwtProperties properties){
        byte[] secret = properties.secret().getBytes(StandardCharsets.UTF_8);
        if(secret.length < 32){
            throw new IllegalStateException("app.jwt.secret must be at least 32 bytes long");
        }
        this.secretKey = Keys.hmacShaKeyFor(secret);
        this.lifetime = Duration.ofMinutes(properties.expirationMinutes());

    }

    @Override
    public String generateToken(String username) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(lifetime)))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    @Override
    public Optional<String> validateAndGetUsername(String token) {
        try {
            String subject = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
            return Optional.ofNullable(subject);
        }
        catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
