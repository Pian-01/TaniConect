package com.taniconnect.backend.dto;
import jakarta.validation.constraints.*;
public record SendMessageRequest(@NotBlank @Size(max=5000) String content) {}
