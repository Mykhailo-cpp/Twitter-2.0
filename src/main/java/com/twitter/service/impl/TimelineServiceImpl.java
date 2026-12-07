package com.twitter.service.impl;

import java.util.List;

import com.twitter.dto.timeline.TimelineCursor;
import com.twitter.dto.timeline.TimelinePage;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.twitter.exception.UserNotFoundException;
import com.twitter.model.Post;
import com.twitter.repository.TimelineRepository;
import com.twitter.repository.UserRepository;
import com.twitter.service.TimelineService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TimelineServiceImpl implements TimelineService {

    static final int PAGE_SIZE = 20;

    private final TimelineRepository timeline;
    private final UserRepository users;

    @Override
    @Transactional(readOnly = true)
    public TimelinePage homeTimeline(String viewerUsername, TimelineCursor cursor) {
        long viewerId = idOf(viewerUsername);
        List<Post> rows = timeline.findHomeTimeline(
                viewerId, cursor.createdAt(), cursor.id(), PageRequest.of(0, PAGE_SIZE + 1));
        return TimelinePage.of(rows, PAGE_SIZE);
    }

    @Override
    @Transactional(readOnly = true)
    public TimelinePage userPosts(String authorUsername, TimelineCursor cursor) {
        long authorId = idOf(authorUsername);
        List<Post> rows = timeline.findAuthorPosts(
                authorId, cursor.createdAt(), cursor.id(), PageRequest.of(0, PAGE_SIZE + 1));
        return TimelinePage.of(rows, PAGE_SIZE);
    }

    private long idOf(String username) {
        return users.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UserNotFoundException(username))
                .getId();
    }
}
