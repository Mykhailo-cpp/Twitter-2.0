package com.twitter.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String username) {
        super("No user named " + username);
    }
}
