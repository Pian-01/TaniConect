package com.taniconnect.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateOrderStatusRequest(
        @NotBlank
        @Pattern(
                regexp = "CONFIRMED|PROCESSING|SHIPPED|COMPLETED|CANCELLED",
                message = "Status pesanan tidak valid"
        )
        String status
) {}
