package com.taniconnect.backend.dto;
import jakarta.validation.constraints.*;
public record AttachmentCreateRequest(
 @NotBlank @Size(max=4000) String fileUrl,
 @Size(max=255) String fileName,
 @Size(max=100) String fileType,
 @PositiveOrZero Long fileSize
) {}
