package com.taniconnect.backend.dto;
import java.time.LocalDateTime;
public record MessageResponse(Long id,Long conversationId,Long senderId,String content,String messageType,LocalDateTime createdAt) {}
