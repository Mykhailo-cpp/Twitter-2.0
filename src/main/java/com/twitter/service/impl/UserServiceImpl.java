package com.twitter.service.impl;

import com.twitter.dto.RegistrationRequest;
import com.twitter.exception.DuplicateFieldException;
import com.twitter.model.User;
import com.twitter.repository.UserRepository;
import com.twitter.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl (UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User registerUser(RegistrationRequest request) {
       String username = request.getUsername().trim();
       String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

       if(userRepository.existsByUsernameIgnoreCase(username)){
           throw new DuplicateFieldException("username", "This username is already in use");
       }

       if(userRepository.existsByEmailIgnoreCase(email)){
           throw new DuplicateFieldException("email", "An account with this email already exists");
       }

       String displayName = isBlank(request.getDisplayName()) ? username : request.getDisplayName().trim();

       User user = new User(username, email, passwordEncoder.encode(request.getPassword()), displayName);

       try{
           return userRepository.save(user);
       } catch (DataIntegrityViolationException ex) {
           throw new DuplicateFieldException("username", "This username or email is already taken");
       }
    }

    @Override
    @Transactional
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username);
    }
}
