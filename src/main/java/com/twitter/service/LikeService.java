package com.twitter.service;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public interface LikeService {

    void like(String username, long postId);

    void unlike(String username, long postId);

    boolean isLiked(String username, long postId);

    long likeCount(long postId);

    Map<Long, Long> likeCounts(Collection<Long> postIds);

    Set<Long> likedByViewer(String username, Collection<Long> postIds);
}
