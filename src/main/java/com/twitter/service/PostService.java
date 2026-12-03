package com.twitter.service;

import java.util.List;

import com.twitter.model.Post;

public interface PostService {

    Post createPost(String username, String text);

    void deletePost(long postId, String username);

    List<Post> findLatestByAuthor(String username);

    long countByAuthor(String username);
}
