package com.taniconnect.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ListingOrderCreateRequest(
        @NotNull @Positive Long listingId,
        @NotNull @DecimalMin("0.01") BigDecimal quantity,
        @Size(max=2000) String shippingAddress,
        @Size(max=5000) String notes
) {}
