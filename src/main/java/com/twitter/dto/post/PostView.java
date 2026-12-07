package com.twitter.dto.post;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.twitter.model.Post;

public record PostView(
        Long id,
        String text,
        String authorUsername,
        String authorDisplayName,
        String createdLabel,
        boolean mine
) {

    private static final DateTimeFormatter LABEL =
            DateTimeFormatter.ofPattern("MMM d, HH:mm", Locale.ENGLISH).withZone(ZoneId.systemDefault());

    public static PostView from(Post post, String viewerUsername) {
        String authorUsername = post.getAuthor().getUsername();
        return new PostView(
                post.getId(),
                post.getText(),
                authorUsername,
                post.getAuthor().getDisplayName(),
                LABEL.format(post.getCreatedAt()),
                authorUsername.equals(viewerUsername));
    }
}
