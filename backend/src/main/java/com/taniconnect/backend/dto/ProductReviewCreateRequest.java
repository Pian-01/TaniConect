package com.taniconnect.backend.dto;

import jakarta.validation.constraints.*;

public record ProductReviewCreateRequest(
        @NotNull @Min(1) @Max(5) Short rating,
        @Size(max=5000) String comment
) {}
