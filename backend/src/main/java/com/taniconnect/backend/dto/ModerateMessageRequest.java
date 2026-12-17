package com.taniconnect.backend.dto;
import jakarta.validation.constraints.*;
public record ModerateMessageRequest(@Pattern(regexp="HIDDEN|RESTORED|DELETED") String action,@Size(max=2000) String reason) {}
