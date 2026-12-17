package com.taniconnect.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PurchaseRequestOfferResponse(
        Long id,
        Long requestId,
        Long farmerId,
        BigDecimal offeredPrice,
        BigDecimal quantity,
        String message,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}