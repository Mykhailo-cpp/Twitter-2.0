package com.twitter.service;

import com.twitter.dto.follow.FollowUserView;

import java.util.List;

public interface FollowService {

    void follow(String followerUsername, String targetUsername);

    void unfollow(String followerUsername, String targetUsername);

    boolean isFollowing(String followerUsername, String targetUsername);

    long countFollowers(String username);

    long countFollowing(String username);

    List<FollowUserView> followers(String username, String viewerUsername);

    List<FollowUserView> following(String username, String viewerUsername);
}
