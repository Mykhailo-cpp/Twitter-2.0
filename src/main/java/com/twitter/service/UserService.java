package com.twitter.service;

import com.twitter.dto.auth.RegistrationRequest;
import com.twitter.model.User;

import java.util.Optional;

public interface UserService {

    User registerUser(RegistrationRequest request);

    Optional<User> findByUsername(String username);
}
