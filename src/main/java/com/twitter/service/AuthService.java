package com.twitter.service;

import org.springframework.http.ResponseCookie;

public interface AuthService {

    String login(String username, String password);

    ResponseCookie createTokenCookie(String token);

}