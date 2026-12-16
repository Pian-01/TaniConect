package com.taniconnect.backend.repository;

import com.taniconnect.backend.entity.PostShare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostShareRepository extends JpaRepository<PostShare, Long> {

    List<PostShare> findByPostIdOrderByCreatedAtDesc(Long postId);

    List<PostShare> findByUserIdOrderByCreatedAtDesc(Long userId);

    long countByPostId(Long postId);

    boolean existsByPostIdAndUserId(Long postId, Long userId);

    @Query("""
        SELECT s.post.id, COUNT(s.id)
        FROM PostShare s
        WHERE s.post.id IN :postIds
        GROUP BY s.post.id
    """)
    List<Object[]> countSharesByPostIds(@Param("postIds") List<Long> postIds);
}
