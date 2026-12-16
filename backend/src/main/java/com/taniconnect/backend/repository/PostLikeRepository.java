package com.taniconnect.backend.repository;

import com.taniconnect.backend.entity.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    Optional<PostLike> findByPostIdAndUserId(Long postId, Long userId);

    List<PostLike> findByPostId(Long postId);

    long countByPostId(Long postId);

    boolean existsByPostIdAndUserId(Long postId, Long userId);

    @Query("""
        SELECT l.post.id, COUNT(l.id)
        FROM PostLike l
        WHERE l.post.id IN :postIds
        GROUP BY l.post.id
    """)
    List<Object[]> countLikesByPostIds(@Param("postIds") List<Long> postIds);

    @Query("""
        SELECT l.post.id
        FROM PostLike l
        WHERE l.post.id IN :postIds
          AND l.user.id = :userId
    """)
    List<Long> findLikedPostIdsByUser(
            @Param("postIds") List<Long> postIds,
            @Param("userId") Long userId
    );
}
