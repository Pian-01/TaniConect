package com.taniconnect.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CallSignalRequest(
        @NotNull @Positive Long targetUserId,
        @NotBlank @Pattern(regexp = "OFFER|ANSWER|ICE_CANDIDATE") String type,
        @Size(max = 20000) String sdp,
        @Size(max = 10000) String candidate,
        @Size(max = 255) String sdpMid,
        @Min(0) @Max(65535) Integer sdpMLineIndex
) {}
