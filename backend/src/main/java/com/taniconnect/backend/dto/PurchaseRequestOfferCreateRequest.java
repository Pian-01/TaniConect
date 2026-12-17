package com.taniconnect.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PurchaseRequestOfferCreateRequest(
        @NotNull @DecimalMin(value = "0.01") BigDecimal offeredPrice,
        @NotNull @DecimalMin(value = "0.01") BigDecimal quantity,
        @Size(max = 5000) String message
) {}