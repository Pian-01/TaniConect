package com.taniconnect.backend.repository;

import com.taniconnect.backend.entity.PostComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PostCommentRepository
        extends JpaRepository<PostComment, Long> {

    List<PostComment> findByPostIdOrderByCreatedAtAsc(Long postId);

    Optional<PostComment> findByIdAndUserId(Long commentId, Long userId);

    List<PostComment> findByUserIdOrderByCreatedAtDesc(Long userId);

    long countByPostId(Long postId);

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
