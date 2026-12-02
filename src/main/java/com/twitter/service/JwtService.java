package com.twitter.service;

import java.util.Optional;

public interface JwtService {

    String generateToken(String username);

    Optional<String> validateAndGetUsername(String token);
}
