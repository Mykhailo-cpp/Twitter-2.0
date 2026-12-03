package com.twitter.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.twitter.service.impl.PostServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import com.twitter.exception.PostNotFoundException;
import com.twitter.model.Post;
import com.twitter.model.User;
import com.twitter.repository.PostRepository;
import com.twitter.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class PostServiceImplTest {

    @Mock
    PostRepository posts;

    @Mock
    UserRepository users;

    @InjectMocks
    PostServiceImpl service;

    private static User anna() {
        return new User("anna", "anna@example.com", "HASH", "Anna");
    }

    @Test
    void createPostTrimsTheTextAndSavesItForTheAuthor() {
        User anna = anna();
        when(users.findByUsernameIgnoreCase("anna")).thenReturn(Optional.of(anna));
        when(posts.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post saved = service.createPost("anna", "  hello pulse  ");

        assertEquals("hello pulse", saved.getText());
        assertEquals(anna, saved.getAuthor());
    }

    @Test
    void aPostOf280CharactersIsAccepted() {
        when(users.findByUsernameIgnoreCase("anna")).thenReturn(Optional.of(anna()));
        when(posts.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post saved = service.createPost("anna", "a".repeat(280));

        assertEquals(280, saved.getText().length());
    }

    @Test
    void aPostOf281CharactersIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.createPost("anna", "a".repeat(281)));
        verify(posts, never()).save(any(Post.class));
    }

    @Test
    void aBlankPostIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.createPost("anna", "   "));
        assertThrows(IllegalArgumentException.class, () -> service.createPost("anna", null));
        verify(posts, never()).save(any(Post.class));
    }

    @Test
    void anAuthorWhoDoesNotExistCannotPost() {
        when(users.findByUsernameIgnoreCase("ghost")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.createPost("ghost", "hello"));
        verify(posts, never()).save(any(Post.class));
    }

    @Test
    void theAuthorCanDeleteTheirOwnPost() {
        Post post = new Post(anna(), "bye");
        when(posts.findById(1L)).thenReturn(Optional.of(post));

        service.deletePost(1L, "anna");

        verify(posts).delete(post);
    }

    @Test
    void anotherUserCannotDeleteThePost() {
        Post post = new Post(anna(), "mine");
        when(posts.findById(1L)).thenReturn(Optional.of(post));

        assertThrows(AccessDeniedException.class, () -> service.deletePost(1L, "bob"));
        verify(posts, never()).delete(any(Post.class));
    }

    @Test
    void deletingAMissingPostIsNotFound() {
        when(posts.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PostNotFoundException.class, () -> service.deletePost(99L, "anna"));
    }
}
