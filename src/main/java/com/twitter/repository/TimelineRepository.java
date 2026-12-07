package com.twitter.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.twitter.model.Post;

public interface TimelineRepository extends Repository<Post, Long> {

    @EntityGraph(attributePaths = "author")
    @Query("""
            select p from Post p
            where (p.author.id = :viewerId
                   or p.author.id in (select f.id.followeeId from Follow f where f.id.followerId = :viewerId))
              and (p.createdAt < :cursorAt or (p.createdAt = :cursorAt and p.id < :cursorId))
            order by p.createdAt desc, p.id desc
            """)
    List<Post> findHomeTimeline(@Param("viewerId") long viewerId,
                                @Param("cursorAt") Instant cursorAt,
                                @Param("cursorId") long cursorId,
                                Pageable pageable);

    @EntityGraph(attributePaths = "author")
    @Query("""
            select p from Post p
            where p.author.id = :authorId
              and (p.createdAt < :cursorAt or (p.createdAt = :cursorAt and p.id < :cursorId))
            order by p.createdAt desc, p.id desc
            """)
    List<Post> findAuthorPosts(@Param("authorId") long authorId,
                               @Param("cursorAt") Instant cursorAt,
                               @Param("cursorId") long cursorId,
                               Pageable pageable);
}
