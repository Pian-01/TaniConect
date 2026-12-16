package com.taniconnect.backend.repository;

import com.taniconnect.backend.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    // Feed Latest
    List<Post> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"user"})
    Page<Post> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // Post berdasarkan user
    @EntityGraph(attributePaths = {"user"})
    List<Post> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Feed Following
    @EntityGraph(attributePaths = {"user"})
    @Query("""
        SELECT p FROM Post p
        WHERE p.user.id IN (
            SELECT f.following.id
            FROM Follow f
            WHERE f.follower.id = :userId
        )
        ORDER BY p.createdAt DESC
    """)
    Page<Post> findFollowingPosts(
            @Param("userId") Long userId,
            Pageable pageable
    );

    // Feed For You
    @EntityGraph(attributePaths = {"user"})
    @Query("""
        SELECT p FROM Post p
        ORDER BY
        (
            SELECT COUNT(l)
            FROM PostLike l
            WHERE l.post = p
        ) +
        (
            SELECT COUNT(c)
            FROM PostComment c
            WHERE c.post = p
        ) DESC,
        p.createdAt DESC
    """)
    Page<Post> findForYouPosts(Pageable pageable);
}
