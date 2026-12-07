package com.twitter.dto.follow;

import com.twitter.model.User;

public record FollowUserView(User user, boolean followedByViewer) {
}
