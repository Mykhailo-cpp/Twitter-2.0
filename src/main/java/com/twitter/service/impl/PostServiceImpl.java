package com.twitter.service.impl;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.twitter.exception.PostNotFoundException;
import com.twitter.model.Post;
import com.twitter.model.User;
import com.twitter.repository.PostRepository;
import com.twitter.repository.UserRepository;
import com.twitter.service.PostService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private static final int PAGE_SIZE = 20;

    private final PostRepository posts;
    private final UserRepository users;

    @Override
    @Transactional
    public Post createPost(String username, String text) {
        String body = text == null ? "" : text.trim();
        if (body.isEmpty()) {
            throw new IllegalArgumentException("Post text cannot be empty");
        }
        if (body.length() > Post.MAX_LENGTH) {
            throw new IllegalArgumentException("Post text is longer than " + Post.MAX_LENGTH + " characters");
        }
        User author = users.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("No user named " + username));
        return posts.save(new Post(author, body));
    }

    @Override
    @Transactional
    public void deletePost(long postId, String username) {
        Post post = posts.findById(postId).orElseThrow(PostNotFoundException::new);
        if (!post.getAuthor().getUsername().equals(username)) {
            throw new AccessDeniedException("Only the author can delete this post");
        }
        posts.delete(post);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Post> findLatestByAuthor(String username) {
        return posts.findLatestByAuthor(
                username, PageRequest.of(0, PAGE_SIZE));
    }

    @Override
    @Transactional(readOnly = true)
    public long countByAuthor(String username) {
        return posts.countByAuthor(username);
    }
}
