package com.taniconnect.backend.repository;

import com.taniconnect.backend.entity.PostComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PostCommentRepository
        extends JpaRepository<PostComment, Long> {

    List<PostComment> findByPostIdOrderByCreatedAtAsc(Long postId);

    Optional<PostComment> findByIdAndUserId(Long commentId, Long userId);

    List<PostComment> findByUserIdOrderByCreatedAtDesc(Long userId);

    long countByPostId(Long postId);

    @Query("""
        SELECT c.post.id, COUNT(c.id)
        FROM PostComment c
        WHERE c.post.id IN :postIds
        GROUP BY c.post.id
    """)
    List<Object[]> countCommentsByPostIds(@Param("postIds") List<Long> postIds);

    @EntityGraph(attributePaths = {"user", "post"})
    Page<PostComment> findByPostIdAndParentCommentIsNullOrderByCreatedAtAsc(
            Long postId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"user", "post"})
    List<PostComment> findByParentComment_IdInOrderByCreatedAtAsc(
            Collection<Long> parentCommentIds
    );
}
