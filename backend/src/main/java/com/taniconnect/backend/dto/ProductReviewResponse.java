package com.taniconnect.backend.dto;

import java.time.LocalDateTime;

public record ProductReviewResponse(
        Long id, Long orderId, Long reviewerId, Long revieweeId,
        Short rating, String comment, LocalDateTime createdAt
) {}
