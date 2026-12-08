package com.twitter.service.impl;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.twitter.exception.PostNotFoundException;
import com.twitter.model.PostLike;
import com.twitter.model.PostLikeId;
import com.twitter.model.User;
import com.twitter.repository.PostLikeRepository;
import com.twitter.repository.PostRepository;
import com.twitter.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class LikeServiceImplTest {

    @Mock
    PostLikeRepository likes;

    @Mock
    PostRepository posts;

    @Mock
    UserRepository users;

    @InjectMocks
    LikeServiceImpl service;

    private void givenAnna() {
        User anna = new User("anna", "anna@example.com", "HASH", "Anna");
        ReflectionTestUtils.setField(anna, "id", 1L);
        when(users.findByUsernameIgnoreCase("anna")).thenReturn(Optional.of(anna));
    }

    @Test
    void likingCreatesTheLike() {
        givenAnna();
        when(posts.existsById(5L)).thenReturn(true);
        when(likes.existsById(new PostLikeId(1L, 5L))).thenReturn(false);

        service.like("anna", 5L);

        verify(likes).save(any(PostLike.class));
    }

    @Test
    void likingTwiceDoesNotCreateAnotherLike() {
        givenAnna();
        when(posts.existsById(5L)).thenReturn(true);
        when(likes.existsById(new PostLikeId(1L, 5L))).thenReturn(true);

        service.like("anna", 5L);

        verify(likes, never()).save(any(PostLike.class));
    }

    @Test
    void likingAMissingPostIsNotFound() {
        givenAnna();
        when(posts.existsById(9L)).thenReturn(false);

        assertThrows(PostNotFoundException.class, () -> service.like("anna", 9L));
        verify(likes, never()).save(any(PostLike.class));
    }

    @Test
    void unlikingRemovesTheLike() {
        givenAnna();
        PostLike like = new PostLike(1L, 5L);
        when(likes.findById(new PostLikeId(1L, 5L))).thenReturn(Optional.of(like));

        service.unlike("anna", 5L);

        verify(likes).delete(like);
    }

    @Test
    void unlikingWhatYouNeverLikedIsNotAnError() {
        givenAnna();
        when(likes.findById(new PostLikeId(1L, 5L))).thenReturn(Optional.empty());

        service.unlike("anna", 5L);

        verify(likes, never()).delete(any(PostLike.class));
    }

    @Test
    void anEmptyPageDoesNotQueryTheDatabase() {
        assertTrue(service.likeCounts(List.of()).isEmpty());
        assertTrue(service.likedByViewer("anna", List.of()).isEmpty());
        verify(likes, never()).countByPostIds(anyCollection());
        verify(likes, never()).findLikedPostIds(org.mockito.ArgumentMatchers.anyLong(), anyCollection());
    }
}
