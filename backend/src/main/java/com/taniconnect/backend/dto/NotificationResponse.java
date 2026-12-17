package com.taniconnect.backend.dto;

import java.time.OffsetDateTime;

public record NotificationResponse(
        Long id,
        String title,
        String message,
        String type,
        Long referenceId,
        String referenceType,
        Boolean isRead,
        OffsetDateTime createdAt
) {}
