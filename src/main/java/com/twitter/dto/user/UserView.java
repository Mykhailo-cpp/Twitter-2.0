package com.twitter.dto.user;

import com.twitter.model.User;

public record UserView(String username, String displayName, String bio) {

    public static UserView from(User user) {
        return new UserView(user.getUsername(), user.getDisplayName(), user.getBio());
    }
}
