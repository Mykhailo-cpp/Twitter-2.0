package com.twitter.service.impl;

import java.time.Duration;

import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.twitter.config.JwtProperties;
import com.twitter.service.AuthService;
import com.twitter.service.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties properties;

    @Override
    public String login(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(username.trim(), password)
        );
        return jwtService.generateToken(authentication.getName());
    }

    @Override
    public ResponseCookie createTokenCookie(String token) {
        return ResponseCookie.from(properties.cookieName(), token)
                .httpOnly(true)
                .secure(properties.cookieSecure())
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofMinutes(properties.expirationMinutes()))
                .build();
    }

}