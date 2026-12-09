package com.taniconnect.backend.dto;

import java.time.LocalDateTime;

public record ReportResponse(
        Long id,
        Long reporterId,
        String reporterUsername,
        String targetType,
        Long targetId,
        String reason,
        String description,
        String status,
        Long reviewerId,
        String reviewerUsername,
        LocalDateTime reviewedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
