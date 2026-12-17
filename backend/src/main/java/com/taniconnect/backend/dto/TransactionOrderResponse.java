package com.taniconnect.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionOrderResponse(
        Long id,
        Long buyerId,
        Long sellerId,
        String orderSource,
        Long requestId,
        Long acceptedOfferId,
        BigDecimal totalAmount,
        String status,
        String paymentStatus,
        String shippingAddress,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}