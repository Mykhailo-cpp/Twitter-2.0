package com.twitter.dto.user;

import com.twitter.dto.follow.FollowUserView;

public record UserRowView(String username, String displayName, String bio, boolean following, boolean canFollow) {

    public static UserRowView from(FollowUserView entry, String viewerUsername) {
        return new UserRowView(
                entry.user().getUsername(),
                entry.user().getDisplayName(),
                entry.user().getBio(),
                entry.followedByViewer(),
                !entry.user().getUsername().equals(viewerUsername));
    }
}
