package com.taniconnect.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PurchaseRequestResponse(
        Long id,
        Long buyerId,
        Long commodityId,
        BigDecimal quantity,
        String unit,
        BigDecimal targetPrice,
        String description,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}