package com.taniconnect.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PurchaseRequestCreateRequest(
        @NotNull @Positive Long commodityId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal quantity,
        @NotBlank @Size(max = 30) String unit,
        @DecimalMin(value = "0.01") BigDecimal targetPrice,
        String description
) {}