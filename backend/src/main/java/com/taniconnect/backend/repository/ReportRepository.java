package com.taniconnect.backend.repository;

import com.taniconnect.backend.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByReporterIdOrderByCreatedAtDesc(Long reporterId);

    List<Report> findByStatusOrderByCreatedAtDesc(String status);

    List<Report> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {
            "reporter", "reviewedBy", "post", "comment", "reportedUser"
    })
    Page<Report> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = {
            "reporter", "reviewedBy", "post", "comment", "reportedUser"
    })
    Page<Report> findByStatusOrderByCreatedAtDesc(
            String status, Pageable pageable
    );

    @EntityGraph(attributePaths = {
            "reporter", "reviewedBy", "post", "comment", "reportedUser"
    })
    Page<Report> findByTargetTypeOrderByCreatedAtDesc(
            String targetType, Pageable pageable
    );

    @EntityGraph(attributePaths = {
            "reporter", "reviewedBy", "post", "comment", "reportedUser"
    })
    Page<Report> findByStatusAndTargetTypeOrderByCreatedAtDesc(
            String status, String targetType, Pageable pageable
    );

    boolean existsByReporterIdAndPostId(Long reporterId, Long postId);

    boolean existsByReporterIdAndCommentId(Long reporterId, Long commentId);

    boolean existsByReporterIdAndReportedUserId(Long reporterId, Long reportedUserId);
}
