package com.twitter.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import com.twitter.exception.UserNotFoundException;
import com.twitter.model.Post;
import com.twitter.model.User;
import com.twitter.repository.TimelineRepository;
import com.twitter.repository.UserRepository;
import com.twitter.dto.timeline.TimelineCursor;
import com.twitter.dto.timeline.TimelinePage;

@ExtendWith(MockitoExtension.class)
class TimelineServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @Mock
    TimelineRepository timeline;

    @Mock
    UserRepository users;

    @InjectMocks
    TimelineServiceImpl service;

    private User anna() {
        User anna = new User("anna", "anna@example.com", "HASH", "Anna");
        ReflectionTestUtils.setField(anna, "id", 1L);
        when(users.findByUsernameIgnoreCase("anna")).thenReturn(Optional.of(anna));
        return anna;
    }

    private static List<Post> posts(User author, int count) {
        List<Post> posts = new ArrayList<>();
        for (int i = count; i >= 1; i--) {
            Post post = new Post(author, "post " + i);
            ReflectionTestUtils.setField(post, "id", (long) i);
            ReflectionTestUtils.setField(post, "createdAt", NOW.plusSeconds(i));
            posts.add(post);
        }
        return posts;
    }

    @Test
    void anExtraRowMeansThereIsANextPageAndIsNotShown() {
        User anna = anna();
        List<Post> rows = posts(anna, 21);
        when(timeline.findHomeTimeline(eq(1L), any(Instant.class), anyLong(), any(Pageable.class))).thenReturn(rows);

        TimelinePage page = service.homeTimeline("anna", TimelineCursor.START);

        assertEquals(20, page.posts().size());
        assertEquals(21L, page.posts().get(0).getId());
        assertEquals(2L, page.posts().get(19).getId());
        TimelineCursor next = page.next().orElseThrow();
        assertEquals(2L, next.id());
        assertEquals(NOW.plusSeconds(2), next.createdAt());
    }

    @Test
    void aFullPageWithNothingAfterItHasNoNextPage() {
        User anna = anna();
        when(timeline.findHomeTimeline(eq(1L), any(Instant.class), anyLong(), any(Pageable.class)))
                .thenReturn(posts(anna, 20));

        TimelinePage page = service.homeTimeline("anna", TimelineCursor.START);

        assertEquals(20, page.posts().size());
        assertTrue(page.next().isEmpty());
    }

    @Test
    void theRepositoryIsAskedForOneRowMoreThanThePageSize() {
        anna();
        when(timeline.findHomeTimeline(eq(1L), any(Instant.class), anyLong(), any(Pageable.class)))
                .thenReturn(List.of());

        service.homeTimeline("anna", TimelineCursor.START);

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(timeline).findHomeTimeline(eq(1L), any(Instant.class), anyLong(), pageable.capture());
        assertEquals(21, pageable.getValue().getPageSize());
        assertEquals(0, pageable.getValue().getPageNumber());
    }

    @Test
    void theCursorIsPassedToTheQuery() {
        anna();
        TimelineCursor cursor = new TimelineCursor(NOW, 7L);
        when(timeline.findAuthorPosts(eq(1L), eq(NOW), eq(7L), any(Pageable.class))).thenReturn(List.of());

        TimelinePage page = service.userPosts("anna", cursor);

        assertTrue(page.posts().isEmpty());
        verify(timeline).findAuthorPosts(eq(1L), eq(NOW), eq(7L), any(Pageable.class));
    }

    @Test
    void anUnknownUserHasNoTimeline() {
        when(users.findByUsernameIgnoreCase("ghost")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.homeTimeline("ghost", TimelineCursor.START));
    }
}
