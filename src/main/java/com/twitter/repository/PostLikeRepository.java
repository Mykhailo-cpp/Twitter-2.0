package com.twitter.repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.twitter.model.PostLike;
import com.twitter.model.PostLikeId;

public interface PostLikeRepository extends JpaRepository<PostLike, PostLikeId> {

    @Query("select count(l) from PostLike l where l.id.postId = :postId")
    long countByPostId(@Param("postId") long postId);

    @Query("""
            select l.id.postId as postId, count(l) as total
            from PostLike l
            where l.id.postId in :postIds
            group by l.id.postId
            """)
    List<LikeCountRow> countByPostIds(@Param("postIds") Collection<Long> postIds);

    @Query("select l.id.postId from PostLike l where l.id.userId = :userId and l.id.postId in :postIds")
    Set<Long> findLikedPostIds(@Param("userId") long userId, @Param("postIds") Collection<Long> postIds);

    interface LikeCountRow {
        Long getPostId();

        Long getTotal();
    }
}
