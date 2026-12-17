package com.taniconnect.backend.dto;
import java.time.LocalDateTime;
public record AttachmentResponse(Long id,Long messageId,String fileUrl,String fileName,String fileType,Long fileSize,LocalDateTime createdAt) {}
