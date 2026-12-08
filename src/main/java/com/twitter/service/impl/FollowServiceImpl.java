package com.twitter.service.impl;

import java.util.List;
import java.util.Set;

import com.twitter.dto.follow.FollowUserView;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.twitter.exception.SelfFollowException;
import com.twitter.exception.UserNotFoundException;
import com.twitter.model.Follow;
import com.twitter.model.FollowId;
import com.twitter.model.User;
import com.twitter.repository.FollowRepository;
import com.twitter.repository.UserRepository;
import com.twitter.service.FollowService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FollowServiceImpl implements FollowService {

    private static final int LIST_LIMIT = 100;

    private final FollowRepository follows;
    private final UserRepository users;

    @Override
    @Transactional
    public void follow(String followerUsername, String targetUsername) {
        User follower = requireUser(followerUsername);
        User target = requireUser(targetUsername);
        if (follower.getId().equals(target.getId())) {
            throw new SelfFollowException();
        }
        FollowId id = new FollowId(follower.getId(), target.getId());
        if (!follows.existsById(id)) {
            follows.save(new Follow(follower.getId(), target.getId()));
        }
    }

    @Override
    @Transactional
    public void unfollow(String followerUsername, String targetUsername) {
        User follower = requireUser(followerUsername);
        User target = requireUser(targetUsername);
        follows.findById(new FollowId(follower.getId(), target.getId())).ifPresent(follows::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFollowing(String followerUsername, String targetUsername) {
        long followerId = idOf(followerUsername);
        long targetId = idOf(targetUsername);
        return follows.existsById(new FollowId(followerId, targetId));
    }

    @Override
    @Transactional(readOnly = true)
    public long countFollowers(String username) {
        return follows.countFollowers(idOf(username));
    }

    @Override
    @Transactional(readOnly = true)
    public long countFollowing(String username) {
        return follows.countFollowing(idOf(username));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FollowUserView> followers(String username, String viewerUsername) {
        List<User> people = follows.findFollowers(idOf(username), PageRequest.of(0, LIST_LIMIT));
        return withViewerFlags(people, viewerUsername);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FollowUserView> following(String username, String viewerUsername) {
        List<User> people = follows.findFollowing(idOf(username), PageRequest.of(0, LIST_LIMIT));
        return withViewerFlags(people, viewerUsername);
    }

    private List<FollowUserView> withViewerFlags(List<User> people, String viewerUsername) {
        if (people.isEmpty()) {
            return List.of();
        }
        Set<Long> followedByViewer = follows.findFollowedAmong(
                idOf(viewerUsername), people.stream().map(User::getId).toList());
        return people.stream()
                .map(person -> new FollowUserView(person, followedByViewer.contains(person.getId())))
                .toList();
    }

    private User requireUser(String username) {
        return users.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UserNotFoundException(username));
    }

    private long idOf(String username) {
        return requireUser(username).getId();
    }
}
