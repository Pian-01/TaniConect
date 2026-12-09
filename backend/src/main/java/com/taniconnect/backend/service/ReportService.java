package com.taniconnect.backend.service;

import com.taniconnect.backend.dto.CreateReportRequest;
import com.taniconnect.backend.dto.ReportResponse;
import com.taniconnect.backend.entity.*;
import com.taniconnect.backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class ReportService {

    private static final Set<String> VALID_STATUSES =
            Set.of("PENDING", "REVIEWED", "RESOLVED", "REJECTED");

    private static final Set<String> FINAL_STATUSES =
            Set.of("RESOLVED", "REJECTED");

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final PostCommentRepository commentRepository;

    public ReportService(
            ReportRepository reportRepository,
            UserRepository userRepository,
            PostRepository postRepository,
            PostCommentRepository commentRepository) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional
    public ReportResponse createReport(String username, CreateReportRequest request) {
        User reporter = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        Report report = new Report();
        report.setReporter(reporter);
        report.setTargetType(request.targetType());
        report.setReason(request.reason());
        report.setDescription(request.description());

        switch (request.targetType()) {
            case "POST" -> {
                Post post = postRepository.findById(request.targetId())
                        .orElseThrow(() -> new RuntimeException("Post tidak ditemukan"));

                if (reportRepository.existsByReporterIdAndPostId(reporter.getId(), post.getId())) {
                    throw new IllegalArgumentException("Kamu sudah pernah melaporkan post ini");
                }

                report.setPost(post);
            }
            case "COMMENT" -> {
                PostComment comment = commentRepository.findById(request.targetId())
                        .orElseThrow(() -> new RuntimeException("Komentar tidak ditemukan"));

                if (reportRepository.existsByReporterIdAndCommentId(reporter.getId(), comment.getId())) {
                    throw new IllegalArgumentException("Kamu sudah pernah melaporkan komentar ini");
                }

                report.setComment(comment);
            }
            case "ACCOUNT" -> {
                User reportedUser = userRepository.findById(request.targetId())
                        .orElseThrow(() -> new RuntimeException("User yang dilaporkan tidak ditemukan"));

                if (reportRepository.existsByReporterIdAndReportedUserId(reporter.getId(), reportedUser.getId())) {
                    throw new IllegalArgumentException("Kamu sudah pernah melaporkan akun ini");
                }

                report.setReportedUser(reportedUser);
            }
            default -> throw new IllegalArgumentException("Tipe laporan tidak valid");
        }

        return toResponse(reportRepository.save(report));
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> getMyReports(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        return reportRepository.findByReporterIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> getAllReports(String status) {
        if (status == null || status.isBlank()) {
            return reportRepository.findAllByOrderByCreatedAtDesc()
                    .stream()
                    .map(this::toResponse)
                    .toList();
        }

        String normalizedStatus = status.trim().toUpperCase();
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            throw new IllegalArgumentException("Status laporan tidak valid");
        }

        return reportRepository.findByStatusOrderByCreatedAtDesc(normalizedStatus)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ReportResponse updateReportStatus(
            Long reportId,
            String username,
            String status) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Laporan tidak ditemukan"));

        User admin = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Admin tidak ditemukan"));

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status tujuan wajib diisi");
        }

        String nextStatus = status.trim().toUpperCase();
        if (!Set.of("REVIEWED", "RESOLVED", "REJECTED").contains(nextStatus)) {
            throw new IllegalArgumentException("Status tujuan tidak valid");
        }

        String currentStatus = report.getStatus();
        boolean allowed = switch (currentStatus) {
            case "PENDING" -> nextStatus.equals("REVIEWED");
            case "REVIEWED" -> FINAL_STATUSES.contains(nextStatus);
            default -> false;
        };

        if (!allowed) {
            throw new IllegalArgumentException(
                    "Perubahan status " + currentStatus + " menjadi " + nextStatus + " tidak diizinkan");
        }

        report.setStatus(nextStatus);
        report.setReviewedBy(admin);
        report.setReviewedAt(LocalDateTime.now());

        return toResponse(reportRepository.save(report));
    }

    private ReportResponse toResponse(Report report) {
        Long targetId = switch (report.getTargetType()) {
            case "POST" -> report.getPost().getId();
            case "COMMENT" -> report.getComment().getId();
            case "ACCOUNT" -> report.getReportedUser().getId();
            default -> null;
        };

        User reviewer = report.getReviewedBy();

        return new ReportResponse(
                report.getId(),
                report.getReporter().getId(),
                report.getReporter().getUsername(),
                report.getTargetType(),
                targetId,
                report.getReason(),
                report.getDescription(),
                report.getStatus(),
                reviewer == null ? null : reviewer.getId(),
                reviewer == null ? null : reviewer.getUsername(),
                report.getReviewedAt(),
                report.getCreatedAt(),
                report.getUpdatedAt()
        );
    }
}
