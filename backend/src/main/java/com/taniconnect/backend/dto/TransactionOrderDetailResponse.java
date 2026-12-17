package com.taniconnect.backend.dto;

import java.util.List;

public record TransactionOrderDetailResponse(
        TransactionOrderResponse order,
        List<OrderItemResponse> items
) {}
