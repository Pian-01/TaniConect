package com.taniconnect.backend.dto;
import jakarta.validation.constraints.*;
import java.util.List;
public record GroupConversationRequest(@NotEmpty @Size(min=2,max=20) List<@NotNull @Positive Long> participantIds) {}
