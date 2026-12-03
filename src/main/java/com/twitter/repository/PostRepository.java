package com.twitter.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.twitter.model.Post;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long> {

    @EntityGraph(attributePaths = "author")
    @Query("""
        select p from Post p
        where lower(p.author.username) = lower(:username)
        order by p.createdAt desc, p.id desc
        """)
    List<Post> findLatestByAuthor(@Param("username") String username, Pageable pageable);

    @Query("""
        select count(p) from Post p
        where lower(p.author.username) = lower(:username)
        """)
    long countByAuthor(@Param("username") String username);
}
