package com.twitter.repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.twitter.model.Follow;
import com.twitter.model.FollowId;
import com.twitter.model.User;

public interface FollowRepository extends JpaRepository<Follow, FollowId> {

    @Query("select count(f) from Follow f where f.id.followeeId = :userId")
    long countFollowers(@Param("userId") long userId);

    @Query("select count(f) from Follow f where f.id.followerId = :userId")
    long countFollowing(@Param("userId") long userId);

    @Query("""
            select u from User u
            where u.id in (select f.id.followerId from Follow f where f.id.followeeId = :userId)
            order by u.username
            """)
    List<User> findFollowers(@Param("userId") long userId, Pageable pageable);

    @Query("""
            select u from User u
            where u.id in (select f.id.followeeId from Follow f where f.id.followerId = :userId)
            order by u.username
            """)
    List<User> findFollowing(@Param("userId") long userId, Pageable pageable);

    @Query("""
            select f.id.followeeId from Follow f
            where f.id.followerId = :viewerId and f.id.followeeId in :candidateIds
            """)
    Set<Long> findFollowedAmong(@Param("viewerId") long viewerId,
                                @Param("candidateIds") Collection<Long> candidateIds);
}
