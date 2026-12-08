package com.twitter.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import com.twitter.exception.SelfFollowException;
import com.twitter.exception.UserNotFoundException;
import com.twitter.model.Follow;
import com.twitter.model.FollowId;
import com.twitter.model.User;
import com.twitter.repository.FollowRepository;
import com.twitter.repository.UserRepository;
import com.twitter.dto.follow.FollowUserView;

@ExtendWith(MockitoExtension.class)
class FollowServiceImplTest {

    @Mock
    FollowRepository follows;

    @Mock
    UserRepository users;

    @InjectMocks
    FollowServiceImpl service;

    private static User user(long id, String username) {
        User user = new User(username, username + "@example.com", "HASH", username);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private void givenUsers(User... people) {
        for (User person : people) {
            when(users.findByUsernameIgnoreCase(person.getUsername())).thenReturn(Optional.of(person));
        }
    }

    @Test
    void followingCreatesTheRelation() {
        givenUsers(user(1, "anna"), user(2, "bob"));
        when(follows.existsById(any(FollowId.class))).thenReturn(false);

        service.follow("anna", "bob");

        ArgumentCaptor<Follow> saved = ArgumentCaptor.forClass(Follow.class);
        verify(follows).save(saved.capture());
        assertEquals(new FollowId(1L, 2L), saved.getValue().getId());
    }

    @Test
    void followingTwiceDoesNotCreateAnotherRelation() {
        givenUsers(user(1, "anna"), user(2, "bob"));
        when(follows.existsById(any(FollowId.class))).thenReturn(true);

        service.follow("anna", "bob");

        verify(follows, never()).save(any(Follow.class));
    }

    @Test
    void youCannotFollowYourself() {
        givenUsers(user(1, "anna"));

        assertThrows(SelfFollowException.class, () -> service.follow("anna", "anna"));
        verify(follows, never()).save(any(Follow.class));
    }

    @Test
    void followingAnUnknownUserFails() {
        givenUsers(user(1, "anna"));
        when(users.findByUsernameIgnoreCase("ghost")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.follow("anna", "ghost"));
        verify(follows, never()).save(any(Follow.class));
    }

    @Test
    void unfollowingRemovesTheRelation() {
        givenUsers(user(1, "anna"), user(2, "bob"));
        Follow follow = new Follow(1L, 2L);
        when(follows.findById(new FollowId(1L, 2L))).thenReturn(Optional.of(follow));

        service.unfollow("anna", "bob");

        verify(follows).delete(follow);
    }

    @Test
    void unfollowingSomeoneYouDoNotFollowDoesNothing() {
        givenUsers(user(1, "anna"), user(2, "bob"));
        when(follows.findById(new FollowId(1L, 2L))).thenReturn(Optional.empty());

        service.unfollow("anna", "bob");

        verify(follows, never()).delete(any(Follow.class));
    }

    @Test
    void isFollowingReadsTheRelation() {
        givenUsers(user(1, "anna"), user(2, "bob"));
        when(follows.existsById(new FollowId(1L, 2L))).thenReturn(true);
        when(follows.existsById(new FollowId(2L, 1L))).thenReturn(false);

        assertTrue(service.isFollowing("anna", "bob"));
        assertFalse(service.isFollowing("bob", "anna"));
    }

    @Test
    void aFollowersListMarksWhomTheViewerAlreadyFollows() {
        User anna = user(1, "anna");
        User bob = user(2, "bob");
        User carl = user(3, "carl");
        givenUsers(anna, bob);
        when(follows.findFollowers(anyLong(), any(Pageable.class))).thenReturn(List.of(anna, carl));
        when(follows.findFollowedAmong(anyLong(), anyCollection())).thenReturn(Set.of(3L));

        List<FollowUserView> entries = service.followers("bob", "anna");

        assertEquals(2, entries.size());
        assertFalse(entries.get(0).followedByViewer());
        assertTrue(entries.get(1).followedByViewer());
    }

    @Test
    void anEmptyListDoesNotAskWhomTheViewerFollows() {
        givenUsers(user(2, "bob"));
        when(follows.findFollowers(anyLong(), any(Pageable.class))).thenReturn(List.of());

        assertTrue(service.followers("bob", "anna").isEmpty());
        verify(follows, never()).findFollowedAmong(anyLong(), anyCollection());
    }
}
