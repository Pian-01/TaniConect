package com.taniconnect.backend.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        Long listingId,
        Long commodityId,
        BigDecimal quantity,
        String unit,
        BigDecimal priceSnapshot,
        BigDecimal subtotal
) {}
