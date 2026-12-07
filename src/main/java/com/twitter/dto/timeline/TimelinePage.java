package com.twitter.dto.timeline;

import java.util.List;
import java.util.Optional;

import com.twitter.model.Post;

public record TimelinePage(List<Post> posts, Optional<TimelineCursor> next) {

    public static TimelinePage of(List<Post> rows, int pageSize) {
        if (rows.size() <= pageSize) {
            return new TimelinePage(List.copyOf(rows), Optional.empty());
        }
        List<Post> page = List.copyOf(rows.subList(0, pageSize));
        Post last = page.get(pageSize - 1);
        return new TimelinePage(page, Optional.of(new TimelineCursor(last.getCreatedAt(), last.getId())));
    }
}
