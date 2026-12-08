package com.twitter.service.impl;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.twitter.exception.PostNotFoundException;
import com.twitter.exception.UserNotFoundException;
import com.twitter.model.PostLike;
import com.twitter.model.PostLikeId;
import com.twitter.model.User;
import com.twitter.repository.PostLikeRepository;
import com.twitter.repository.PostRepository;
import com.twitter.repository.UserRepository;
import com.twitter.service.LikeService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final PostLikeRepository likes;
    private final PostRepository posts;
    private final UserRepository users;

    @Override
    @Transactional
    public void like(String username, long postId) {
        long userId = idOf(username);
        if (!posts.existsById(postId)) {
            throw new PostNotFoundException();
        }
        PostLikeId id = new PostLikeId(userId, postId);
        if (!likes.existsById(id)) {
            likes.save(new PostLike(userId, postId));
        }
    }

    @Override
    @Transactional
    public void unlike(String username, long postId) {
        long userId = idOf(username);
        likes.findById(new PostLikeId(userId, postId)).ifPresent(likes::delete);
    }

    @Override
    public boolean isLiked(String username, long postId) {
        return likes.existsById(new PostLikeId(idOf(username), postId));
    }

    @Override
    public long likeCount(long postId) {
        return likes.countByPostId(postId);
    }

    @Override
    public Map<Long, Long> likeCounts(Collection<Long> postIds) {
        if (postIds.isEmpty()) {
            return Map.of();
        }
        return likes.countByPostIds(postIds).stream()
                .collect(Collectors.toMap(
                        PostLikeRepository.LikeCountRow::getPostId,
                        PostLikeRepository.LikeCountRow::getTotal));
    }

    @Override
    public Set<Long> likedByViewer(String username, Collection<Long> postIds) {
        if (postIds.isEmpty()) {
            return Set.of();
        }
        return likes.findLikedPostIds(idOf(username), postIds);
    }

    private long idOf(String username) {
        return users.findByUsernameIgnoreCase(username)
                .map(User::getId)
                .orElseThrow(() -> new UserNotFoundException(username));
    }
}
